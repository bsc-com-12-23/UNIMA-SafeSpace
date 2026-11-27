@file:OptIn(ExperimentalLayoutApi::class)

package mw.unima.safespace.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.*
import mw.unima.safespace.ui.theme.AppColors
import java.io.ByteArrayOutputStream

@Composable
fun AddListingScreen(
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    hostelToEdit: Hostel? = null
) {
    val context = LocalContext.current
    var name by remember(hostelToEdit) { mutableStateOf(hostelToEdit?.name ?: "") }
    var location by remember(hostelToEdit) {
        mutableStateOf(
            if (hostelToEdit != null && hostelToEdit.distance.isNotBlank()) {
                val dist = hostelToEdit.distance.replace(" Area", "").replace(" from UNIMA", "").trim()
                if (dist in listOf("Zomba", "Chancellor College", "Kasonga")) dist else "Zomba"
            } else "Select location"
        )
    }
    var price by remember(hostelToEdit) {
        mutableStateOf(
            if (hostelToEdit != null && hostelToEdit.price.isNotBlank()) {
                hostelToEdit.price.replace("MK ", "").replace(" / month", "").replace(",", "").trim()
            } else ""
        )
    }
    var type by remember(hostelToEdit) { mutableStateOf(hostelToEdit?.roomType ?: "Select room type") }
    var desc by remember(hostelToEdit) { mutableStateOf(hostelToEdit?.description ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val facilities = remember {
        mutableStateMapOf("WiFi" to true, "Parking" to false, "Study Area" to false, "Water & Electricity" to true)
    }

    val selectedImages = remember(hostelToEdit) {
        mutableStateListOf<Any>().apply {
            hostelToEdit?.images?.let { addAll(it) }
        }
    }
    var showImageSourceDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        selectedImages.addAll(uris)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) selectedImages.add(bitmap)
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Add Photos", fontWeight = FontWeight.SemiBold, fontSize = 16.sp) },
            text = { Text("Choose photo source for your hostel/room listing.") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    cameraLauncher.launch()
                }) {
                    Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Take Photo")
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

    if (showDeleteConfirm && hostelToEdit != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Cancel / Delete Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text("Are you sure you want to cancel and remove '${hostelToEdit.name}'?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    FirebaseRepository.deleteHostel(hostelToEdit) {
                        onSubmit()
                    }
                }) {
                    Text("Delete", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Keep Listing", color = Color.Gray)
                }
            }
        )
    }

    BrownScaffold(if (hostelToEdit != null) "Edit Listing" else "Add Room / Hostel", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Property Details", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            FormLabel("Hostel Name")
            AppTextField(name, { name = it; errorMessage = null }, "e.g. Riverside Hostel", minHeight = 44.dp)
            FormLabel("Location")
            DropdownField(location, listOf("Zomba", "Chancellor College", "Kasonga"), { location = it; errorMessage = null })
            FormLabel("Price (per month)")
            AppTextField(price, { price = it; errorMessage = null }, "e.g. 45000", keyboardType = KeyboardType.Number, minHeight = 44.dp)
            FormLabel("Room Type")
            DropdownField(type, listOf("Hostels", "Rooms", "Apartments"), { type = it; errorMessage = null })
            FormLabel("Description")
            AppTextField(desc, { desc = it }, "Enter description...", singleLine = false, minHeight = 80.dp)
            Spacer(Modifier.height(14.dp))
            Row {
                Text("Facilities ", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("(select all that apply)", fontSize = 11.sp, color = AppColors.TextMuted)
            }
            FlowRow(maxItemsInEachRow = 2) {
                facilities.keys.toList().forEach { f ->
                    Row(Modifier.fillMaxWidth(.5f), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            facilities[f] == true, { facilities[f] = it },
                            colors = CheckboxDefaults.colors(checkedColor = AppColors.Brown)
                        )
                        Text(f, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Upload Images", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))

            if (selectedImages.isEmpty()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Field)
                        .border(1.dp, AppColors.TanDark, RoundedCornerShape(12.dp))
                        .clickable { showImageSourceDialog = true },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.CameraAlt, null, tint = AppColors.Brown, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(4.dp))
                    Text("Tap to add photos from Camera or Gallery", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("(You can add multiple images)", fontSize = 10.sp, color = AppColors.TextMuted)
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(selectedImages) { img ->
                        Box(
                            Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.Field)
                        ) {
                            DisplayImage(img, modifier = Modifier.fillMaxSize())
                            IconButton(
                                onClick = { selectedImages.remove(img) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Filled.Close, "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    item {
                        Column(
                            Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.Field)
                                .border(1.dp, AppColors.TanDark, RoundedCornerShape(12.dp))
                                .clickable { showImageSourceDialog = true },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.AddAPhoto, null, tint = AppColors.Brown, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("Add More", fontSize = 11.sp, color = AppColors.TextDark, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            var isSubmitting by remember { mutableStateOf(false) }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = if (isSubmitting) "Saving..." else if (hostelToEdit != null) "Save Changes" else "Submit Listing",
                onClick = {
                    if (isSubmitting) return@PrimaryButton
                    if (name.isBlank() || price.isBlank() || location == "Select location" || type == "Select room type") {
                        errorMessage = "Please fill in all required listing details: Name, Location, Price, and Room Type."
                        return@PrimaryButton
                    }

                    isSubmitting = true
                    val hostelPrice = if (price.startsWith("MK")) price else "MK $price / month"
                    val hostelDistance = if (location.contains("from UNIMA") || location.contains("Area")) location else "$location Area"
                    
                    val encodedImages = selectedImages.take(3).mapNotNull {
                        if (it is String) it else uriOrBitmapToBase64(context, it)
                    }

                    if (hostelToEdit != null) {
                        val updatedHostel = Hostel(
                            id = hostelToEdit.id,
                            name = name,
                            price = hostelPrice,
                            roomType = type,
                            extra = hostelToEdit.extra.ifBlank { "WiFi" },
                            distance = hostelDistance,
                            description = desc,
                            images = if (encodedImages.isNotEmpty()) encodedImages else hostelToEdit.images,
                            ownerUid = hostelToEdit.ownerUid
                        )
                        FirebaseRepository.updateHostel(hostelToEdit, updatedHostel) { success ->
                            isSubmitting = false
                            if (success) {
                                onSubmit()
                            } else {
                                errorMessage = "Failed to update listing. Please try again."
                            }
                        }
                    } else {
                        val newHostel = Hostel(
                            name = name,
                            price = hostelPrice,
                            roomType = type,
                            extra = "WiFi",
                            distance = hostelDistance,
                            description = desc,
                            images = encodedImages
                        )
                        FirebaseRepository.addHostel(newHostel) { success ->
                            isSubmitting = false
                            if (success) {
                                onSubmit()
                            } else {
                                errorMessage = "Failed to upload listing to server. Please try again with fewer or smaller images."
                            }
                        }
                    }
                }
            )

            Spacer(Modifier.height(10.dp))
            OutlineButton("Cancel", onClick = onBack)

            if (hostelToEdit != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F))
                ) {
                    Icon(Icons.Filled.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete / Cancel Listing", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun uriOrBitmapToBase64(context: Context, item: Any): String? {
    return try {
        val bitmap = when (item) {
            is Bitmap -> item
            is Uri -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, item))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, item)
                }
            }
            else -> null
        } ?: return null

        val maxDimension = 300
        val width = bitmap.width
        val height = bitmap.height
        val scaledBitmap = if (width > maxDimension || height > maxDimension) {
            val scale = maxDimension.toFloat() / Math.max(width, height)
            Bitmap.createScaledBitmap(bitmap, (width * scale).toInt(), (height * scale).toInt(), true)
        } else bitmap

        val outputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 40, outputStream)
        val byteArray = outputStream.toByteArray()
        android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun FormLabel(t: String) {
    Text(t, fontSize = 12.sp, color = AppColors.TextDark, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
}
