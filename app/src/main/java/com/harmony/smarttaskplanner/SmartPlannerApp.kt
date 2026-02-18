package com.harmony.smarttaskplanner

import android.app.Application
import com.harmony.smarttaskplanner.notifications.NotificationChannels

class SmartPlannerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensureCreated(this)
        container = AppContainer(this)
    }
}

