package com.example.sleepapp.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.sleepapp.R
import com.example.sleepapp.databinding.FragmentMonCompteBinding
import com.example.sleepapp.ui.LoginActivity // Assurez-vous d'avoir LoginActivity

class ProfileFragment : Fragment(R.layout.fragment_mon_compte) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMonCompteBinding.bind(view)

        val prefs = requireActivity().getSharedPreferences("sleep_db", android.content.Context.MODE_PRIVATE)
        val userName = prefs.getString("user_name", "User")
        val userEmail = prefs.getString("user_email", "email@example.com")
        
        binding.compteNom.text = userName
        binding.compteEmail.text = userEmail

        val notificationsEnabled = prefs.getBoolean("notifications_enabled", true)
        binding.switchNotifications.isChecked = notificationsEnabled

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notifications_enabled", isChecked).apply()
        }

        binding.boutonDeconnexion.setOnClickListener {
            prefs.edit().clear().apply()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}