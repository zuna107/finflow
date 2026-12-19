package com.finflow.ui.navigation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat

@Composable
fun rememberVoiceRecognizerLauncher(
    context: Context,
    onSpeechResult: (String) -> Unit,
    onListeningStateChange: (Boolean) -> Unit,
    onRmsChanged: (Float) -> Unit = {}
): () -> Unit {
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        onRmsChanged(-2f)
        onListeningStateChange(false)
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onSpeechResult(spoken)
            }
        }
    }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else null
    }

    DisposableEffect(recognizer) {
        onDispose {
            recognizer?.destroy()
        }
    }

    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Katakan transaksi Anda...")
        }

        if (recognizer != null) {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onListeningStateChange(true)
                    onRmsChanged(-2f)
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {
                    onRmsChanged(rmsdB)
                }
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    onRmsChanged(-2f)
                    onListeningStateChange(false)
                }
                override fun onError(error: Int) {
                    onRmsChanged(-2f)
                    onListeningStateChange(false)
                    if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || error == SpeechRecognizer.ERROR_CLIENT) {
                        try {
                            speechLauncher.launch(intent)
                        } catch (_: Exception) {}
                    }
                }
                override fun onResults(results: Bundle?) {
                    onRmsChanged(-2f)
                    onListeningStateChange(false)
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        onSpeechResult(spoken)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            Handler(Looper.getMainLooper()).post {
                try {
                    onListeningStateChange(true)
                    recognizer.startListening(intent)
                } catch (_: Exception) {
                    try {
                        speechLauncher.launch(intent)
                    } catch (_: Exception) {
                        onListeningStateChange(false)
                        Toast.makeText(context, "Voice input tidak tersedia", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            try {
                onListeningStateChange(true)
                speechLauncher.launch(intent)
            } catch (_: Exception) {
                onListeningStateChange(false)
                Toast.makeText(context, "Voice input tidak tersedia", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListening()
        } else {
            onListeningStateChange(false)
            Toast.makeText(context, "Izin mikrofon diperlukan untuk perintah suara", Toast.LENGTH_SHORT).show()
        }
    }

    return {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}
