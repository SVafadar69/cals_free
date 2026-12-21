package com.example.free_cals

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import java.util.Properties

@Composable
fun CalorieScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("")}
    var result by remember { mutableIntStateOf(0)}
    val apiKey =  Properties().apply {
        context.assets.open("secrets.properties").use { load(it) }
    }.getProperty("OPENAI_API_KEY")
    val caloriesBurned = remember { CaloriesBurned(context)}
    var daily_total by remember { mutableStateOf(caloriesBurned.get())}

    var height = HealthStorage.get(context).height.toString()
    var weight = HealthStorage.get(context).weight.toString()
    var age = HealthStorage.get(context).age.toString()
    var sex = HealthStorage.get(context).sex.toString()

    val healthProfile = """
    Height: ${height} cm
    Weight: ${weight} lbs
    Age: ${age} years old
    Sex: ${sex}
    """.trimIndent()

    val prompt = context.assets.open("prompts/calories_burned.txt")
        .bufferedReader().use { it.readText() }
        .replace("{{HEALTH_PROFILE}}", healthProfile)
        .replace("{{ACTIVITY}}", query)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        TextBox(modifier = Modifier.align(Alignment.BottomCenter))
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(prompt, fontSize = 12.sp)
            Text("total calories burned in this one activity: $result", fontSize = 32.sp)
            Text("total calories burned for the day: $daily_total")
            OutlinedTextField(value = query, onValueChange = { query = it})

            Button(onClick = {
                scope.launch {
                    result = withContext(Dispatchers.IO) {
                        openAIInference(
                            context,
                            "$prompt\n$query",
                            apiKey = apiKey
                        ).trim().toInt()
                    }
                    caloriesBurned.add(result)
                    daily_total = caloriesBurned.get()
                }
            }) {
                Text("Submit")
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalorieScreenPreview() {
    CalorieScreen()
}