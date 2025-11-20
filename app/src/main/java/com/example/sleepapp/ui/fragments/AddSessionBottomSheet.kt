package com.example.sleepapp.ui.fragments

import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.sleepapp.R
import com.example.sleepapp.SleepApplication
import com.example.sleepapp.data.local.SleepSession
import com.example.sleepapp.databinding.DialogAddSessionBinding
import com.example.sleepapp.ui.viewmodel.SleepViewModel
import com.example.sleepapp.ui.viewmodel.SleepViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class AddSessionBottomSheet : BottomSheetDialogFragment() {

    private val viewModel: SleepViewModel by activityViewModels {
        SleepViewModelFactory((requireActivity().application as SleepApplication).repository)
    }
    
    private var bedTime = LocalTime.of(22, 0)
    private var wakeTime = LocalTime.of(7, 0)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    
    private fun showTimePicker(isForBedTime: Boolean, binding: DialogAddSessionBinding) {
        val currentTime = if (isForBedTime) bedTime else wakeTime
        
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                val selectedTime = LocalTime.of(hour, minute)
                if (isForBedTime) {
                    bedTime = selectedTime
                    binding.coucherEditText.setText(bedTime.format(timeFormatter))
                } else {
                    wakeTime = selectedTime
                    binding.reveilEditText.setText(wakeTime.format(timeFormatter))
                }
            },
            currentTime.hour,
            currentTime.minute,
            true
        ).show()
    }

    private fun saveSession(binding: DialogAddSessionBinding) {
        try {
            val quality = when (binding.qualiteChipGroup.checkedChipId) {
                R.id.chip_bonne -> "Good"
                R.id.chip_moyenne -> "Average"
                R.id.chip_mauvaise -> "Bad"
                else -> "Good"
            }
            
            val today = LocalDate.now()
            val yesterday = today.minusDays(1)
            
            val start = LocalDateTime.of(yesterday, bedTime)
            val end = LocalDateTime.of(today, wakeTime)
            
            val session = SleepSession(
                startTime = start,
                endTime = end,
                quality = quality
            )

            Log.d("AddSessionBottomSheet", "Saving session: $session")
            viewModel.insert(session)

            Toast.makeText(requireContext(), "Session saved successfully", Toast.LENGTH_SHORT).show()

            // Attendre un peu pour que la base de données se mette à jour
            lifecycleScope.launch {
                delay(500)
                Log.d("AddSessionBottomSheet", "Dismissing bottom sheet")
                dismiss()
            }
        } catch (e: Exception) {
            Log.e("AddSessionBottomSheet", "Error saving session", e)
            Toast.makeText(requireContext(), "Error saving session", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val binding = DialogAddSessionBinding.inflate(inflater, container, false)
        
        binding.coucherEditText.setText(bedTime.format(timeFormatter))
        binding.reveilEditText.setText(wakeTime.format(timeFormatter))
        
        binding.coucherEditText.setOnClickListener {
            showTimePicker(true, binding)
        }
        
        binding.reveilEditText.setOnClickListener {
            showTimePicker(false, binding)
        }
        
        binding.boutonEnregistrer.setOnClickListener {
            saveSession(binding)
        }
        
        binding.boutonAnnuler.setOnClickListener {
            dismiss()
        }
        
        return binding.root
    }
}