package com.harmony.smarttaskplanner.ui.month

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.data.db.entity.EventEntity
import com.harmony.smarttaskplanner.databinding.DialogEventEditBinding
import com.harmony.smarttaskplanner.databinding.FragmentMonthBinding
import com.harmony.smarttaskplanner.ui.common.AppViewModelFactory
import com.harmony.smarttaskplanner.ui.expense.ExpenseActivity
import com.harmony.smarttaskplanner.ui.expense.ExpenseViewModel
import com.harmony.smarttaskplanner.util.DateTimeUtils
import java.util.Calendar

class MonthFragment : Fragment() {
    private var _binding: FragmentMonthBinding? = null
    private val binding get() = _binding!!

    private val vm: MonthViewModel by viewModels {
        val container = (requireActivity().application as SmartPlannerApp).container
        AppViewModelFactory(container)
    }

    private lateinit var adapter: EventAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMonthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = EventAdapter(
            onClick = { event -> onEventClicked(event) },
            onLongClick = { event -> confirmDelete(event) },
        )
        binding.recyclerEvents.adapter = adapter

        val now = System.currentTimeMillis()
        binding.tvMonthTitle.text = DateTimeUtils.formatDate(now, "MMMM yyyy")

        binding.calendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val c = Calendar.getInstance()
            c.set(Calendar.YEAR, year)
            c.set(Calendar.MONTH, month)
            c.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            vm.setSelectedDay(DateTimeUtils.startOfDayMillis(c.timeInMillis))
            updateSelectedDayLabel()
        }

        updateSelectedDayLabel()
        binding.btnAddEvent.setOnClickListener { showEventDialog(null) }

        vm.eventsForSelectedDay.observe(viewLifecycleOwner) { adapter.submitList(it) }
    }

    private fun updateSelectedDayLabel() {
        binding.tvSelectedDay.text = DateTimeUtils.formatDate(vm.currentSelectedDayMillis(), "EEE, dd MMM")
    }

    private fun onEventClicked(event: EventEntity) {
        val today = DateTimeUtils.todayStartMillis()
        if (event.eventDayMillis == today) {
            startActivity(
                Intent(requireContext(), ExpenseActivity::class.java).putExtra(
                    ExpenseViewModel.ARG_EVENT_ID,
                    event.id,
                ),
            )
        } else {
            showEventDialog(event)
        }
    }

    private fun confirmDelete(event: EventEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete event?")
            .setMessage(event.name)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> vm.delete(event) }
            .show()
    }

    private fun showEventDialog(existing: EventEntity?) {
        val dialogBinding = DialogEventEditBinding.inflate(layoutInflater)
        dialogBinding.etName.setText(existing?.name.orEmpty())
        dialogBinding.etType.setText(existing?.type.orEmpty())
        dialogBinding.etNotes.setText(existing?.notes.orEmpty())

        var eventDay = existing?.eventDayMillis ?: vm.currentSelectedDayMillis()
        dialogBinding.btnDate.text = "Event date: ${DateTimeUtils.formatDate(eventDay, "dd MMM yyyy")}"
        dialogBinding.btnDate.setOnClickListener {
            val c = Calendar.getInstance()
            c.timeInMillis = eventDay
            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    val cc = Calendar.getInstance()
                    cc.set(Calendar.YEAR, y)
                    cc.set(Calendar.MONTH, m)
                    cc.set(Calendar.DAY_OF_MONTH, d)
                    eventDay = DateTimeUtils.startOfDayMillis(cc.timeInMillis)
                    dialogBinding.btnDate.text = "Event date: ${DateTimeUtils.formatDate(eventDay, "dd MMM yyyy")}"
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH),
            ).show()
        }

        val builder = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existing == null) "Add event" else "Edit event")
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)

        if (existing != null) {
            builder.setNeutralButton("Delete") { _, _ -> confirmDelete(existing) }
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = dialogBinding.etName.text?.toString().orEmpty()
                if (name.isBlank()) {
                    dialogBinding.etName.error = "Required"
                    return@setOnClickListener
                }
                dialogBinding.etName.error = null

                vm.saveEvent(
                    existingId = existing?.id ?: 0L,
                    name = name,
                    eventDayMillis = eventDay,
                    type = dialogBinding.etType.text?.toString().orEmpty(),
                    notes = dialogBinding.etNotes.text?.toString().orEmpty(),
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

