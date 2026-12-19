package com.finflow.ui.screens.report

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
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
import com.finflow.domain.model.CategoryBreakdownItem
import com.finflow.domain.model.MonthlyBarMetric
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.components.mapIconNameToFinFlowIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.ui.theme.parseHexColor
import com.finflow.utils.CurrencyFormatter

@Composable
internal fun MonthlyBarChart(
    bars: List<MonthlyBarMetric>,
    selectedMonth: Int,
    activeColor: Color,
    onSelectMonth: (Int) -> Unit
) {
    val maxAmount = (bars.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val isSelected = bar.monthIndex == selectedMonth
            val ratio = (bar.amount / maxAmount).toFloat().coerceIn(0.15f, 1.0f)
            val animatedBarHeight by animateDpAsState(
                targetValue = 118.dp * ratio,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                label = "barHeight_${bar.monthIndex}"
            )
            val animatedBarWidth by animateDpAsState(
                targetValue = if (isSelected) 18.dp else 12.dp,
                animationSpec = tween(durationMillis = 200),
                label = "barWidth_${bar.monthIndex}"
            )
            val animatedBarColor by animateColorAsState(
                targetValue = if (isSelected) activeColor else Color(0xFFE2E8F0),
                animationSpec = tween(durationMillis = 200),
                label = "barColor_${bar.monthIndex}"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelectMonth(bar.monthIndex) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .wrapContentWidth(unbounded = true)
                            .background(ColorTextMain, RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = CurrencyFormatter.formatCompactIdr(bar.amount),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                } else {
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Box(
                    modifier = Modifier
                        .width(animatedBarWidth)
                        .height(animatedBarHeight)
                        .clip(RoundedCornerShape(100.dp))
                        .background(animatedBarColor)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = bar.monthLabel,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) (if (activeColor == ColorIncome) ColorIncome else ColorTextMain) else ColorTextMuted
                )
            }
        }
    }
}

@Composable
internal fun CategoryBreakdownCard(
    item: CategoryBreakdownItem,
    onClick: () -> Unit = {}
) {
    val bgColor = parseHexColor(item.colorHex, Color(0xFFF1F2F6))
    val barColor = parseHexColor(item.barColorHex, ColorPrimary)
    val iconTint = when (item.categoryId) {
        "food" -> Color(0xFFEA580C)
        "salary_payroll" -> ColorIncome
        "investment_return" -> ColorPrimary
        else -> ColorTextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorSurface, RoundedCornerShape(18.dp))
            .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(bgColor, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(
                icon = mapIconNameToFinFlowIcon(item.iconName),
                tint = iconTint,
                size = 20.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.categoryName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMain
                )
                Text(
                    text = CurrencyFormatter.formatIdr(item.amount, useDotSeparator = false),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.amount > 0) ColorTextMain else ColorTextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    val fillFraction by animateFloatAsState(
                        targetValue = (item.percentage / 100f).coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                        label = "categoryFill_${item.categoryId}"
                    )
                    if (fillFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fillFraction)
                                .clip(RoundedCornerShape(100.dp))
                                .background(barColor)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${item.percentage}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorTextMuted
                )
            }
        }
    }
}
