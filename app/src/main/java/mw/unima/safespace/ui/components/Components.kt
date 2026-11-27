package mw.unima.safespace.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.ui.theme.AppColors

data class Hostel(
    val name: String,
    val price: String,
    val roomType: String,
    val extra: String,
    val distance: String,
    val description: String = "",
    val images: List<String> = emptyList(),
    val ownerUid: String = "",
    val id: String = ""
)

@Composable
fun BrownScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier.fillMaxSize().background(AppColors.Brown)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
            } else Spacer(Modifier.width(16.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 18.sp)
        }
        Surface(
            Modifier.fillMaxSize(),
            color = AppColors.Cream,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) { Column(content = content) }
    }
}

@Composable
fun AuthScaffold(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(AppColors.Brown)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(vertical = 28.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Home, null, tint = Color.White, modifier = Modifier.size(56.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("UNIMA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("SafeSpace", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Surface(
            Modifier.fillMaxSize(), color = AppColors.Cream,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Brown, contentColor = Color.Black)
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(18.dp), tint = Color.Black); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.Medium, color = Color.Black)
    }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(25.dp),
        border = BorderStroke(1.dp, Color.Black),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
    ) { Text(text, fontWeight = FontWeight.Medium, color = Color.Black) }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minHeight: Dp = 52.dp
) {
    var visible by remember { mutableStateOf(false) }
    TextField(
        value = value, onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = minHeight),
        placeholder = { Text(placeholder, fontSize = 14.sp, color = Color.Black.copy(alpha = 0.6f)) },
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = AppColors.Brown) } },
        trailingIcon = if (isPassword) {
            {
                IconButton({ visible = !visible }) {
                    Icon(if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null,
                        tint = Color.Black)
                }
            }
        } else null,
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = AppColors.Field, unfocusedContainerColor = AppColors.Field,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            cursorColor = AppColors.Brown
        )
    )
}

@Composable
fun DropdownField(
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    leadingIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(14.dp))
                .background(Color.White).border(1.dp, AppColors.TanDark, RoundedCornerShape(14.dp))
                .clickable { open = true }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) { Icon(leadingIcon, null, tint = AppColors.Brown); Spacer(Modifier.width(12.dp)) }
            Text(value, Modifier.weight(1f), fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Medium)
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = Color.Black)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { DropdownMenuItem(text = { Text(it, color = Color.Black, fontWeight = FontWeight.Medium) }, onClick = { onSelect(it); open = false }) }
        }
    }
}

@Composable
fun DisplayImage(
    image: Any?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (image == null) return
    val context = LocalContext.current
    val imageBitmap = remember(image) {
        when (image) {
            is Bitmap -> image.asImageBitmap()
            is Int -> {
                try {
                    BitmapFactory.decodeResource(context.resources, image)?.asImageBitmap()
                } catch (e: Exception) {
                    null
                }
            }
            is Uri -> {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, image)).asImageBitmap()
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, image).asImageBitmap()
                    }
                } catch (e: Exception) {
                    null
                }
            }
            is String -> {
                try {
                    if (image.length > 30) {
                        val decodedBytes = android.util.Base64.decode(image, android.util.Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)?.asImageBitmap()
                    } else {
                        val resId = context.resources.getIdentifier(image, "drawable", context.packageName)
                        if (resId != 0) {
                            BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
                        } else null
                    }
                } catch (e: Exception) {
                    null
                }
            }
            else -> null
        }
    }

    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        ImagePlaceholder(modifier)
    }
}

@Composable
fun ImagePlaceholder(modifier: Modifier = Modifier, shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(12.dp)) {
    Box(
        modifier.clip(shape).background(Brush.verticalGradient(listOf(Color(0xFF8D6E63), Color(0xFF5D4037)))),
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Filled.Apartment, null, tint = Color.White.copy(alpha = .8f), modifier = Modifier.size(40.dp)) }
}

@Composable
fun SmallInfo(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(13.dp), tint = Color.Black)
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun HostelRow(
    h: Hostel,
    onDelete: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 90.dp, height = 84.dp).clip(RoundedCornerShape(12.dp))) {
                if (h.images.isNotEmpty()) {
                    DisplayImage(h.images.first(), modifier = Modifier.fillMaxSize())
                } else {
                    ImagePlaceholder(Modifier.fillMaxSize())
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(h.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Black)
                Text(h.price, fontSize = 12.sp, color = Color.Black)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallInfo(Icons.Filled.Bed, h.roomType)
                    SmallInfo(if (h.extra == "Parking") Icons.Filled.LocalParking else Icons.Filled.Wifi, h.extra)
                }
                Spacer(Modifier.height(4.dp))
                SmallInfo(Icons.Filled.LocationOn, h.distance)
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.height(84.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.Delete, "Remove Listing", tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    Icon(Icons.Outlined.FavoriteBorder, null, tint = AppColors.Brown, modifier = Modifier.size(20.dp))
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Black, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun FacilityChip(text: String) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp)).background(AppColors.Field).padding(horizontal = 14.dp, vertical = 6.dp)
    ) { Text(text, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Medium) }
}

@Composable
fun SectionLabel(text: String) =
    Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.Black)

data class NavItem(val route: String, val label: String, val filled: ImageVector, val outlined: ImageVector)

@Composable
fun AppBottomBar(items: List<NavItem>, current: String?, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = Color.White) {
        items.forEach { item ->
            val selected = current == item.route
            NavigationBarItem(
                selected = selected, onClick = { onSelect(item.route) },
                icon = { Icon(if (selected) item.filled else item.outlined, item.label) },
                label = { Text(item.label, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Medium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppColors.Brown, selectedTextColor = Color.Black,
                    unselectedIconColor = Color.Black, unselectedTextColor = Color.Black,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
