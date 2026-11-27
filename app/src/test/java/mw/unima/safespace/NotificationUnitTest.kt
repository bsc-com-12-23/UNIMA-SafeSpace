package mw.unima.safespace

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import mw.unima.safespace.ui.screens.NotificationItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationUnitTest {

    @Test
    fun testNotificationItemCreation() {
        val notification = NotificationItem(
            id = 101,
            title = "New Listing Uploaded",
            description = "New Hostels 'Riverside' was posted!",
            time = "Just now",
            icon = Icons.Filled.Notifications,
            isRead = false
        )

        assertEquals(101, notification.id)
        assertEquals("New Listing Uploaded", notification.title)
        assertEquals("New Hostels 'Riverside' was posted!", notification.description)
        assertEquals("Just now", notification.time)
        assertFalse(notification.isRead)
    }

    @Test
    fun testFilteringListingNotificationsOnly() {
        val allNotifications = listOf(
            Pair("New Listing Uploaded", "New Hostel added"),
            Pair("System Update", "App updated to v1.0"),
            Pair("Listing Approved", "Your listing was published")
        )

        val listingNotificationsOnly = allNotifications.filter { (title, _) ->
            title.contains("Listing", ignoreCase = true)
        }

        assertEquals(2, listingNotificationsOnly.size)
        assertTrue(listingNotificationsOnly.all { it.first.contains("Listing", ignoreCase = true) })
    }
}
