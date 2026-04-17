package com.example.wowlao

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class Translator {

    suspend fun translate(englishText: String): String = withContext(Dispatchers.IO) {
        val connection = URL("https://openrouter.ai/api/v1/chat/completions")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "Bearer ${BuildConfig.OPENROUTER_API_KEY}")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val body = JSONObject().apply {
                put("model", "anthropic/claude-3-haiku")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "Translate the following English text to Thai. Return only the Thai translation, nothing else.")
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", englishText)
                    })
                })
            }

            OutputStreamWriter(connection.outputStream).use { it.write(body.toString()) }

            if (connection.responseCode != 200) {
                val error = connection.errorStream?.bufferedReader()?.readText() ?: ""
                throw Exception("Translation failed (HTTP ${connection.responseCode}): $error")
            }

            val response = connection.inputStream.bufferedReader().readText()
            JSONObject(response)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } finally {
            connection.disconnect()
        }
    }
}
