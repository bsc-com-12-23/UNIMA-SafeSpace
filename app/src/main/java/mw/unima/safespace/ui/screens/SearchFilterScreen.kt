package mw.unima.safespace.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.ui.components.*

@Composable
fun SearchFilterScreen(onBack: () -> Unit, onSearch: () -> Unit) {
    var q by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf("All Locations") }
    var price by remember { mutableStateOf("Any Price") }
    var type by remember { mutableStateOf("Any Type") }
    var fac by remember { mutableStateOf("Any Facilities") }

    BrownScaffold("Search & Filter", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
            AppTextField(q, { q = it }, "Search by location, price, or keyword...", leadingIcon = Icons.Filled.Search)
            Spacer(Modifier.height(20.dp))
            FilterBlock("Location") {
                DropdownField(loc, listOf("All Locations", "Old Naisi", "Chancellor College", "New Road"), { loc = it }, Icons.Filled.LocationOn)
            }
            FilterBlock("Price Range") {
                DropdownField(price, listOf("Any Price", "Below MK 30,000", "MK 30,000 - 50,000", "Above MK 50,000"), { price = it }, Icons.Filled.Payments)
            }
            FilterBlock("Room Type") {
                DropdownField(type, listOf("Any Type", "Hostels", "Rooms", "Apartments"), { type = it }, Icons.Filled.Bed)
            }
            FilterBlock("Facilities") {
                DropdownField(fac, listOf("Any Facilities", "WiFi", "Parking", "Study Area", "Water & Electricity"), { fac = it }, Icons.Filled.Settings)
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton("Search", onClick = onSearch)
            Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
                TextButton(onClick = {
                    loc = "All Locations"; price = "Any Price"; type = "Any Type"; fac = "Any Facilities"; q = ""
                }) { Text("Clear filters", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun FilterBlock(label: String, content: @Composable () -> Unit) {
    Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
    Spacer(Modifier.height(8.dp)); content(); Spacer(Modifier.height(18.dp))
}
