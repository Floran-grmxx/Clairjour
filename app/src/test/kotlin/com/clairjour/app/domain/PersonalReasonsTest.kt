package com.clairjour.app.domain

import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PersonalReasonsTest {

    private val day = LocalDate(2026, 11, 25)

    @Test
    fun `no reasons shows nothing`() {
        assertNull(PersonalReasons.ofTheDay(emptyList(), day))
        assertNull(PersonalReasons.ofTheDay(listOf("  ", ""), day))
    }

    @Test
    fun `same reason all day, another one the next day`() {
        val reasons = listOf("Ma santé", "Mes enfants", "Mon argent")
        val today = PersonalReasons.ofTheDay(reasons, day)
        assertEquals(today, PersonalReasons.ofTheDay(reasons, day))
        assertNotEquals(today, PersonalReasons.ofTheDay(reasons, LocalDate(2026, 11, 26)))
    }

    @Test
    fun `every reason comes up over consecutive days`() {
        val reasons = listOf("A", "B", "C")
        val shown = (0 until 3).map { offset ->
            PersonalReasons.ofTheDay(reasons, LocalDate.fromEpochDays(day.toEpochDays() + offset))
        }.toSet()
        assertEquals(reasons.toSet(), shown)
    }

    @Test
    fun `blank reasons are skipped and text is trimmed`() {
        assertEquals("Ma santé", PersonalReasons.ofTheDay(listOf(" ", " Ma santé "), day))
    }
}
