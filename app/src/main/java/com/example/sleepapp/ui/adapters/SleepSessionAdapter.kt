package com.example.sleepapp.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepapp.databinding.ItemObjectifHistoriqueBinding
import com.example.sleepapp.data.local.SleepSession
import java.time.format.DateTimeFormatter

class SleepSessionAdapter(private var sessions: List<SleepSession>) :
    RecyclerView.Adapter<SleepSessionAdapter.ViewHolder>() {

    fun updateData(newSessions: List<SleepSession>) {
        sessions = newSessions
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemObjectifHistoriqueBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(sessions[position])
    }

    override fun getItemCount() = sessions.size

    class ViewHolder(private val binding: ItemObjectifHistoriqueBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(session: SleepSession) {
            val formatter = DateTimeFormatter.ofPattern("dd MMM")
            binding.historyDate.text = "${session.startTime.format(formatter)} - ${session.endTime.format(formatter)}"
            binding.historyResult.text = "Duration: ${session.getFormattedDuration()}"
            binding.historyStatus.text = session.quality
            
            val color = when (session.quality.lowercase()) {
                "good", "bonne" -> android.graphics.Color.GREEN
                "average", "moyenne" -> android.graphics.Color.YELLOW
                else -> android.graphics.Color.RED
            }
            binding.historyStatus.setTextColor(color)
        }
    }
}