package com.example.free_cals

import android.media.AudioAttributes
import android.util.Log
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
import com.google.mlkit.genai.prompt.Feature
import com.google.mlkit.genai.texttospeech.SpeechSynthesis
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerRequest
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerResponse
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerOptions
import com.google.mlkit.genai.texttospeech.speechSynthesizerOptions // if using the DSL helper

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import com.google.mlkit.genai.texttospeech.*
import kotlinx.coroutines.flow.collect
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

@Composable
fun playAudioButton() {
    val scope = rememberCoroutineScope()

    var output by remember { mutableStateOf("Press the microphone") }
    var playingAudio by remember { mutableStateOf(false) }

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
            enabled = !playingAudio,
            onClick = {
                scope.launch {

                    playingAudio = true
                    output = "Starting..."

                    try {

                        playAudio { message ->
                            output = message
                            Log.d("TTS_DEBUG", message)
                        }

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: LinkageError) {
                        output = "${e.javaClass.simpleName}\n${e.message}"
                        Log.e("TTS_DEBUG", "Dependency error", e)

                    } catch (e: Exception) {
                        output = "${e.javaClass.simpleName}\n${e.message}"
                        Log.e("TTS_DEBUG", "Playback failed", e)

                    } finally {
                        playingAudio = false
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

suspend fun playAudio(onStatus: (String) -> Unit) {

    val options = speechSynthesizerOptions(Locale.US) {}
    val client = SpeechSynthesis.getClient(options)

    try {

        onStatus("Checking available voices...")

        val englishVoice = client.getSupportedVoices(Locale.US).firstOrNull()
            ?: error("No supported English voices found")

        val voiceStatus = client.checkStatus(englishVoice)

        if (voiceStatus.status == FeatureStatus.DOWNLOADABLE) {

            onStatus("Downloading voice...")

            client.download(englishVoice).collect { status ->

                when (status) {

                    is DownloadStatus.DownloadStarted -> {
                        onStatus("Download started")
                    }

                    is DownloadStatus.DownloadProgress -> {
                        onStatus("Downloading voice...")
                    }

                    is DownloadStatus.DownloadCompleted -> {
                        onStatus("Download completed")
                    }

                    is DownloadStatus.DownloadFailed -> {
                        error("Voice download failed")
                    }

                    else -> Unit
                }
            }
        }

        val currentStatus = client.checkStatus(englishVoice)

        when (currentStatus.status) {

            FeatureStatus.AVAILABLE -> {
                onStatus("Voice available")
            }

            FeatureStatus.DOWNLOADING -> {
                error("Voice is still downloading")
            }

            else -> {
                error("Voice unavailable: ${currentStatus.unavailableReason}")
            }
        }

        val text = "I have logged your calories"

        val request = SpeechSynthesizerRequest(
            input = SpeechSynthesizerRequest.Input.Text(
                text,
                englishVoice
            ),
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
            queueMode = SpeechSynthesizerRequest.QueueMode.QUEUE_FLUSH
        )

        onStatus("Speaking...")

        client.synthesize(request).collect { response ->

            when (response) {

                is SpeechSynthesizerResponse.StatusUpdate -> {

                    when (response.status) {

                        SpeechSynthesizerResponse.Status.DONE -> {
                            onStatus("Playback finished")
                        }

                        SpeechSynthesizerResponse.Status.STOP -> {
                            onStatus("Playback stopped")
                        }

                        else -> {
                            onStatus("Playback: ${response.status}")
                        }
                    }
                }

                is SpeechSynthesizerResponse.AudioAvailable -> {
                    println("Audio chunk: ${response.audio.size} bytes")
                }

                is SpeechSynthesizerResponse.RangeStart -> {
                    onStatus(
                        "Speaking: ${text.substring(response.start, response.end)}"
                    )
                }

                is SpeechSynthesizerResponse.Error -> {
                    error("Speech error: ${response.errorCode}")
                }
            }
        }

    } finally {
        client.close()
    }
}