package com.harmony.smarttaskplanner.ui.month

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import com.harmony.smarttaskplanner.databinding.ItemEventBinding

class EventAdapter(
    private val onClick: (EventEntity) -> Unit,
    private val onLongClick: (EventEntity) -> Unit,
) : ListAdapter<EventEntity, EventAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val b: ItemEventBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(e: EventEntity) {
            b.tvName.text = e.name
            b.tvType.text = if (e.type.isBlank()) "Event" else e.type
            b.root.setOnClickListener { onClick(e) }
            b.root.setOnLongClickListener {
                onLongClick(e)
                true
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<EventEntity>() {
            override fun areItemsTheSame(oldItem: EventEntity, newItem: EventEntity): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: EventEntity, newItem: EventEntity): Boolean = oldItem == newItem
        }
    }
}

