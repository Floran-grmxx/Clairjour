package com.clairjour.app.domain

import kotlinx.datetime.LocalDate

object PersonalReasons {
    /**
     * One of the user's own reasons, stable for the whole [day] and rotating the next day.
     * Blank reasons are skipped; returns null when there is nothing to show.
     */
    fun ofTheDay(reasons: List<String>, day: LocalDate): String? {
        val usable = reasons.map { it.trim() }.filter { it.isNotEmpty() }
        if (usable.isEmpty()) return null
        return usable[Math.floorMod(day.toEpochDays(), usable.size)]
    }
}
