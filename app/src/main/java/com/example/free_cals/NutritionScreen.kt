package com.example.free_cals
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import kotlinx.coroutines.launch

@Composable
fun NutritionScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember  { NutritionStorage(context)}
    var stats by remember { mutableStateOf(storage.get())}
    val prompt = context.assets.open("prompts/calories_burned.txt")
        .bufferedReader().use { it.readText() }
        .replace("{{HEALTH_PROFILE}}", healthProfile)
        .replace("{{ACTIVITY}}", query)
    var capturedImage by remember { mutableStateOf<Bitmap?>(null)}
    var response by remember { mutableStateOf("")}
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()) { bitmap ->
        capturedImage = bitmap
    }

        LaunchedEffect(capturedImage) {
            capturedImage?.let { image ->
                response = "Analyzing image..."
                try {
                    response = withContext(Dispatchers.IO) {
                        val apiKey = Properties().apply {
                            context.assets.open("secrets.properties").use {
                                load(it)
                            }
                        }.getProperty("OPENAI_API_KEY") ?: error("API key not found")

                        openAIVisionInference(context, apiKey, image)
                    }

                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    response = e.message ?: "Inference Failed"
                }
            }

    }


    var showOptions by remember { mutableStateOf(false)}
    var showTextBox by remember { mutableStateOf(false)}
    var query by remember { mutableStateOf("")}

    LaunchedEffect(Unit) {
        while(true) {
            stats = storage.get()
            delay(1000)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Daily Nutrition", fontSize = 28.sp)
        Text("Calories: ${stats.calories} kcal", fontSize = 32.sp)
        Text("Protein, ${stats.protein} g", fontSize = 24.sp)
        Text("Fats: ${stats.fats} g", fontSize = 24.sp)
        Text("Carbs: ${stats.carbs} g", fontSize = 24.sp)

        Button(onClick = { showOptions = !showOptions}) {
            Text("Add Food")
        }

        if (showOptions) {
            Row {
                IconButton(onClick = { cameraLauncher.launch(null)}) {
                    Icon(Icons.Default.CameraAlt, "Camera")
                }
                IconButton(onClick = { showTextBox = !showTextBox}) {
                    Icon(Icons.Default.Keyboard, "Type")
                }
            }
        }
        if (showTextBox) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Describe your food") },
                modifier = Modifier.fillMaxWidth()
            )

            if (query.isNotBlank()) {
                Button(onClick = {
                    scope.launch {
                        response = "Analyzing food..."

                        try {
                            response = withContext(Dispatchers.IO) {
                                val apiKey = Properties().apply {
                                    context.assets.open("secrets.properties").use {
                                        load(it)
                                    }
                                }.getProperty("OPENAI_API_KEY")
                                    ?: error("API key not found")

                                openAIInference(
                                    context,
                                    query,
                                    apiKey = apiKey
                                )
                            }
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            response = e.message ?: "Inference Failed"
                        }
                    }
                }) {
                    Text("Submit")
                }
            }
        }
        if (showOptions) {
            Text(response, fontSize = 16.sp)
        }

    }
}