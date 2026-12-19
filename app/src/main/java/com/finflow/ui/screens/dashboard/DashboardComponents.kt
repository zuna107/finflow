package com.finflow.ui.screens.dashboard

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SummaryMetricCard
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorExpenseBg
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorIncomeBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
internal fun DashboardGreetingRow(
    uiState: DashboardUiState,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!uiState.userPhotoUrl.isNullOrBlank()) {
            AsyncImage(
                model = uiState.userPhotoUrl,
                contentDescription = "User Avatar",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFD8B4FE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.userInitial,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4C1D95)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = uiState.userGreeting,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Manage your finances with confidence today.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = ColorTextMuted
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(ColorSurface, RoundedCornerShape(12.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSettingsClick() },
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(icon = FinFlowIcon.SETTINGS, tint = ColorTextMain, size = 18.dp)
        }
    }
}

@Composable
internal fun DashboardSummarySection(
    uiState: DashboardUiState,
    onDetailWalletsClick: () -> Unit,
    onDetailTransactionsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColorSurface, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Your Balance",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMain
                )
                Spacer(modifier = Modifier.width(6.dp))
                VectorIcon(icon = FinFlowIcon.INFO, tint = ColorTextMuted, size = 15.dp)
            }

            Text(
                text = "Detail >",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ColorTextMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onDetailWalletsClick() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryMetricCard(
                label = "Income",
                amount = uiState.totalIncomeMonth,
                icon = FinFlowIcon.COINS_INCOME,
                iconBg = ColorIncomeBg,
                iconTint = ColorIncome,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = "Expenses",
                amount = uiState.totalExpenseMonth,
                icon = FinFlowIcon.WALLET,
                iconBg = ColorExpenseBg,
                iconTint = ColorExpense,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RECENT TRANSACTIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Total ${CurrencyFormatter.formatIdr(uiState.todayTotalDelta, useDotSeparator = true)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMain
                )
            }
            Text(
                text = "Detail >",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = ColorTextMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onDetailTransactionsClick() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
    }
}
