package com.finflow.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finflow.data.local.AiEngineMode
import com.finflow.data.local.DeviceAiSpecChecker
import com.finflow.data.local.DeviceSpecReport
import com.finflow.data.local.LocalLlmModelSpec
import com.finflow.data.remote.ModelDownloadState
import com.finflow.di.RepositoryModule
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface

@Composable
fun AiModelSetupScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = RepositoryModule.aiSettingsStore
    val downloader = RepositoryModule.localModelDownloader
    val scanner = RepositoryModule.onDeviceReceiptScanner

    val currentMode by store.currentMode.collectAsStateWithLifecycle()
    val downloadState by downloader.state.collectAsStateWithLifecycle()
    val spec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC

    var specDialogReport by remember { mutableStateOf<DeviceSpecReport?>(null) }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(Unit) {
        downloader.refreshStatus(spec)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp)
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        SettingsTopBar(title = "Mode AI", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ColorSurface)
                    .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
            ) {
                AiModeOptionRow(
                    title = "Online",
                    subtitle = "AI Cloud, butuh internet",
                    selected = currentMode == AiEngineMode.CLOUD_API,
                    onClick = {
                        store.setMode(AiEngineMode.CLOUD_API)
                        scanner.unloadModel()
                    }
                )
                HorizontalDivider(
                    color = ColorBorder,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                AiModeOptionRow(
                    title = "Offline",
                    subtitle = "Lokal di perangkat, tanpa internet",
                    selected = currentMode == AiEngineMode.ON_DEVICE_OFFLINE,
                    trailingHint = if (downloadState is ModelDownloadState.Ready) null else "Belum diunduh",
                    onClick = {
                        if (!store.setMode(AiEngineMode.ON_DEVICE_OFFLINE)) {
                            specDialogReport = DeviceAiSpecChecker.inspect(context)
                        }
                    }
                )
            }

            OfflineModelPackageRow(
                spec = spec,
                downloadState = downloadState,
                onRequestDownload = { specDialogReport = DeviceAiSpecChecker.inspect(context) },
                onCancelDownload = { downloader.cancelDownload(spec) },
                onDeleteModel = {
                    downloader.deleteModel(spec) { scanner.unloadModel() }
                    Toast.makeText(context, "Paket offline dihapus", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    specDialogReport?.let { report ->
        DeviceCompatibilityDialog(
            report = report,
            approxPackageMb = spec.approxSizeMb,
            onConfirmDownload = {
                specDialogReport = null
                downloader.startDownload(spec)
            },
            onDismiss = { specDialogReport = null }
        )
    }
}
