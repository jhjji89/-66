package com.example.strategicanalyst.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface CurriculumDao {
    @Query("SELECT * FROM curriculum_days ORDER BY dayNumber ASC")
    fun getAllDays(): LiveData<List<DayEntity>>

    @Query("SELECT * FROM curriculum_days WHERE nextReviewTimestamp <= :currentTime AND isCompleted = 1 ORDER BY dayNumber ASC")
    fun getDueReviews(currentTime: Long = System.currentTimeMillis()): LiveData<List<DayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(days: List<DayEntity>)

    @Update
    suspend fun updateDay(day: DayEntity)

    @Query("SELECT COUNT(*) FROM curriculum_days")
    suspend fun count(): Int
}
