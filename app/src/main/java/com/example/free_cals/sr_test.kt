package com.example.free_cals

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.mlkit.genai.speechrecognition.*
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.audio.AudioSource

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import java.util.Locale

@Composable
fun MicrophoneButton() {

    val scope = rememberCoroutineScope()

    var output by remember { mutableStateOf("Press the microphone") }
    var recording by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = output,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(24.dp)
        )

        IconButton(
            modifier = Modifier.offset(y = 100.dp),
            enabled = !recording,
            onClick = {

                scope.launch {

                    recording = true
                    output = "Checking model status..."

                    try {

                        recordAudio { message ->
                            output = message
                        }

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {
                        output = "Error: ${e.javaClass.simpleName}\n${e.message}"

                    } finally {
                        recording = false
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Microphone",
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

suspend fun recordAudio(onResult: (String) -> Unit) {

    val options = speechRecognizerOptions {
        locale = Locale.US
        preferredMode = SpeechRecognizerOptions.Mode.MODE_ADVANCED
    }

    val speechRecognizer = SpeechRecognition.getClient(options)

    try {

        val status = speechRecognizer.checkStatus()

        when (status) {

            FeatureStatus.DOWNLOADABLE -> {

                onResult("Model available for download")

                speechRecognizer.download().collect { downloadStatus ->

                    when (downloadStatus) {

                        is DownloadStatus.DownloadStarted -> {
                            onResult("Model download started")
                        }

                        is DownloadStatus.DownloadProgress -> {
                            onResult("Downloading model...")
                        }

                        is DownloadStatus.DownloadCompleted -> {
                            onResult("Model downloaded successfully")
                        }

                        is DownloadStatus.DownloadFailed -> {
                            error("Model download failed")
                        }
                    }
                }

                if (speechRecognizer.checkStatus() == FeatureStatus.AVAILABLE) {

                    onResult("Model downloaded successfully\nListening...")

                    startMyRecognition(speechRecognizer, onResult)

                } else {
                    onResult("Model downloaded but not yet available")
                }
            }

            FeatureStatus.AVAILABLE -> {

                onResult("Model already downloaded\nListening...")

                startMyRecognition(speechRecognizer, onResult)
            }

            FeatureStatus.DOWNLOADING -> {
                onResult("Model is currently downloading")
            }

            FeatureStatus.UNAVAILABLE -> {
                onResult("Speech recognition model unavailable on this device")
            }

            else -> {
                onResult("Unknown model status: $status")
            }
        }

    } finally {
        speechRecognizer.close()
    }
}

suspend fun startMyRecognition(
    recognizer: SpeechRecognizer,
    onResult: (String) -> Unit
) {

    val mic = AudioSource.fromMic()

    try {

        val request = speechRecognizerRequest {
            audioSource = mic
        }

        recognizer.startRecognition(request).first { response ->

            when (response) {

                is SpeechRecognizerResponse.PartialTextResponse -> {

                    onResult("Listening...\n${response.text}")
                    false
                }

                is SpeechRecognizerResponse.FinalTextResponse -> {

                    onResult("Final transcription:\n${response.text}")
                    true
                }

                is SpeechRecognizerResponse.ErrorResponse -> {

                    onResult("Recognition error:\n${response.e.message}")
                    true
                }

                is SpeechRecognizerResponse.CompletedResponse -> {

                    onResult("Recognition completed without a final transcript")
                    true
                }

                else -> false
            }
        }

    } finally {
        mic.close()
    }
}