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

private val workouts = List(5) {
    List(7) { exercise -> "Exercise ${exercise + 1}"}
}

private const val SETS_PER_EXERCISE = 3

@Composable
fun WorkoutScreen() {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("workout_log", Context.MODE_PRIVATE)

    }
    var date by remember { mutableStateOf(LocalDate.now().toString())}
    var workout by rememberSaveable { mutableIntStateOf(0)}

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
        Text("Workout Log", fontSize = 28.sp)
        Text(date, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(workouts.size) { i ->
                FilterChip(
                    selected = workout == i,
                    onClick = { workout = i},
                    label = { Text("${i + 1}")}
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
                key = { "$date-$workout-$it"}
            ) { exercise ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(workouts[workout][exercise], fontSize = 20.sp)
                        repeat(SETS_PER_EXERCISE) { set ->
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
                                    label = { Text("Weight (lb)"},
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal
                                ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)

                            }
                        }
                    }
                }
            }
        }
    }

}