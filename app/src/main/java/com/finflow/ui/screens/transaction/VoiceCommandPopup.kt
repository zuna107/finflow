package com.finflow.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AppOutlineButton
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun VoiceCommandPopup(
    voiceState: VoicePopupState,
    onStartListeningClick: () -> Unit,
    onTranscriptPresetClick: (String) -> Unit,
    onReviewTransactionClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onDirectSaveClick: (() -> Unit)? = null,
    directSaveError: String? = null
) {
    val isListening = voiceState.isListening
    val parsed = voiceState.parsedResult
    val hasData = !voiceState.transcript.isBlank() && parsed != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(328.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ColorSurface)
                .border(1.dp, ColorBorder, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Interactive Microphone Circle
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(ColorPrimaryLight)
                    .then(if (isListening) Modifier.border(2.dp, ColorPrimary, CircleShape) else Modifier)
                    .clickable { onStartListeningClick() },
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(
                    icon = FinFlowIcon.MIC,
                    tint = ColorPrimary,
                    size = 30.dp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isListening) "Mendengarkan... Silakan bicara" else if (hasData) "Ketuk mikrofon untuk rekam ulang" else "Ketuk mikrofon untuk bicara",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isListening) ColorPrimary else ColorTextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            VoiceWaveformIndicator(
                isListening = isListening,
                voiceLevel = voiceState.voiceLevel
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (!hasData) {
                // Clean empty state before speaking
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Text(
                        text = "Silakan bicara untuk mencatat transaksi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorTextMuted
                    )
                }
            } else {
                // Detected Voice Transcript Quote
                Text(
                    text = "\"${voiceState.transcript}\"",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // AI PARSED TRANSACTION Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                        .border(1.dp, ColorBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "AI PARSED TRANSACTION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorTextMuted,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = parsed.merchant,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextMain
                        )
                        val isBonNoWallet = parsed.category.equals("Bon", ignoreCase = true) && parsed.suggested_wallet == null
                        val isHutangRepayment = parsed.category.equals("Hutang", ignoreCase = true) &&
                            voiceState.transcript.contains("bayar", ignoreCase = true)
                        val isPositive = parsed.is_income || isBonNoWallet || isHutangRepayment
                        val signPrefix = if (isPositive) "+" else "-"
                        Text(
                            text = "$signPrefix${CurrencyFormatter.formatIdr(parsed.total_amount, useDotSeparator = true)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) ColorIncome else ColorTextMain
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ParsedBadgeChip(text = parsed.category)
                        if (!parsed.suggested_wallet.isNullOrBlank()) {
                            ParsedBadgeChip(text = parsed.suggested_wallet)
                        }
                    }
                }

                if (!directSaveError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = directSaveError,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorExpense,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (onDirectSaveClick != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppOutlineButton(
                            text = "Edit Detail",
                            onClick = onReviewTransactionClick,
                            modifier = Modifier.weight(1f)
                        )
                        AppPrimaryButton(
                            text = "Simpan",
                            onClick = onDirectSaveClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        )
                    }
                } else {
                    AppPrimaryButton(
                        text = "Review Transaction",
                        onClick = onReviewTransactionClick,
                        trailingIcon = FinFlowIcon.ARROW_RIGHT
                    )
                }
            }
        }
    }
}
