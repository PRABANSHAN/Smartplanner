package com.harmony.smarttaskplanner.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.harmony.smarttaskplanner.SmartPlannerApp
import com.harmony.smarttaskplanner.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userPrefs = (application as SmartPlannerApp).container.userPrefs

        lifecycleScope.launch {
            val isOnboardingCompleted = userPrefs.isOnboardingCompleted.first()
            
            if (isOnboardingCompleted) {
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            } else {
                startActivity(Intent(this@SplashActivity, OnboardingActivity::class.java))
            }
            finish()
        }
    }
}
