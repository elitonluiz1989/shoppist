package com.elitonluiz1989.data

import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ItemRepository
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.ShoppingList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject

class ItemRepositoryImpl @Inject constructor(
    private val dao: ItemsDao
) : ItemRepository {
    override fun getLists(): Flow<List<ShoppingList>> {
        return dao.getLists().map { entities -> entities.map { it.toShoppingList() } }
    }

    override suspend fun ensureDefaultList(defaultName: String): Long {
        val existingId = dao.getFirstListId()
        if (existingId != null) return existingId

        return dao.insertList(
            ShoppingListEntity(
                id = Item.DEFAULT_LIST_ID,
                name = defaultName,
                budgetCents = null
            )
        )
    }

    override suspend fun createList(name: String): Long {
        return dao.insertList(ShoppingListEntity(name = name.trim()))
    }

    override suspend fun renameList(listId: Long, newName: String) {
        dao.renameList(listId, newName.trim())
    }

    override suspend fun updateListBudget(listId: Long, budgetCents: Long?) {
        dao.updateListBudget(listId, budgetCents)
    }

    override suspend fun deleteList(listId: Long) {
        dao.deleteAll(listId)
        dao.deleteList(listId)
    }

    override fun getItems(listId: Long): Flow<List<Item>> {
        return dao.getItemsByList(listId).map { list -> list.map { it.toItem() } }
    }

    override suspend fun upsert(item: Item) {
        dao.upsert(ItemEntity.fromItem(item))
    }

    override suspend fun delete(item: Item) {
        dao.delete(ItemEntity.fromItem(item))
    }

    override suspend fun deleteChecked(listId: Long) {
        dao.deleteChecked(listId)
    }

    override suspend fun deleteAll(listId: Long) {
        dao.deleteAll(listId)
    }

    override fun getSuggestions(): Flow<List<ItemSuggestion>> {
        return dao.getSuggestions().map { entities -> entities.map { it.toSuggestion() } }
    }

    override suspend fun saveSuggestion(suggestion: ItemSuggestion) {
        val trimmed = suggestion.name.trim()
        if (trimmed.isBlank()) return

        dao.upsertHistory(
            ItemHistoryEntity(
                normalizedName = trimmed.lowercase(Locale.ROOT),
                displayName = trimmed,
                lastPrice = suggestion.lastPrice,
                lastUnitType = suggestion.lastUnitType.name,
                lastWeightGrams = suggestion.lastWeightGrams,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
