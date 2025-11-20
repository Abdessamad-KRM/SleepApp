package com.example.sleepapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepapp.R
import com.example.sleepapp.databinding.ActivityOnboardingBinding
import com.example.sleepapp.databinding.ItemOnboardingPageBinding
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Données des pages (Titre, Description)
        val pages = listOf(
            PageData(getString(R.string.onboarding_title_1), getString(R.string.onboarding_desc_1)),
            PageData(getString(R.string.onboarding_title_2), getString(R.string.onboarding_desc_2)),
            PageData(getString(R.string.onboarding_title_3), getString(R.string.onboarding_desc_3))
        )

        // 2. Configuration du ViewPager
        binding.viewPager.adapter = OnboardingAdapter(pages)

        // 3. Lier les points (TabLayout) au ViewPager
        TabLayoutMediator(binding.tabIndicator, binding.viewPager) { _, _ -> }.attach()

        // 4. Bouton Suivant / Terminer
        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < pages.size - 1) {
                binding.viewPager.currentItem = current + 1
            } else {
                // Fin de l'onboarding -> Aller au Login
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }

    // --- ADAPTER INTERNE POUR LE VIEWPAGER ---
    data class PageData(val title: String, val desc: String)

    inner class OnboardingAdapter(private val pages: List<PageData>) :
        RecyclerView.Adapter<OnboardingAdapter.PageViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
            val binding = ItemOnboardingPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return PageViewHolder(binding)
        }

        override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
            holder.bind(pages[position])
        }

        override fun getItemCount() = pages.size

        inner class PageViewHolder(private val binding: ItemOnboardingPageBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bind(page: PageData) {
                binding.textTitle.text = page.title
                binding.textDesc.text = page.desc
                // Ici vous pourriez changer l'image selon la page si vous aviez plusieurs icônes
            }
        }
    }
}