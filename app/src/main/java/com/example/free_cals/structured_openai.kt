package com.example.free_cals

import android.graphics.Bitmap
import android.content.Context
import android.util.Base64
import org.json.JSONObject
import org.json.JSONArray
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.util.Properties
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

@Serializable
data class CalorieOutput(
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fats: Float
)

val calorieSchema = JSONObject(
    """
    {
        "type": "json_schema",
        "json_schema": {
            "name": "CalorieOutput",
            "strict": true,
            "schema": {
                "type": "object",
                "properties": {
                    "calories": {
                        "type": "integer"
                    },
                    "protein": {
                        "type": "number"
                    },
                    "carbs": {
                        "type": "number"
                    },
                    "fats": {
                        "type": "number"
                    }
                },
                "required": [
                    "calories",
                    "protein",
                    "carbs",
                    "fats"
                ],
                "additionalProperties": false
            }
        }
    }
    """.trimIndent()
)

fun structuredOpenAIInference(
    context: Context,
    prompt: String,
    apiKey: String,
    imageName: String? = null,
): CalorieOutput {


    val content = JSONArray()


    content.put(
        JSONObject()
            .put("type", "text")
            .put("text", prompt)
    )

    if (imageName != null) {
        val bytes = context.assets.open(imageName).use {
            it.readBytes()
        }

        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

        val mime = when {
            imageName.endsWith(".webp", true) -> "image/webp"
            imageName.endsWith(".png", true) -> "image/png"
            else -> "image/jpeg"
        }

        content.put(
            JSONObject()
                .put("type", "image_url")
                .put("image_url", JSONObject()
                    .put("url", "data:$mime;base64,$base64"))
        )
    }

    val body = JSONObject()
        .put("model", "gpt-6.2-sol")
        .put("reasoning_effort", "low")
        .put("max_completion_tokens", 256)
        .put("response_format", calorieSchema)
        .put("messages", JSONArray().put(
            JSONObject()
                .put("role", "user")
                .put("content", content)
        ))


    val connection = URL(
        "https://api.openai.com/v1/chat/completions"
    ).openConnection() as HttpsURLConnection

    try {
        connection.requestMethod = "POST"
        connection.setRequestProperty("Authorization", "Bearer $apiKey")
        connection.setRequestProperty("Content-Type", "application/json")
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.doOutput = true

        connection.outputStream.use {
            it.write(body.toString().toByteArray(Charsets.UTF_8))
        }

        if (connection.responseCode !in 200..299) {
            throw Exception(
                connection.errorStream?.bufferedReader()?.use {
                    it.readText()
                } ?: "HTTP ${connection.responseCode}"
            )
        }

        val response = connection.inputStream.bufferedReader().use {
            it.readText()
        }

        val message =  JSONObject(response)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")

        return Json.decodeFromString<CalorieOutput>(message)


    } finally {
        connection.disconnect()
    }
}