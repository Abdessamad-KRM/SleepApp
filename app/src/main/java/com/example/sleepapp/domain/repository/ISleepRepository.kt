package com.example.sleepapp.domain.repository

import com.example.sleepapp.domain.model.SleepSession

interface ISleepRepository {
    fun getAllSessions(): List<SleepSession>
    fun saveSession(session: SleepSession)
    fun getLastNightSession(): SleepSession?
    fun getWeeklyAverageHours(): String
}