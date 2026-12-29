package com.elitonluiz1989.domain

enum class UnitType {
    UNIT,
    KILOGRAM;

    companion object {
        fun fromNameOrDefault(value: String?): UnitType {
            return entries.firstOrNull { it.name == value } ?: UNIT
        }
    }
}
