package com.finflow.ui.screens.transaction

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSecondaryBg
import kotlin.math.abs
import kotlin.math.sin

@Composable
internal fun VoiceWaveformIndicator(
    isListening: Boolean,
    voiceLevel: Float
) {
    val activeAudioTarget = if (isListening && voiceLevel >= VOICE_SPEAKING_THRESHOLD) voiceLevel else 0f
    val smoothLevel by animateFloatAsState(
        targetValue = activeAudioTarget,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "voiceAmplitude"
    )
    val isSpeaking = smoothLevel > 0.08f
    val waveTransition = rememberInfiniteTransition(label = "voiceWavePhase")
    val phase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhaseAngle"
    )

    val barCount = 10
    val envelopes = listOf(0.35f, 0.58f, 0.85f, 0.72f, 1.0f, 0.90f, 0.75f, 0.88f, 0.55f, 0.35f)
    Box(
        modifier = Modifier.height(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (idx in 0 until barCount) {
                val targetHeightDp = if (isSpeaking) {
                    val ripple = 0.45f + 0.55f * abs(sin(phase - idx * 0.62f))
                    val dynamicDp = 5f + (29f * smoothLevel * envelopes[idx] * ripple)
                    dynamicDp.coerceIn(5f, 34f).dp
                } else {
                    5.dp
                }
                val animatedHeight by animateDpAsState(
                    targetValue = targetHeightDp,
                    animationSpec = tween(durationMillis = if (isSpeaking) 90 else 180),
                    label = "dotBarHeight_$idx"
                )
                val dotColor = when {
                    isSpeaking && idx in 2..7 -> ColorPrimary
                    isSpeaking -> ColorPrimary.copy(alpha = 0.55f)
                    isListening -> ColorPrimary.copy(alpha = 0.45f)
                    else -> ColorBorder
                }
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(animatedHeight)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

@Composable
internal fun ParsedBadgeChip(text: String) {
    Box(
        modifier = Modifier
            .background(ColorSecondaryBg, RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF475569)
        )
    }
}
