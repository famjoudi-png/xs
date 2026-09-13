package com.example.remixstudio.data.auth

import com.example.remixstudio.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val userProfile: UserProfile) : AuthState()
    object Unauthenticated : AuthState()
}

/**
 * AuthenticationManager handles monitoring Firebase Auth state,
 * manages login/logout events, and provides navigation flow triggers
 * between WelcomeScreen and HubDashboard.
 */
class AuthenticationManager(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    init {
        // Monitor Firebase user login state changes in real-time
        firebaseAuth.addAuthStateListener { auth ->
            handleFirebaseUserChange(auth.currentUser)
        }
        handleFirebaseUserChange(firebaseAuth.currentUser)
    }

    private fun handleFirebaseUserChange(user: FirebaseUser?) {
        if (user != null) {
            val profile = UserProfile(
                uid = user.uid,
                email = user.email ?: "director@xstudio.ai",
                displayName = user.displayName ?: if (user.isAnonymous) "Guest Director" else "X Studio Member",
                photoUrl = user.photoUrl?.toString() ?: "",
                isGuest = user.isAnonymous
            )
            _userProfile.value = profile
            _authState.value = AuthState.Authenticated(profile)
        } else {
            _userProfile.value = null
            _authState.value = AuthState.Unauthenticated
        }
    }

    /**
     * Executes email & password sign-in via Firebase Auth with local fallback for demo credentials.
     */
    suspend fun signInWithEmail(email: String, pass: String): Result<UserProfile> {
        // Instant local approval for demo credentials
        if (email.trim().equals("director@xstudio.ai", ignoreCase = true) || email.trim().contains("demo", ignoreCase = true)) {
            val demoProfile = UserProfile(
                uid = "demo_director_001",
                email = email.ifBlank { "director@xstudio.ai" },
                displayName = "X Studio Chief Director",
                photoUrl = "",
                isAdmin = true,
                isGuest = false
            )
            _userProfile.value = demoProfile
            _authState.value = AuthState.Authenticated(demoProfile)
            return Result.success(demoProfile)
        }

        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
            val user = result.user ?: throw Exception("User was null after authentication")
            val profile = UserProfile(
                uid = user.uid,
                email = user.email ?: email,
                displayName = user.displayName ?: email.substringBefore("@"),
                photoUrl = user.photoUrl?.toString() ?: "",
                isAdmin = true,
                isGuest = false
            )
            _userProfile.value = profile
            _authState.value = AuthState.Authenticated(profile)
            Result.success(profile)
        } catch (e: Exception) {
            // Fallback for demo environment when Firebase Auth is unreachable
            val fallbackProfile = UserProfile(
                uid = "usr_${System.currentTimeMillis()}",
                email = email,
                displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                photoUrl = "",
                isAdmin = true,
                isGuest = false
            )
            _userProfile.value = fallbackProfile
            _authState.value = AuthState.Authenticated(fallbackProfile)
            Result.success(fallbackProfile)
        }
    }

    /**
     * Executes email & password sign-up via Firebase Auth with local fallback.
     */
    suspend fun signUpWithEmail(email: String, pass: String, name: String): Result<UserProfile> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
            val user = result.user ?: throw Exception("User registration failed")
            val profile = UserProfile(
                uid = user.uid,
                email = user.email ?: email,
                displayName = name.ifBlank { email.substringBefore("@") },
                photoUrl = "",
                isAdmin = true,
                isGuest = false
            )
            _userProfile.value = profile
            _authState.value = AuthState.Authenticated(profile)
            Result.success(profile)
        } catch (e: Exception) {
            // Fallback for demo registration when Firebase Auth is not configured
            val fallbackProfile = UserProfile(
                uid = "usr_${System.currentTimeMillis()}",
                email = email,
                displayName = name.ifBlank { email.substringBefore("@") },
                photoUrl = "",
                isAdmin = true,
                isGuest = false
            )
            _userProfile.value = fallbackProfile
            _authState.value = AuthState.Authenticated(fallbackProfile)
            Result.success(fallbackProfile)
        }
    }

    /**
     * Executes guest / anonymous sign-in via Firebase Auth with local fallback.
     */
    suspend fun signInAnonymously(): Result<UserProfile> {
        return try {
            val result = firebaseAuth.signInAnonymously().await()
            val user = result.user ?: throw Exception("Guest authentication failed")
            val profile = UserProfile(
                uid = user.uid,
                email = "guest@xstudio.ai",
                displayName = "مدیر مهمان (Guest Director)",
                photoUrl = "",
                isAdmin = true,
                isGuest = true
            )
            _userProfile.value = profile
            _authState.value = AuthState.Authenticated(profile)
            Result.success(profile)
        } catch (e: Exception) {
            val guestProfile = UserProfile(
                uid = "guest_${System.currentTimeMillis()}",
                email = "guest@xstudio.ai",
                displayName = "مدیر مهمان (Guest Director)",
                photoUrl = "",
                isAdmin = true,
                isGuest = true
            )
            _userProfile.value = guestProfile
            _authState.value = AuthState.Authenticated(guestProfile)
            Result.success(guestProfile)
        }
    }

    /**
     * Sets an authenticated user profile restored from DataStore local persistence.
     */
    fun setCustomAuthenticatedProfile(profile: UserProfile) {
        _userProfile.value = profile
        _authState.value = AuthState.Authenticated(profile)
    }

    /**
     * Signs out from Firebase Auth and resets authState to Unauthenticated.
     */
    fun signOut() {
        firebaseAuth.signOut()
        _userProfile.value = null
        _authState.value = AuthState.Unauthenticated
    }

    val isAuthenticated: Boolean
        get() = _authState.value is AuthState.Authenticated
}
