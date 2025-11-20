package com.example.sleepapp.domain.model

import java.time.Duration
import java.time.LocalDateTime

enum class SleepQuality(val label: String, val colorHex: String) {
    // Couleurs strictes du PDF [cite: 20]
    BAD("Mauvaise", "#E74C3C"),    // Rouge
    AVERAGE("Moyenne", "#F1C40F"), // Jaune
    GOOD("Bonne", "#7ED321")       // Vert demandé par le PDF
}

data class SleepSession(
    val id: String = java.util.UUID.randomUUID().toString(),
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val quality: SleepQuality
) {
    // Calcul de la durée en heures (pour les graphiques)
    fun getDurationHours(): Float {
        val minutes = Duration.between(startTime, endTime).toMinutes()
        return minutes / 60f
    }

    // Formatage pour l'UI (ex: "7h 15m")
    fun getFormattedDuration(): String {
        val d = Duration.between(startTime, endTime)
        return String.format("%dh %02dm", d.toHours(), d.toMinutes() % 60)
    }
}