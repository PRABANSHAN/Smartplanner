package com.harmony.smarttaskplanner.ui.analysis

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.android.material.snackbar.Snackbar
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.data.repo.MonthlySummary
import com.harmony.smarttaskplanner.databinding.FragmentAnalysisBinding
import com.harmony.smarttaskplanner.pdf.MonthlyPdfExporter
import com.harmony.smarttaskplanner.ui.common.AppViewModelFactory
import kotlinx.coroutines.launch

class AnalysisFragment : Fragment() {
    private var _binding: FragmentAnalysisBinding? = null
    private val binding get() = _binding!!

    private val vm: AnalysisViewModel by viewModels {
        val container = (requireActivity().application as SmartPlannerApp).container
        AppViewModelFactory(container)
    }

    private val pdfExporter = MonthlyPdfExporter()
    private var latestSummary: MonthlySummary? = null

    private val requestStoragePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) exportPdf()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAnalysisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.pieChart.description.isEnabled = false
        binding.pieChart.setDrawEntryLabels(false)
        binding.pieChart.setUsePercentValues(false)
        binding.pieChart.centerText = "Expenses"

        vm.monthlyBudget.observe(viewLifecycleOwner) { budget ->
            if (binding.etBudget.text.isNullOrBlank()) {
                binding.etBudget.setText(if (budget == 0.0) "" else budget.toString())
            }
        }

        vm.summary.observe(viewLifecycleOwner) { summary ->
            latestSummary = summary
            render(summary)
        }

        binding.btnSaveBudget.setOnClickListener {
            val v = binding.etBudget.text?.toString()?.toDoubleOrNull() ?: 0.0
            vm.setMonthlyBudget(v)
            Snackbar.make(binding.root, "Budget saved", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnExportPdf.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                val granted = ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    requestStoragePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    return@setOnClickListener
                }
            }
            exportPdf()
        }
    }

    private fun render(summary: MonthlySummary) {
        binding.tvTotals.text = "Budget: ${summary.budget} • Total expenses: ${summary.totalExpenses}"

        val entries = summary.categoryTotals
            .filterValues { it > 0.0 }
            .map { (label, v) -> PieEntry(v.toFloat(), label) }

        if (entries.isEmpty()) {
            binding.pieChart.data = null
            binding.pieChart.centerText = "No expenses yet"
            binding.pieChart.invalidate()
            return
        }

        val ds = PieDataSet(entries, "Categories").apply {
            setDrawValues(true)
            colors = listOf(
                0xFF4CAF50.toInt(),
                0xFF2196F3.toInt(),
                0xFFFFC107.toInt(),
                0xFFE91E63.toInt(),
                0xFF9C27B0.toInt(),
            )
        }

        binding.pieChart.data = PieData(ds).apply {
            setValueTextSize(11f)
        }
        binding.pieChart.centerText = "Category breakdown"
        binding.pieChart.invalidate()
    }

    private fun exportPdf() {
        val summary = latestSummary ?: run {
            Snackbar.make(binding.root, "No data yet", Snackbar.LENGTH_SHORT).show()
            return
        }
        val (monthStart, _) = vm.currentMonthRange()

        lifecycleScope.launch {
            val uri = pdfExporter.export(requireContext(), summary, monthStart)
            if (uri == null) {
                Snackbar.make(binding.root, "PDF export failed", Snackbar.LENGTH_LONG).show()
            } else {
                Snackbar.make(binding.root, "Saved to Downloads/SmartPlanner", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

