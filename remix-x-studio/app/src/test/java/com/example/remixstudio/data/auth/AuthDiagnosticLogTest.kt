package com.example.remixstudio.data.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * AuthDiagnosticLogTest
 *
 * Tests the format, event types, and exception diagnostics of the Auth diagnostic log subsystem.
 */
class AuthDiagnosticLogTest {

    @Test
    fun `AuthDiagnosticEntry formats log entry cleanly with details and remedy`() {
        val entry = AuthDiagnosticEntry(
            eventType = AuthDiagnosticEventType.CREDENTIAL_MANAGER_EXCEPTION,
            messageEn = "Credential Manager failed: NoCredentialException",
            messageFa = "خطای عدم وجود اعتبار حساب گوگل",
            details = mapOf("exceptionClass" to "androidx.credentials.exceptions.NoCredentialException"),
            exceptionClass = "NoCredentialException",
            exceptionMessage = "No credentials available on device",
            suggestedRemedyEn = "Register SHA-1 fingerprint in Firebase Console.",
            suggestedRemedyFa = "اثر انگشت SHA-1 را در کنسول فایرباس ثبت کنید."
        )

        val logOutput = entry.toFormattedLog()
        assertTrue(logOutput.contains("[CREDENTIAL_MANAGER_EXCEPTION]"))
        assertTrue(logOutput.contains("NoCredentialException"))
        assertTrue(logOutput.contains("[Remedy]: Register SHA-1"))
        assertNotNull(entry.id)
    }

    @Test
    fun `AuthDiagnosticEventType contains all expected lifecycle triggers`() {
        val types = AuthDiagnosticEventType.values()
        assertTrue(types.contains(AuthDiagnosticEventType.AUTH_STATE_CHANGED))
        assertTrue(types.contains(AuthDiagnosticEventType.CREDENTIAL_MANAGER_EXCEPTION))
        assertTrue(types.contains(AuthDiagnosticEventType.GOOGLE_SIGN_IN_START))
        assertTrue(types.contains(AuthDiagnosticEventType.GOOGLE_SIGN_IN_SUCCESS))
        assertTrue(types.contains(AuthDiagnosticEventType.GOOGLE_SIGN_IN_FAILURE))
    }
}
