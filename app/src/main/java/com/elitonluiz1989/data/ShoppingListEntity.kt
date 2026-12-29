package com.elitonluiz1989.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.elitonluiz1989.domain.ShoppingList

@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val budgetCents: Long? = null
) {
    fun toShoppingList(): ShoppingList = ShoppingList(
        id = id,
        name = name,
        budgetCents = budgetCents
    )
}
