package com.harmony.smarttaskplanner.ui.today

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.harmony.smarttaskplanner.R
import com.harmony.smarttaskplanner.data.db.entity.TaskEntity
import com.harmony.smarttaskplanner.data.model.Priority
import com.harmony.smarttaskplanner.databinding.ItemTaskBinding
import com.harmony.smarttaskplanner.util.DateTimeUtils

class TaskAdapter(
    private val onToggleCompleted: (TaskEntity, Boolean) -> Unit,
    private val onClick: (TaskEntity) -> Unit,
    private val onLongClick: (TaskEntity) -> Unit,
) : ListAdapter<TaskEntity, TaskAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: TaskEntity) {
            binding.tvTitle.text = task.title

            val metaParts = buildList {
                add(task.category.name.lowercase().replaceFirstChar { it.titlecase() })
                task.deadlineAtMillis?.let { add("Due ${DateTimeUtils.formatTime(it)}") }
            }
            binding.tvMeta.text = metaParts.joinToString(" • ")

            binding.cbDone.setOnCheckedChangeListener(null)
            binding.cbDone.isChecked = task.isCompleted
            binding.cbDone.setOnCheckedChangeListener { _, checked ->
                onToggleCompleted(task, checked)
            }

            val titleFlags = if (task.isCompleted) {
                Paint.STRIKE_THRU_TEXT_FLAG or Paint.ANTI_ALIAS_FLAG
            } else {
                Paint.ANTI_ALIAS_FLAG
            }
            binding.tvTitle.paintFlags = titleFlags

            binding.tvPriority.text = task.priority.name.lowercase().replaceFirstChar { it.titlecase() }
            val color = when (task.priority) {
                Priority.LOW -> R.color.priority_low
                Priority.MEDIUM -> R.color.priority_medium
                Priority.HIGH -> R.color.priority_high
            }
            binding.tvPriority.setTextColor(ContextCompat.getColor(binding.root.context, color))

            binding.root.setOnClickListener { onClick(task) }
            binding.root.setOnLongClickListener {
                onLongClick(task)
                true
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<TaskEntity>() {
            override fun areItemsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean = oldItem == newItem
        }
    }
}

