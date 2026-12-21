package com.example.free_cals
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HealthDashboard() {
    val stats = HealthStorage.get(LocalContext.current)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Health Dashboard", fontSize = 28.sp)

        Text("Your Height: ${stats.height} cm")
        Text("Your Weight: ${stats.weight} kg")
        Text("Your Age: ${stats.age}")
        Text("Your Sex: ${stats.sex}")
    }
}