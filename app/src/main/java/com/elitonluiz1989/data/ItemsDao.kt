package com.elitonluiz1989.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemsDao {
    @Query("SELECT * FROM shopping_lists ORDER BY id ASC")
    fun getLists(): Flow<List<ShoppingListEntity>>

    @Query("SELECT COUNT(*) FROM shopping_lists")
    suspend fun getListCount(): Int

    @Query("SELECT id FROM shopping_lists ORDER BY id ASC LIMIT 1")
    suspend fun getFirstListId(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ShoppingListEntity): Long

    @Query("UPDATE shopping_lists SET name = :newName WHERE id = :listId")
    suspend fun renameList(listId: Long, newName: String)

    @Query("UPDATE shopping_lists SET budgetCents = :budgetCents WHERE id = :listId")
    suspend fun updateListBudget(listId: Long, budgetCents: Long?)

    @Query("DELETE FROM shopping_lists WHERE id = :listId")
    suspend fun deleteList(listId: Long)

    @Query("SELECT * FROM items WHERE listId = :listId ORDER BY id ASC")
    fun getItemsByList(listId: Long): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(itemEntity: ItemEntity)

    @Delete
    suspend fun delete(itemEntity: ItemEntity)

    @Query("DELETE FROM items WHERE listId = :listId AND isChecked = 1")
    suspend fun deleteChecked(listId: Long)

    @Query("DELETE FROM items WHERE listId = :listId")
    suspend fun deleteAll(listId: Long)

    @Query("SELECT * FROM item_history ORDER BY updatedAt DESC LIMIT 50")
    fun getSuggestions(): Flow<List<ItemHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(history: ItemHistoryEntity)
}
