package mw.unima.safespace.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.BrownScaffold
import mw.unima.safespace.ui.theme.AppColors

data class NotificationItem(
    val id: Int,
    val title: String,
    val description: String,
    val time: String,
    val icon: ImageVector,
    val isRead: Boolean = false
)

private val sampleNotificationsList = emptyList<NotificationItem>()

@Composable
fun NotificationsScreen(onBack: (() -> Unit)? = null) {
    var notifications by remember { mutableStateOf(sampleNotificationsList) }

    DisposableEffect(Unit) {
        val listener = FirebaseRepository.listenToNotifications { updatedList ->
            if (updatedList.isNotEmpty()) {
                notifications = updatedList
            }
        }
        onDispose {
            listener.remove()
        }
    }

    BrownScaffold("Notifications", onBack = onBack) {
        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No notifications yet", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${notifications.count { !it.isRead }} Unread", fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                    Row {
                        TextButton(onClick = {
                            notifications = notifications.map { it.copy(isRead = true) }
                        }) {
                            Text("Mark read", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = {
                            notifications = emptyList()
                            FirebaseRepository.clearNotifications()
                        }) {
                            Text("Clear All", fontSize = 12.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    notifications = notifications.map {
                                        if (it.id == item.id) it.copy(isRead = true) else it
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.isRead) Color.White else AppColors.Field
                            ),
                            elevation = CardDefaults.cardElevation(if (item.isRead) 1.dp else 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Tan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(item.icon, null, tint = AppColors.Brown, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            item.title,
                                            fontWeight = if (item.isRead) FontWeight.SemiBold else FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.Black
                                        )
                                        Text(item.time, fontSize = 11.sp, color = Color.Black)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        item.description,
                                        fontSize = 12.sp,
                                        color = Color.Black,
                                        lineHeight = 17.sp
                                    )
                                }
                                if (!item.isRead) {
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.Brown)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
