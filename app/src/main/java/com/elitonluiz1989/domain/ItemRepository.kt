package com.elitonluiz1989.domain

import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun getLists(): Flow<List<ShoppingList>>
    suspend fun ensureDefaultList(defaultName: String): Long
    suspend fun createList(name: String): Long
    suspend fun renameList(listId: Long, newName: String)
    suspend fun updateListBudget(listId: Long, budgetCents: Long?)
    suspend fun deleteList(listId: Long)

    fun getItems(listId: Long): Flow<List<Item>>
    suspend fun upsert(item: Item)
    suspend fun delete(item: Item)
    suspend fun deleteChecked(listId: Long)
    suspend fun deleteAll(listId: Long)

    fun getSuggestions(): Flow<List<ItemSuggestion>>
    suspend fun saveSuggestion(suggestion: ItemSuggestion)
}
