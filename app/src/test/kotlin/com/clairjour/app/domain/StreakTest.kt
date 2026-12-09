package com.clairjour.app.domain

import kotlinx.datetime.Instant
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.days

class StreakTest {

    @Test
    fun `daysSince returns 0 when startDate equals now`() {
        val now = Instant.parse("2026-07-20T12:00:00Z")
        assertEquals(0, Streak.daysSince(now, now))
    }

    @Test
    fun `daysSince returns 0 when startDate is in the future`() {
        val now = Instant.parse("2026-07-20T12:00:00Z")
        val future = now.plus(2.days)
        assertEquals(0, Streak.daysSince(future, now))
    }

    @Test
    fun `daysSince across 30 calendar days returns 30`() {
        val start = Instant.parse("2026-06-30T12:00:00Z")
        val now = Instant.parse("2026-07-30T12:00:00Z")
        assertEquals(30, Streak.daysSince(start, now))
    }

    @Test
    fun `daysSince counts whole 24h periods like the home counter`() {
        // 6 days 14 h 57 min after the start: the counter shows 6, so must milestones.
        val start = Instant.parse("2026-11-18T18:14:00Z")
        val now = Instant.parse("2026-11-25T09:11:00Z")
        assertEquals(6, Streak.daysSince(start, now))
        // Crossing midnight alone does not add a day.
        assertEquals(0, Streak.daysSince(Instant.parse("2026-07-19T22:00:00Z"), Instant.parse("2026-07-20T10:00:00Z")))
    }
}
