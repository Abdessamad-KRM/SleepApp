package com.example.sleepapp.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleepapp.R
import com.example.sleepapp.SleepApplication
import com.example.sleepapp.databinding.FragmentObjectifsBinding
import com.example.sleepapp.ui.adapters.SleepSessionAdapter
import com.example.sleepapp.ui.viewmodel.SleepViewModel
import com.example.sleepapp.ui.viewmodel.SleepViewModelFactory

class GoalsFragment : Fragment(R.layout.fragment_objectifs) {

    private val viewModel: SleepViewModel by activityViewModels {
        SleepViewModelFactory((requireActivity().application as SleepApplication).repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentObjectifsBinding.bind(view)

        Log.d("GoalsFragment", "onViewCreated called")

        val prefs = requireActivity().getSharedPreferences("sleep_db", android.content.Context.MODE_PRIVATE)
        val dailyGoal = prefs.getFloat("daily_goal", 8f)
        binding.goalText.text = "${dailyGoal.toInt()}h 00m"

        binding.goalText.setOnClickListener {
            showEditGoalDialog(binding)
        }

        val adapter = SleepSessionAdapter(emptyList())
        binding.goalsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.goalsRecyclerView.adapter = adapter

        // Observer les sessions - se met à jour automatiquement grâce à Room Flow
        viewModel.allSessions.observe(viewLifecycleOwner) { sessions ->
            Log.d("GoalsFragment", "LiveData updated - Received ${sessions.size} sessions")
            adapter.updateData(sessions)
            
            if (sessions.isNotEmpty()) {
                val lastWeek = sessions.take(7)
                val goal = prefs.getFloat("daily_goal", 8f)
                val achieved = lastWeek.count { it.getDurationHours() >= goal }
                val percentage = (achieved * 100 / lastWeek.size)
                
                binding.progressBar.progress = percentage
                binding.weeklyConsistencyText.text = "$percentage% achieved"
            }
        }
    }

    private fun showEditGoalDialog(binding: FragmentObjectifsBinding) {
        val input = EditText(requireContext())
        input.hint = "Hours (e.g., 8)"
        
        AlertDialog.Builder(requireContext())
            .setTitle("Set Daily Goal")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val hours = input.text.toString().toFloatOrNull() ?: 8f
                val prefs = requireActivity().getSharedPreferences("sleep_db", android.content.Context.MODE_PRIVATE)
                prefs.edit().putFloat("daily_goal", hours).apply()
                binding.goalText.text = "${hours.toInt()}h 00m"
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}