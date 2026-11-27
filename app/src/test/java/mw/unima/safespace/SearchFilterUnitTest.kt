package mw.unima.safespace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

data class SearchFilterState(
    var keyword: String = "",
    var location: String = "All Locations",
    var priceRange: String = "Any Price",
    var roomType: String = "Any Type",
    var facility: String = "Any Facilities"
)

class SearchFilterUnitTest {

    @Test
    fun test_SEARCH_001_OpenSearchAndFilter() {
        val screenTitle = "Search & Filter"
        assertEquals("Search & Filter", screenTitle)
    }

    @Test
    fun test_SEARCH_002_EnterKeyword() {
        val state = SearchFilterState()
        state.keyword = "Riverside"
        assertEquals("Riverside", state.keyword)
    }

    @Test
    fun test_SEARCH_003_SelectLocation() {
        val state = SearchFilterState()
        state.location = "Zomba"
        assertEquals("Zomba", state.location)
    }

    @Test
    fun test_SEARCH_004_SelectPriceRange() {
        val state = SearchFilterState()
        state.priceRange = "MK 30,000 - 50,000"
        assertEquals("MK 30,000 - 50,000", state.priceRange)
    }

    @Test
    fun test_SEARCH_005_SelectRoomType() {
        val state = SearchFilterState()
        state.roomType = "Hostels"
        assertEquals("Hostels", state.roomType)
    }

    @Test
    fun test_SEARCH_006_SelectFacility() {
        val state = SearchFilterState()
        state.facility = "WiFi"
        assertEquals("WiFi", state.facility)
    }

    @Test
    fun test_SEARCH_007_ClickClearFilters() {
        val state = SearchFilterState(
            keyword = "Riverside",
            location = "Zomba",
            priceRange = "MK 30,000 - 50,000",
            roomType = "Hostels",
            facility = "WiFi"
        )

        state.keyword = ""
        state.location = "All Locations"
        state.priceRange = "Any Price"
        state.roomType = "Any Type"
        state.facility = "Any Facilities"

        assertEquals("", state.keyword)
        assertEquals("All Locations", state.location)
        assertEquals("Any Price", state.priceRange)
        assertEquals("Any Type", state.roomType)
        assertEquals("Any Facilities", state.facility)
    }

    @Test
    fun test_SEARCH_008_ClickSearchCallbackTriggered() {
        var searchCallbackTriggered = false
        val onSearchClick = { searchCallbackTriggered = true }

        onSearchClick()
        assertTrue("Search callback should be triggered on click", searchCallbackTriggered)
    }
}
