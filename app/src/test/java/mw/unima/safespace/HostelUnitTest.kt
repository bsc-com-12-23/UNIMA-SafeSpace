package mw.unima.safespace

import mw.unima.safespace.ui.components.Hostel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HostelUnitTest {

    @Test
    fun testHostelCreationAndDefaultValues() {
        val hostel = Hostel(
            name = "Riverside Hostel",
            price = "MK 45,000 / month",
            roomType = "Hostels",
            extra = "WiFi",
            distance = "1.2 km from UNIMA"
        )

        assertEquals("Riverside Hostel", hostel.name)
        assertEquals("MK 45,000 / month", hostel.price)
        assertEquals("Hostels", hostel.roomType)
        assertEquals("WiFi", hostel.extra)
        assertEquals("1.2 km from UNIMA", hostel.distance)
        assertEquals("", hostel.description)
        assertTrue(hostel.images.isEmpty())
        assertEquals("", hostel.ownerUid)
    }

    @Test
    fun testHostelWithCustomImagesAndOwner() {
        val images = listOf("base64_image_1", "base64_image_2")
        val hostel = Hostel(
            name = "Green View Lodge",
            price = "MK 35,000 / month",
            roomType = "Rooms",
            extra = "Parking",
            distance = "0.8 km from UNIMA",
            description = "Quiet single room near campus",
            images = images,
            ownerUid = "user_12345"
        )

        assertEquals("Quiet single room near campus", hostel.description)
        assertEquals(2, hostel.images.size)
        assertEquals("user_12345", hostel.ownerUid)
    }

    @Test
    fun testHostelFilteringByCategory() {
        val list = listOf(
            Hostel("Hostel A", "MK 40,000", "Hostels", "WiFi", "1 km"),
            Hostel("Room B", "MK 30,000", "Rooms", "WiFi", "0.5 km"),
            Hostel("Apartment C", "MK 60,000", "Apartments", "Parking", "2 km")
        )

        val hostelsOnly = list.filter { it.roomType.equals("Hostels", ignoreCase = true) }
        val roomsOnly = list.filter { it.roomType.equals("Rooms", ignoreCase = true) }
        val apartmentsOnly = list.filter { it.roomType.equals("Apartments", ignoreCase = true) }

        assertEquals(1, hostelsOnly.size)
        assertEquals("Hostel A", hostelsOnly.first().name)

        assertEquals(1, roomsOnly.size)
        assertEquals("Room B", roomsOnly.first().name)

        assertEquals(1, apartmentsOnly.size)
        assertEquals("Apartment C", apartmentsOnly.first().name)
    }
}
