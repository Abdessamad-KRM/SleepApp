package com.example.sleepapp

import android.app.Application
import com.example.sleepapp.data.local.SleepDatabase
import com.example.sleepapp.data.repository.SleepRepository

class SleepApplication : Application() {
    // Initialisation Lazy de la DB et du Repository
    val database by lazy { SleepDatabase.getDatabase(this) }
    val repository by lazy { SleepRepository(database.sleepDao()) }
}