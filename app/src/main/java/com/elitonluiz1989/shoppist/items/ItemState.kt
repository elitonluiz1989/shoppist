package com.elitonluiz1989.shoppist.items

import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.ShoppingList
import java.util.Locale

data class ItemState(
    val lists: List<ShoppingList> = emptyList(),
    val selectedListId: Long = Item.DEFAULT_LIST_ID,
    val items: List<Item> = emptyList(),
    val suggestions: List<ItemSuggestion> = emptyList(),
    val form: ItemFormData = ItemFormData(),
    val searchQuery: String = "",
    val sortOrder: ItemSortOrder = ItemSortOrder.RECENT,
    val keepScreenOn: Boolean = false,
    val isLoading: Boolean = false,
    val error: Int? = null
) {
    val currentList: ShoppingList?
        get() = lists.firstOrNull { it.id == selectedListId } ?: lists.firstOrNull()

    val currentBudgetCents: Long?
        get() = currentList?.budgetCents

    val totalCents: Long
        get() = items.sumOf { it.total }

    val checkedTotalCents: Long
        get() = items.filter { it.isChecked }.sumOf { it.total }

    val filteredAndSortedItems: List<Item>
        get() {
            val query = searchQuery.trim()
            val filtered = if (query.isBlank()) {
                items
            } else {
                items.filter { it.name.contains(query, ignoreCase = true) }
            }

            return when (sortOrder) {
                ItemSortOrder.RECENT -> filtered
                ItemSortOrder.NAME -> filtered.sortedBy { it.name.lowercase(Locale.ROOT) }
                ItemSortOrder.HIGHEST_PRICE -> filtered.sortedByDescending { it.total }
            }
        }

    val matchingSuggestions: List<ItemSuggestion>
        get() {
            val query = form.name.trim()
            if (query.isBlank() || query.equals(DEFAULT_ITEM_NAME, ignoreCase = true)) {
                return emptyList()
            }

            return suggestions
                .filter { suggestion ->
                    suggestion.name.contains(query, ignoreCase = true) &&
                        !suggestion.name.equals(query, ignoreCase = true)
                }
                .take(5)
        }

    companion object {
        const val DEFAULT_ITEM_NAME = "Item"
    }
}
