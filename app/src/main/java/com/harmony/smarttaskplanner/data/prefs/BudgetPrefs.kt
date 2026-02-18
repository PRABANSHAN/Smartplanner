package com.harmony.smarttaskplanner.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "smart_planner_prefs")

class BudgetPrefs(private val context: Context) {
    private val KEY_MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")

    val monthlyBudget: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[KEY_MONTHLY_BUDGET] ?: 0.0
    }

    suspend fun setMonthlyBudget(value: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MONTHLY_BUDGET] = value
        }
    }
}

