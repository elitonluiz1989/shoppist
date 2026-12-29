package com.elitonluiz1989.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.UnitType

@Entity(
    tableName = "items",
    indices = [
        Index(value = ["name"]),
        Index(value = ["listId"])
    ]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) var id: Long = 0,
    var name: String,
    var quantity: Short,
    var price: Int,
    @ColumnInfo(defaultValue = "0") var isChecked: Boolean = false,
    @ColumnInfo(defaultValue = "'UNIT'") var unitType: String = UnitType.UNIT.name,
    @ColumnInfo(defaultValue = "1000") var weightGrams: Int = 1000,
    @ColumnInfo(defaultValue = "1") var listId: Long = Item.DEFAULT_LIST_ID
) {
    fun toItem(): Item = Item(
        id = id,
        name = name,
        quantity = quantity,
        price = price,
        isChecked = isChecked,
        unitType = UnitType.fromNameOrDefault(unitType),
        weightGrams = weightGrams,
        listId = listId
    )

    companion object {
        fun fromItem(item: Item): ItemEntity = ItemEntity(
            id = item.id,
            name = item.name,
            quantity = item.quantity,
            price = item.price,
            isChecked = item.isChecked,
            unitType = item.unitType.name,
            weightGrams = item.weightGrams,
            listId = item.listId
        )
    }
}
