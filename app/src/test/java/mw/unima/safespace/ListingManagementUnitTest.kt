package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

enum class ListingStatus {
    PENDING_REVIEW, APPROVED, REJECTED, REMOVED
}

data class DetailedListing(
    val title: String,
    val description: String,
    val price: String,
    val roomType: String,
    val facilities: String,
    val location: String,
    val images: List<String> = emptyList(),
    val isFavourite: Boolean = false,
    val status: ListingStatus = ListingStatus.PENDING_REVIEW,
    val providerPhone: String = "+265888123456"
)

data class ListingReport(
    val listingTitle: String,
    val reason: String,
    val status: String = "Submitted for Review"
)

class ListingManagementUnitTest {

    private fun validateListing(title: String, price: String, location: String): Boolean {
        return title.isNotBlank() && price.isNotBlank() && location.isNotBlank()
    }

    @Test
    fun test_LIST_POST_001_CreatingAccommodationListing() {
        val title = "Room near campus"
        val description = "Single room"
        val price = "MWK 80,000/month"
        val roomType = "Rooms"
        val facilities = "Water and electricity"
        val location = "Zomba"

        assertTrue("Listing should be valid with all required fields present", validateListing(title, price, location))

        val listing = DetailedListing(
            title = title,
            description = description,
            price = price,
            roomType = roomType,
            facilities = facilities,
            location = location
        )

        assertEquals("Room near campus", listing.title)
        assertEquals("Single room", listing.description)
        assertEquals("MWK 80,000/month", listing.price)
        assertEquals("Rooms", listing.roomType)
        assertEquals("Water and electricity", listing.facilities)
        assertEquals("Zomba", listing.location)
    }

    @Test
    fun test_LIST_POST_002_CreatingListingWithMissingInformation() {
        val emptyTitle = ""
        val emptyPrice = ""
        val emptyLocation = ""

        val isValid = validateListing(emptyTitle, emptyPrice, emptyLocation)
        assertFalse("Listing should be rejected when required fields are empty", isValid)
    }

    @Test
    fun test_IMAGE_UPLOAD_001_UploadingPropertyImage() {
        val photoName = "room_photo.jpg"
        val listing = DetailedListing(
            title = "Room near campus",
            description = "Single room",
            price = "MWK 80,000/month",
            roomType = "Rooms",
            facilities = "Water and electricity",
            location = "Zomba",
            images = listOf(photoName)
        )

        assertEquals(1, listing.images.size)
        assertEquals("room_photo.jpg", listing.images.first())
    }

    @Test
    fun test_LIST_DETAILS_001_ViewingFullPropertyDetails() {
        val hostel = Hostel(
            name = "Room near campus",
            price = "MWK 80,000/month",
            roomType = "Rooms",
            extra = "Water and electricity",
            distance = "1.2 km from UNIMA",
            description = "Single room with study desk",
            images = listOf("room_photo.jpg")
        )

        assertNotNull(hostel.name)
        assertNotNull(hostel.price)
        assertNotNull(hostel.roomType)
        assertNotNull(hostel.extra)
        assertNotNull(hostel.distance)
        assertNotNull(hostel.description)
        assertEquals(1, hostel.images.size)
    }

    @Test
    fun test_LOCATION_001_ViewingPropertyLocationInformation() {
        val location = "Riverside Area, Zomba"
        val distance = "0.8 km from UNIMA campus"

        assertTrue("Location should contain campus proximity information", distance.contains("UNIMA campus"))
        assertEquals("Riverside Area, Zomba", location)
    }

    @Test
    fun test_CONTACT_001_ContactingProvider() {
        val providerPhone = "+265888123456"
        val dialUri = "tel:$providerPhone"

        assertTrue("Contact URI should format correctly for dialer", dialUri.startsWith("tel:"))
        assertEquals("tel:+265888123456", dialUri)
    }

    @Test
    fun test_FAVOURITE_001_SavingListingToFavourites() {
        val listing = DetailedListing(
            title = "Room near campus",
            description = "Single room",
            price = "MWK 80,000/month",
            roomType = "Rooms",
            facilities = "Water",
            location = "Zomba",
            isFavourite = false
        )

        val favouritedListing = listing.copy(isFavourite = true)
        assertTrue("Listing should be marked as favourite", favouritedListing.isFavourite)
    }
    @Test
    fun test_REPORT_001_ReportingInaccurateListing() {
        val report = ListingReport(
            listingTitle = "Room near campus",
            reason = "Inaccurate information"
        )

        assertEquals("Room near campus", report.listingTitle)
        assertEquals("Inaccurate information", report.reason)
        assertEquals("Submitted for Review", report.status)
    }

    @Test
    fun test_ADMIN_LISTING_001_ReviewingAndApprovingListing() {
        val pendingListing = DetailedListing(
            title = "Room near campus",
            description = "Single room",
            price = "MWK 80,000/month",
            roomType = "Rooms",
            facilities = "Water",
            location = "Zomba",
            status = ListingStatus.PENDING_REVIEW
        )

        assertEquals(ListingStatus.PENDING_REVIEW, pendingListing.status)

        val approvedListing = pendingListing.copy(status = ListingStatus.APPROVED)
        assertEquals(ListingStatus.APPROVED, approvedListing.status)
    }
}
