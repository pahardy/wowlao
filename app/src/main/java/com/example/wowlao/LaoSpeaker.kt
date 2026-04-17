package com.example.wowlao

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LaoSpeaker(private val context: Context) {

    private var player: MediaPlayer? = null

    suspend fun speak(laoText: String) {
        val audioBytes = fetchAudio(laoText)
        val file = writeTempFile(audioBytes)
        playAudio(file)
    }

    private suspend fun fetchAudio(text: String): ByteArray = withContext(Dispatchers.IO) {
        val connection = URL(
            "https://texttospeech.googleapis.com/v1/text:synthesize?key=${BuildConfig.GOOGLE_TTS_API_KEY}"
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val body = JSONObject().apply {
                put("input", JSONObject().put("text", text))
                put("voice", JSONObject().apply {
                    put("languageCode", "th-TH")
                    put("name", "th-TH-Standard-A")
                    put("ssmlGender", "FEMALE")
                })
                put("audioConfig", JSONObject().put("audioEncoding", "MP3"))
            }

            OutputStreamWriter(connection.outputStream).use { it.write(body.toString()) }

            if (connection.responseCode != 200) {
                val error = connection.errorStream?.bufferedReader()?.readText() ?: ""
                throw Exception("TTS request failed (HTTP ${connection.responseCode}): $error")
            }

            val response = connection.inputStream.bufferedReader().readText()
            val base64Audio = JSONObject(response).getString("audioContent")
            Base64.decode(base64Audio, Base64.DEFAULT)
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun writeTempFile(bytes: ByteArray): File = withContext(Dispatchers.IO) {
        File(context.cacheDir, "lao_speech.mp3").also { it.writeBytes(bytes) }
    }

    private suspend fun playAudio(file: File) = suspendCancellableCoroutine { continuation ->
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                release()
                player = null
                continuation.resume(Unit)
            }
            setOnErrorListener { _, _, _ ->
                release()
                player = null
                continuation.resumeWithException(Exception("Audio playback failed."))
                true
            }
            prepare()
            start()
        }
        continuation.invokeOnCancellation {
            player?.release()
            player = null
        }
    }

    fun release() {
        player?.release()
        player = null
    }
}
