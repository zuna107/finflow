package com.finflow.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.ui.components.AnimatedFadeOverlay
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.components.TransactionFeedItem
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.screens.dashboard.DashboardUiState
import com.finflow.ui.screens.dashboard.DeleteConfirmationPopup
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun TransactionHistoryScreen(
    uiState: DashboardUiState,
    initialCategoryFilter: String? = null,
    initialIsIncome: Boolean? = null,
    onBackClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onDeleteTransactionClick: (Transaction) -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTypeTab by remember(initialIsIncome) {
        mutableStateOf(
            when (initialIsIncome) {
                true -> 2
                false -> 1
                null -> 0
            }
        )
    }
    var selectedCategory by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter) }

    val availableCategories = remember(uiState.todayTransactions, selectedTypeTab) {
        uiState.todayTransactions
            .filter { tx ->
                when (selectedTypeTab) {
                    1 -> tx.type == TransactionType.EXPENSE
                    2 -> tx.type == TransactionType.INCOME
                    else -> true
                }
            }
            .map { it.categoryName }
            .distinct()
    }

    val filteredTransactions = remember(uiState.todayTransactions, selectedTypeTab, selectedCategory) {
        uiState.todayTransactions.filter { tx ->
            val typeOk = when (selectedTypeTab) {
                1 -> tx.type == TransactionType.EXPENSE
                2 -> tx.type == TransactionType.INCOME
                else -> true
            }
            val catOk = selectedCategory == null || tx.categoryName.equals(selectedCategory, ignoreCase = true)
            typeOk && catOk
        }
    }

    val filteredIncome = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }
    val filteredExpense = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val topStatusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(modifier = modifier.fillMaxSize().background(ColorBgApp)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = topStatusPadding + 16.dp,
                bottom = 32.dp
            )
        ) {
            item(key = "history_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(ColorSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onBackClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            VectorIcon(icon = FinFlowIcon.CHEVRON_LEFT, tint = ColorTextMain, size = 18.dp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Transaction Breakdown",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextMain
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface, RoundedCornerShape(18.dp))
                            .border(1.dp, ColorBorder, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "INCOME", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.formatIdr(filteredIncome, useDotSeparator = true),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorIncome
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "EXPENSES", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ColorTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.formatIdr(filteredExpense, useDotSeparator = true),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorExpense
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    SegmentedSwitcher(
                        options = listOf("All", "Expenses", "Income"),
                        selectedIndex = selectedTypeTab,
                        onSelect = {
                            selectedTypeTab = it
                            selectedCategory = null
                        }
                    )

                    if (availableCategories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterCategoryChip(
                                label = "All",
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                            availableCategories.forEach { cat ->
                                FilterCategoryChip(
                                    label = cat,
                                    selected = selectedCategory.equals(cat, ignoreCase = true),
                                    onClick = {
                                        selectedCategory = if (selectedCategory.equals(cat, ignoreCase = true)) null else cat
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "${filteredTransactions.size} Transactions",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorTextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            items(items = filteredTransactions, key = { it.id }) { tx ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ColorSurface, RoundedCornerShape(16.dp))
                        .border(1.dp, ColorBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    TransactionFeedItem(
                        transaction = tx,
                        onItemClick = { onTransactionClick(tx) },
                        onDeleteClick = { onDeleteTransactionClick(tx) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            item(key = "history_nav_spacer") {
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

@Composable
private fun FilterCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(if (selected) ColorTextMain else ColorSurface)
            .border(
                width = 1.dp,
                color = if (selected) ColorTextMain else ColorBorder,
                shape = RoundedCornerShape(100.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else ColorTextMain
        )
    }
}
