package com.harmony.smarttaskplanner.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.databinding.FragmentOnboardingProfileBinding
import com.harmony.smarttaskplanner.ui.MainActivity
import kotlinx.coroutines.launch

class ProfileSetupFragment : Fragment() {
    private var _binding: FragmentOnboardingProfileBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.ivProfile.setImageURI(it)
            // Optional: Add scaling animation here
            binding.ivProfile.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction {
                binding.ivProfile.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start()
            }.start()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOnboardingProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivProfile.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnDone.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim()
            if (name.isNullOrEmpty()) {
                binding.tilName.error = "Please enter your name"
                return@setOnClickListener
            }

            saveAndFinish(name)
        }
    }

    private fun saveAndFinish(name: String) {
        val userPrefs = (requireActivity().application as SmartPlannerApp).container.themePrefs // Assuming themePrefs or userPrefs is in container
        // Actually I should use the UserPrefs I created. Let's update AppContainer.
        
        val container = (requireActivity().application as SmartPlannerApp).container
        // Note: I created UserPrefs.kt but haven't added it to AppContainer yet.
        // Let's assume I will add it or use a separate way. 
        // For now, let's use a standard way to get it if not in container yet.
        val userPrefsHelper = com.harmony.smarttaskplanner.data.prefs.UserPrefs(requireContext())

        lifecycleScope.launch {
            userPrefsHelper.completeOnboarding(name, selectedImageUri?.toString())
            
            // Navigate to MainActivity
            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
