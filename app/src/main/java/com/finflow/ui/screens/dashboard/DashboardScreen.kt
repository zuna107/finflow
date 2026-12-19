package com.finflow.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Transaction
import com.finflow.ui.components.AnimatedFadeOverlay
import com.finflow.ui.components.BalanceHeroCard
import com.finflow.ui.components.TransactionFeedItem
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onDetailWalletsClick: () -> Unit,
    onDetailTransactionsClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onDeleteTransactionClick: (Transaction) -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topStatusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val previewTransactions = remember(uiState.todayTransactions) {
        uiState.todayTransactions.take(4)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorSurface)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            item(key = "dashboard_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFDF2F8), Color(0xFFFDF2F8), Color(0xFFF8F9FA))
                            )
                        )
                        .padding(top = topStatusPadding)
                ) {
                    DashboardGreetingRow(uiState = uiState, onSettingsClick = onSettingsClick)
                    BalanceHeroCard(
                        currentBalance = uiState.currentBalance,
                        monthlyIncome = uiState.totalIncomeMonth,
                        monthlyTransactionCount = uiState.monthlyTransactionCount
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            item(key = "dashboard_summary") {
                DashboardSummarySection(
                    uiState = uiState,
                    onDetailWalletsClick = onDetailWalletsClick,
                    onDetailTransactionsClick = onDetailTransactionsClick
                )
            }

            if (uiState.todayTransactions.isEmpty()) {
                item(key = "dashboard_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface)
                            .padding(horizontal = 20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ColorSurface, RoundedCornerShape(16.dp))
                                .border(1.dp, ColorBorder, RoundedCornerShape(16.dp))
                                .padding(vertical = 28.dp, horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Belum ada transaksi",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ColorTextMain
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tekan tombol + di bawah untuk mencatat transaksi pertama Anda.",
                                    fontSize = 12.sp,
                                    color = ColorTextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    items = previewTransactions,
                    key = { it.id }
                ) { tx ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface)
                            .padding(horizontal = 10.dp)
                    ) {
                        TransactionFeedItem(
                            transaction = tx,
                            onItemClick = { onTransactionClick(tx) },
                            onDeleteClick = { onDeleteTransactionClick(tx) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                if (uiState.todayTransactions.size > previewTransactions.size) {
                    item(key = "dashboard_see_all") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ColorSurface)
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ColorSurface)
                                    .border(1.dp, ColorBorder, RoundedCornerShape(14.dp))
                                    .clickable { onDetailTransactionsClick() }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lihat Semua",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ColorTextMain
                                )
                            }
                        }
                    }
                }
            }

            item(key = "dashboard_nav_spacer") {
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }

        AnimatedFadeOverlay(visible = uiState.transactionToDelete != null) {
            uiState.transactionToDelete?.let { txToDelete ->
                DeleteConfirmationPopup(
                    transaction = txToDelete,
                    onCancel = onCancelDelete,
                    onConfirmDelete = onConfirmDelete
                )
            }
        }
    }
}
