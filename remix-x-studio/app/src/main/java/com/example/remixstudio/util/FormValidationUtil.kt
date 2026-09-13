package com.example.remixstudio.util

/**
 * ValidationResult
 *
 * Represents the outcome of a form field validation check with localized error messaging.
 */
data class ValidationResult(
    val isValid: Boolean,
    val errorMessageEn: String? = null,
    val errorMessageFa: String? = null
)

/**
 * FormValidationUtil
 *
 * Standardized form validation utility class for X Studio UI entry forms,
 * including project titles, collection slugs, email addresses, security passkeys, and user roles.
 */
object FormValidationUtil {

    fun validateProjectTitle(title: String): ValidationResult {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(
                isValid = false,
                errorMessageEn = "Project title cannot be empty",
                errorMessageFa = "عنوان پروژه نمی‌تواند خالی باشد"
            )
            trimmed.length < 3 -> ValidationResult(
                isValid = false,
                errorMessageEn = "Project title must be at least 3 characters",
                errorMessageFa = "عنوان پروژه باید حداقل ۳ کاراکتر باشد"
            )
            trimmed.length > 80 -> ValidationResult(
                isValid = false,
                errorMessageEn = "Project title cannot exceed 80 characters",
                errorMessageFa = "عنوان پروژه نمی‌تواند بیشتر از ۸۰ کاراکتر باشد"
            )
            else -> ValidationResult(isValid = true)
        }
    }

    fun validateCollectionSlug(slug: String): ValidationResult {
        val trimmed = slug.trim()
        val slugRegex = Regex("^[a-z0-9_]+$")
        return when {
            trimmed.isEmpty() -> ValidationResult(
                isValid = false,
                errorMessageEn = "Collection slug is required",
                errorMessageFa = "شناسه کالکشن الزامی است"
            )
            !trimmed.matches(slugRegex) -> ValidationResult(
                isValid = false,
                errorMessageEn = "Slug must contain only lowercase letters, numbers, and underscores (e.g. tech_reports)",
                errorMessageFa = "شناسه فقط باید شامل حروف کوچک انگلیسی، اعداد و خط زیر باشد"
            )
            else -> ValidationResult(isValid = true)
        }
    }

    fun validateEmail(email: String): ValidationResult {
        val trimmed = email.trim()
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
        return when {
            trimmed.isEmpty() -> ValidationResult(
                isValid = false,
                errorMessageEn = "Email address is required",
                errorMessageFa = "آدرس ایمیل الزامی است"
            )
            !trimmed.matches(emailRegex) -> ValidationResult(
                isValid = false,
                errorMessageEn = "Please enter a valid email address (e.g. user@xstudio.io)",
                errorMessageFa = "لطفاً یک آدرس ایمیل معتبر وارد کنید"
            )
            else -> ValidationResult(isValid = true)
        }
    }

    fun validatePasskey(passkey: String): ValidationResult {
        val trimmed = passkey.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(
                isValid = false,
                errorMessageEn = "Security passkey is required",
                errorMessageFa = "رمز عبور امنیتی الزامی است"
            )
            trimmed.length < 6 -> ValidationResult(
                isValid = false,
                errorMessageEn = "Security passkey must be at least 6 characters",
                errorMessageFa = "رمز عبور باید حداقل ۶ کاراکتر باشد"
            )
            else -> ValidationResult(isValid = true)
        }
    }
}
