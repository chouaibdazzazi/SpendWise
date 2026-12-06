package com.spendwise.app.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyFormatterTest {
    @Test
    fun formatUsesFrenchGroupingAndDecimalSeparators() {
        assertEquals(
            "12 450,00 MAD",
            CurrencyFormatter.format(12450.0, "MAD")
        )
    }
}
