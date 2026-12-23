package com.hansholz.bestenotenapp

import android.app.Application
import android.content.res.Configuration
import com.hansholz.bestenotenapp.notifications.GradeNotifications
import com.hansholz.bestenotenapp.utils.alignAppLanguage

class BesteNotenApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        alignAppLanguage()
        GradeNotifications.initialize(this)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        alignAppLanguage()
        super.onConfigurationChanged(newConfig)
    }
}
