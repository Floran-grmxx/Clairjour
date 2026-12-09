package com.clairjour.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `large costs are shown in plain digits, not scientific notation`() {
        assertEquals("10000000", Formatters.editableNumber(10_000_000.0))
    }

    @Test
    fun `decimals are kept and useless zeros dropped`() {
        assertEquals("12.5", Formatters.editableNumber(12.5))
        assertEquals("3", Formatters.editableNumber(3.0))
        assertEquals("0.07", Formatters.editableNumber(0.07))
    }
}
