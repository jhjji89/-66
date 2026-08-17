package com.example.strategicanalyst.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "curriculum_days")
data class DayEntity(
    @PrimaryKey val dayNumber: Int,
    val stageId: Int,
    val stageTitle: String,
    val dayTitle: String,
    val content: String,
    val resources: String,
    val goal: String = "",
    val example: String = "",
    val exercise: String = "",
    val review: String = "",
    var notes: String = "",
    var isCompleted: Boolean = false,
    var repetitionCount: Int = 0,
    var intervalDays: Int = 1,
    var easeFactor: Float = 2.5f,
    var nextReviewTimestamp: Long = System.currentTimeMillis()
)
