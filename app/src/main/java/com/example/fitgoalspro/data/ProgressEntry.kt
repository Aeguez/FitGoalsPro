package com.example.fitgoalspro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayCount: Int,
    val steps: Int,
    val hydration: Int,
    val timestamp: Long = System.currentTimeMillis()
)
