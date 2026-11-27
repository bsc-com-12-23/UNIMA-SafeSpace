package mw.unima.safespace.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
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
fun ProfileScreen(
    onAddListing: () -> Unit,
    onListingClick: () -> Unit,
    onEditListing: ((Hostel) -> Unit)? = null,
    onLogout: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var profileImage by remember { mutableStateOf<Any?>(null) }
    var showImageSourceDialog by remember { mutableStateOf(false) }
    var hostelToDelete by remember { mutableStateOf<Hostel?>(null) }

    var userName by remember { mutableStateOf("UNIMA User") }
    var userEmail by remember { mutableStateOf("") }
    var userPhone by remember { mutableStateOf("+265 888 123 456") }
    var userRole by remember { mutableStateOf("Student") }

    var allHostels by remember { mutableStateOf(emptyList<Hostel>()) }

    DisposableEffect(Unit) {
        val userListener = FirebaseRepository.listenToUserProfile { name, email, phone, role ->
            if (name.isNotBlank()) userName = name
            if (email.isNotBlank()) userEmail = email
            if (phone.isNotBlank()) userPhone = phone
            if (role.isNotBlank()) userRole = role
        }
        val hostelListener = FirebaseRepository.listenToHostels { updatedList ->
            allHostels = updatedList
        }
        onDispose {
            userListener?.remove()
            hostelListener.remove()
        }
    }

    val userListings = remember(allHostels, userRole) {
        val currentUserId = FirebaseRepository.getCurrentUserId()
        val isLandlord = userRole.equals("Landlord", ignoreCase = true)
        allHostels.filter {
            it.ownerUid == currentUserId || (isLandlord && (it.ownerUid.isBlank() || it.ownerUid == "anonymous_user"))
        }
    }

    val isLandlord = userRole.equals("Landlord", ignoreCase = true)

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) profileImage = uri
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) profileImage = bitmap
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Profile Picture", fontWeight = FontWeight.SemiBold, fontSize = 16.sp) },
            text = { Text("Choose a photo source to update your profile image.") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    cameraLauncher.launch()
                }) {
                    Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    galleryLauncher.launch("image/*")
                }) {
                    Icon(Icons.Filled.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
            }
        )
    }

    if (hostelToDelete != null) {
        AlertDialog(
            onDismissRequest = { hostelToDelete = null },
            title = { Text("Remove Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text("Are you sure you want to remove '${hostelToDelete?.name}'? It will no longer appear on the home screen or listings.") },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = hostelToDelete
                    hostelToDelete = null
                    if (toDelete != null) {
                        FirebaseRepository.deleteHostel(toDelete)
                    }
                }) {
                    Text("Remove", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { hostelToDelete = null }) {
                    Text("Keep Listing", color = Color.Gray)
                }
            }
        )
    }

    BrownScaffold("My Profile", onBack) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.clickable { showImageSourceDialog = true }) {
                Box(
                    Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(AppColors.Tan),
                    contentAlignment = Alignment.Center
                ) {
                    if (profileImage != null) {
                        DisplayImage(profileImage, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Filled.Person, null, tint = AppColors.Brown, modifier = Modifier.size(60.dp))
                    }
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(AppColors.Brown),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.CameraAlt, "Change Photo", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(userName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (userEmail.isNotBlank()) {
                Text(userEmail, fontSize = 12.sp, color = AppColors.TextMuted)
            }
            Spacer(Modifier.height(4.dp))
            Text("Role: $userRole", fontSize = 12.sp, color = AppColors.Brown, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            SmallInfo(Icons.Filled.Phone, userPhone)
            HorizontalDivider(Modifier.padding(vertical = 18.dp), color = AppColors.Divider)
            Text("My Listings", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(10.dp))

            if (userListings.isEmpty()) {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Box(
                        Modifier.fillMaxWidth().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No listing is uploaded by user",
                            fontSize = 13.sp,
                            color = AppColors.TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    userListings.forEach { hostel ->
                        Column(Modifier.fillMaxWidth()) {
                            HostelRow(hostel) { onListingClick() }
                            Row(
                                Modifier.fillMaxWidth().padding(top = 2.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { onEditListing?.invoke(hostel) }) {
                                    Icon(Icons.Filled.Edit, null, tint = AppColors.Brown, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit", fontSize = 12.sp, color = AppColors.Brown, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.width(4.dp))
                                TextButton(onClick = { hostelToDelete = hostel }) {
                                    Icon(Icons.Filled.Delete, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Remove Listing", fontSize = 12.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            if (isLandlord) {
                PrimaryButton("Add Room / Hostel", icon = Icons.Filled.Add, onClick = onAddListing)
                Spacer(Modifier.height(12.dp))
            }
            OutlinedButton(
                onClick = {
                    FirebaseRepository.logout()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1C1414))
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Log Out", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
