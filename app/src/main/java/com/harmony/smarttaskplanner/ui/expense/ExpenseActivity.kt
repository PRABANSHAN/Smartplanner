package com.harmony.smarttaskplanner.ui.expense

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.google.android.material.snackbar.Snackbar
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.databinding.ActivityExpenseBinding
import com.harmony.smarttaskplanner.ui.common.AppViewModelFactory
import com.harmony.smarttaskplanner.ui.common.SimpleTextWatcher
import com.harmony.smarttaskplanner.util.DateTimeUtils
import kotlin.math.roundToLong

class ExpenseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityExpenseBinding

    private val eventId: Long by lazy { intent.getLongExtra(ExpenseViewModel.ARG_EVENT_ID, -1L) }

    private val vm: ExpenseViewModel by viewModels {
        val container = (application as SmartPlannerApp).container
        AppViewModelFactory(container, args = mapOf(ExpenseViewModel.ARG_EVENT_ID to eventId))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (eventId <= 0L) {
            finish()
            return
        }

        vm.event.observe(this) { event ->
            if (event == null) {
                binding.tvHeader.text = "Event"
            } else {
                binding.tvHeader.text = "${event.name} • ${DateTimeUtils.formatDate(event.eventDayMillis, "dd MMM yyyy")}"
            }
        }

        vm.expense.observe(this) { expense ->
            if (expense != null) {
                binding.etFood.setText(expense.food.toCleanString())
                binding.etTravel.setText(expense.travel.toCleanString())
                binding.etAccommodation.setText(expense.accommodation.toCleanString())
                binding.etShopping.setText(expense.shopping.toCleanString())
                binding.etOthers.setText(expense.others.toCleanString())
                updateTotal()
            } else {
                updateTotal()
            }
        }

        listOf(
            binding.etFood,
            binding.etTravel,
            binding.etAccommodation,
            binding.etShopping,
            binding.etOthers,
        ).forEach { et ->
            et.addTextChangedListener(SimpleTextWatcher { updateTotal() })
        }

        binding.btnSave.setOnClickListener {
            vm.save(
                food = binding.etFood.text.toString().toDoubleOrNull() ?: 0.0,
                travel = binding.etTravel.text.toString().toDoubleOrNull() ?: 0.0,
                accommodation = binding.etAccommodation.text.toString().toDoubleOrNull() ?: 0.0,
                shopping = binding.etShopping.text.toString().toDoubleOrNull() ?: 0.0,
                others = binding.etOthers.text.toString().toDoubleOrNull() ?: 0.0,
                onSaved = {
                    Snackbar.make(binding.root, "Saved", Snackbar.LENGTH_SHORT).show()
                    finish()
                },
            )
        }
    }

    private fun updateTotal() {
        val total =
            (binding.etFood.text.toString().toDoubleOrNull() ?: 0.0) +
                (binding.etTravel.text.toString().toDoubleOrNull() ?: 0.0) +
                (binding.etAccommodation.text.toString().toDoubleOrNull() ?: 0.0) +
                (binding.etShopping.text.toString().toDoubleOrNull() ?: 0.0) +
                (binding.etOthers.text.toString().toDoubleOrNull() ?: 0.0)

        binding.tvTotal.text = "Total: ${total.toCleanString()}"
    }
}

private fun Double.toCleanString(): String {
    val rounded = (this * 100.0).roundToLong() / 100.0
    return if (rounded == 0.0) "0" else rounded.toString()
}

