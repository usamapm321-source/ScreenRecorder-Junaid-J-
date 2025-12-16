package com.example.screenrecorder.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.screenrecorder.Models.LanguageSelectionItem
import com.example.screenrecorder.R
import com.example.screenrecorder.databinding.ItemLanguageBinding
import java.util.Locale

class LanguageAdapter(
    private val fullList: List<LanguageSelectionItem>,
    private val onLanguageClick: (LanguageSelectionItem) -> Unit
) : RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder>() {

    private var filteredList: MutableList<LanguageSelectionItem> = fullList.toMutableList()

    inner class LanguageViewHolder(val binding: ItemLanguageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageViewHolder {
        val binding = ItemLanguageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LanguageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LanguageViewHolder, position: Int) {
        val item = filteredList[position]
        val binding = holder.binding

        binding.nameTextView.text = item.name
        item.flagImage?.let { binding.imageView.setImageResource(it) }

        val context = holder.itemView.context

        if (item.isSelected == true) {
            binding.selectionTick.visibility = View.VISIBLE
            binding.mainCard.strokeColor = ContextCompat.getColor(context, R.color.app_orange_text)
            binding.mainCard.cardElevation = 0f
        } else {
            binding.selectionTick.visibility = View.INVISIBLE
            binding.mainCard.strokeColor =
                ContextCompat.getColor(context, android.R.color.transparent)
            binding.mainCard.cardElevation = 5f
        }

        binding.root.setOnClickListener {
            updateSelection(position)
            onLanguageClick(item)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    private fun updateSelection(selectedPosition: Int) {
        filteredList.forEachIndexed { index, lang ->
            filteredList[index] = lang.copy(isSelected = index == selectedPosition)
        }
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val lowerQuery = query.lowercase(Locale.getDefault())
        filteredList = if (lowerQuery.isEmpty()) {
            fullList.toMutableList()
        } else {
            fullList.filter {
                it.name?.lowercase(Locale.getDefault())?.contains(lowerQuery) == true
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun isListEmpty(): Boolean = filteredList.isEmpty()

}