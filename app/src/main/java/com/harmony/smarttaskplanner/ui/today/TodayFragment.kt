package com.harmony.smarttaskplanner.ui.today

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.harmony.smarttaskplanner.R
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.data.db.entity.TaskEntity
import com.harmony.smarttaskplanner.data.model.Priority
import com.harmony.smarttaskplanner.data.model.TaskCategory
import com.harmony.smarttaskplanner.databinding.DialogTaskEditBinding
import com.harmony.smarttaskplanner.databinding.FragmentTodayBinding
import com.harmony.smarttaskplanner.ui.common.AppViewModelFactory
import com.harmony.smarttaskplanner.util.DateTimeUtils
import java.util.Calendar

class TodayFragment : Fragment() {
    private var _binding: FragmentTodayBinding? = null
    private val binding get() = _binding!!

    private val vm: TodayTasksViewModel by viewModels {
        val container = (requireActivity().application as SmartPlannerApp).container
        AppViewModelFactory(container)
    }

    private lateinit var adapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentTodayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TaskAdapter(
            onToggleCompleted = { task, checked -> vm.toggleCompleted(task, checked) },
            onClick = { task -> showTaskDialog(task) },
            onLongClick = { task -> confirmDelete(task) },
        )
        binding.recycler.adapter = adapter

        binding.tvDate.text = DateTimeUtils.formatDate(vm.currentDayStartMillis())
        binding.btnAdd.setOnClickListener { showTaskDialog(null) }

        vm.tasks.observe(viewLifecycleOwner) { adapter.submitList(it) }
        vm.progress.observe(viewLifecycleOwner) { (completed, total) ->
            val percent = if (total == 0) 0 else ((completed * 100.0) / total).toInt()
            binding.progress.progress = percent
            binding.tvProgress.text = "$percent% • $completed of $total completed"
        }
    }

    private fun confirmDelete(task: TaskEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete task?")
            .setMessage(task.title)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> vm.delete(task) }
            .show()
    }

    private fun showTaskDialog(existing: TaskEntity?) {
        val dialogBinding = DialogTaskEditBinding.inflate(layoutInflater)

        dialogBinding.etTitle.setText(existing?.title.orEmpty())
        dialogBinding.etDescription.setText(existing?.description.orEmpty())
        dialogBinding.cbCompleted.isChecked = existing?.isCompleted ?: false

        val categories = TaskCategory.entries.map { it.name.lowercase().replaceFirstChar { c -> c.titlecase() } }
        val priorities = Priority.entries.map { it.name.lowercase().replaceFirstChar { c -> c.titlecase() } }

        dialogBinding.ddCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, categories),
        )
        dialogBinding.ddPriority.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, priorities),
        )

        val initialCategory = existing?.category ?: TaskCategory.WORK
        val initialPriority = existing?.priority ?: Priority.MEDIUM
        dialogBinding.ddCategory.setText(categories[TaskCategory.entries.indexOf(initialCategory)], false)
        dialogBinding.ddPriority.setText(priorities[Priority.entries.indexOf(initialPriority)], false)

        dialogBinding.etReminderMinutes.setText((existing?.reminderMinutesBefore ?: 30).toString())

        val scheduledDay = vm.currentDayStartMillis()
        var deadlineAtMillis: Long? = existing?.deadlineAtMillis
        dialogBinding.btnDeadline.text = deadlineAtMillis?.let { "Deadline: ${DateTimeUtils.formatTime(it)}" } ?: "Set deadline time"

        dialogBinding.btnDeadline.setOnClickListener {
            val cal = Calendar.getInstance()
            cal.timeInMillis = deadlineAtMillis ?: (scheduledDay + 18 * 60 * 60 * 1000L)
            val picker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(cal.get(Calendar.HOUR_OF_DAY))
                .setMinute(cal.get(Calendar.MINUTE))
                .setTitleText("Deadline time")
                .build()

            picker.addOnPositiveButtonClickListener {
                val c = Calendar.getInstance()
                c.timeInMillis = scheduledDay
                c.set(Calendar.HOUR_OF_DAY, picker.hour)
                c.set(Calendar.MINUTE, picker.minute)
                c.set(Calendar.SECOND, 0)
                c.set(Calendar.MILLISECOND, 0)
                deadlineAtMillis = c.timeInMillis
                dialogBinding.btnDeadline.text = "Deadline: ${DateTimeUtils.formatTime(deadlineAtMillis!!)}"
            }
            picker.show(parentFragmentManager, "deadline_picker")
        }

        val builder = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existing == null) "Add task" else "Edit task")
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)

        if (existing != null) {
            builder.setNeutralButton("Delete") { _, _ -> confirmDelete(existing) }
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = dialogBinding.etTitle.text?.toString().orEmpty()
                if (title.isBlank()) {
                    dialogBinding.etTitle.error = "Required"
                    return@setOnClickListener
                }
                dialogBinding.etTitle.error = null

                val desc = dialogBinding.etDescription.text?.toString().orEmpty()
                val category = TaskCategory.entries[categories.indexOf(dialogBinding.ddCategory.text.toString()).coerceAtLeast(0)]
                val priority = Priority.entries[priorities.indexOf(dialogBinding.ddPriority.text.toString()).coerceAtLeast(0)]
                val minutes = dialogBinding.etReminderMinutes.text?.toString()?.toIntOrNull()?.coerceAtLeast(0) ?: 30
                val completed = dialogBinding.cbCompleted.isChecked

                vm.saveTask(
                    existingId = existing?.id ?: 0L,
                    title = title,
                    description = desc,
                    category = category,
                    priority = priority,
                    scheduledDayMillis = scheduledDay,
                    deadlineAtMillis = deadlineAtMillis,
                    reminderMinutesBefore = minutes,
                    isCompleted = completed,
                    onSaved = { },
                )
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

