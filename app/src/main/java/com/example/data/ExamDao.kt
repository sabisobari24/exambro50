package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_links ORDER BY dateAdded DESC")
    fun getAllExamLinks(): Flow<List<ExamLink>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamLink(examLink: ExamLink): Long

    @Delete
    suspend fun deleteExamLink(examLink: ExamLink)

    @Query("SELECT * FROM violation_logs ORDER BY timestamp DESC")
    fun getAllViolations(): Flow<List<ViolationLog>>

    @Insert
    suspend fun insertViolation(log: ViolationLog)

    @Query("DELETE FROM violation_logs")
    suspend fun clearViolations()
}
