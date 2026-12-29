package com.elitonluiz1989.shoppist.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemViewModel @Inject constructor(
    private val repository: ItemRepository
) : ViewModel() {
    private val _defaultItem = Item(
        id = 0,
        name = "Item",
        quantity = 1,
        price = 0,
        isChecked = false
    )

    private val _state = MutableStateFlow(
        ItemState(
            form = ItemFormData(
                id = _defaultItem.id,
                name = _defaultItem.name,
                quantity = _defaultItem.quantity.toString(),
                price = "",
                isChecked = _defaultItem.isChecked
            )
        )
    )
    val state: StateFlow<ItemState> = _state.asStateFlow()

    init {
        observeItems()
    }

    fun onEvent(event: ItemEvent) {
        when (event) {
            is ItemEvent.UpdateId -> updateId(event.value)
            is ItemEvent.UpdateName -> updateName(event.value)
            is ItemEvent.UpdateQuantity -> updateQuantity(event.value)
            is ItemEvent.UpdatePrice -> updatePrice(event.value)
            is ItemEvent.UpdateForm -> updateForm(event.value)
            is ItemEvent.ToggleChecked -> toggleChecked(event.item)
            is ItemEvent.MarkFormAsTouched -> markFormTouched()
            is ItemEvent.Add -> add()
            is ItemEvent.Delete -> delete(event)
            is ItemEvent.ClearChecked -> clearChecked()
            is ItemEvent.ClearAll -> clearAll()
            is ItemEvent.reset -> reset()
            is ItemEvent.Submit -> submit()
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

        _state.update { it.copy(form = it.form.copy(quantity = value)) }
    }

    private fun updatePrice(value: String) {
        _state.update { it.copy(form = it.form.copy(price = value.filter { ch -> ch.isDigit() })) }
    }

    private fun updateForm(value: Item) {
        val price =
            if (value.price > 0) value.price.toString()
            else ""

        _state.update {
            it.copy(
                form = ItemFormData(
                    id = value.id,
                    name = value.name,
                    quantity = value.quantity.toString(),
                    price = price,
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
        viewModelScope.launch {
            if (!state.value.form.valid) return@launch

            val item = Item(
                id = state.value.form.id,
                name = state.value.form.name.trim(),
                quantity = state.value.form.quantityConverted,
                price = state.value.form.priceConverted,
                isChecked = state.value.form.isChecked
            )

            repository.upsert(item)

            updateForm(_defaultItem)
        }
    }

    private fun reset() {
        updateForm(_defaultItem)
    }

    private fun delete(event: ItemEvent.Delete) {
        viewModelScope.launch {
            repository.delete(event.item)
        }
    }

    private fun clearChecked() {
        viewModelScope.launch {
            repository.deleteChecked()
            if (state.value.form.isChecked && state.value.form.idValid) {
                reset()
            }
        }
    }

    private fun clearAll() {
        viewModelScope.launch {
            repository.deleteAll()
            reset()
        }
    }

    private fun submit() {
        markFormTouched()
        add()
    }

    private fun observeItems() {
        viewModelScope.launch {
            repository.getAll().collect { allItems ->
                _state.update { it.copy(items = allItems) }
            }
        }
    }
}
