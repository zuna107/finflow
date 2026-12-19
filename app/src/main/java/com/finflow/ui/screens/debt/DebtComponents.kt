package com.finflow.ui.screens.debt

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Transaction
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter
import com.finflow.utils.DateUtils

@Composable
internal fun DebtSummaryCard(
    group: DebtViewModel.DebtGroupSummary,
    primaryTx: Transaction,
    isBonTab: Boolean,
    onClick: () -> Unit,
    onSettleClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val actionLabel = if (isBonTab) "Bayar Bon" else "Catat Pelunasan"
    val statusLabel = if (group.totalPaid > 0.0) {
        "Terbayar ${CurrencyFormatter.formatIdr(group.totalPaid, useDotSeparator = true)}"
    } else {
        "Belum lunas"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorSurface, RoundedCornerShape(18.dp))
            .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(ColorSecondaryBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(
                    icon = FinFlowIcon.BOOK_OPEN,
                    tint = ColorTextMain,
                    size = 18.dp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryTx.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val walletText = primaryTx.walletName ?: "Tanpa Wallet"
                Text(
                    text = "${DateUtils.formatMonthDayYear(primaryTx.date)} • $walletText",
                    fontSize = 12.sp,
                    color = ColorTextMuted,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = CurrencyFormatter.formatIdr(group.remaining, useDotSeparator = true),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = ColorBorder.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = statusLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ColorTextMuted
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ColorSurface)
                        .border(1.dp, ColorBorder, RoundedCornerShape(10.dp))
                        .clickable { onSettleClick() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorTextMain
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onDeleteClick() },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(
                        icon = FinFlowIcon.TRASH,
                        tint = ColorTextMuted,
                        size = 15.dp
                    )
                }
            }
        }
    }
}
