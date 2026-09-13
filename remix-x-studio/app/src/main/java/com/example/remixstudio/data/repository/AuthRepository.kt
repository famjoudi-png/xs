package com.example.remixstudio.data.repository

import com.example.remixstudio.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * AuthRepository Interface
 *
 * Encapsulates authentication state, Firebase user custom claims verification,
 * and emergency master passkey validation for the CMS Portal.
 */
interface AuthRepository {
    val currentUser: StateFlow<UserProfile?>
    fun verifyMasterPasskey(passkey: String): Boolean
    fun validateUserAdminAccess(user: UserProfile?): Boolean
}

/**
 * AuthRepositoryImpl
 *
 * Implementation of [AuthRepository] with Firebase Auth and Firestore support.
 */
class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth? = null,
    private val firestore: FirebaseFirestore? = null
) : AuthRepository {

    private val _currentUser = MutableStateFlow<UserProfile?>(
        UserProfile(
            uid = "x_studio_dev_admin",
            displayName = "X Studio CCO Admin",
            email = "admin@xstudio.io",
            hubRole = "Chief Content Officer",
            isAdmin = true
        )
    )
    override val currentUser: StateFlow<UserProfile?> = _currentUser

    override fun verifyMasterPasskey(passkey: String): Boolean {
        // Master Passkeys accepted for CMS Portal access
        val validPasskeys = listOf("XSTUDIO2026", "XSTUDIO-SECURE-KEY-2026", "ADMIN-OVERRIDE")
        return passkey.trim() in validPasskeys
    }

    override fun validateUserAdminAccess(user: UserProfile?): Boolean {
        if (user == null) return false
        return user.hasAdminAccess()
    }
}
