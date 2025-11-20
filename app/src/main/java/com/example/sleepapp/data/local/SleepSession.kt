package com.example.sleepapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Duration
import java.time.LocalDateTime

@Entity(tableName = "sleep_sessions")
data class SleepSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val quality: String // "Bonne", "Moyenne", "Mauvaise"
) {
    fun getDurationHours(): Float {
        val minutes = Duration.between(startTime, endTime).toMinutes()
        return minutes / 60f
    }

    fun getFormattedDuration(): String {
        val d = Duration.between(startTime, endTime)
        return String.format("%dh %02dm", d.toHours(), d.toMinutes() % 60)
    }
}