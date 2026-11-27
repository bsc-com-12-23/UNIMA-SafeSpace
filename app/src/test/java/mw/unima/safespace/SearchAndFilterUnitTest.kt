package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchAndFilterUnitTest {

    private val testListings = listOf(
        Hostel("Zomba Single Room", "MWK 80,000/month", "Rooms", "Water and electricity", "Zomba"),
        Hostel("Blantyre Flat", "MWK 150,000/month", "Apartments", "Parking", "Blantyre"),
        Hostel("Lilongwe Lodge", "MWK 40,000/month", "Hostels", "WiFi", "Lilongwe")
    )

    @Test
    fun test_SEARCH_FILTER_001_SearchingAndFilteringListings() {
        val searchLocation = "Zomba"
        val searchType = "Rooms"
        val searchFacility = "Water"

        val searchResults = testListings.filter { hostel ->
            hostel.distance.contains(searchLocation, ignoreCase = true) &&
                    hostel.roomType.equals(searchType, ignoreCase = true) &&
                    hostel.extra.contains(searchFacility, ignoreCase = true)
        }

        assertEquals(1, searchResults.size)
        assertEquals("Zomba Single Room", searchResults.first().name)
        assertEquals("Rooms", searchResults.first().roomType)
    }

    @Test
    fun test_SEARCH_FILTER_002_SearchingWithNoMatchingResults() {
        val nonExistentLocation = "Test Location With No Listings"

        val searchResults = testListings.filter { hostel ->
            hostel.distance.contains(nonExistentLocation, ignoreCase = true)
        }

        assertTrue("Search results should be empty for non-existent criteria", searchResults.isEmpty())
    }
}
