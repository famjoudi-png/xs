package com.example.remixstudio.util

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * CredentialManagerAuthHelper
 *
 * Provides Google Credential Manager API integration for Remix X Studio.
 * Enables zero-friction, modern Google Sign-In with ID Token generation
 * and Firebase Auth integration.
 */
object CredentialManagerAuthHelper {

    // Default Web Client ID placeholder for Remix X Studio Firebase Integration
    const val DEFAULT_WEB_CLIENT_ID = "108429623160-xstudio-default-client.apps.googleusercontent.com"

    suspend fun getGoogleIdToken(
        context: Context,
        webClientId: String = DEFAULT_WEB_CLIENT_ID,
        filterByAuthorizedAccounts: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                XLogger.i("Google Credential Manager retrieved ID token for: ${googleIdTokenCredential.id}")
                Result.success(googleIdTokenCredential.idToken)
            } else {
                Result.failure(Exception("Unsupported credential type: ${credential.type}"))
            }
        } catch (e: GetCredentialCancellationException) {
            XLogger.i("Google Credential Manager prompt cancelled by user")
            Result.failure(Exception("User cancelled Google Sign-In"))
        } catch (e: NoCredentialException) {
            XLogger.w("No Google credentials available on device: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            XLogger.e("Credential Manager error: ${e.message}")
            Result.failure(e)
        }
    }
}
