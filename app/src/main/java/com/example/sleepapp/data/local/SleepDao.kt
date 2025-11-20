package com.example.sleepapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Insert
    suspend fun insertSleep(session: SleepSession)

    @Query("SELECT * FROM sleep_sessions ORDER BY endTime DESC")
    fun getAllSessions(): Flow<List<SleepSession>> // Flow met à jour l'UI auto

    @Query("SELECT * FROM sleep_sessions ORDER BY endTime DESC LIMIT 1")
    suspend fun getLastSession(): SleepSession?
}