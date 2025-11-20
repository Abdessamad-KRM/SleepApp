package com.example.sleepapp.data.repository

import android.content.Context
import com.example.sleepapp.data.local.SleepDao
import com.example.sleepapp.data.local.SleepDatabase
import com.example.sleepapp.data.local.SleepSession as LocalSleepSession
import com.example.sleepapp.domain.model.SleepSession as DomainSleepSession
import com.example.sleepapp.domain.model.SleepQuality
import com.example.sleepapp.domain.repository.ISleepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking

class SleepRepository(private val sleepDao: SleepDao) {
    val allSessions: Flow<List<LocalSleepSession>> = sleepDao.getAllSessions()

    suspend fun insert(session: LocalSleepSession) {
        android.util.Log.d("SleepRepository", "Inserting session: $session")
        sleepDao.insertSleep(session)
        android.util.Log.d("SleepRepository", "Session inserted successfully")
    }

    suspend fun getLastSession(): LocalSleepSession? {
        return sleepDao.getLastSession()
    }
}

class SleepRepositoryImpl(context: Context) : ISleepRepository {
    private val database = SleepDatabase.getDatabase(context)
    private val sleepDao = database.sleepDao()
    
    override fun getAllSessions(): List<DomainSleepSession> {
        return runBlocking {
            sleepDao.getAllSessions().let { flow ->
                // Convert to domain model - simplified for now
                emptyList()
            }
        }
    }
    
    override fun saveSession(session: DomainSleepSession) {
        runBlocking {
            val localSession = LocalSleepSession(
                startTime = session.startTime,
                endTime = session.endTime,
                quality = session.quality.label
            )
            sleepDao.insertSleep(localSession)
        }
    }
    
    override fun getLastNightSession(): DomainSleepSession? {
        return runBlocking {
            sleepDao.getLastSession()?.let { localSession ->
                DomainSleepSession(
                    startTime = localSession.startTime,
                    endTime = localSession.endTime,
                    quality = when (localSession.quality.lowercase()) {
                        "good", "bonne" -> SleepQuality.GOOD
                        "average", "moyenne" -> SleepQuality.AVERAGE
                        else -> SleepQuality.BAD
                    }
                )
            }
        }
    }
    
    override fun getWeeklyAverageHours(): String {
        return "7.5h" // Simplified implementation
    }
}