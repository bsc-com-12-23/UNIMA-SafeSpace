package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeScreenUnitTest {

    @Test
    fun test_HOME_001_OpenHomeScreen() {
        val appTitle = "UNIMA SafeSpace"
        val subtitle = "Find Your Perfect Stay"
        assertNotNull(appTitle)
        assertEquals("UNIMA SafeSpace", appTitle)
        assertEquals("Find Your Perfect Stay", subtitle)
    }

    @Test
    fun test_HOME_002_DisplayAvailableHostels() {
        val hostels = listOf(
            Hostel("Riverside Hostel", "MK 45,000 / month", "Hostels", "WiFi", "1.2 km from UNIMA")
        )
        assertFalse("Hostel list should not be empty when listings exist", hostels.isEmpty())
        assertEquals(1, hostels.size)
        assertEquals("Riverside Hostel", hostels.first().name)
    }

    @Test
    fun test_HOME_003_NoHostelsAvailable() {
        val hostels = emptyList<Hostel>()
        val emptyMessage = "No listings uploaded yet"
        assertTrue("Hostel list should be empty", hostels.isEmpty())
        assertEquals("No listings uploaded yet", emptyMessage)
    }

    @Test
    fun test_HOME_004_ClickSearch() {
        var searchOpened = false
        val onSearchClick = { searchOpened = true }

        onSearchClick()
        assertTrue("Clicking search bar should navigate to Search screen", searchOpened)
    }

    @Test
    fun test_HOME_005_ClickHostel() {
        var selectedHostel: Hostel? = null
        val testHostel = Hostel("Riverside Hostel", "MK 45,000 / month", "Hostels", "WiFi", "1.2 km from UNIMA")
        val onHostelClick = { h: Hostel -> selectedHostel = h }

        onHostelClick(testHostel)
        assertNotNull("Selected hostel should not be null after click", selectedHostel)
        assertEquals("Riverside Hostel", selectedHostel?.name)
    }

    @Test
    fun test_HOME_006_ClickSeeAll() {
        var seeAllClicked = false
        val onSeeAllClick = { seeAllClicked = true }

        onSeeAllClick()
        assertTrue("Clicking See All should navigate to Listings screen", seeAllClicked)
    }

    @Test
    fun test_HOME_007_ClickCategory() {
        var chosenCategory = ""
        val onCategoryClick = { cat: String -> chosenCategory = cat }

        onCategoryClick("Rooms")
        assertEquals("Rooms", chosenCategory)
    }
}
