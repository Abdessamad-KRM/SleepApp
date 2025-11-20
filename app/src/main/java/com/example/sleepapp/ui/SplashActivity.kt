package com.example.sleepapp.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.sleepapp.MainActivity
import com.example.sleepapp.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animation simple : le logo apparaît en fondu
        binding.logoContainer.alpha = 0f
        binding.logoContainer.animate().alpha(1f).setDuration(1000).start()

        // Attendre 2 secondes puis naviguer
        Handler(Looper.getMainLooper()).postDelayed({
            // Logique : Vérifier si l'utilisateur est déjà connecté (via SharedPrefs)
            val prefs = getSharedPreferences("sleep_db", MODE_PRIVATE)
            val isLoggedIn = prefs.getBoolean("is_logged_in", false)

            val intent = if (isLoggedIn) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, OnboardingActivity::class.java)
            }

            startActivity(intent)
            finish()
        }, 2000)
    }
}