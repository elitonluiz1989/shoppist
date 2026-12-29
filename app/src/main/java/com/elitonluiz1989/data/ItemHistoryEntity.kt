package com.elitonluiz1989.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.elitonluiz1989.domain.ItemSuggestion
import com.elitonluiz1989.domain.UnitType

@Entity(tableName = "item_history")
data class ItemHistoryEntity(
    @PrimaryKey val normalizedName: String,
    val displayName: String,
    val lastPrice: Int,
    @ColumnInfo(defaultValue = "'UNIT'") val lastUnitType: String = UnitType.UNIT.name,
    @ColumnInfo(defaultValue = "1000") val lastWeightGrams: Int = 1000,
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = 0L
) {
    fun toSuggestion(): ItemSuggestion = ItemSuggestion(
        name = displayName,
        lastPrice = lastPrice,
        lastUnitType = UnitType.fromNameOrDefault(lastUnitType),
        lastWeightGrams = lastWeightGrams
    )
}
