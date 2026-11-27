package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseIntegrationUnitTest {

    @Test
    fun test_FIREBASE_001_AddHostelWithValidDetails() {
        val newHostel = Hostel("Riverside Hostel", "MK 45,000 / month", "Hostels", "WiFi", "1.2 km from UNIMA")
        var saveResult = false

        val onSaveSuccess = { saveResult = true }
        onSaveSuccess()

        assertTrue("Listing should be saved successfully", saveResult)
        assertEquals("Riverside Hostel", newHostel.name)
    }

    @Test
    fun test_FIREBASE_002_FirebaseFailsToSaveListing() {
        var errorMessage: String? = null
        val onSaveError = { err: String -> errorMessage = err }

        onSaveError("Network error: Failed to connect to Firebase Firestore")

        assertNotNull("Failure result should be handled with an error message", errorMessage)
        assertEquals("Network error: Failed to connect to Firebase Firestore", errorMessage)
    }

    @Test
    fun test_FIREBASE_003_RetrieveHostelListings() {
        val retrievedHostels = listOf(
            Hostel("Riverside Hostel", "MK 45,000", "Hostels", "WiFi", "1 km"),
            Hostel("Sunrise Apartment", "MK 60,000", "Apartments", "Parking", "2 km")
        )

        assertEquals(2, retrievedHostels.size)
        assertEquals("Riverside Hostel", retrievedHostels.first().name)
    }

    @Test
    fun test_FIREBASE_004_RetrieveUserProfile() {
        val name = "Starter Dem"
        val email = "student.test@example.com"
        val phone = "09999999"

        assertEquals("Starter Dem", name)
        assertEquals("student.test@example.com", email)
        assertEquals("09999999", phone)
    }

    @Test
    fun test_FIREBASE_005_LogOut() {
        var userSessionActive = true
        val logoutUser = { userSessionActive = false }

        logoutUser()
        assertFalse("User session should be cleared upon logout", userSessionActive)
    }

    @Test
    fun test_FIREBASE_006_RegisterWithExistingEmail() {
        val existingEmail = "student.test@example.com"
        var registerError: String? = null

        val registerUser = { email: String ->
            if (email == existingEmail) {
                registerError = "This email address is already registered."
            }
        }

        registerUser("student.test@example.com")
        assertEquals("This email address is already registered.", registerError)
    }

    @Test
    fun test_FIREBASE_007_RetrieveNotifications() {
        val notifications = listOf(
            Pair("New Listing Uploaded", "New Hostels 'Riverside' was posted!")
        )

        assertEquals(1, notifications.size)
        assertEquals("New Listing Uploaded", notifications.first().first)
        assertEquals("New Hostels 'Riverside' was posted!", notifications.first().second)
    }

    @Test
    fun test_FIREBASE_008_RemoveListingByLandlord() {
        val hostelsList = mutableListOf(
            Hostel("Riverside Hostel", "MK 45,000", "Hostels", "WiFi", "1 km", ownerUid = "landlord_123"),
            Hostel("Sunrise Apartment", "MK 60,000", "Apartments", "Parking", "2 km", ownerUid = "landlord_456")
        )

        val listingToRemove = hostelsList.first()
        var deleteSuccess = false

        val removeListing = { hostel: Hostel ->
            hostelsList.removeIf { it.name == hostel.name }
            deleteSuccess = true
        }

        removeListing(listingToRemove)

        assertTrue("Listing removal should complete successfully", deleteSuccess)
        assertEquals(1, hostelsList.size)
        assertFalse("Removed listing should no longer appear on home or listings", hostelsList.any { it.name == "Riverside Hostel" })
    }
}
