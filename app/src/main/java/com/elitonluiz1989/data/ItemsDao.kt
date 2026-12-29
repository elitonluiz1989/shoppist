package com.elitonluiz1989.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemsDao {
    @RawQuery(observedEntities = [ItemEntity::class])
    fun getAll(sql: SupportSQLiteQuery): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(itemEntity: ItemEntity)

    @Delete
    suspend fun delete(itemEntity: ItemEntity)

    @Query("DELETE FROM items WHERE isChecked = 1")
    suspend fun deleteChecked()

    @Query("DELETE FROM items")
    suspend fun deleteAll()
}
