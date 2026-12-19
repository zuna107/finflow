package com.finflow.ui.screens.report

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
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorExpenseBg
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorIncomeBg
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.DateUtils
import com.finflow.utils.ExportScope

@Composable
fun ExportReportSheet(
    year: Int,
    month: Int,
    onSelectScope: (ExportScope) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val periodLabel = DateUtils.formatMonthYear(year, month)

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
                        text = "Export Report",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextMain
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pilih data bulan $periodLabel (CSV)",
                        fontSize = 13.sp,
                        color = ColorTextMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .border(1.dp, ColorBorder, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(icon = FinFlowIcon.CLOSE, tint = ColorTextMain, size = 16.dp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ExportOptionRow(
                title = "Export Pengeluaran",
                subtitle = "Hanya transaksi pengeluaran bulan ini",
                icon = FinFlowIcon.WALLET,
                iconBg = ColorExpenseBg,
                iconTint = ColorExpense,
                onClick = { onSelectScope(ExportScope.EXPENSES) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            ExportOptionRow(
                title = "Export Pemasukan",
                subtitle = "Hanya transaksi pemasukan bulan ini",
                icon = FinFlowIcon.COINS_INCOME,
                iconBg = ColorIncomeBg,
                iconTint = ColorIncome,
                onClick = { onSelectScope(ExportScope.INCOME) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            ExportOptionRow(
                title = "Export Keduanya",
                subtitle = "Gabungan pengeluaran & pemasukan bulan ini",
                icon = FinFlowIcon.DOWNLOAD,
                iconBg = ColorSecondaryBg,
                iconTint = ColorTextMain,
                onClick = { onSelectScope(ExportScope.BOTH) }
            )

            Spacer(modifier = Modifier.navigationBarsPadding().height(12.dp))
        }
    }
}

@Composable
private fun ExportOptionRow(
    title: String,
    subtitle: String,
    icon: FinFlowIcon,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ColorSurface)
            .border(1.dp, ColorBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(iconBg, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(icon = icon, tint = iconTint, size = 20.dp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorTextMain
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ColorTextMuted
            )
        }
        VectorIcon(icon = FinFlowIcon.CHEVRON_RIGHT, tint = ColorTextMuted, size = 16.dp)
    }
}
