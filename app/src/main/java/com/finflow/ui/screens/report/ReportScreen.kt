package com.finflow.ui.screens.report

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AppOutlineButton
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter
import com.finflow.utils.DateUtils

@Composable
fun ReportScreen(
    uiState: ReportUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenMonthPicker: () -> Unit,
    onToggleTab: (Boolean) -> Unit,
    onSelectBarMonth: (Int) -> Unit,
    onCategoryClick: (String) -> Unit,
    onExportReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val report = uiState.report
    val monthTitle = DateUtils.formatMonthYear(uiState.selectedYear, uiState.selectedMonth)
    val activeBarColor = if (uiState.isIncomeTab) ColorIncome else ColorTextMain
    val totalLabel = if (uiState.isIncomeTab) "TOTAL INCOME" else "TOTAL EXPENSES"
    val avgFormatted = if (report.averageMonthlyAmount > 0) {
        "Rp ${CurrencyFormatter.formatCompactIdr(report.averageMonthlyAmount)}"
    } else {
        "Rp 0"
    }
    val topStatusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topStatusPadding + 18.dp, bottom = 112.dp)
        ) {
            item(key = "report_header_and_chart") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ColorSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPreviousMonth() },
                            contentAlignment = Alignment.Center
                        ) {
                            VectorIcon(icon = FinFlowIcon.CHEVRON_LEFT, tint = ColorTextMain, size = 16.dp)
                        }

                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .background(ColorSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenMonthPicker() }
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = monthTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorTextMain
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            VectorIcon(icon = FinFlowIcon.CHEVRON_DOWN, tint = ColorTextMuted, size = 14.dp)
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ColorSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNextMonth() },
                            contentAlignment = Alignment.Center
                        ) {
                            VectorIcon(icon = FinFlowIcon.CHEVRON_RIGHT, tint = ColorTextMain, size = 16.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SegmentedSwitcher(
                        options = listOf("Expenses", "Income"),
                        selectedIndex = if (uiState.isIncomeTab) 1 else 0,
                        onSelect = { idx -> onToggleTab(idx == 1) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface, RoundedCornerShape(24.dp))
                            .border(1.dp, ColorBorder, RoundedCornerShape(24.dp))
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly Comparison",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorTextMain
                            )
                            Text(
                                text = "Avg: $avgFormatted",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorTextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        MonthlyBarChart(
                            bars = report.monthlyBars,
                            selectedMonth = uiState.selectedMonth,
                            activeColor = activeBarColor,
                            onSelectMonth = onSelectBarMonth
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface, RoundedCornerShape(20.dp))
                            .border(1.dp, ColorBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = totalLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorTextMuted,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CurrencyFormatter.formatIdr(report.totalAmount, useDotSeparator = true),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextMain
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Category Breakdown",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextMain
                        )
                        Text(
                            text = "${report.categoryBreakdown.size} Categories",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ColorTextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (report.categoryBreakdown.isEmpty()) {
                item(key = "report_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface, RoundedCornerShape(18.dp))
                            .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
                            .padding(vertical = 24.dp, horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada transaksi di bulan ini.",
                            fontSize = 13.sp,
                            color = ColorTextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            } else {
                items(
                    items = report.categoryBreakdown,
                    key = { it.categoryId }
                ) { item ->
                    CategoryBreakdownCard(
                        item = item,
                        onClick = { onCategoryClick(item.categoryName) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            item(key = "report_export_footer") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    AppOutlineButton(
                        text = "Export Report",
                        onClick = onExportReport,
                        leadingIcon = FinFlowIcon.DOWNLOAD
                    )
                    if (!uiState.exportMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.exportMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ColorIncome
                        )
                    }
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }
        }
    }
}
