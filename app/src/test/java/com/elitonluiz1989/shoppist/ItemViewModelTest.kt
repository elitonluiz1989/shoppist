package com.elitonluiz1989.shoppist

import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ItemRepository
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.ShoppingList
import com.elitonluiz1989.domain.UnitType
import com.elitonluiz1989.shoppist.items.ItemEvent
import com.elitonluiz1989.shoppist.items.ItemSortOrder
import com.elitonluiz1989.shoppist.items.ItemState
import com.elitonluiz1989.shoppist.items.ItemViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeItemRepository
    private lateinit var viewModel: ItemViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeItemRepository()
        viewModel = ItemViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun quickAddWithDefaultItemName_addsItemAndDoesNotSaveDefaultAsSuggestion() = runTest {
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdatePrice("1299"))
        viewModel.onEvent(ItemEvent.Submit)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(1, state.items.size)
        assertEquals(ItemState.DEFAULT_ITEM_NAME, state.items.first().name)
        assertEquals(1299L, state.totalCents)
        assertEquals(ItemState.DEFAULT_ITEM_NAME, state.form.name)
        assertEquals("", state.form.price)
        assertTrue(state.suggestions.isEmpty())
    }

    @Test
    fun addNamedItemAndKgItem_savesSuggestionsAndComputesTotals() = runTest {
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdateName("Café Arábica"))
        viewModel.onEvent(ItemEvent.UpdateQuantity("2"))
        viewModel.onEvent(ItemEvent.UpdatePrice("2500"))
        viewModel.onEvent(ItemEvent.Submit)

        viewModel.onEvent(ItemEvent.UpdateName("Picanha"))
        viewModel.onEvent(ItemEvent.UpdateUnitType(UnitType.KILOGRAM))
        viewModel.onEvent(ItemEvent.UpdateWeightGrams("500"))
        viewModel.onEvent(ItemEvent.UpdatePrice("6000"))
        viewModel.onEvent(ItemEvent.Submit)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(2, state.items.size)
        assertEquals(8000L, state.totalCents)
        assertEquals(2, state.suggestions.size)

        // Typing partial query surfaces matching suggestion
        viewModel.onEvent(ItemEvent.UpdateName("Caf"))
        val matching = viewModel.state.value.matchingSuggestions
        assertEquals(1, matching.size)
        assertEquals("Café Arábica", matching.first().name)

        // Applying suggestion populates form fields
        viewModel.onEvent(ItemEvent.ApplySuggestion(matching.first()))
        assertEquals("Café Arábica", viewModel.state.value.form.name)
        assertEquals("2500", viewModel.state.value.form.price)
    }

    @Test
    fun toggleCheckedAndInstantDeleteWithUndoRestore_workCorrectly() = runTest {
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdateName("Leite"))
        viewModel.onEvent(ItemEvent.UpdatePrice("650"))
        viewModel.onEvent(ItemEvent.Submit)
        advanceUntilIdle()

        val added = viewModel.state.value.items.first()
        viewModel.onEvent(ItemEvent.ToggleChecked(added))
        advanceUntilIdle()

        val checked = viewModel.state.value.items.first()
        assertTrue(checked.isChecked)
        assertEquals(650L, viewModel.state.value.checkedTotalCents)

        // Instant delete removes immediately and updates total
        viewModel.onEvent(ItemEvent.Delete(checked))
        advanceUntilIdle()
        assertTrue(viewModel.state.value.items.isEmpty())
        assertEquals(0L, viewModel.state.value.totalCents)

        // Undo restores the exact item
        viewModel.onEvent(ItemEvent.Restore(checked))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.items.size)
        assertTrue(viewModel.state.value.items.first().isChecked)
    }

    @Test
    fun searchAndSortOrders_filterAndOrderItemsCorrectly() = runTest {
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdateName("Banana"))
        viewModel.onEvent(ItemEvent.UpdatePrice("800"))
        viewModel.onEvent(ItemEvent.Submit)

        viewModel.onEvent(ItemEvent.UpdateName("Arroz"))
        viewModel.onEvent(ItemEvent.UpdatePrice("3200"))
        viewModel.onEvent(ItemEvent.Submit)

        viewModel.onEvent(ItemEvent.UpdateName("Café"))
        viewModel.onEvent(ItemEvent.UpdatePrice("1500"))
        viewModel.onEvent(ItemEvent.Submit)
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdateSortOrder(ItemSortOrder.NAME))
        assertEquals(
            listOf("Arroz", "Banana", "Café"),
            viewModel.state.value.filteredAndSortedItems.map { it.name }
        )

        viewModel.onEvent(ItemEvent.UpdateSortOrder(ItemSortOrder.HIGHEST_PRICE))
        assertEquals(
            listOf("Arroz", "Café", "Banana"),
            viewModel.state.value.filteredAndSortedItems.map { it.name }
        )

        viewModel.onEvent(ItemEvent.UpdateSearchQuery("caf"))
        assertEquals(
            listOf("Café"),
            viewModel.state.value.filteredAndSortedItems.map { it.name }
        )
    }

    @Test
    fun multipleListsBudgetAndKeepScreenOn_manageStateProperly() = runTest {
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdateBudget(30000L))
        advanceUntilIdle()
        assertEquals(30000L, viewModel.state.value.currentBudgetCents)

        viewModel.onEvent(ItemEvent.UpdateBudget(null))
        advanceUntilIdle()
        assertNull(viewModel.state.value.currentBudgetCents)

        // Create second list and verify isolation
        val firstListId = viewModel.state.value.selectedListId
        viewModel.onEvent(ItemEvent.CreateList("Churrasco"))
        advanceUntilIdle()

        val secondListId = viewModel.state.value.selectedListId
        assertTrue(secondListId != firstListId)
        assertEquals("Churrasco", viewModel.state.value.currentList?.name)

        viewModel.onEvent(ItemEvent.RenameList(secondListId, "Churrasco Domingo"))
        advanceUntilIdle()
        assertEquals("Churrasco Domingo", viewModel.state.value.currentList?.name)

        // Delete active list falls back to remaining list
        viewModel.onEvent(ItemEvent.DeleteList(secondListId))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.lists.size)
        assertEquals(firstListId, viewModel.state.value.selectedListId)

        // Cannot delete the last remaining list
        viewModel.onEvent(ItemEvent.DeleteList(firstListId))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.lists.size)

        // Keep screen on toggle
        assertFalse(viewModel.state.value.keepScreenOn)
        viewModel.onEvent(ItemEvent.ToggleKeepScreenOn(true))
        assertTrue(viewModel.state.value.keepScreenOn)
    }

    @Test
    fun priceInput_enforcesMaxDigits() = runTest {
        advanceUntilIdle()

        viewModel.onEvent(ItemEvent.UpdatePrice("999999999999"))
        assertEquals(8, viewModel.state.value.form.price.length)
    }
}

private class FakeItemRepository : ItemRepository {
    private var nextListId = 1L
    private var nextItemId = 1L

    private val listsFlow = MutableStateFlow<List<ShoppingList>>(emptyList())
    private val itemsFlow = MutableStateFlow<List<Item>>(emptyList())
    private val suggestionsFlow = MutableStateFlow<List<ItemSuggestion>>(emptyList())

    override fun getLists(): Flow<List<ShoppingList>> = listsFlow

    override suspend fun ensureDefaultList(defaultName: String): Long {
        listsFlow.value.firstOrNull()?.let { return it.id }
        val id = nextListId++
        listsFlow.value = listOf(ShoppingList(id = id, name = defaultName))
        return id
    }

    override suspend fun createList(name: String): Long {
        val id = nextListId++
        listsFlow.update { it + ShoppingList(id = id, name = name) }
        return id
    }

    override suspend fun renameList(listId: Long, newName: String) {
        listsFlow.update { lists ->
            lists.map { if (it.id == listId) it.copy(name = newName) else it }
        }
    }

    override suspend fun updateListBudget(listId: Long, budgetCents: Long?) {
        listsFlow.update { lists ->
            lists.map { if (it.id == listId) it.copy(budgetCents = budgetCents) else it }
        }
    }

    override suspend fun deleteList(listId: Long) {
        itemsFlow.update { items -> items.filterNot { it.listId == listId } }
        listsFlow.update { lists -> lists.filterNot { it.id == listId } }
    }

    override fun getItems(listId: Long): Flow<List<Item>> {
        return itemsFlow.map { items -> items.filter { it.listId == listId } }
    }

    override suspend fun upsert(item: Item) {
        itemsFlow.update { items ->
            val targetId = if (item.id == 0L) nextItemId++ else item.id
            val updated = item.copy(id = targetId)
            val exists = items.any { it.id == targetId }
            if (exists) items.map { if (it.id == targetId) updated else it }
            else items + updated
        }
    }

    override suspend fun delete(item: Item) {
        itemsFlow.update { items -> items.filterNot { it.id == item.id } }
    }

    override suspend fun deleteChecked(listId: Long) {
        itemsFlow.update { items -> items.filterNot { it.listId == listId && it.isChecked } }
    }

    override suspend fun deleteAll(listId: Long) {
        itemsFlow.update { items -> items.filterNot { it.listId == listId } }
    }

    override fun getSuggestions(): Flow<List<ItemSuggestion>> = suggestionsFlow

    override suspend fun saveSuggestion(suggestion: ItemSuggestion) {
        suggestionsFlow.update { existing ->
            listOf(suggestion) + existing.filterNot { it.name.equals(suggestion.name, ignoreCase = true) }
        }
    }
}
