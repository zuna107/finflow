package com.finflow.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.R
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorPrimary
import com.finflow.utils.CurrencyFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun QuickActionsPreviewCard(
    balance: Double,
    income: Double = 0.0,
    expense: Double = 0.0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1D2D44))
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("Total Saldo", fontSize = 11.sp, color = Color(0xFF94A3B8))
                Text(
                    text = CurrencyFormatter.formatIdr(balance, showSign = false, useDotSeparator = true),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = CurrencyFormatter.formatSignedIdr(income, isPositivePrefix = true, useDotSeparator = true),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF34D399)
                    )
                    Text(
                        text = "  ·  ",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = CurrencyFormatter.formatSignedIdr(expense, isPositivePrefix = false, useDotSeparator = true),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFCA5A5)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "FinFlow",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0x26FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh",
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // 3 Dark elevated action tiles (BRImo 4x2 style matching FinFlow 4x4 dark theme)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionPreviewTile(
                label = "Scan Struk",
                icon = FinFlowIcon.CAMERA,
                modifier = Modifier.weight(1f)
            )
            QuickActionPreviewTile(
                label = "Voice",
                icon = FinFlowIcon.MIC,
                modifier = Modifier.weight(1f)
            )
            QuickActionPreviewTile(
                label = "Manual",
                icon = FinFlowIcon.PENCIL,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionPreviewTile(
    label: String,
    icon: FinFlowIcon,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x1CFFFFFF))
            .border(1.dp, Color(0x1EFFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        VectorIcon(icon = icon, tint = Color.White, size = 21.dp)
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF1F5F9),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun OverviewPreviewCard(
    balance: Double,
    income: Double,
    expense: Double,
    recentTxs: List<Transaction>,
    modifier: Modifier = Modifier
) {
    val idLocale = Locale.forLanguageTag("id-ID")
    val today = LocalDate.now()
    val dayName = today.format(DateTimeFormatter.ofPattern("EEEE", idLocale))
        .replaceFirstChar { it.uppercase() }
    val monthYear = today.format(DateTimeFormatter.ofPattern("MMM yyyy", idLocale))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1D2D44))
                )
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(text = dayName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFCBD5E1))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = today.dayOfMonth.toString(),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 46.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = monthYear,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("Total Saldo", fontSize = 11.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = CurrencyFormatter.formatIdr(balance, showSign = false, useDotSeparator = true),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = CurrencyFormatter.formatSignedIdr(income, isPositivePrefix = true, useDotSeparator = true),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399)
                )
                Text(
                    text = CurrencyFormatter.formatSignedIdr(expense, isPositivePrefix = false, useDotSeparator = true),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFCA5A5)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Transaksi Terbaru", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF94A3B8))
        Spacer(modifier = Modifier.height(8.dp))

        if (recentTxs.isEmpty()) {
            Text("Belum ada transaksi tercatat", fontSize = 12.sp, color = Color(0xFF94A3B8))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentTxs.forEach { tx ->
                    val isIncome = tx.type == TransactionType.INCOME
                    val amountText = CurrencyFormatter.formatSignedIdr(
                        amount = tx.amount,
                        isPositivePrefix = isIncome,
                        useDotSeparator = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.width(64.dp)) {
                            Text(tx.categoryName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(tx.walletName ?: "Tanpa Wallet", fontSize = 9.sp, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .width(3.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(ColorPrimary)
                        )
                        Text(
                            text = tx.title.ifBlank { tx.categoryName },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = amountText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isIncome) Color(0xFF34D399) else Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        VectorIcon(icon = FinFlowIcon.CHEVRON_RIGHT, tint = Color(0xFF94A3B8), size = 12.dp)
                    }
                }
            }
        }
    }
}
