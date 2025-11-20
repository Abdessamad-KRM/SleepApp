package com.example.sleepapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleepapp.R
import com.example.sleepapp.databinding.FragmentConseilsBinding
import com.example.sleepapp.ui.adapters.Tip
import com.example.sleepapp.ui.adapters.TipsAdapter

class TipsFragment : Fragment(R.layout.fragment_conseils) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentConseilsBinding.bind(view)

        val tipsList = listOf(
            Tip(getString(R.string.tip_screens), getString(R.string.tip_screens)),
            Tip(getString(R.string.tip_temperature), getString(R.string.tip_temperature)),
            Tip(getString(R.string.tip_caffeine), getString(R.string.tip_caffeine)),
            Tip(getString(R.string.tip_routine), getString(R.string.tip_routine))
        )

        // CORRECTION ICI : Utiliser le bon ID du XML (tipsRecyclerView)
        binding.tipsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.tipsRecyclerView.adapter = TipsAdapter(tipsList)
    }
}