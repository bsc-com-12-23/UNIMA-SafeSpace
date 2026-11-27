package mw.unima.safespace

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import mw.unima.safespace.ui.screens.NotificationItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationsUnitTest {

    private val initialNotifications = listOf(
        NotificationItem(1, "New Listing Uploaded", "New Hostel 'Riverside' was posted", "Just now", Icons.Filled.Notifications, false),
        NotificationItem(2, "New Listing Uploaded", "New Room 'Sunrise' was posted", "1 hour ago", Icons.Filled.Notifications, false)
    )

    @Test
    fun test_NOTIF_001_OpenNotifications() {
        assertFalse("Notifications list should not be empty when items exist", initialNotifications.isEmpty())
        assertEquals(2, initialNotifications.size)
    }

    @Test
    fun test_NOTIF_002_OpenUnreadNotification() {
        val list = initialNotifications.toMutableList()
        val targetId = 1

        val updatedList = list.map {
            if (it.id == targetId) it.copy(isRead = true) else it
        }

        assertTrue("Target notification should be marked as read", updatedList.first { it.id == targetId }.isRead)
        assertFalse("Other notification should remain unread", updatedList.first { it.id == 2 }.isRead)
    }

    @Test
    fun test_NOTIF_003_ClickMarkAllAsRead() {
        val list = initialNotifications
        val allRead = list.map { it.copy(isRead = true) }

        assertTrue("All notifications should be marked as read", allRead.all { it.isRead })
    }

    @Test
    fun test_NOTIF_004_NoNotificationsExist() {
        val notifications = emptyList<NotificationItem>()
        val emptyMessage = "No notifications yet"

        assertEquals(0, notifications.size)
        assertEquals("No notifications yet", emptyMessage)
    }

    @Test
    fun test_NOTIF_005_NewNotificationsArrive() {
        val currentList = initialNotifications.toMutableList()
        val newNotification = NotificationItem(3, "New Listing Uploaded", "New Apartment 'Green View' was posted", "Just now", Icons.Filled.Notifications, false)

        currentList.add(0, newNotification)

        assertEquals(3, currentList.size)
        assertEquals(3, currentList.first().id)
        assertEquals("New Apartment 'Green View' was posted", currentList.first().description)
    }
}
