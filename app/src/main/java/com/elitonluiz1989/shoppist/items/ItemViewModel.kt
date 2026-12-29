package com.elitonluiz1989.shoppist.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ItemRepository
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.UnitType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ItemViewModel @Inject constructor(
    private val repository: ItemRepository
) : ViewModel() {
    private val selectedListIdFlow = MutableStateFlow(Item.DEFAULT_LIST_ID)

    private fun defaultItem(listId: Long = selectedListIdFlow.value) = Item(
        id = 0,
        name = ItemState.DEFAULT_ITEM_NAME,
        quantity = 1,
        price = 0,
        isChecked = false,
        unitType = UnitType.UNIT,
        weightGrams = 1000,
        listId = listId
    )

    private val _state = MutableStateFlow(
        ItemState(
            isLoading = true,
            form = ItemFormData(
                id = 0,
                name = ItemState.DEFAULT_ITEM_NAME,
                quantity = "1",
                price = "",
                unitType = UnitType.UNIT,
                weightGrams = "1000",
                isChecked = false
            )
        )
    )
    val state: StateFlow<ItemState> = _state.asStateFlow()

    init {
        initializeDefaultList()
        observeLists()
        observeItems()
        observeSuggestions()
    }

    fun onEvent(event: ItemEvent) {
        when (event) {
            is ItemEvent.UpdateId -> updateId(event.value)
            is ItemEvent.UpdateName -> updateName(event.value)
            is ItemEvent.UpdateQuantity -> updateQuantity(event.value)
            is ItemEvent.UpdatePrice -> updatePrice(event.value)
            is ItemEvent.UpdateUnitType -> updateUnitType(event.value)
            is ItemEvent.UpdateWeightGrams -> updateWeightGrams(event.value)
            is ItemEvent.ApplySuggestion -> applySuggestion(event.suggestion)
            is ItemEvent.UpdateForm -> updateForm(event.value)
            is ItemEvent.ToggleChecked -> toggleChecked(event.item)
            is ItemEvent.MarkFormAsTouched -> markFormTouched()
            is ItemEvent.Add -> add()
            is ItemEvent.Delete -> delete(event.item)
            is ItemEvent.Restore -> restore(event.item)
            is ItemEvent.ClearChecked -> clearChecked()
            is ItemEvent.ClearAll -> clearAll()
            is ItemEvent.Reset -> reset()
            is ItemEvent.Submit -> submit()
            is ItemEvent.UpdateSearchQuery -> updateSearchQuery(event.query)
            is ItemEvent.UpdateSortOrder -> updateSortOrder(event.sortOrder)
            is ItemEvent.ToggleKeepScreenOn -> toggleKeepScreenOn(event.enabled)
            is ItemEvent.SelectList -> selectList(event.listId)
            is ItemEvent.CreateList -> createList(event.name)
            is ItemEvent.RenameList -> renameList(event.listId, event.newName)
            is ItemEvent.DeleteList -> deleteList(event.listId)
            is ItemEvent.UpdateBudget -> updateBudget(event.budgetCents)
        }
    }

    private fun initializeDefaultList() {
        viewModelScope.launch {
            val defaultId = repository.ensureDefaultList("Shoppist")
            selectedListIdFlow.value = defaultId
            _state.update { it.copy(selectedListId = defaultId) }
        }
    }

    private fun observeLists() {
        viewModelScope.launch {
            repository.getLists().collect { lists ->
                _state.update { current ->
                    val validSelectedId = if (lists.any { it.id == current.selectedListId }) {
                        current.selectedListId
                    } else {
                        lists.firstOrNull()?.id ?: current.selectedListId
                    }

                    if (validSelectedId != selectedListIdFlow.value && lists.isNotEmpty()) {
                        selectedListIdFlow.value = validSelectedId
                    }

                    current.copy(
                        lists = lists,
                        selectedListId = validSelectedId
                    )
                }
            }
        }
    }

    private fun observeItems() {
        viewModelScope.launch {
            selectedListIdFlow
                .flatMapLatest { listId -> repository.getItems(listId) }
                .collect { allItems ->
                    _state.update { it.copy(items = allItems, isLoading = false) }
                }
        }
    }

    private fun observeSuggestions() {
        viewModelScope.launch {
            repository.getSuggestions().collect { suggestions ->
                _state.update { it.copy(suggestions = suggestions) }
            }
        }
    }

    private fun updateId(value: Long) {
        _state.update { it.copy(form = it.form.copy(id = value)) }
    }

    private fun updateName(value: String) {
        _state.update { it.copy(form = it.form.copy(name = value)) }
    }

    private fun updateQuantity(value: String) {
        if (value.any { !it.isDigit() }) return

        _state.update { it.copy(form = it.form.copy(quantity = value.take(2))) }
    }

    private fun updatePrice(value: String) {
        val digits = value.filter { it.isDigit() }.take(ItemFormData.MAX_PRICE_DIGITS)
        _state.update { it.copy(form = it.form.copy(price = digits)) }
    }

    private fun updateUnitType(value: UnitType) {
        _state.update {
            it.copy(
                form = it.form.copy(
                    unitType = value,
                    weightGrams = if (value == UnitType.KILOGRAM && it.form.weightGrams.isBlank()) {
                        "1000"
                    } else {
                        it.form.weightGrams
                    }
                )
            )
        }
    }

    private fun updateWeightGrams(value: String) {
        val digits = value.filter { it.isDigit() }.take(ItemFormData.MAX_WEIGHT_DIGITS)
        _state.update { it.copy(form = it.form.copy(weightGrams = digits)) }
    }

    private fun applySuggestion(suggestion: ItemSuggestion) {
        _state.update { current ->
            current.copy(
                form = current.form.copy(
                    name = suggestion.name,
                    price = if (suggestion.lastPrice > 0) suggestion.lastPrice.toString() else "",
                    unitType = suggestion.lastUnitType,
                    weightGrams = suggestion.lastWeightGrams.coerceAtLeast(1).toString()
                )
            )
        }
    }

    private fun updateForm(value: Item) {
        val price = if (value.price > 0) value.price.toString() else ""

        _state.update {
            it.copy(
                form = ItemFormData(
                    id = value.id,
                    name = value.name,
                    quantity = value.quantity.toString(),
                    price = price,
                    unitType = value.unitType,
                    weightGrams = value.weightGrams.toString(),
                    isChecked = value.isChecked,
                    formTouched = false
                )
            )
        }
    }

    private fun toggleChecked(item: Item) {
        viewModelScope.launch {
            repository.upsert(item.copy(isChecked = !item.isChecked))
        }
    }

    private fun markFormTouched() {
        _state.update { it.copy(form = it.form.copy(formTouched = true)) }
    }

    private fun add() {
        val form = state.value.form
        if (!form.valid) return

        val trimmedName = form.name.trim()
        val listId = state.value.selectedListId
        val item = Item(
            id = form.id,
            name = trimmedName,
            quantity = if (form.unitType == UnitType.UNIT) form.quantityConverted else 1,
            price = form.priceConverted,
            isChecked = form.isChecked,
            unitType = form.unitType,
            weightGrams = if (form.unitType == UnitType.KILOGRAM) form.weightGramsConverted else 1000,
            listId = listId
        )

        updateForm(defaultItem(listId))

        viewModelScope.launch {
            repository.upsert(item)

            if (!trimmedName.equals(ItemState.DEFAULT_ITEM_NAME, ignoreCase = true)) {
                repository.saveSuggestion(
                    ItemSuggestion(
                        name = trimmedName,
                        lastPrice = item.price,
                        lastUnitType = item.unitType,
                        lastWeightGrams = item.weightGrams
                    )
                )
            }
        }
    }

    private fun reset() {
        updateForm(defaultItem())
    }

    private fun delete(item: Item) {
        viewModelScope.launch {
            repository.delete(item)
            if (state.value.form.idValid && state.value.form.id == item.id) {
                reset()
            }
        }
    }

    private fun restore(item: Item) {
        viewModelScope.launch {
            repository.upsert(item)
        }
    }

    private fun clearChecked() {
        viewModelScope.launch {
            repository.deleteChecked(state.value.selectedListId)
            if (state.value.form.isChecked && state.value.form.idValid) {
                reset()
            }
        }
    }

    private fun clearAll() {
        viewModelScope.launch {
            repository.deleteAll(state.value.selectedListId)
            reset()
        }
    }

    private fun submit() {
        markFormTouched()
        add()
    }

    private fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    private fun updateSortOrder(sortOrder: ItemSortOrder) {
        _state.update { it.copy(sortOrder = sortOrder) }
    }

    private fun toggleKeepScreenOn(enabled: Boolean) {
        _state.update { it.copy(keepScreenOn = enabled) }
    }

    private fun selectList(listId: Long) {
        if (listId == selectedListIdFlow.value) return
        selectedListIdFlow.value = listId
        _state.update {
            it.copy(
                selectedListId = listId,
                searchQuery = "",
                isLoading = true
            )
        }
        reset()
    }

    private fun createList(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            val newId = repository.createList(trimmed)
            selectList(newId)
        }
    }

    private fun renameList(listId: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            repository.renameList(listId, trimmed)
        }
    }

    private fun deleteList(listId: Long) {
        val currentLists = state.value.lists
        if (currentLists.size <= 1) return

        viewModelScope.launch {
            val fallbackId = currentLists.firstOrNull { it.id != listId }?.id ?: Item.DEFAULT_LIST_ID
            repository.deleteList(listId)
            if (selectedListIdFlow.value == listId) {
                selectList(fallbackId)
            }
        }
    }

    private fun updateBudget(budgetCents: Long?) {
        val sanitized = budgetCents?.takeIf { it > 0L }
        viewModelScope.launch {
            repository.updateListBudget(state.value.selectedListId, sanitized)
        }
    }
}
