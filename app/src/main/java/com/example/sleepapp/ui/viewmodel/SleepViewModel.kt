package com.example.sleepapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.sleepapp.data.local.SleepSession
import com.example.sleepapp.data.repository.SleepRepository
import kotlinx.coroutines.launch

class SleepViewModel(private val repository: SleepRepository) : ViewModel() {

    // LiveData connecté directement à la base de données via Flow
    val allSessions: LiveData<List<SleepSession>> = repository.allSessions.asLiveData()

    fun insert(session: SleepSession) = viewModelScope.launch {
        repository.insert(session)
    }
}

// La Factory indispensable pour passer le repository au ViewModel
class SleepViewModelFactory(private val repository: SleepRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SleepViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SleepViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}