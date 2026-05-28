package com.harmony.smarttaskplanner.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.harmony.smarttaskplanner.databinding.ItemFaqBinding

class FAQAdapter(private val items: List<FaqItem>) : RecyclerView.Adapter<FAQAdapter.VH>() {

    private var expandedPosition = -1

    inner class VH(val binding: ItemFaqBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFaqBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val isExpanded = position == expandedPosition

        holder.binding.tvQuestion.text = item.question
        holder.binding.tvAnswer.text = item.answer
        
        // Expand/Collapse logic
        holder.binding.layoutAnswer.visibility = if (isExpanded) View.VISIBLE else View.GONE
        holder.binding.ivArrow.rotation = if (isExpanded) 180f else 0f

        holder.binding.layoutQuestion.setOnClickListener {
            val previousExpanded = expandedPosition
            expandedPosition = if (isExpanded) -1 else position
            
            notifyItemChanged(previousExpanded)
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
