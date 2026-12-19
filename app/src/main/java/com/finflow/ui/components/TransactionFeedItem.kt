package com.finflow.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.ui.theme.CategoryFoodBg
import com.finflow.ui.theme.CategoryFoodIcon
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter
import com.finflow.utils.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionFeedItem(
    transaction: Transaction,
    onItemClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitleNoteOverride: String? = null
) {
    val isHutangCategory = transaction.categoryName.equals("Hutang", ignoreCase = true)
    val isBonCategory = transaction.categoryName.equals("Bon", ignoreCase = true)

    val (iconBg, iconTint) = when {
        isHutangCategory && transaction.type == TransactionType.INCOME -> Color(0xFFE8F8F5) to ColorIncome
        isHutangCategory -> Color(0xFFF3EFFE) to ColorPrimary
        isBonCategory && transaction.isBonInitialRecord -> Color(0xFFF3EFFE) to ColorPrimary
        isBonCategory -> Color(0xFFF1F5F9) to ColorTextMain
        transaction.categoryName.equals("Food", ignoreCase = true) -> CategoryFoodBg to CategoryFoodIcon
        else -> ColorSecondaryBg to ColorTextMain
    }

    val isPositiveSign = when {
        transaction.isBonInitialRecord -> true
        transaction.type == TransactionType.INCOME -> true
        else -> false
    }

    val amountColor = when {
        transaction.type == TransactionType.INCOME -> ColorIncome
        else -> ColorTextMain
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onItemClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(iconBg, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(
                icon = mapIconNameToFinFlowIcon(transaction.categoryIcon),
                tint = iconTint,
                size = 20.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorTextMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!subtitleNoteOverride.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitleNoteOverride,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Category Chip
                PillChip(text = transaction.categoryName)

                // Wallet Chip (shown whenever walletName is present; omitted for initial Bon record where walletName == null)
                if (!transaction.walletName.isNullOrBlank()) {
                    PillChip(text = transaction.walletName)
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = CurrencyFormatter.formatSignedIdr(
                    amount = transaction.amount,
                    isPositivePrefix = isPositiveSign,
                    useDotSeparator = false
                ),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = DateUtils.formatMonthDayYear(transaction.date),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorTextMuted
                )
                Spacer(modifier = Modifier.width(8.dp))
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
                        size = 14.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun PillChip(text: String) {
    Box(
        modifier = Modifier
            .background(ColorSecondaryBg, RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF475569),
            maxLines = 1,
            softWrap = false
        )
    }
}
