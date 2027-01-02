package com.example.free_cals

import android.Manifest
import android.os.Bundle
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.example.caloriescanner.PermissionManager

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.*

import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()

        //CalorieScreen(transcript)
        //setContent {MainTab()}
        setContent{MicrophoneButton()}
        //setContent {MaterialTheme {MicrophoneScreen()}}
        //geminiScreen()
        //googleSearchScreen()
        //geminiVisionScreen()
        //openAIScreen()
        //exaScreen()
        //setContent {CalorieScreen()}

    }

}