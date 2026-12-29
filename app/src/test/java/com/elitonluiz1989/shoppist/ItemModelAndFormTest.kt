package com.elitonluiz1989.shoppist

import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.UnitType
import com.elitonluiz1989.shoppist.items.ItemFormData
import com.elitonluiz1989.shoppist.shared.currencyFormatter
import com.elitonluiz1989.shoppist.shared.formatShareableList
import com.elitonluiz1989.shoppist.shared.weightFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class ItemModelAndFormTest {

    @Test
    fun unitItemTotal_calculatesWithoutIntOverflow() {
        val item = Item(
            id = 1,
            name = "TV",
            quantity = 50,
            price = 99_999_999,
            unitType = UnitType.UNIT
        )

        assertEquals(4_999_999_950L, item.total)
    }

    @Test
    fun kilogramItemTotal_roundsAccuratelyToCents() {
        val meat = Item(
            id = 1,
            name = "Picanha",
            quantity = 1,
            price = 3990,
            unitType = UnitType.KILOGRAM,
            weightGrams = 450
        )

        // 0.450 kg * 39.90 = 17.955 -> rounds to 1796 cents
        assertEquals(1796L, meat.total)
    }

    @Test
    fun formData_validatesUnitAndKilogramModes() {
        val validUnit = ItemFormData(name = "Café", quantity = "2", price = "1590", unitType = UnitType.UNIT)
        assertTrue(validUnit.valid)

        val invalidUnitQty = ItemFormData(name = "Café", quantity = "0", price = "1590", unitType = UnitType.UNIT)
        assertFalse(invalidUnitQty.valid)

        val blankName = ItemFormData(name = "   ", quantity = "1", price = "500", formTouched = true)
        assertFalse(blankName.valid)
        assertTrue(blankName.nameInvalid)

        val validKg = ItemFormData(
            name = "Maçã",
            price = "1290",
            unitType = UnitType.KILOGRAM,
            weightGrams = "750"
        )
        assertTrue(validKg.valid)

        val invalidKg = ItemFormData(
            name = "Maçã",
            price = "1290",
            unitType = UnitType.KILOGRAM,
            weightGrams = "0",
            formTouched = true
        )
        assertFalse(invalidKg.valid)
        assertTrue(invalidKg.weightInvalid)
    }

    @Test
    fun formData_capsPriceDigitsToPreventOverflow() {
        val form = ItemFormData(name = "Item", quantity = "1", price = "123456789012")
        assertEquals(12_345_678, form.priceConverted)
    }

    @Test
    fun currencyFormatter_formatsPtBrAndEnUs() {
        val ptBr = Locale("pt", "BR")
        val enUs = Locale.US

        val brFormatted = currencyFormatter(2575L, ptBr)
        assertTrue(brFormatted.contains("25,75"))

        val usFormatted = currencyFormatter("125000", enUs)
        assertEquals("$1,250.00", usFormatted)
    }

    @Test
    fun weightFormatter_formatsThreeDecimalKilograms() {
        val enUs = Locale.US
        assertEquals("0.450 kg", weightFormatter(450, enUs))
        assertEquals("1.250 kg", weightFormatter("1250", enUs))
    }

    @Test
    fun formatShareableList_includesCheckedStateUnitsAndTotal() {
        val items = listOf(
            Item(id = 1, name = "Coffee", quantity = 2, price = 1000, isChecked = false),
            Item(
                id = 2,
                name = "Apples",
                quantity = 1,
                price = 500,
                unitType = UnitType.KILOGRAM,
                weightGrams = 500,
                isChecked = true
            )
        )

        val text = formatShareableList(
            listName = "Groceries",
            items = items,
            totalLabel = "Total",
            locale = Locale.US
        )

        assertTrue(text.contains("Groceries"))
        assertTrue(text.contains("[ ] Coffee (2x) - $20.00"))
        assertTrue(text.contains("[x] Apples (0.500 kg) - $2.50"))
        assertTrue(text.contains("Total: $22.50"))
    }
}
