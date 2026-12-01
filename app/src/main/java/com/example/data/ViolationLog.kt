package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "violation_logs")
data class ViolationLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val examTitle: String,
    val violationType: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
