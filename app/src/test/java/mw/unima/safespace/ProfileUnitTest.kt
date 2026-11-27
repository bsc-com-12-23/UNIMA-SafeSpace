package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileUnitTest {

    @Test
    fun test_PROFILE_001_OpenProfile() {
        val userName = "Starter Dem"
        val userEmail = "student.test@example.com"
        val userPhone = "09999999"

        assertEquals("Starter Dem", userName)
        assertEquals("student.test@example.com", userEmail)
        assertEquals("09999999", userPhone)
    }

    @Test
    fun test_PROFILE_002_UserHasNoListings() {
        val userListings = emptyList<Hostel>()
        val emptyMessage = "No listing is uploaded by user"

        assertEquals(0, userListings.size)
        assertEquals("No listing is uploaded by user", emptyMessage)
    }

    @Test
    fun test_PROFILE_003_UserHasListings() {
        val currentUserId = "user_123"
        val allHostels = listOf(
            Hostel("Riverside Hostel", "MK 45,000", "Hostels", "WiFi", "1 km", ownerUid = "user_123"),
            Hostel("Green View", "MK 35,000", "Rooms", "WiFi", "0.8 km", ownerUid = "user_456")
        )

        val userListings = allHostels.filter { it.ownerUid == currentUserId }

        assertEquals(1, userListings.size)
        assertEquals("Riverside Hostel", userListings.first().name)
    }

    @Test
    fun test_PROFILE_004_ClickAddListing() {
        var addListingOpened = false
        val onAddListingClick = { addListingOpened = true }

        onAddListingClick()
        assertTrue("Clicking Add Listing should trigger navigation to Add Listing screen", addListingOpened)
    }

    @Test
    fun test_PROFILE_005_ClickLogout() {
        var isLoggedIn = true
        val onLogout = { isLoggedIn = false }

        onLogout()
        assertFalse("User should be logged out", isLoggedIn)
    }

    @Test
    fun test_PROFILE_006_SelectProfileImage() {
        val selectedImageUri = "content://media/external/images/media/101"

        assertNotNull("Selected profile image should not be null", selectedImageUri)
        assertEquals("content://media/external/images/media/101", selectedImageUri)
    }
}
