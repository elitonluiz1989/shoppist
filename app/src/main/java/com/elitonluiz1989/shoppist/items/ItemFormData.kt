package com.elitonluiz1989.shoppist.items

import com.elitonluiz1989.domain.UnitType

data class ItemFormData(
    val id: Long = 0,
    val name: String = "",
    val quantity: String = "1",
    val price: String = "",
    val unitType: UnitType = UnitType.UNIT,
    val weightGrams: String = "1000",
    val isChecked: Boolean = false,
    val formTouched: Boolean = false
) {
    val idValid: Boolean
        get() = id > 0

    val quantityConverted: Short
        get() = quantity.toShortOrNull() ?: 0

    val priceConverted: Int
        get() = price.take(MAX_PRICE_DIGITS).toIntOrNull() ?: 0

    val weightGramsConverted: Int
        get() = weightGrams.take(MAX_WEIGHT_DIGITS).toIntOrNull() ?: 0

    val nameInvalid: Boolean
        get() = formTouched && !validateName()

    val priceInvalid: Boolean
        get() = formTouched && !validatePrice()

    val weightInvalid: Boolean
        get() = formTouched && unitType == UnitType.KILOGRAM && !validateWeight()

    val valid: Boolean
        get() = validateName() && validatePrice() && when (unitType) {
            UnitType.UNIT -> validateQuantity()
            UnitType.KILOGRAM -> validateWeight()
        }

    private fun validateName(): Boolean {
        return name.isNotBlank()
    }

    private fun validateQuantity(): Boolean {
        return quantityConverted in 1..99
    }

    private fun validateWeight(): Boolean {
        return weightGramsConverted in 1..999_999
    }

    private fun validatePrice(): Boolean {
        return priceConverted >= 0
    }

    companion object {
        const val MAX_PRICE_DIGITS = 8
        const val MAX_WEIGHT_DIGITS = 6
    }
}
