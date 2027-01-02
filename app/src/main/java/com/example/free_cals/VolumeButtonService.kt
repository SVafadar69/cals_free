package com.example.free_cals

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.KeyguardManager
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.*

class VolumeButtonService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var playbackJob: Job? = null

    override fun onServiceConnected() {
        super.onServiceConnected()

        Log.e("LOCK_TEST", "SERVICE CONNECTED")

        val info = serviceInfo

        info.flags = info.flags or
                AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS

        serviceInfo = info

        Log.e("LOCK_TEST", "Flags: \${info.flags}")
        Log.e("LOCK_TEST", "Capabilities: \${info.capabilities}")
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {

        if (
            event.keyCode == KeyEvent.KEYCODE_VOLUME_UP &&
            event.action == KeyEvent.ACTION_DOWN &&
            event.repeatCount == 0
        ) {

            Log.e("LOCK_TEST", "1. Volume Up detected")

            val keyguardManager =
                getSystemService(KEYGUARD_SERVICE) as KeyguardManager

            if (keyguardManager.isKeyguardLocked) {

                Log.e("LOCK_TEST", "2. Phone locked")

                if (playbackJob?.isActive == true) {
                    Log.e("LOCK_TEST", "Playback already active")
                    return false
                }

                playbackJob = scope.launch {

                    try {

                        Log.e("LOCK_TEST", "3. Calling playAudio")

                        playAudio { message ->
                            Log.e("LOCK_TEST", "TTS: $message")
                        }

                        Log.e("LOCK_TEST", "4. Playback function finished")

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: LinkageError) {
                        Log.e("LOCK_TEST", "Dependency error", e)

                    } catch (e: Exception) {
                        Log.e("LOCK_TEST", "Playback exception", e)
                    }
                }
            }
        }

        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        Log.e("LOCK_TEST", "SERVICE INTERRUPTED")
    }

    override fun onDestroy() {
        Log.e("LOCK_TEST", "SERVICE DESTROYED")
        scope.cancel()
        super.onDestroy()
    }
}