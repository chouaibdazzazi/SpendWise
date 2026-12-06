package com.spendwise.app.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    fun format(amount: Double, currencyLabel: String): String {
        val formatter = NumberFormat.getNumberInstance(Locale.FRANCE).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val formattedAmount = formatter.format(amount)
            .replace('\u202F', ' ')
            .replace('\u00A0', ' ')

        return "$formattedAmount $currencyLabel"
    }
}
