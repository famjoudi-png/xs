package com.example.remixstudio.data.auth

/**
 * AuthDiagnosticEventType
 *
 * Categorization of authentication and credential manager events for diagnostic tracing.
 */
enum class AuthDiagnosticEventType(val labelEn: String, val labelFa: String) {
    AUTH_STATE_CHANGED("Firebase Auth State Changed", "تغییر وضعیت نشست فایرباس"),
    ID_TOKEN_REFRESHED("ID Token Refreshed", "بروزرسانی توکن شناسه"),
    CREDENTIAL_MANAGER_REQUEST("Credential Manager Request", "درخواست کریدنشال منیجر گوگل"),
    CREDENTIAL_MANAGER_SUCCESS("Credential Manager Success", "موفقیت در دریافت کریدنشال گوگل"),
    CREDENTIAL_MANAGER_EXCEPTION("Credential Manager Exception", "خطای کریدنشال منیجر گوگل"),
    GOOGLE_SIGN_IN_START("Google Sign-In Initiated", "شروع فرآیند ورود با گوگل"),
    GOOGLE_SIGN_IN_SUCCESS("Google Sign-In Success", "ورود موفق با گوگل"),
    GOOGLE_SIGN_IN_FAILURE("Google Sign-In Failure", "عدم موفقیت ورود با گوگل"),
    EMAIL_SIGN_IN_ATTEMPT("Email Sign-In Attempt", "تلاش برای ورود با ایمیل"),
    EMAIL_SIGN_IN_SUCCESS("Email Sign-In Success", "ورود موفق با ایمیل"),
    EMAIL_SIGN_IN_FAILURE("Email Sign-In Failure", "خطای ورود با ایمیل"),
    SIGN_OUT_EVENT("Sign Out Executed", "خروج از حساب کاربری"),
    PLAY_SERVICES_DIAGNOSTIC("Google Play Services Diagnostic", "بررسی سرویس‌های گوگل‌پلی")
}

/**
 * AuthDiagnosticEntry
 *
 * Immutable diagnostic record detailing an authentication lifecycle event,
 * including raw exception classes, stack traces, and actionable remediation steps.
 */
data class AuthDiagnosticEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: AuthDiagnosticEventType,
    val messageEn: String,
    val messageFa: String,
    val details: Map<String, String> = emptyMap(),
    val exceptionClass: String? = null,
    val exceptionMessage: String? = null,
    val suggestedRemedyEn: String = "",
    val suggestedRemedyFa: String = ""
) {
    fun toFormattedLog(): String {
        val timeStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.US).format(java.util.Date(timestamp))
        val detailsStr = if (details.isNotEmpty()) details.entries.joinToString(", ") { "${it.key}=${it.value}" } else "none"
        val errorStr = if (exceptionClass != null) "\n   [Error]: $exceptionClass: $exceptionMessage" else ""
        val remedyStr = if (suggestedRemedyEn.isNotBlank()) "\n   [Remedy]: $suggestedRemedyEn" else ""
        return "[$timeStr] [${eventType.name}] $messageEn (Details: $detailsStr)$errorStr$remedyStr"
    }
}
