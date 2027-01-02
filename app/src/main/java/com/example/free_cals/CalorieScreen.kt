package com.example.free_cals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import java.util.Properties

@Composable
fun CalorieScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var result by remember { mutableIntStateOf(0) }

    val apiKey = remember {
        Properties().apply {
            context.assets.open("secrets.properties").use { load(it) }
        }.getProperty("OPENAI_API_KEY")
            ?: error("API key not found")
    }

    val caloriesBurned = remember { CaloriesBurned(context) }

    var daily_total by remember {
        mutableIntStateOf(caloriesBurned.get())
    }

    val stats = HealthStorage.get(context)

    val healthProfile = """
        Height: ${stats.height} cm
        Weight: ${stats.weight} kg
        Age: ${stats.age} years old
        Sex: ${stats.sex}
    """.trimIndent()

    val prompt = context.assets.open("prompts/calories_burned.txt")
        .bufferedReader().use { it.readText() }
        .replace("{{HEALTH_PROFILE}}", healthProfile)
        .replace("{{ACTIVITY}}", query)

    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {


        Text(
            "Total calories burned in this one activity: $result",
            fontSize = 32.sp
        )

        Text("Total calories burned for the day: $daily_total")

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Describe your activity") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = {
                scope.launch {
//                    result = withContext(Dispatchers.IO) {
//                        openAIInference(
//                            context,
//                            prompt,
//                            apiKey = apiKey
//                        ).trim().toInt()
//                    }
//
//                    caloriesBurned.add(result)
//                    daily_total = caloriesBurned.get()
                }
            }
        ) {
            Text("Submit")
        }
        Button(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = {
                caloriesBurned.reset()
                daily_total = caloriesBurned.get()
                result = 0
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Reset Calories for the Day")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalorieScreenPreview() {
    CalorieScreen()
}