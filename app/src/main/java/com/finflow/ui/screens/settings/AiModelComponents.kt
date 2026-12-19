package com.finflow.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.data.local.LocalLlmModelSpec
import com.finflow.data.remote.ModelDownloadState
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
internal fun AiModeOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    trailingHint: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMain)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = ColorTextMuted)
        }
        if (!trailingHint.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = trailingHint, fontSize = 12.sp, color = ColorTextMuted)
        }
        Spacer(modifier = Modifier.width(12.dp))
        RadioIndicator(selected = selected)
    }
}

@Composable
private fun RadioIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 6.dp else 1.5.dp,
                color = if (selected) ColorPrimary else ColorBorder,
                shape = CircleShape
            )
            .background(ColorSurface)
    )
}

@Composable
internal fun OfflineModelPackageRow(
    spec: LocalLlmModelSpec,
    downloadState: ModelDownloadState,
    onRequestDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteModel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ColorSurface)
            .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (downloadState) {
            is ModelDownloadState.Downloading -> {
                val pct = (downloadState.progress * 100).toInt().coerceIn(0, 100)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mengunduh ${downloadState.downloadedMb} / ${downloadState.totalMb} MB ($pct%)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorTextMain
                    )
                    Text(
                        text = "Batal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorExpense,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCancelDownload() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                LinearProgressIndicator(
                    progress = { downloadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(100.dp)),
                    color = ColorPrimary,
                    trackColor = ColorSecondaryBg
                )
            }

            is ModelDownloadState.Ready -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Paket Offline", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMain)
                        Text("${downloadState.sizeMb} MB tersimpan", fontSize = 12.sp, color = ColorTextMuted)
                    }
                    Text(
                        text = "Hapus",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorExpense,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDeleteModel() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            is ModelDownloadState.Error -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Paket Offline", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMain)
                        Text(downloadState.message, fontSize = 12.sp, color = ColorExpense)
                    }
                    Text(
                        text = "Ulangi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onRequestDownload() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            ModelDownloadState.NotDownloaded -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRequestDownload() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Unduh Paket Offline", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMain)
                        Text("Ukuran ~${spec.approxSizeMb} MB", fontSize = 12.sp, color = ColorTextMuted)
                    }
                    Text(
                        text = "Unduh",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorPrimary
                    )
                }
            }
        }
    }
}
