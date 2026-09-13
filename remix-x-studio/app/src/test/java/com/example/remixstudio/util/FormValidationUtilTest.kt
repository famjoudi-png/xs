package com.example.remixstudio.util

import org.junit.Assert.*
import org.junit.Test

/**
 * FormValidationUtilTest
 *
 * Unit test suite validating form input validation logic for project titles,
 * collection slugs, email addresses, and security passkeys.
 */
class FormValidationUtilTest {

    @Test
    fun `validateProjectTitle accepts valid titles`() {
        val result = FormValidationUtil.validateProjectTitle("X Studio Campaign 2026")
        assertTrue(result.isValid)
        assertNull(result.errorMessageEn)
    }

    @Test
    fun `validateProjectTitle rejects short titles`() {
        val result = FormValidationUtil.validateProjectTitle("X")
        assertFalse(result.isValid)
        assertNotNull(result.errorMessageEn)
        assertNotNull(result.errorMessageFa)
    }

    @Test
    fun `validateCollectionSlug accepts valid slug format`() {
        val result = FormValidationUtil.validateCollectionSlug("tech_reports_2026")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateCollectionSlug rejects invalid characters`() {
        val result = FormValidationUtil.validateCollectionSlug("Invalid Slug Name!")
        assertFalse(result.isValid)
        assertNotNull(result.errorMessageEn)
    }

    @Test
    fun `validateEmail validates standard email format`() {
        assertTrue(FormValidationUtil.validateEmail("user@xstudio.io").isValid)
        assertFalse(FormValidationUtil.validateEmail("invalid-email").isValid)
    }

    @Test
    fun `validatePasskey validates security passkey length`() {
        assertTrue(FormValidationUtil.validatePasskey("XSTUDIO2026").isValid)
        assertFalse(FormValidationUtil.validatePasskey("123").isValid)
    }
}
