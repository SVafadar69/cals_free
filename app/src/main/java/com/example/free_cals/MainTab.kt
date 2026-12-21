package com.example.free_cals
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainTab() {
    var selectedTab by remember { mutableIntStateOf(0)}
    val labels = listOf("Daily", "Nutrition", "Edit", "Remaining", "Workouts", "Health Profile")
    val icons = listOf(
        Icons.Default.FitnessCenter,
        Icons.Default.Restaurant,
        Icons.Default.Add,
        Icons.Default.MonitorWeight,
        Icons.Default.Insights,
        Icons.Default.Height
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                labels.forEachIndexed { index, label ->

                    if (index == 2) {

                        // Larger circular Entry button
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FloatingActionButton(
                                onClick = { selectedTab = index },
                                shape = CircleShape,
                                modifier = Modifier.size(60.dp),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Icon(
                                    imageVector = icons[index],
                                    contentDescription = label,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(label, fontSize = 12.sp)
                        }

                    } else {

                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(icons[index], contentDescription = label)
                        },
                        label = { Text(label) }
                    ) }
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> CalorieScreen()
                1 -> NutritionScreen()
                2 -> Text("Entry")
                3 -> RemainingCaloriesScreen()
                4 -> Text("Calorie Balance")
                5 -> HealthDashboard()
            }
        }
    }
}