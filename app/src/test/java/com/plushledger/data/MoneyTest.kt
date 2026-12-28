package com.plushledger.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun entryDoesNotTurnAmbiguousInputIntoADifferentAmount() {
        assertEquals(2836L, Money.parseEntry("28,36"))
        assertEquals(7L, Money.parseEntry(".07"))
        for (input in listOf("0", "0.009", "1,234", "1,23.45", "-80", "1e3", "12x3")) {
            assertNull(input, Money.parseEntry(input))
        }
    }

    @Test
    fun parseToMinorKeepsTwoDecimals() {
        assertEquals(1288L, Money.parseToMinor("12.88"))
        assertEquals(1200L, Money.parseToMinor("12"))
        assertEquals(123456L, Money.parseToMinor("1,234.56"))
    }

    @Test
    fun parseToMinorRejectsInvalidOrZero() {
        assertNull(Money.parseToMinor(""))
        assertNull(Money.parseToMinor("abc"))
        assertNull(Money.parseToMinor("0"))
    }
}
