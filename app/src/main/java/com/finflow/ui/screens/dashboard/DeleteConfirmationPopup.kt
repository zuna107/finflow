package com.finflow.ui.screens.dashboard

import androidx.compose.foundation.background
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
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorExpenseBg
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun DeleteConfirmationPopup(
    transaction: Transaction,
    onCancel: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedAmount = CurrencyFormatter.formatIdr(transaction.amount, useDotSeparator = false)
    val signedTxText = if (transaction.type == TransactionType.INCOME) "+$formattedAmount" else "-$formattedAmount"
    val restoredSignText = if (transaction.type == TransactionType.INCOME) "-$formattedAmount" else "+$formattedAmount"
    val walletLabel = transaction.walletName ?: "Wallet"
    val description = if (transaction.walletName != null) {
        "${transaction.title} ($signedTxText) will be removed & $walletLabel balance restored ($restoredSignText)."
    } else {
        "${transaction.title} ($formattedAmount) will be removed from your records."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable { onCancel() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(312.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ColorSurface)
                .clickable(enabled = false) {}
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(ColorExpenseBg, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(
                    icon = FinFlowIcon.TRASH,
                    tint = ColorExpense,
                    size = 24.dp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Delete Transaction?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = ColorTextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ColorSecondaryBg)
                        .clickable { onCancel() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorTextMain
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ColorExpense)
                        .clickable { onConfirmDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Yes, Delete",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
