package com.example.strategicanalyst.data

import kotlin.math.max

object SpacedRepetitionCalculator {
    /** quality: 0..5 (0 = forgotten, 5 = perfect recall) */
    fun calculateNextReview(day: DayEntity, quality: Int): DayEntity {
        val q = quality.coerceIn(0, 5)
        var reps = day.repetitionCount
        var interval = day.intervalDays
        var ef = day.easeFactor

        if (q >= 3) {
            interval = when (reps) {
                0 -> 1
                1 -> 6
                else -> max(1, (interval * ef).toInt())
            }
            reps++
        } else {
            reps = 0
            interval = 1
        }

        ef = ef + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f))
        ef = max(1.3f, ef)
        val next = System.currentTimeMillis() + interval * 24L * 60L * 60L * 1000L

        return day.copy(
            repetitionCount = reps,
            intervalDays = interval,
            easeFactor = ef,
            nextReviewTimestamp = next,
            isCompleted = true
        )
    }
}
