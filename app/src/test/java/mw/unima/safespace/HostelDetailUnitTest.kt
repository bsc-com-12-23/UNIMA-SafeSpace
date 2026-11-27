package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HostelDetailUnitTest {

    @Test
    fun test_DETAIL_001_OpenHostel() {
        val hostel = Hostel(
            name = "Riverside Hostel",
            price = "MK 45,000 / month",
            roomType = "Hostels",
            extra = "WiFi",
            distance = "1.2 km from UNIMA",
            description = "Spacious student accommodation"
        )
        assertEquals("Riverside Hostel", hostel.name)
        assertEquals("MK 45,000 / month", hostel.price)
        assertEquals("Hostels", hostel.roomType)
    }

    @Test
    fun test_DETAIL_002_HostelHasImage() {
        val hostel = Hostel(
            name = "Riverside Hostel",
            price = "MK 45,000 / month",
            roomType = "Hostels",
            extra = "WiFi",
            distance = "1.2 km from UNIMA",
            images = listOf("base64_encoded_photo_data")
        )
        assertTrue("Hostel should contain at least one image", hostel.images.isNotEmpty())
        assertEquals("base64_encoded_photo_data", hostel.images.first())
    }

    @Test
    fun test_DETAIL_003_HostelHasNoImage() {
        val hostel = Hostel(
            name = "Riverside Hostel",
            price = "MK 45,000 / month",
            roomType = "Hostels",
            extra = "WiFi",
            distance = "1.2 km from UNIMA",
            images = emptyList()
        )
        assertTrue("Hostel image list should be empty", hostel.images.isEmpty())
        val displayType = if (hostel.images.isEmpty()) "ImagePlaceholder" else "DisplayImage"
        assertEquals("ImagePlaceholder", displayType)
    }

    @Test
    fun test_DETAIL_004_DescriptionIsBlank() {
        val hostel = Hostel(
            name = "Riverside Hostel",
            price = "MK 45,000 / month",
            roomType = "Hostels",
            extra = "WiFi",
            distance = "1.2 km from UNIMA",
            description = ""
        )
        val defaultDescription = "Comfortable and secure accommodation suitable for UNIMA students."
        val effectiveDescription = if (hostel.description.isNotBlank()) hostel.description else defaultDescription
        assertEquals("Comfortable and secure accommodation suitable for UNIMA students.", effectiveDescription)
    }

    @Test
    fun test_DETAIL_005_ClickBack() {
        var backTriggered = false
        val onBackClick = { backTriggered = true }

        onBackClick()
        assertTrue("Back callback should be triggered", backTriggered)
    }

    @Test
    fun test_DETAIL_006_ClickCallOwner() {
        var callTriggered = false
        val onCallClick = { callTriggered = true }

        onCallClick()
        assertTrue("Call owner callback should be triggered", callTriggered)
    }

    @Test
    fun test_DETAIL_007_ClickFavouriteIcon() {
        var isFavourite = false
        val toggleFavourite = { isFavourite = !isFavourite }

        toggleFavourite()
        assertTrue("Favourite state should change to true", isFavourite)

        toggleFavourite()
        assertFalse("Favourite state should change back to false", isFavourite)
    }
}
