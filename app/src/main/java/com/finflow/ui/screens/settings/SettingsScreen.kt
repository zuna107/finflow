package com.finflow.ui.screens.settings

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.finflow.data.local.AiEngineMode
import com.finflow.di.RepositoryModule
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.screens.dashboard.DashboardUiState
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: DashboardUiState,
    onBackClick: () -> Unit,
    onOpenWidgetSetup: () -> Unit,
    onOpenAiSetup: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aiMode by RepositoryModule.aiSettingsStore.currentMode.collectAsStateWithLifecycle()
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var cacheBytes by remember { mutableLongStateOf(calculateDirBytes(context.cacheDir)) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp)
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        SettingsTopBar(title = "Pengaturan", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Account Summary Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ColorSurface)
                        .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!uiState.userPhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = uiState.userPhotoUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(ColorPrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.userInitial,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = uiState.userFullName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextMain
                        )
                        if (uiState.userEmail.isNotBlank()) {
                            Text(
                                text = uiState.userEmail,
                                fontSize = 12.sp,
                                color = ColorTextMuted
                            )
                        }
                    }
                }

                // Main Settings Menu Group
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ColorSurface)
                        .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
                ) {
                    SettingsMenuRow(
                        title = "Widget",
                        subtitle = "Tambahkan pintasan 4x2 atau ringkasan 4x4",
                        trailingText = null,
                        showChevron = true,
                        onClick = onOpenWidgetSetup
                    )
                    HorizontalDivider(color = ColorBorder, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        title = "Scan AI & Mode Offline",
                        subtitle = if (aiMode == AiEngineMode.ON_DEVICE_OFFLINE) {
                            "Offline (Tanpa Internet)"
                        } else {
                            "Online (Otomatis & Akurat)"
                        },
                        trailingText = if (aiMode == AiEngineMode.ON_DEVICE_OFFLINE) "Offline" else "Online",
                        showChevron = true,
                        onClick = onOpenAiSetup
                    )
                    HorizontalDivider(color = ColorBorder, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        title = "Bersihkan Cache",
                        subtitle = "Hapus file ekspor sementara & cache gambar",
                        trailingText = formatCacheMb(cacheBytes),
                        showChevron = false,
                        onClick = {
                            clearCacheDir(context.cacheDir)
                            cacheBytes = calculateDirBytes(context.cacheDir)
                            Toast.makeText(context, "Cache berhasil dibersihkan", Toast.LENGTH_SHORT).show()
                        }
                    )
                    HorizontalDivider(color = ColorBorder, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsMenuRow(
                        title = "Tentang FinFlow",
                        subtitle = "Catatan keuangan pribadi & sinkronisasi cloud",
                        trailingText = "v1.0",
                        showChevron = true,
                        onClick = { showAboutDialog = true }
                    )
                }
            }

            // Bottom Logout Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(ColorSurface)
                    .border(1.dp, ColorBorder, RoundedCornerShape(100.dp))
                    .clickable { onLogoutClick() },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VectorIcon(icon = FinFlowIcon.LOGOUT, tint = ColorExpense, size = 18.dp)
                    Text(
                        text = "Log Out",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorExpense
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = ColorSurface,
            title = {
                Text("FinFlow v1.0", fontWeight = FontWeight.Bold, color = ColorTextMain)
            },
            text = {
                Text(
                    "Aplikasi pencatatan keuangan dengan dukungan Scan Struk AI, Voice Command, Hutang/Bon terpisah dari Cash, dan Widget Layar Utama.\n\nModel AI Offline berbasis Gemma tunduk pada Gemma Terms of Use (ai.google.dev/gemma/terms).",
                    fontSize = 13.sp,
                    color = ColorTextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Tutup", color = ColorPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}
