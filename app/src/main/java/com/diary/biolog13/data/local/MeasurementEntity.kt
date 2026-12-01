package com.diary.biolog13.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val moodIndex: Int,
    val tags: String,
    val timestamp: Long
)
