package com.example.sleepapp.domain.model

import java.time.LocalDate
import java.time.Period

data class User(
    val username: String,
    val email: String,
    val birthDate: LocalDate,
    val dailyGoalHours: Float = 8.0f
) {
    // Règle Métier stricte : Validation âge >= 18 ans
    fun isAdult(): Boolean {
        val today = LocalDate.now()
        val age = Period.between(birthDate, today).years
        return age >= 18
    }
}