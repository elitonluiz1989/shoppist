package com.elitonluiz1989.domain

data class ItemSuggestion(
    val name: String,
    val lastPrice: Int,
    val lastUnitType: UnitType = UnitType.UNIT,
    val lastWeightGrams: Int = 1000
)
