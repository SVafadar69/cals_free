package com.example.free_cals

import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.genai.prompt.*
import com.google.mlkit.genai.common.FeatureStatus
import kotlinx.coroutines.launch

fun ComponentActivity.geminiScreen() {

    val ai_prompt = """
            Find the macronutrients of the following food. Return the response as follows: 
            1. Calories: ___
            2. Protein: ___ 
            3. Carbs: ___ 
            4. Fats: ___"""

    val model = Generation.getClient(
        generationConfig {
            modelConfig = modelConfig {
                releaseStage = ModelReleaseStage.PREVIEW
                preference = ModelPreference.FULL
            }
        }
    )

    val input = EditText(this)
    input.hint = "Enter prompt"

    val button = Button(this)
    button.text = "Submit"

    val output = TextView(this)

    val layout = LinearLayout(this)
    layout.orientation = LinearLayout.VERTICAL

    layout.addView(input)
    layout.addView(button)
    layout.addView(output)

    setContentView(layout)

    button.setOnClickListener {
        lifecycleScope.launch {
            try {
                if (model.checkStatus() == FeatureStatus.AVAILABLE) {
                    val response = model.generateContent(
                        prompt = ai_prompt + "\n\n" + input.text.toString()
                    )

                    output.text = response.candidates.firstOrNull()?.text
                        ?: "No response"
                } else {
                    output.text = "Model unavailable"
                }
            } catch (e: Exception) {
                output.text = e.message
            }
        }
    }
}