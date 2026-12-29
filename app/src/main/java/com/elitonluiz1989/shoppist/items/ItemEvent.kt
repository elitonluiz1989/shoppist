package com.elitonluiz1989.shoppist.items

import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.UnitType

sealed class ItemEvent {
    data class UpdateId(val value: Long) : ItemEvent()
    data class UpdateName(val value: String) : ItemEvent()
    data class UpdateQuantity(val value: String) : ItemEvent()
    data class UpdatePrice(val value: String) : ItemEvent()
    data class UpdateUnitType(val value: UnitType) : ItemEvent()
    data class UpdateWeightGrams(val value: String) : ItemEvent()
    data class ApplySuggestion(val suggestion: ItemSuggestion) : ItemEvent()
    data class UpdateForm(val value: Item) : ItemEvent()
    data class ToggleChecked(val item: Item) : ItemEvent()
    object MarkFormAsTouched : ItemEvent()
    object Add : ItemEvent()
    data class Delete(val item: Item) : ItemEvent()
    data class Restore(val item: Item) : ItemEvent()
    object ClearChecked : ItemEvent()
    object ClearAll : ItemEvent()
    object Reset : ItemEvent()
    object Submit : ItemEvent()

    data class UpdateSearchQuery(val query: String) : ItemEvent()
    data class UpdateSortOrder(val sortOrder: ItemSortOrder) : ItemEvent()
    data class ToggleKeepScreenOn(val enabled: Boolean) : ItemEvent()

    data class SelectList(val listId: Long) : ItemEvent()
    data class CreateList(val name: String) : ItemEvent()
    data class RenameList(val listId: Long, val newName: String) : ItemEvent()
    data class DeleteList(val listId: Long) : ItemEvent()
    data class UpdateBudget(val budgetCents: Long?) : ItemEvent()
}
