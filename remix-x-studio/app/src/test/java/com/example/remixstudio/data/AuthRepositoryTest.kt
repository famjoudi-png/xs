package com.example.remixstudio.data

import com.example.remixstudio.data.model.UserProfile
import org.junit.Assert.*
import org.junit.Test

/**
 * AuthRepositoryTest
 *
 * Unit tests validating user profile models and credential parsing.
 */
class AuthRepositoryTest {

    @Test
    fun `userProfile creation and defaults`() {
        val user = UserProfile(
            uid = "u1",
            displayName = "Admin User",
            email = "admin@xstudio.io",
            hubRole = "X Architectury",
            isGuest = false
        )

        assertEquals("u1", user.uid)
        assertEquals("Admin User", user.displayName)
        assertFalse(user.isGuest)
        assertEquals("X Architectury", user.hubRole)
    }

    @Test
    fun `guest profile is guest`() {
        val guest = UserProfile(
            uid = "guest_1",
            displayName = "Guest User",
            email = "guest@xstudio.io",
            isGuest = true
        )

        assertTrue(guest.isGuest)
    }
}
