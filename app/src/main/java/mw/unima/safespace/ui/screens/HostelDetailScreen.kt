@file:OptIn(ExperimentalLayoutApi::class)

package mw.unima.safespace.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.*
import mw.unima.safespace.ui.theme.AppColors

@Composable
fun HostelDetailScreen(
    hostel: Hostel,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    var fav by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val currentUserId = FirebaseRepository.getCurrentUserId()
    val isLandlord = FirebaseRepository.isLandlord()
    val isOwner = isLandlord || (hostel.ownerUid.isNotBlank() && hostel.ownerUid == currentUserId) || hostel.ownerUid.isBlank() || onEdit != null || onDelete != null

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text("Are you sure you want to remove '${hostel.name}'? It will no longer appear on the home screen or listings.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    if (onDelete != null) {
                        onDelete()
                    } else {
                        FirebaseRepository.deleteHostel(hostel) {
                            onBack()
                        }
                    }
                }) {
                    Text("Remove", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Keep Listing", color = Color.Gray)
                }
            }
        )
    }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 90.dp)) {
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                if (hostel.images.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { hostel.images.size })
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { pageIndex ->
                        DisplayImage(hostel.images[pageIndex], modifier = Modifier.fillMaxSize())
                    }
                    if (hostel.images.size > 1) {
                        Text(
                            "${pagerState.currentPage + 1}/${hostel.images.size}",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(14.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x99000000))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    ImagePlaceholder(Modifier.fillMaxSize(), RoundedCornerShape(0.dp))
                }
                IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOwner) {
                        IconButton(
                            onClick = { onEdit?.invoke() },
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White)
                        ) {
                            Icon(Icons.Filled.Edit, "Edit Listing", tint = AppColors.Brown, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White)
                        ) {
                            Icon(Icons.Filled.Delete, "Cancel Listing", tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(
                        onClick = { fav = !fav },
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White)
                    ) {
                        Icon(
                            if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, null,
                            tint = AppColors.Brown, modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(hostel.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black, modifier = Modifier.weight(1f))
                    Text(
                        "Available", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(AppColors.Brown)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(hostel.price, fontSize = 15.sp, color = Color.Black, modifier = Modifier.padding(top = 2.dp))
                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = AppColors.Divider)
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    SmallInfo(Icons.Filled.Bed, hostel.roomType)
                    SmallInfo(Icons.Filled.Wifi, "WiFi")
                    SmallInfo(Icons.Filled.LocalParking, "Parking")
                }
                Spacer(Modifier.height(14.dp))
                Row {
                    Icon(Icons.Filled.LocationOn, null, tint = AppColors.Brown, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(hostel.distance, fontSize = 13.sp, color = Color.Black)
                        Text("Near UNIMA Campus", fontSize = 12.sp, color = Color.Black)
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = AppColors.Divider)
                Text("Description", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (hostel.description.isNotBlank()) hostel.description else "Comfortable and secure accommodation suitable for UNIMA students.",
                    fontSize = 13.sp, color = Color.Black, lineHeight = 19.sp
                )
                Spacer(Modifier.height(16.dp))
                Text("Facilities", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("WiFi", "Parking", "Study Area", "Water & Electricity").forEach { FacilityChip(it) }
                }
            }
        }
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.White)
                .navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)
        ) { PrimaryButton("Call Owner", icon = Icons.Filled.Phone, onClick = onCall) }
    }
}
