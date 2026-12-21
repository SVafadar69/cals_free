package com.example.free_cals

import android.graphics.BitmapFactory
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.genai.prompt.*
import com.google.mlkit.genai.common.FeatureStatus
import kotlinx.coroutines.launch

fun ComponentActivity.geminiVisionScreen() {

    val output = TextView(this)
    output.text = "Analyzing image..."
    output.textSize = 20f

    setContentView(output)

    lifecycleScope.launch {
        try {
            val model = Generation.getClient(
                generationConfig {
                    modelConfig = modelConfig {
                        releaseStage = ModelReleaseStage.PREVIEW
                        preference = ModelPreference.FAST
                    }
                }
            )

            if (model.checkStatus() != FeatureStatus.AVAILABLE) {
                output.text = "Model unavailable"
                return@launch
            }

            val bitmap = assets.open("mcd_jc.webp").use {
                BitmapFactory.decodeStream(it)
            }

            val request = generateContentRequest(
                ImagePart(bitmap),
                TextPart("""What food is in this image? What brand is it? Respond in the following format: " +
                        "Brand: "
                        "Food: 
                        Example Response: 
                        "Mcdonalds Junior Chicken" 
                        "Wendy's Bacon CheeseBurger" 
                        
                        If there are no brands it can be attributed to, just include the food name itself """)
            ) {
                enableThinking = true
            }

            val response = model.generateContent(request)

            output.text = response.candidates.firstOrNull()?.text
                ?: "No response"

            model.close()

        } catch (e: Exception) {
            output.text = e.toString()
        }
    }
}