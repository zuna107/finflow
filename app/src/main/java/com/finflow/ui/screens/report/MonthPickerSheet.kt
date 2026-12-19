package com.finflow.ui.screens.report

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.utils.DateUtils

@Composable
fun MonthPickerSheet(
    pickerYear: Int,
    pickerMonth: Int,
    onYearDelta: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(ColorSurface)
                .clickable(enabled = false) {}
                .padding(horizontal = 22.dp, vertical = 18.dp)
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
                Text(
                    text = "Select Month",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .border(1.dp, ColorBorder, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(
                        icon = FinFlowIcon.CLOSE,
                        tint = ColorTextMain,
                        size = 16.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Year Selector Row: < 2026 >
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                    .border(1.dp, ColorBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(ColorSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, ColorBorder, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onYearDelta(-1) },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(
                        icon = FinFlowIcon.CHEVRON_LEFT,
                        tint = ColorTextMain,
                        size = 14.dp
                    )
                }

                Text(
                    text = pickerYear.toString(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(ColorSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, ColorBorder, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onYearDelta(1) },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(
                        icon = FinFlowIcon.CHEVRON_RIGHT,
                        tint = ColorTextMain,
                        size = 14.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3x4 Grid of 12 Months
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val monthIdx = row * 3 + col + 1
                        val isSelected = monthIdx == pickerMonth
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ColorTextMain else Color(0xFFF8FAFC))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) ColorTextMain else ColorBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectMonth(monthIdx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DateUtils.shortMonthName(monthIdx),
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else ColorTextMain
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))
            AppPrimaryButton(
                text = "Select Month",
                onClick = onConfirm
            )
            Spacer(modifier = Modifier.navigationBarsPadding().height(12.dp))
        }
    }
}
