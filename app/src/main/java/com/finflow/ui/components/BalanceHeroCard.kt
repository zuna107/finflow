package com.finflow.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun BalanceHeroCard(
    currentBalance: Double,
    monthlyIncome: Double,
    monthlyTransactionCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Current Balance",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = ColorTextMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = CurrencyFormatter.formatIdr(currentBalance, useDotSeparator = false),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = ColorTextMain,
            letterSpacing = (-1).sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .background(ColorSurface, RoundedCornerShape(100.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(100.dp))
                .padding(horizontal = 18.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val incomeText = CurrencyFormatter.formatIdr(monthlyIncome, useDotSeparator = false)
                Text(
                    text = "+ $incomeText this month  •  $monthlyTransactionCount Transactions",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorTextMuted
                )
            }
        }
    }
}
