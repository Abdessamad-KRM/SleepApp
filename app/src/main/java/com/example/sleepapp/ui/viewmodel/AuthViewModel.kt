package com.example.sleepapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.sleepapp.domain.model.User
import java.time.LocalDate

class AuthViewModel : ViewModel() {

    private val _loginState = MutableLiveData<Boolean>()
    val loginState: LiveData<Boolean> = _loginState

    private val _errorMsg = MutableLiveData<String>()
    val errorMsg: LiveData<String> = _errorMsg

    fun registerUser(username: String, email: String, birthDate: LocalDate) {
        val newUser = User(username, email, birthDate)

        // LOGIQUE : Validation âge >= 18 ans [cite: 98]
        if (newUser.isAdult()) {
            // Sauvegarder l'utilisateur (simulé ici)
            _loginState.value = true
        } else {
            _errorMsg.value = "Vous devez avoir plus de 18 ans pour utiliser cette application."
        }
    }
}