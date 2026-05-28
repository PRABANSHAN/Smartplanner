package com.harmony.smarttaskplanner.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.harmony.smarttaskplanner.R
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.databinding.FragmentProfileBinding
import com.harmony.smarttaskplanner.ui.common.AppViewModelFactory
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        val container = (requireActivity().application as SmartPlannerApp).container
        AppViewModelFactory(container)
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            viewModel.updateProfileImage(it.toString())
            binding.ivProfilePic.setImageURI(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupHeader()
        setupOptionsList()
        observeViewModel()
    }

    private fun setupHeader() {
        binding.ivProfilePic.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.tvEditProfile.setOnClickListener {
            // Show simple edit name dialog
            val editText = android.widget.EditText(requireContext())
            editText.setText(viewModel.userName.value)
            
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Edit Name")
                .setView(editText)
                .setPositiveButton("Save") { _, _ ->
                    viewModel.updateUserName(editText.text.toString())
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun setupOptionsList() {
        val options = listOf(
            ProfileOption(ProfileOption.ID_THEME, android.R.drawable.ic_menu_manage, "Theme"),
            ProfileOption(ProfileOption.ID_WIDGETS, android.R.drawable.ic_menu_view, "Widgets"),
            ProfileOption(ProfileOption.ID_FAQ, android.R.drawable.ic_menu_help, "FAQ"),
            ProfileOption(ProfileOption.ID_FEEDBACK, android.R.drawable.ic_menu_send, "Feedback"),
            ProfileOption(ProfileOption.ID_SETTINGS, android.R.drawable.ic_menu_preferences, "Settings"),
            ProfileOption(ProfileOption.ID_SHARE, android.R.drawable.ic_menu_share, "Share App"),
            ProfileOption(ProfileOption.ID_ABOUT, android.R.drawable.ic_menu_info_details, "About App")
        )

        val adapter = ProfileAdapter(options) { option ->
            handleOptionClick(option)
        }
        binding.recyclerProfileOptions.adapter = adapter
    }

    private fun handleOptionClick(option: ProfileOption) {
        when (option.id) {
            ProfileOption.ID_THEME -> showThemeSelector()
            ProfileOption.ID_SHARE -> shareApp()
            ProfileOption.ID_FEEDBACK -> sendFeedback()
            ProfileOption.ID_ABOUT -> showAbout()
            // Add other handlers as needed
        }
    }

    private fun showThemeSelector() {
        val modes = arrayOf("Light", "Dark", "System Default")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Select Theme")
            .setItems(modes) { _, which ->
                val mode = when (which) {
                    0 -> {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                        "LIGHT"
                    }
                    1 -> {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                        "DARK"
                    }
                    else -> {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                        "SYSTEM"
                    }
                }
                viewModel.setThemeMode(mode)
            }
            .show()
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Schedora App")
            putExtra(Intent.EXTRA_TEXT, "Check out Schedora, the ultimate planner app! Download here: https://play.google.com/store/apps/details?id=${requireContext().packageName}")
        }
        startActivity(Intent.createChooser(intent, "Share via"))
    }

    private fun sendFeedback() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:prabanshan2@gmail.com")
            putExtra(Intent.EXTRA_SUBJECT, "Schedora Feedback")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // No email app
        }
    }

    private fun showAbout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("About Schedora")
            .setMessage("Version: 1.0.0\nDeveloper: Prabanshan\n\nYour ultimate productivity partner.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.userName.collect { name ->
                binding.tvUserName.text = name
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
