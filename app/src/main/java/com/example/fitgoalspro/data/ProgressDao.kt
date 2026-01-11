package com.example.fitgoalspro.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress")
    fun getAllProgressFlow(): Flow<List<ProgressEntry>>

    @Query("SELECT * FROM progress")
    suspend fun getAllProgress(): List<ProgressEntry>

    @Insert
    suspend fun insert(entry: ProgressEntry)

    @Query("DELETE FROM progress")
    suspend fun deleteAllProgress()
}
