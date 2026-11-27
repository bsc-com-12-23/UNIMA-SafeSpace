package mw.unima.safespace.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.R
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.*
import mw.unima.safespace.ui.theme.AppColors

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onHostelClick: (Hostel) -> Unit,
    onSeeAll: () -> Unit
) {
    var hostels by remember { mutableStateOf(emptyList<Hostel>()) }

    DisposableEffect(Unit) {
        val listener = FirebaseRepository.listenToHostels { updatedList ->
            hostels = updatedList
        }
        onDispose {
            listener.remove()
        }
    }

    val featuredHostel = hostels.firstOrNull()

    Column(Modifier.fillMaxSize().background(AppColors.Brown)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Outlined.Home, null, tint = Color.White, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text("UNIMA", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("SafeSpace", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Surface(
            Modifier.fillMaxSize(), color = AppColors.Cream,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp))) {
                    Image(
                        painter = painterResource(id = R.drawable.unima_hostel_banner),
                        contentDescription = "UNIMA Student Hostel Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                        Text("Find Your Perfect Stay", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Search, compare and connect with student accommodation near UNIMA.",
                            color = Color.White, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(23.dp))
                        .background(Color.White).border(1.dp, AppColors.Divider, RoundedCornerShape(23.dp))
                        .clickable(onClick = onSearchClick).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, null, tint = AppColors.Brown)
                    Spacer(Modifier.width(10.dp))
                    Text("Search by location, price or room type...", fontSize = 13.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    CategoryItem(Icons.Outlined.Home, "All Listings") { onCategoryClick("All Listings") }
                    CategoryItem(Icons.Outlined.Hotel, "Hostels") { onCategoryClick("Hostels") }
                    CategoryItem(Icons.Outlined.MeetingRoom, "Rooms") { onCategoryClick("Rooms") }
                    CategoryItem(Icons.Outlined.Apartment, "Apartments") { onCategoryClick("Apartments") }
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Featured Accommodation", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, modifier = Modifier.weight(1f))
                    Text("See all", color = AppColors.Brown, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onSeeAll))
                }
                Spacer(Modifier.height(10.dp))

                if (featuredHostel != null) {
                    FeaturedCard(featuredHostel) { onHostelClick(featuredHostel) }
                } else {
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
                            Icon(Icons.Outlined.HomeWork, null, tint = AppColors.Brown, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No listings uploaded yet", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Black)
                            Text("Be the first to post a room or hostel for UNIMA students!", fontSize = 12.sp, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(AppColors.Tan), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = AppColors.Brown, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = Color.Black)
    }
}

@Composable
private fun FeaturedCard(h: Hostel, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box {
            Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))) {
                if (h.images.isNotEmpty()) {
                    DisplayImage(h.images.first(), modifier = Modifier.fillMaxSize())
                } else {
                    ImagePlaceholder(Modifier.fillMaxSize(), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                }
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Favorite, null, tint = AppColors.Brown, modifier = Modifier.size(16.dp)) }
        }
        Column(Modifier.padding(12.dp)) {
            Text(h.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Black)
            Text(h.price, fontSize = 12.sp, color = Color.Black)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallInfo(Icons.Filled.Bed, h.roomType); SmallInfo(Icons.Filled.Wifi, h.extra)
            }
            SmallInfo(Icons.Filled.LocationOn, h.distance)
        }
    }
}
