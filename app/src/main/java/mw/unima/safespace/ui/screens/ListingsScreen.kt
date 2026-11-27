package mw.unima.safespace.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.*
import mw.unima.safespace.ui.theme.AppColors

@Composable
fun ListingsScreen(
    selectedCategory: String = "All Listings",
    onBack: (() -> Unit)? = null,
    onHostelClick: (Hostel) -> Unit
) {
    var categoryState by remember(selectedCategory) { mutableStateOf(selectedCategory.ifBlank { "All Listings" }) }
    var allHostels by remember { mutableStateOf(emptyList<Hostel>()) }

    DisposableEffect(Unit) {
        val listener = FirebaseRepository.listenToHostels { updatedList ->
            allHostels = updatedList
        }
        onDispose {
            listener.remove()
        }
    }

    val filteredHostels = remember(allHostels, categoryState) {
        if (categoryState == "All Listings" || categoryState.isBlank()) {
            allHostels
        } else {
            allHostels.filter { h ->
                h.roomType.equals(categoryState, ignoreCase = true) ||
                        h.roomType.contains(categoryState.lowercase().removeSuffix("s"), ignoreCase = true)
            }
        }
    }

    val categories = listOf("All Listings", "Hostels", "Rooms", "Apartments")

    BrownScaffold("Available Accommodation", onBack) {
        Column(Modifier.fillMaxSize()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = categoryState.equals(cat, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { categoryState = cat },
                        label = {
                            Text(
                                cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Brown,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = AppColors.TextDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = AppColors.TanDark,
                            selectedBorderColor = AppColors.Brown
                        )
                    )
                }
            }

            if (filteredHostels.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(
                            Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.HomeWork, null, tint = AppColors.Brown, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No $categoryState Found", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("No accommodation uploaded under this category yet.", fontSize = 12.sp, color = AppColors.TextMuted)
                        }
                    }
                }
            } else {
                var hostelToRemove by remember { mutableStateOf<Hostel?>(null) }
                val isLandlord = FirebaseRepository.isLandlord()
                val currentUserId = FirebaseRepository.getCurrentUserId()

                if (hostelToRemove != null) {
                    AlertDialog(
                        onDismissRequest = { hostelToRemove = null },
                        title = { Text("Remove Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                        text = { Text("Are you sure you want to remove '${hostelToRemove?.name}'? It will no longer appear on the home screen or listings.") },
                        confirmButton = {
                            TextButton(onClick = {
                                val toDelete = hostelToRemove
                                hostelToRemove = null
                                if (toDelete != null) {
                                    FirebaseRepository.deleteHostel(toDelete)
                                }
                            }) {
                                Text("Remove", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { hostelToRemove = null }) {
                                Text("Keep Listing", color = Color.Gray)
                            }
                        }
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredHostels) { h ->
                        val canRemove = isLandlord || h.ownerUid.isBlank() || h.ownerUid == currentUserId
                        HostelRow(
                            h = h,
                            onClick = { onHostelClick(h) },
                            onDelete = if (canRemove) { { hostelToRemove = h } } else null
                        )
                    }
                }
            }
        }
    }
}
