package com.example.sleepapp.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sleepapp.R
import com.example.sleepapp.databinding.ActivityRegisterBinding
import java.time.LocalDate
import java.time.Period

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private var selectedBirthDate: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Comme votre XML Goodnite n'avait pas de champ Date visible,
        // on va lancer le sélecteur quand on clique sur le bouton "S'inscrire"
        // ou idéalement, ajoutez un EditText clickable pour la date.

        // Pour cet exemple, je lance la vérification au clic du bouton
        binding.registerButton.setOnClickListener {
            val name = binding.nameInput.text.toString()
            val email = binding.emailInput.text.toString()
            val pass = binding.passInput.text.toString()

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showDatePickerAndRegister(name, email)
        }
    }

    private fun showDatePickerAndRegister(name: String, email: String) {
        val now = LocalDate.now()

        val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val birthDate = LocalDate.of(year, month + 1, dayOfMonth)
            validateAndRegister(birthDate, name, email)
        }, now.year - 18, now.monthValue - 1, now.dayOfMonth)

        datePicker.setTitle("Votre date de naissance")
        datePicker.show()
    }

    private fun validateAndRegister(birthDate: LocalDate, name: String, email: String) {
        val age = Period.between(birthDate, LocalDate.now()).years

        if (age >= 18) {
            val prefs = getSharedPreferences("sleep_db", MODE_PRIVATE)
            prefs.edit()
                .putString("user_name", name)
                .putString("user_email", email)
                .apply()
            
            Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Vous devez avoir au moins 18 ans.", Toast.LENGTH_LONG).show()
        }
    }
}