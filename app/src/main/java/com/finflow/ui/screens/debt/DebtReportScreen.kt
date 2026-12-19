package com.finflow.ui.screens.debt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Transaction
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun DebtReportScreen(
    uiState: DebtUiState,
    onSelectTab: (DebtTab) -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onSettleDebt: (Transaction, Double, Boolean) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBonTab = uiState.activeTab == DebtTab.BON
    val summaryLabel = if (isBonTab) "BON (HUTANGKU KE ORANG)" else "HUTANG (ORANG KEPADAKU)"
    val summaryHelper = if (isBonTab) {
        "Daftar bon atau hutangmu kepada orang / toko."
    } else {
        "Daftar orang yang memiliki hutang kepadamu."
    }
    val summaryAmount = if (isBonTab) uiState.totalBon else uiState.totalHutang
    val sectionTitle = if (isBonTab) "Daftar Bon Aktif" else "Daftar Piutang Aktif"
    val activeGroups = if (isBonTab) uiState.bonGroups else uiState.hutangGroups
    val topStatusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topStatusPadding + 20.dp, bottom = 112.dp)
    ) {
        item(key = "debt_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Debt Report",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                )

                Spacer(modifier = Modifier.height(16.dp))

                SegmentedSwitcher(
                    options = listOf("Hutang", "Bon"),
                    selectedIndex = if (isBonTab) 1 else 0,
                    onSelect = { idx ->
                        onSelectTab(if (idx == 1) DebtTab.BON else DebtTab.HUTANG)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ColorSurface, RoundedCornerShape(20.dp))
                        .border(1.dp, ColorBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = summaryLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorTextMuted,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyFormatter.formatIdr(summaryAmount, useDotSeparator = true),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextMain
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = summaryHelper,
                        fontSize = 12.sp,
                        color = ColorTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sectionTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextMain
                    )
                    Text(
                        text = "${activeGroups.size} Aktif",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (activeGroups.isEmpty()) {
            item(key = "debt_empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ColorSurface, RoundedCornerShape(18.dp))
                        .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBonTab) "Belum ada catatan hutangmu ke orang." else "Belum ada hutang orang kepadamu.",
                        fontSize = 13.sp,
                        color = ColorTextMuted
                    )
                }
            }
        } else {
            items(
                items = activeGroups,
                key = { "${uiState.activeTab.name}_${it.key}" }
            ) { group ->
                val primaryTx = group.primaryTransaction ?: group.items.first()
                DebtSummaryCard(
                    group = group,
                    primaryTx = primaryTx,
                    isBonTab = isBonTab,
                    onClick = { onTransactionClick(primaryTx) },
                    onSettleClick = { onSettleDebt(primaryTx, group.remaining, isBonTab) },
                    onDeleteClick = { onDeleteTransaction(primaryTx.id) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        item(key = "debt_nav_spacer") {
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}
