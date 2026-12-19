package com.finflow.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun AddTransactionSheet(
    onScanReceiptClick: () -> Unit,
    onVoiceCommandClick: () -> Unit,
    onManualEntryClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(ColorSurface)
                .clickable(
                    enabled = false,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 44.dp, height = 4.dp)
                    .background(ColorBorder, RoundedCornerShape(100.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Add Transaction",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextMain
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "How would you like to add?",
                        fontSize = 13.sp,
                        color = ColorTextMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ColorSecondaryBg)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(
                        icon = FinFlowIcon.CLOSE,
                        tint = ColorTextMuted,
                        size = 16.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Option 1: Scan Receipt (without sparkle stars)
            AddOptionCard(
                title = "Scan Receipt",
                subtitle = "AI will auto-fill everything for you",
                icon = FinFlowIcon.CAMERA,
                iconBg = ColorPrimaryLight,
                iconTint = ColorPrimary,
                borderColor = ColorBorder,
                onClick = onScanReceiptClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Option 2: Voice Command (without sparkle stars, subtitle "Say something")
            AddOptionCard(
                title = "Voice Command",
                subtitle = "Say something",
                icon = FinFlowIcon.MIC,
                iconBg = Color(0xFFE0F7FA),
                iconTint = Color(0xFF0081A7),
                borderColor = ColorBorder,
                onClick = onVoiceCommandClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Option 3: Manual Entry
            AddOptionCard(
                title = "Manual Entry",
                subtitle = "Type your transaction details in",
                icon = FinFlowIcon.PENCIL,
                iconBg = ColorSecondaryBg,
                iconTint = ColorTextMain,
                borderColor = ColorBorder,
                onClick = onManualEntryClick
            )

            Spacer(modifier = Modifier.navigationBarsPadding().height(12.dp))
        }
    }
}

@Composable
private fun AddOptionCard(
    title: String,
    subtitle: String,
    icon: FinFlowIcon,
    iconBg: Color,
    iconTint: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ColorSurface)
            .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(iconBg, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(
                icon = icon,
                tint = iconTint,
                size = 22.dp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = ColorTextMuted
            )
        }
    }
}
