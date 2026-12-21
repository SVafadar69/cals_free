package com.example.free_cals

import android.widget.TextView
import androidx.activity.ComponentActivity
import java.util.Properties

fun ComponentActivity.openAIScreen() {

    val output = TextView(this)
    output.textSize = 24f
    output.text = "Analyzing..."
    output.setPadding(40, 300, 40, 0)

    setContentView(output)

    Thread {
        val start = System.nanoTime()

        val result = try {
            val prompt = assets.open("prompts/pf_short.txt")
                .bufferedReader().use { it.readText() }
//            val secrets = Properties().apply {
//                assets.open(".env").use { load(it) }
//            }
            val secrets =  Properties().apply {
                assets.open("secrets.properties").use { load(it) }
            }


            val apiKey = secrets.getProperty("OPENAI_API_KEY") ?: error("API key not found")

            openAIInference(this, prompt, apiKey, "mcd_jc.webp")

        } catch (e: Exception) {
            e.toString()
        }

        val ms = (System.nanoTime() - start) / 1_000_000.0

        runOnUiThread {
            output.text = "$result\n\nTime: $ms ms"
        }
    }.start()
}