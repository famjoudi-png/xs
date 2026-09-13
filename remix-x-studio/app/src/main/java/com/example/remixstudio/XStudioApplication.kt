package com.example.remixstudio

import android.app.Application
import com.example.remixstudio.util.XLogger
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

/**
 * XStudioApplication
 *
 * Root Application class for X Studio Universal Content OS.
 * Configured with Hilt dependency injection and Firebase initialization.
 */
@HiltAndroidApp
class XStudioApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase safely
        try {
            FirebaseApp.initializeApp(this)
            com.example.remixstudio.util.XAnalytics.init(this)
        } catch (e: Exception) {
            XLogger.w("Firebase initialization note: ${e.message}")
        }

        XLogger.i("X Studio Universal Content OS Started")
    }
}
