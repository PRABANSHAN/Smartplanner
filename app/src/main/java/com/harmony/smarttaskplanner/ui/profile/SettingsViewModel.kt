package com.harmony.smarttaskplanner.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.db.AppDatabase
import com.harmony.smarttaskplanner.data.prefs.UserPrefs
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPrefs: UserPrefs,
    private val db: AppDatabase
) : ViewModel() {

    val isNotificationsEnabled = userPrefs.isNotificationsEnabled.asLiveData()
    val isAppLockEnabled = userPrefs.isAppLockEnabled.asLiveData()

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPrefs.setNotificationsEnabled(enabled)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPrefs.setAppLockEnabled(enabled)
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            // Clear all preferences
            userPrefs.clearAllData()
            // Clear Room database
            db.clearAllTables()
            onDeleted()
        }
    }
}
