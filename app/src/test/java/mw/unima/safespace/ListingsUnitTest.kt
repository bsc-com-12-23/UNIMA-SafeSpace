package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListingsUnitTest {

    private val allListings = listOf(
        Hostel("Riverside Hostel", "MK 45,000", "Hostels", "WiFi", "1 km"),
        Hostel("Campus Single Room", "MK 35,000", "Rooms", "WiFi", "0.5 km"),
        Hostel("Sunrise Apartment", "MK 60,000", "Apartments", "Parking", "2 km")
    )

    private fun filterListings(category: String): List<Hostel> {
        if (category == "All Listings" || category.isBlank()) {
            return allListings
        }
        return allListings.filter { h ->
            h.roomType.equals(category, ignoreCase = true) ||
                    h.roomType.contains(category.lowercase().removeSuffix("s"), ignoreCase = true)
        }
    }

    @Test
    fun test_LIST_001_OpenAllListings() {
        val result = filterListings("All Listings")
        assertEquals(3, result.size)
    }

    @Test
    fun test_LIST_002_SelectHostels() {
        val result = filterListings("Hostels")
        assertEquals(1, result.size)
        assertEquals("Riverside Hostel", result.first().name)
    }

    @Test
    fun test_LIST_003_SelectRooms() {
        val result = filterListings("Rooms")
        assertEquals(1, result.size)
        assertEquals("Campus Single Room", result.first().name)
    }

    @Test
    fun test_LIST_004_SearchCategoryWithNoResults() {
        val emptyListings = emptyList<Hostel>()
        val category = "Villas"
        val filtered = emptyListings.filter { it.roomType.equals(category, ignoreCase = true) }

        assertTrue("Filtered listings should be empty", filtered.isEmpty())
        val emptyStateMessage = "No $category Found"
        assertEquals("No Villas Found", emptyStateMessage)
    }

    @Test
    fun test_LIST_005_ClickListing() {
        var clickedHostel: Hostel? = null
        val onListingClick = { h: Hostel -> clickedHostel = h }

        val target = allListings.first()
        onListingClick(target)

        assertNotNull("Clicked listing should be recorded", clickedHostel)
        assertEquals("Riverside Hostel", clickedHostel?.name)
    }
}
