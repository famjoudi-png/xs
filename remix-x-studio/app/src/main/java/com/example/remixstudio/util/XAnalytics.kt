package com.example.remixstudio.util

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject
import javax.inject.Singleton

/**
 * XAnalytics
 *
 * Centralized Firebase Analytics tracking service for Remix X Studio.
 * Captures user navigation flows, authentication events, studio hub switches,
 * AI content remix actions, and CMS portal accesses.
 */
@Singleton
class XAnalytics @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics
) {

    fun logScreenView(screenName: String, screenClass: String = "ComposeScreen") {
        try {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
            }
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
            XLogger.i("Analytics Screen View: $screenName")
        } catch (e: Exception) {
            XLogger.w("Analytics screen view error: ${e.message}")
        }
    }

    fun logLogin(method: String) {
        try {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.METHOD, method)
            }
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.LOGIN, bundle)
            XLogger.i("Analytics Login Event: method=$method")
        } catch (e: Exception) {
            XLogger.w("Analytics login error: ${e.message}")
        }
    }

    fun logSignUp(method: String) {
        try {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.METHOD, method)
            }
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SIGN_UP, bundle)
            XLogger.i("Analytics Sign Up Event: method=$method")
        } catch (e: Exception) {
            XLogger.w("Analytics sign up error: ${e.message}")
        }
    }

    fun logHubSwitch(hubName: String) {
        try {
            val bundle = Bundle().apply {
                putString("hub_name", hubName)
                putLong("timestamp", System.currentTimeMillis())
            }
            firebaseAnalytics.logEvent("studio_hub_switch", bundle)
            XLogger.i("Analytics Hub Switch: $hubName")
        } catch (e: Exception) {
            XLogger.w("Analytics hub switch error: ${e.message}")
        }
    }

    fun logContentRemixAction(actionType: String, promptLength: Int) {
        try {
            val bundle = Bundle().apply {
                putString("action_type", actionType)
                putInt("prompt_length", promptLength)
            }
            firebaseAnalytics.logEvent("content_remix_executed", bundle)
            XLogger.i("Analytics Content Remix: type=$actionType, length=$promptLength")
        } catch (e: Exception) {
            XLogger.w("Analytics content remix error: ${e.message}")
        }
    }

    fun logProjectCreated(projectId: String, title: String) {
        try {
            val bundle = Bundle().apply {
                putString("project_id", projectId)
                putString("project_title", title)
            }
            firebaseAnalytics.logEvent("project_created", bundle)
            XLogger.i("Analytics Project Created: $projectId ($title)")
        } catch (e: Exception) {
            XLogger.w("Analytics project created error: ${e.message}")
        }
    }

    fun logCmsAccess(passkeyVerified: Boolean) {
        try {
            val bundle = Bundle().apply {
                putBoolean("passkey_verified", passkeyVerified)
            }
            firebaseAnalytics.logEvent("cms_portal_accessed", bundle)
            XLogger.i("Analytics CMS Portal Access: passkeyVerified=$passkeyVerified")
        } catch (e: Exception) {
            XLogger.w("Analytics CMS access error: ${e.message}")
        }
    }

    /**
     * Log user engagement with creative tools within the studio dashboard.
     */
    fun logCreativeToolEngagement(toolId: String, hubName: String, actionName: String) {
        try {
            val bundle = Bundle().apply {
                putString("tool_id", toolId)
                putString("hub_name", hubName)
                putString("action_name", actionName)
                putLong("timestamp", System.currentTimeMillis())
            }
            firebaseAnalytics.logEvent("creative_tool_engagement", bundle)
            XLogger.i("Analytics Creative Tool: tool=$toolId, hub=$hubName, action=$actionName")
        } catch (e: Exception) {
            XLogger.w("Analytics tool engagement error: ${e.message}")
        }
    }

    /**
     * Log generation of cinematic Higgsfield prompts.
     */
    fun logHiggsfieldPromptGenerated(promptCategory: String, cameraMotion: String) {
        try {
            val bundle = Bundle().apply {
                putString("prompt_category", promptCategory)
                putString("camera_motion", cameraMotion)
                putLong("timestamp", System.currentTimeMillis())
            }
            firebaseAnalytics.logEvent("higgsfield_prompt_generated", bundle)
            XLogger.i("Analytics Higgsfield Generated: category=$promptCategory, motion=$cameraMotion")
        } catch (e: Exception) {
            XLogger.w("Analytics Higgsfield prompt error: ${e.message}")
        }
    }

    /**
     * Log Director Brief and Shot List creation via Gemini.
     */
    fun logDirectorBriefCreated(projectTitle: String, shotCount: Int) {
        try {
            val bundle = Bundle().apply {
                putString("project_title", projectTitle)
                putInt("shot_count", shotCount)
                putLong("timestamp", System.currentTimeMillis())
            }
            firebaseAnalytics.logEvent("director_brief_created", bundle)
            XLogger.i("Analytics Director Brief Created: project=$projectTitle, shots=$shotCount")
        } catch (e: Exception) {
            XLogger.w("Analytics Director brief error: ${e.message}")
        }
    }

    companion object {
        private var instance: FirebaseAnalytics? = null

        fun init(context: Context) {
            try {
                instance = FirebaseAnalytics.getInstance(context)
                XLogger.i("Firebase Analytics initialized successfully")
            } catch (e: Exception) {
                XLogger.w("Firebase Analytics init error: ${e.message}")
            }
        }

        fun logEvent(eventName: String, params: Bundle? = null) {
            try {
                instance?.logEvent(eventName, params)
            } catch (e: Exception) {
                XLogger.w("Firebase Analytics log error: ${e.message}")
            }
        }
    }
}
