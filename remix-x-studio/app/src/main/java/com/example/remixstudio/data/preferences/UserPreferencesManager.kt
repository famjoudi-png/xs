package com.example.remixstudio.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "x_studio_user_prefs")

/**
 * UserPreferencesManager
 *
 * Modern Jetpack DataStore implementation managing local user preferences,
 * theme mode, language selection, and session tokens.
 */
class UserPreferencesManager(private val context: Context) {

    companion object {
        val KEY_IS_PERSIAN = booleanPreferencesKey("is_persian_language")
        val KEY_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val KEY_SECURITY_TOKEN = stringPreferencesKey("cms_security_passkey")
        val KEY_ACTIVE_HUB = stringPreferencesKey("active_studio_hub")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")

        // Authentication State Keys for DataStore
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_user_logged_in")
        val KEY_USER_UID = stringPreferencesKey("user_uid")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
        val KEY_USER_PHOTO_URL = stringPreferencesKey("user_photo_url")
        val KEY_IS_GUEST = booleanPreferencesKey("is_guest_user")
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    val userUidFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_UID]
    }

    val savedUserProfileFlow: Flow<com.example.remixstudio.data.model.UserProfile?> = context.dataStore.data.map { prefs ->
        val isLoggedIn = prefs[KEY_IS_LOGGED_IN] ?: false
        if (!isLoggedIn) null
        else {
            com.example.remixstudio.data.model.UserProfile(
                uid = prefs[KEY_USER_UID] ?: "",
                email = prefs[KEY_USER_EMAIL] ?: "",
                displayName = prefs[KEY_USER_DISPLAY_NAME] ?: "X Studio Member",
                photoUrl = prefs[KEY_USER_PHOTO_URL] ?: "",
                isGuest = prefs[KEY_IS_GUEST] ?: false
            )
        }
    }

    val isOnboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val isPersianFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_PERSIAN] ?: true
    }

    val isDarkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: true
    }

    val securityTokenFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SECURITY_TOKEN] ?: "XSTUDIO-SECURE-KEY-2026"
    }

    val activeHubFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_HUB] ?: "X Architectury"
    }

    suspend fun setPersianLanguage(isPersian: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_PERSIAN] = isPersian
        }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = isDark
        }
    }

    suspend fun saveSecurityToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SECURITY_TOKEN] = token
        }
    }

    suspend fun setActiveHub(hubName: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACTIVE_HUB] = hubName
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun saveAuthSession(profile: com.example.remixstudio.data.model.UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_USER_UID] = profile.uid
            prefs[KEY_USER_EMAIL] = profile.email
            prefs[KEY_USER_DISPLAY_NAME] = profile.displayName
            prefs[KEY_USER_PHOTO_URL] = profile.photoUrl
            prefs[KEY_IS_GUEST] = profile.isGuest
        }
    }

    suspend fun clearAuthSession() {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs.remove(KEY_USER_UID)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_DISPLAY_NAME)
            prefs.remove(KEY_USER_PHOTO_URL)
            prefs.remove(KEY_IS_GUEST)
        }
    }
}
