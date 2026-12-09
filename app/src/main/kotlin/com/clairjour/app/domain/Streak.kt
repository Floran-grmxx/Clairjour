package com.clairjour.app.domain

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

object Streak {
    /**
     * Whole 24 h periods since [startDate], like the home counter ("6 jours + 14 h"): milestones,
     * widget and stats must show the same day count as the counter.
     */
    fun daysSince(startDate: Instant, now: Instant = Clock.System.now()): Int =
        (now - startDate).inWholeDays.coerceAtLeast(0).toInt()

    fun daysBetween(a: LocalDate, b: LocalDate): Int = a.daysUntil(b)
}
