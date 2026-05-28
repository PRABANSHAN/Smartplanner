package com.harmony.smarttaskplanner.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.prefs.ThemePrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val themePrefs: ThemePrefs) : ViewModel() {

    private val _userName = MutableStateFlow("Prabanshan")
    val userName: StateFlow<String> = _userName

    private val _profileImageUri = MutableStateFlow<String?>(null)
    val profileImageUri: StateFlow<String?> = _profileImageUri

    val themeMode = themePrefs.themeMode.asLiveData()
    val accentColor = themePrefs.accentColor.asLiveData()

    fun updateUserName(name: String) {
        _userName.value = name
    }

    fun updateProfileImage(uri: String) {
        _profileImageUri.value = uri
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            themePrefs.setThemeMode(mode)
        }
    }

    fun setAccentColor(color: String) {
        viewModelScope.launch {
            themePrefs.setAccentColor(color)
        }
    }
}
