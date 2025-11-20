package com.example.sleepapp.ui.fragments

import android.app.Dialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.sleepapp.R
import com.example.sleepapp.SleepApplication
import com.example.sleepapp.databinding.DialogSleepCalculatorBinding
import com.example.sleepapp.databinding.FragmentDashboardBinding
import com.example.sleepapp.ui.viewmodel.SleepViewModel
import com.example.sleepapp.ui.viewmodel.SleepViewModelFactory
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private val viewModel: SleepViewModel by activityViewModels {
        SleepViewModelFactory((requireActivity().application as SleepApplication).repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentDashboardBinding.bind(view)

        Log.d("DashboardFragment", "onViewCreated called")

        // Observer les sessions - se met à jour automatiquement grâce à Room Flow
        viewModel.allSessions.observe(viewLifecycleOwner) { sessions ->
            Log.d("DashboardFragment", "LiveData updated - Received ${sessions.size} sessions")
            if (sessions.isNotEmpty()) {
                val last = sessions.first()
                val hours = last.getDurationHours().toInt()
                val minutes = ((last.getDurationHours() - hours) * 60).toInt()
                binding.sleepHoursText.text = "${hours}h"
                binding.sleepMinutesText.text = "${minutes}m"
                
                val progress = ((last.getDurationHours() / 8f) * 100).toInt().coerceIn(0, 100)
                binding.circularProgressBar.progress = progress
                
                val dateFormatter = java.time.format.DateTimeFormatter.ofPattern("EEE dd MMM")
                binding.dateText.text = last.startTime.format(dateFormatter)
                
                if (sessions.size > 1) {
                    val average = sessions.drop(1).take(6).map { it.getDurationHours() }.average()
                    val difference = ((last.getDurationHours() - average) / average * 100).toInt()
                    binding.comparisonText.text = when {
                        difference > 0 -> "${difference}% longer than usual"
                        difference < 0 -> "${-difference}% shorter than usual"
                        else -> "Same as usual"
                    }
                } else {
                    binding.comparisonText.text = "No comparison data"
                }
            } else {
                binding.dateText.text = "No data"
                binding.comparisonText.text = ""
                binding.circularProgressBar.progress = 0
            }

            if (sessions.isNotEmpty()) {
                val entries = sessions.take(7).reversed().mapIndexed { index, session ->
                    Entry(index.toFloat(), session.getDurationHours())
                }
                val dates = sessions.take(7).reversed().map { it.endTime }

                val dataSet = LineDataSet(entries, "Sleep")
                dataSet.color = Color.parseColor("#8B9DC3")
                dataSet.setCircleColor(Color.parseColor("#8B9DC3"))
                dataSet.circleRadius = 4f
                dataSet.lineWidth = 3f
                dataSet.setDrawValues(false)
                dataSet.setDrawFilled(true)
                dataSet.fillColor = Color.parseColor("#3A4A5C")
                dataSet.fillAlpha = 100
                dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER

                val lineData = LineData(dataSet)
                binding.sleepChart.data = lineData
                binding.sleepChart.description.isEnabled = false
                binding.sleepChart.setBackgroundColor(Color.parseColor("#1A2332"))
                binding.sleepChart.legend.isEnabled = false
                
                binding.sleepChart.xAxis.apply {
                    textColor = Color.parseColor("#8B9DC3")
                    position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    setDrawAxisLine(false)
                    valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            val index = value.toInt()
                            return if (index in dates.indices) {
                                dates[index].format(java.time.format.DateTimeFormatter.ofPattern("dd"))
                            } else ""
                        }
                    }
                }
                
                binding.sleepChart.axisLeft.apply {
                    textColor = Color.parseColor("#8B9DC3")
                    setDrawGridLines(true)
                    gridColor = Color.parseColor("#2A3A4C")
                    setDrawAxisLine(false)
                    axisMinimum = 0f
                    axisMaximum = 12f
                    valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return "${value.toInt()}h"
                        }
                    }
                }
                
                binding.sleepChart.axisRight.isEnabled = false
                binding.sleepChart.invalidate()
            }
        }

        binding.btnCalculate.setOnClickListener {
            showSleepCalculatorDialog()
        }
    }

    private fun showSleepCalculatorDialog() {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogSleepCalculatorBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        var wakeUpTime: LocalTime? = null

        dialogBinding.wakeUpTimeInput.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    wakeUpTime = LocalTime.of(hour, minute)
                    dialogBinding.wakeUpTimeInput.setText(wakeUpTime?.format(DateTimeFormatter.ofPattern("HH:mm")))
                },
                7, 0, true
            ).show()
        }

        dialogBinding.calculateButton.setOnClickListener {
            wakeUpTime?.let { time ->
                val sleepTimes = calculateSleepTimes(time)
                dialogBinding.resultText.visibility = View.VISIBLE
                dialogBinding.sleepTimesText.visibility = View.VISIBLE
                dialogBinding.sleepTimesText.text = sleepTimes.joinToString("\n")
            }
        }

        dialogBinding.cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun calculateSleepTimes(wakeUpTime: LocalTime): List<String> {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val sleepCycles = listOf(6.0, 4.5, 3.0, 1.5)
        return sleepCycles.map { hours ->
            val sleepTime = wakeUpTime.minusMinutes((hours * 60).toLong())
            "${sleepTime.format(formatter)} (${hours}h sleep)"
        }
    }
}
