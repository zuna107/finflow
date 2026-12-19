package com.finflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun ScanningPopup(
    modifier: Modifier = Modifier,
    isOfflineMode: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(324.dp)
                .background(ColorSurface, RoundedCornerShape(24.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(44.dp),
                color = ColorPrimary,
                trackColor = ColorPrimaryLight,
                strokeWidth = 4.dp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (isOfflineMode) "Memindai Offline..." else "Magic Scanning...",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isOfflineMode) {
                    "AI Offline sedang membaca detail transaksi langsung di HP Anda"
                } else {
                    "AI sedang membaca & mencatat struk atau bukti pembayaran"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = ColorTextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
