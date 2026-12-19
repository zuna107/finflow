package com.finflow.widget

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finflow.MainActivity
import com.finflow.di.RepositoryModule
import com.finflow.ui.navigation.rememberVoiceRecognizerLauncher
import com.finflow.ui.screens.transaction.TransactionViewModel
import com.finflow.ui.screens.transaction.VoiceCommandPopup
import com.finflow.ui.theme.FinFlowTheme

class QuickVoiceActivity : ComponentActivity() {

    private val transactionViewModel: TransactionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RepositoryModule.init(applicationContext)

        if (!RepositoryModule.authRepository.isLoggedIn.value) {
            Toast.makeText(this, "Masuk ke akun FinFlow terlebih dahulu", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        setContent {
            FinFlowTheme {
                val txState by transactionViewModel.uiState.collectAsStateWithLifecycle()
                var directSaveError by remember { mutableStateOf<String?>(null) }

                val launchVoice = rememberVoiceRecognizerLauncher(
                    context = this,
                    onSpeechResult = { text ->
                        directSaveError = null
                        transactionViewModel.onVoiceTranscriptChange(text)
                    },
                    onListeningStateChange = transactionViewModel::onVoiceListeningChange,
                    onRmsChanged = transactionViewModel::onVoiceLevelChange
                )

                LaunchedEffect(Unit) {
                    transactionViewModel.onVoiceCommandOptionClick()
                    launchVoice()
                }

                VoiceCommandPopup(
                    voiceState = txState.voicePopup,
                    onStartListeningClick = {
                        directSaveError = null
                        transactionViewModel.onVoiceListeningChange(true)
                        launchVoice()
                    },
                    onTranscriptPresetClick = transactionViewModel::onVoiceTranscriptChange,
                    onReviewTransactionClick = {
                        val spoken = txState.voicePopup.transcript
                        val intent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra(FinFlowWidgetUpdater.EXTRA_WIDGET_ACTION, FinFlowWidgetUpdater.ACTION_OPEN_VOICE_REVIEW)
                            putExtra(FinFlowWidgetUpdater.EXTRA_VOICE_TRANSCRIPT, spoken)
                        }
                        startActivity(intent)
                        finish()
                    },
                    onDirectSaveClick = {
                        transactionViewModel.saveVoiceTransactionDirectly(
                            onSaved = {
                                FinFlowWidgetUpdater.updateAllWidgets(applicationContext)
                                Toast.makeText(this, "Transaksi tersimpan", Toast.LENGTH_SHORT).show()
                                finish()
                            },
                            onError = { msg -> directSaveError = msg }
                        )
                    },
                    directSaveError = directSaveError,
                    onDismiss = { finish() }
                )
            }
        }
    }
}
