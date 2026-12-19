package com.finflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun SummaryMetricCard(
    label: String,
    amount: Double,
    icon: FinFlowIcon,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFFF4F6F9), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(icon = icon, tint = iconTint, size = 18.dp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = ColorTextMuted)
            Spacer(modifier = Modifier.width(5.dp))
            VectorIcon(icon = FinFlowIcon.INFO, tint = ColorTextMuted, size = 13.dp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = CurrencyFormatter.formatIdr(amount, useDotSeparator = false),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = ColorTextMain
        )
    }
}

