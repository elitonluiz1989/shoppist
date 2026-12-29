package com.elitonluiz1989.shoppist.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat
import com.elitonluiz1989.domain.Item
import com.elitonluiz1989.domain.UnitType
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

@Composable
fun getCurrentLocale(): Locale {
    val configuration = LocalConfiguration.current
    val locales = ConfigurationCompat.getLocales(configuration)

    return locales[0] ?: Locale.getDefault()
}

fun currencyFormatter(text: String, locale: Locale): String {
    val onlyDigits = text.filter { it.isDigit() }
    val amount = onlyDigits.toBigDecimalOrNull()?.divide(BigDecimal(100)) ?: BigDecimal.ZERO
    return NumberFormat.getCurrencyInstance(locale).format(amount)
}

fun currencyFormatter(cents: Long, locale: Locale): String {
    val amount = BigDecimal.valueOf(cents).divide(BigDecimal(100))
    return NumberFormat.getCurrencyInstance(locale).format(amount)
}

fun weightFormatter(grams: Int, locale: Locale): String {
    val kg = grams.coerceAtLeast(0) / 1000.0
    val numberFormat = NumberFormat.getNumberInstance(locale) as? DecimalFormat
        ?: return String.format(locale, "%.3f kg", kg)
    numberFormat.minimumFractionDigits = 3
    numberFormat.maximumFractionDigits = 3
    return "${numberFormat.format(kg)} kg"
}

fun weightFormatter(gramsText: String, locale: Locale): String {
    val grams = gramsText.filter { it.isDigit() }.toIntOrNull() ?: 0
    return weightFormatter(grams, locale)
}

fun formatShareableList(
    listName: String,
    items: List<Item>,
    totalLabel: String,
    locale: Locale
): String {
    return buildString {
        appendLine(listName)
        appendLine()

        items.forEach { item ->
            val mark = if (item.isChecked) "[x]" else "[ ]"
            val qtyOrWeight = when (item.unitType) {
                UnitType.UNIT -> "${item.quantity}x"
                UnitType.KILOGRAM -> weightFormatter(item.weightGrams, locale)
            }
            val pricePart = if (item.total > 0) {
                " - ${currencyFormatter(item.total, locale)}"
            } else {
                ""
            }
            appendLine("$mark ${item.name} ($qtyOrWeight)$pricePart")
        }

        val total = items.sumOf { it.total }
        appendLine()
        append("$totalLabel: ${currencyFormatter(total, locale)}")
    }
}
