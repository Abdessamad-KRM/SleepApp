package com.example.sleepapp.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepapp.databinding.ItemConseilBinding

data class Tip(val title: String, val description: String)

class TipsAdapter(private val tips: List<Tip>) : RecyclerView.Adapter<TipsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemConseilBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(tips[position])
    }

    override fun getItemCount() = tips.size

    class ViewHolder(private val binding: ItemConseilBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tip: Tip) {
            binding.conseilTitre.text = tip.title
            binding.conseilDesc.text = tip.description
            // Le bouton partager peut être géré ici
        }
    }
}