package com.example.free_cals
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.unit.Dp


fun parseNutrition(response: String): NutritionStats {
    val values = response.trim().lines().map {
        it.trim()
    }
    require(values.size ==4) {
        "Expected 4  values from OpenAI Call, ${values.size}"
    }

    val calories = values[0].toIntOrNull()
        ?: error("Invalid Calories")
    val protein = values[1].toFloatOrNull()
        ?: error("Invalid Protein")
    val carbs = values[2].toFloatOrNull()
        ?: error("Invalid Carbs")
    val fats = values[3].toFloatOrNull()
        ?: error("Invalid Fats")

    return NutritionStats(
        calories = calories,
        protein = protein,
        carbs = carbs,
        fats = fats
    )
}
@Composable
fun NutritionScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember  { NutritionStorage(context)}
    var stats by remember { mutableStateOf(storage.get())}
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
                        val prompt = context.assets.open("prompts/scan_food.txt")
                        .bufferedReader().use { it.readText() }

                        openAIVisionInference(context, prompt, apiKey, image)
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
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Daily Nutrition", fontSize = 28.sp)
        Text("Calories: ${stats.calories} kcal", fontSize = 32.sp)
        Text("Protein: ${stats.protein} g", fontSize = 24.sp)
        Text("Fats: ${stats.fats} g", fontSize = 24.sp)
        Text("Carbs: ${stats.carbs} g", fontSize = 24.sp)

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    showOptions = !showOptions
                }
            ) {
                Text("Add Food")
            }

            Button(
                onClick = {
                    storage.reset()
                    stats = storage.get()
                    response = ""
                    query = ""
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Reset")
            }
        }

        if (showOptions) {
            Row {
                IconButton(onClick = { cameraLauncher.launch(null)}) {
                    Icon(Icons.Default.CameraAlt, "Camera")
                }
                IconButton(onClick = { showTextBox = !showTextBox}) {
                    Icon(Icons.Default.Keyboard, "Type")
                }
                IconButton(onClick = {
                    // Start speech recognition
                }) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Microphone"
                    )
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
            val prompt = context.assets.open("prompts/predict_food_text.txt")
                .bufferedReader().use { it.readText() }
                .replace("{{INPUTTED_FOOD}}", query)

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
                                    prompt,
                                    apiKey = apiKey
                                )
                            }
                            val nutritionStats = parseNutrition(response)
                            storage.add(nutritionStats)
                            stats = storage.get()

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
        if (showOptions && showTextBox) {
            Text(response, fontSize = 16.sp)
        }

    }
}
