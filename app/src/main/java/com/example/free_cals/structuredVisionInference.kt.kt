package com.example.free_cals
import android.graphics.Bitmap
import android.content.Context
import android.util.Base64
import org.json.JSONObject
import org.json.JSONArray
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.util.Properties
import java.io.ByteArrayOutputStream
import com.example.free_cals.calorieSchema
import kotlinx.serialization.json.Json

fun structuredOpenAIVisionInference(
    context: Context,
    apiKey: String,
    image: Bitmap? = null
): CalorieOutput {

    val prompt = context.assets.open("prompts/scan_food.txt")
        .bufferedReader().use { it.readText() }
    val content = JSONArray()


    content.put(
        JSONObject()
            .put("type", "text")
            .put("text", prompt)
    )

    if (image != null) {
        val stream = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        val base64 = Base64.encodeToString(
            stream.toByteArray(),
            Base64.NO_WRAP
        )
        content.put(
            JSONObject()
                .put("type", "image_url")
                .put("image_url", JSONObject()
                    .put("url", "data:image/jpeg;base64,$base64"))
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

        val message = JSONObject(response)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
        if (!message.isNull("refusal")) {
            throw IllegalStateException(message.getString("refusal"))
        }
        val result = message.getString("content")
        return Json.decodeFromString<CalorieOutput>(result)
    } finally {
        connection.disconnect()
    }
}