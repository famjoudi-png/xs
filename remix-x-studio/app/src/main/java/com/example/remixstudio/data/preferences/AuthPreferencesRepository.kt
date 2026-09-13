package com.example.remixstudio.data.preferences

import com.example.remixstudio.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AuthPreferencesRepository
 *
 * Dedicated repository utilizing Jetpack DataStore to persist user authentication state,
 * user credentials, and session tokens locally on the device.
 * Ensures the user remains logged in across application restarts.
 */
@Singleton
class AuthPreferencesRepository @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) {

    val isLoggedInFlow: Flow<Boolean> = userPreferencesManager.isLoggedInFlow

    val savedUserProfileFlow: Flow<UserProfile?> = userPreferencesManager.savedUserProfileFlow

    val activeHubFlow: Flow<String> = userPreferencesManager.activeHubFlow

    val isPersianFlow: Flow<Boolean> = userPreferencesManager.isPersianFlow

    val isDarkModeFlow: Flow<Boolean> = userPreferencesManager.isDarkModeFlow

    suspend fun saveAuthSession(profile: UserProfile) {
        userPreferencesManager.saveAuthSession(profile)
    }

    suspend fun clearAuthSession() {
        userPreferencesManager.clearAuthSession()
    }

    suspend fun setActiveHub(hubName: String) {
        userPreferencesManager.setActiveHub(hubName)
    }

    suspend fun setPersianLanguage(isPersian: Boolean) {
        userPreferencesManager.setPersianLanguage(isPersian)
    }

    suspend fun setDarkMode(isDark: Boolean) {
        userPreferencesManager.setDarkMode(isDark)
    }
}
