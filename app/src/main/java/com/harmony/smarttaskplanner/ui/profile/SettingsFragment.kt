package com.harmony.smarttaskplanner.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.databinding.FragmentSettingsBinding
import com.harmony.smarttaskplanner.ui.common.AppViewModelFactory
import com.harmony.smarttaskplanner.ui.onboarding.OnboardingActivity

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels {
        val container = (requireActivity().application as SmartPlannerApp).container
        AppViewModelFactory(container)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Notifications Toggle
        viewModel.isNotificationsEnabled.observe(viewLifecycleOwner) { enabled ->
            binding.switchNotifications.isChecked = enabled
        }
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setNotificationsEnabled(isChecked)
        }

        // App Lock Toggle
        viewModel.isAppLockEnabled.observe(viewLifecycleOwner) { enabled ->
            binding.switchAppLock.isChecked = enabled
        }
        binding.switchAppLock.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setAppLockEnabled(isChecked)
        }

        // Delete Account
        binding.btnDeleteAccount.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Account?")
            .setMessage("This action will permanently delete your profile and all your data. This cannot be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteAccount {
                    // Reset to onboarding state
                    val intent = Intent(requireContext(), OnboardingActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
