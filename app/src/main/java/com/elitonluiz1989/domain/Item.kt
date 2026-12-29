package com.elitonluiz1989.domain

import kotlin.math.roundToLong

data class Item(
    val id: Long,
    val name: String,
    val quantity: Short,
    val price: Int,
    val isChecked: Boolean = false,
    val unitType: UnitType = UnitType.UNIT,
    val weightGrams: Int = 1000,
    val listId: Long = DEFAULT_LIST_ID
) {
    val total: Long
        get() = when (unitType) {
            UnitType.UNIT -> quantity.toLong() * price.toLong()
            UnitType.KILOGRAM -> ((weightGrams.toDouble() * price.toDouble()) / 1000.0).roundToLong()
        }

    companion object {
        const val DEFAULT_LIST_ID = 1L
    }
}
