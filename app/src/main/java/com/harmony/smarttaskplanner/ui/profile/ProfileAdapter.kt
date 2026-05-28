package com.harmony.smarttaskplanner.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.harmony.smarttaskplanner.databinding.ItemProfileOptionBinding

class ProfileAdapter(
    private val options: List<ProfileOption>,
    private val onItemClick: (ProfileOption) -> Unit
) : RecyclerView.Adapter<ProfileAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProfileOptionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(options[position])
    }

    override fun getItemCount(): Int = options.size

    inner class ViewHolder(private val binding: ItemProfileOptionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(option: ProfileOption) {
            binding.ivIcon.setImageResource(option.icon)
            binding.tvTitle.text = option.title
            binding.root.setOnClickListener { onItemClick(option) }
        }
    }
}
