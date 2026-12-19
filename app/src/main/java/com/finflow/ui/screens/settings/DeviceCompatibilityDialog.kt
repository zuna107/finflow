package com.finflow.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.data.local.DeviceAiSpecChecker
import com.finflow.data.local.DeviceSpecReport
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
internal fun DeviceCompatibilityDialog(
    report: DeviceSpecReport,
    approxPackageMb: Int,
    onConfirmDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ColorSurface,
        title = {
            Text(
                text = "Spesifikasi Perangkat",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (report.isCompatible) {
                        "Perangkat memenuhi syarat untuk mengunduh (~$approxPackageMb MB)."
                    } else {
                        "Perangkat belum memenuhi syarat minimum."
                    },
                    fontSize = 13.sp,
                    color = ColorTextMuted
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ColorBgApp)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecCheckRow("RAM Perangkat", "${report.formattedRam()} (${DeviceAiSpecChecker.MIN_RAM_DISPLAY_LABEL})", report.ramOk)
                    SpecCheckRow("Memori Bebas", "${report.formattedStorage()} (Min. 1.0 GB)", report.storageOk)
                    SpecCheckRow("Arsitektur CPU", if (report.isArm64) "64-bit ARM64" else "Bukan ARM64", report.cpuOk)
                    SpecCheckRow("Versi Android", "API ${report.androidApi} (Min. 28)", report.apiOk)
                }
            }
        },
        confirmButton = {
            if (report.isCompatible) {
                TextButton(onClick = onConfirmDownload) {
                    Text("Lanjutkan Unduh", color = ColorPrimary, fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Mengerti", color = ColorPrimary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (report.isCompatible) {
                TextButton(onClick = onDismiss) {
                    Text("Batal", color = ColorTextMuted)
                }
            }
        }
    )
}

@Composable
private fun SpecCheckRow(label: String, value: String, isOk: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, color = ColorTextMuted)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMain)
        }
        Text(
            text = if (isOk) "Sesuai" else "Kurang",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isOk) ColorIncome else ColorExpense
        )
    }
}
