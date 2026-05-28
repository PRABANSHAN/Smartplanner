package com.harmony.smarttaskplanner.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.user_dataStore by preferencesDataStore(name = "user_prefs")

class UserPrefs(private val context: Context) {
    companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.user_dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED] ?: false
    }

    val userName: Flow<String?> = context.user_dataStore.data.map { prefs ->
        prefs[USER_NAME]
    }

    val profileImageUri: Flow<String?> = context.user_dataStore.data.map { prefs ->
        prefs[PROFILE_IMAGE_URI]
    }

    suspend fun completeOnboarding(name: String, imageUri: String?) {
        context.user_dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = true
            prefs[USER_NAME] = name
            if (imageUri != null) {
                prefs[PROFILE_IMAGE_URI] = imageUri
            }
        }
    }
    
    suspend fun updateProfile(name: String, imageUri: String?) {
        context.user_dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            if (imageUri != null) {
                prefs[PROFILE_IMAGE_URI] = imageUri
            }
        }
    }
}
