package mw.unima.safespace.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.unima.safespace.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) { delay(2000); onFinished() }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(AppColors.Brown, AppColors.BrownDark))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.Home, null, tint = Color.White, modifier = Modifier.size(96.dp))
            Spacer(Modifier.height(12.dp))
            Text("UNIMA", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("SafeSpace", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Find Your Perfect Stay", color = Color.White.copy(alpha = .9f), fontSize = 16.sp)
        }
        Text(
            "Student Accommodation\nMade Easy", color = Color.White, textAlign = TextAlign.Center,
            fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp)
        )
    }
}
