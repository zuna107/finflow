package com.finflow.ui.screens.wallet

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.ui.theme.parseHexColor
import java.util.Locale

private val EXTRA_COLOR_SWATCHES = listOf(
    "#0081A7",
    "#15803D",
    "#7C3AED",
    "#9F1239",
    "#334155",
    "#0E7490"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WalletColorPickerDialog(
    initialHex: String,
    onConfirmColor: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialHsv = remember(initialHex) {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(parseHexColor(initialHex).toArgb(), hsv)
        hsv
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1].coerceIn(0.15f, 1f)) }
    var brightness by remember { mutableFloatStateOf(initialHsv[2].coerceIn(0.18f, 0.90f)) }

    val previewHex = remember(hue, saturation, brightness) {
        val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
        String.format(Locale.US, "#%06X", 0xFFFFFF and argb)
    }
    val previewColor = parseHexColor(previewHex)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(ColorSurface)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilih Warna Custom",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, ColorBorder, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(icon = FinFlowIcon.CLOSE, tint = ColorTextMain, size = 14.dp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(previewColor, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VectorIcon(icon = FinFlowIcon.WALLET, tint = Color.White, size = 18.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Preview Wallet",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
                Text(
                    text = previewHex,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("WARNA (HUE)", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMuted)
            Slider(
                value = hue,
                onValueChange = { hue = it },
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(thumbColor = previewColor, activeTrackColor = previewColor)
            )

            Text("KEPEKATAN", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMuted)
            Slider(
                value = saturation,
                onValueChange = { saturation = it },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(thumbColor = previewColor, activeTrackColor = previewColor)
            )

            Text("KECERAHAN", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMuted)
            Slider(
                value = brightness,
                onValueChange = { brightness = it },
                valueRange = 0.15f..0.90f,
                colors = SliderDefaults.colors(thumbColor = previewColor, activeTrackColor = previewColor)
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EXTRA_COLOR_SWATCHES.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .clickable {
                                val hsv = FloatArray(3)
                                AndroidColor.colorToHSV(parseHexColor(hex).toArgb(), hsv)
                                hue = hsv[0]
                                saturation = hsv[1]
                                brightness = hsv[2]
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AppPrimaryButton(
                text = "Gunakan Warna",
                backgroundColor = ColorPrimary,
                onClick = { onConfirmColor(previewHex) }
            )
        }
    }
}
