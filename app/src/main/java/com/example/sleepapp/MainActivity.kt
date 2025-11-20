package com.example.sleepapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.sleepapp.databinding.ActivityMainBinding
import com.example.sleepapp.ui.fragments.AddSessionBottomSheet
import com.example.sleepapp.ui.fragments.DashboardFragment
import com.example.sleepapp.ui.fragments.GoalsFragment
import com.example.sleepapp.ui.fragments.ProfileFragment
import com.example.sleepapp.ui.fragments.TipsFragment
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("PERMISSIONS", "Permission de notification accordée")
        } else {
            Log.d("PERMISSIONS", "Permission de notification refusée")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

        // 1. Configuration de l'interface
        setupNavigation()
        setupFab()

        // 2. Configuration Notifications & Firebase
        askNotificationPermission()
        logFcmToken()
    }

    private fun setupNavigation() {
        // Configuration de l'adaptateur pour les fragments
        val adapter = MainViewPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // Garder tous les fragments en mémoire pour qu'ils reçoivent les mises à jour LiveData
        binding.viewPager.offscreenPageLimit = 3

        // Désactiver le swipe manuel pour forcer l'utilisation de la barre de navigation
        binding.viewPager.isUserInputEnabled = false

        // Gestion des clics sur la barre de navigation du bas
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    binding.viewPager.setCurrentItem(0, false)
                    true
                }
                R.id.nav_goals -> {
                    binding.viewPager.setCurrentItem(1, false)
                    true
                }
                R.id.nav_tips -> {
                    binding.viewPager.setCurrentItem(2, false)
                    true
                }
                R.id.nav_profile -> {
                    binding.viewPager.setCurrentItem(3, false)
                    true
                }
                else -> false
            }
        }

        // Désactiver le clic sur l'élément vide (placeholder) au milieu
        binding.bottomNavigationView.menu.findItem(R.id.placeholder)?.isEnabled = false
    }

    private fun setupFab() {
        // Le bouton flottant (+) ouvre le BottomSheet
        binding.fab.setOnClickListener {
            val bottomSheet = AddSessionBottomSheet()
            bottomSheet.show(supportFragmentManager, "AddSession")
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // --- GESTION FIREBASE ---
    private fun logFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }

            // Récupérer le token et l'afficher dans le Logcat
            val token = task.result
            Log.d("FCM_TOKEN", token)
        })
    }

    // --- ADAPTATEUR VIEWPAGER ---
    private inner class MainViewPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 4

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> DashboardFragment()
                1 -> GoalsFragment()
                2 -> TipsFragment()
                3 -> ProfileFragment()
                else -> DashboardFragment()
            }
        }
    }
}