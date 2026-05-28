package com.harmony.smarttaskplanner.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.prefs.UserPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(private val userPrefs: UserPrefs) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _imageUri = MutableStateFlow<String?>(null)
    val imageUri: StateFlow<String?> = _imageUri

    private val _appLockEnabled = MutableStateFlow(false)
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled

    fun setName(newName: String) {
        _name.value = newName
    }

    fun setImageUri(uri: String?) {
        _imageUri.value = uri
    }

    fun setAppLockEnabled(enabled: Boolean) {
        _appLockEnabled.value = enabled
    }

    fun completeOnboarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userPrefs.completeOnboarding(_name.value, _imageUri.value)
            userPrefs.setAppLockEnabled(_appLockEnabled.value)
            onSuccess()
        }
    }
}
