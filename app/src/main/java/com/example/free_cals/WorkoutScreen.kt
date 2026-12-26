package com.example.free_cals

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate

private data class Exercise(
    val name: String,
    val sets: Int
)

private val workouts = listOf(
    // Workout 1
    listOf(
        Exercise("Machine Leg Press", 3),
        Exercise("Leg Curl", 3),
        Exercise("Leg Extensions", 3),
        Exercise("Calfs", 4),
        Exercise("Shrugs", 4),
        Exercise("Rope Crunches", 3),
        Exercise("Neck", 1)
    ),

    // Workout 2
    listOf(
        Exercise("Incline DB", 3),
        Exercise("Flat Bench", 3),
        Exercise("Concentrated Curls", 3),
        Exercise("Bicep Machine", 2),
        Exercise("Incline Flies", 3),
        Exercise("Lat Machine", 3),
        Exercise("Rope Crunches", 3),
        Exercise("Neck", 1)
    ),

    // Workout 3
    listOf(
        Exercise("Arnold Press", 3),
        Exercise("Standing One Arm Dumbbell", 3),
        Exercise("Sternum", 2),
        Exercise("Medium Grip Row", 3),
        Exercise("Close Grip Bench Press", 3),
        Exercise("One Arm Tricep Push", 3),
        Exercise("Rope Crunches", 3),
        Exercise("Neck", 1)
    ),

    // Workout 4
    listOf(
        Exercise("Incline Bench", 3),
        Exercise("Flat DB", 4),
        Exercise("Pinned Curls", 3),
        Exercise("Hammer Curls", 3),
        Exercise("EZ Curls", 3),
        Exercise("Machine Rear Delt", 3),
        Exercise("Rope Crunches", 3),
        Exercise("Neck", 1)
    ),

    // Workout 5
    listOf(
        Exercise("Smith Machine Barbell", 3),
        Exercise("Seated Dumbbell", 3),
        Exercise("Weighted Chin Up", 2),
        Exercise("Neutral Grip", 4),
        Exercise("Weighted Dip", 2),
        Exercise("Tricep Bar", 4),
        Exercise("Kinobody", 3),
        Exercise("Rope Crunches", 3),
        Exercise("Neck", 1)
    )
)


@Composable
fun WorkoutScreen() {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("workout_log", Context.MODE_PRIVATE)
    }

    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var workout by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            date = LocalDate.now().toString()
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .padding(16.dp)
    ) {
        Text("Your current workouts", fontSize = 28.sp)
        Text("Today: $date", fontSize = 16.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(workouts.size) { i ->
                FilterChip(
                    selected = workout == i,
                    onClick = { workout = i },
                    label = { Text("${i + 1}") }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(
                count = workouts[workout].size,
                key = { "$date-$workout-$it" }
            ) { exercise ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(workouts[workout][exercise].name, fontSize = 20.sp)

                        repeat(workouts[workout][exercise].sets) { set ->
                            val key = "$date-$workout-$exercise-$set"

                            var weight by remember(key) {
                                mutableStateOf(prefs.getString("$key-weight", "") ?: "")
                            }
                            var reps by remember(key) {
                                mutableStateOf(prefs.getString("$key-reps", "") ?: "")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Set ${set + 1}")

                                OutlinedTextField(
                                    value = weight,
                                    onValueChange = {
                                        weight = it
                                        prefs.edit().putString("$key-weight", it).apply()
                                    },
                                    label = { Text("Weight (lb)") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = reps,
                                    onValueChange = {
                                        reps = it
                                        prefs.edit().putString("$key-reps", it).apply()
                                    },
                                    label = { Text("Reps") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}