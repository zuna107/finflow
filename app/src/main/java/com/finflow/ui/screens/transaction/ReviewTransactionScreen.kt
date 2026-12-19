package com.finflow.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Category
import com.finflow.domain.model.Wallet
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.AppTextField
import com.finflow.ui.components.CategoryDropdown
import com.finflow.ui.components.CurrencyVisualTransformation
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.components.TransactionDateField
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.components.WalletDebtModeHint
import com.finflow.ui.components.WalletDropdownMenu
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorExpenseBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun ReviewTransactionScreen(
    formState: ReviewFormState,
    wallets: List<Wallet>,
    categories: List<Category>,
    onCloseClick: () -> Unit,
    onToggleIncomeExpense: (Boolean) -> Unit,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onSelectWallet: (String?) -> Unit,
    onToggleCategoryDropdown: () -> Unit,
    onCategorySearchQueryChange: (String) -> Unit,
    onSelectCategory: (Category) -> Unit,
    onCreateCustomCategory: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var walletMenuExpanded by remember { mutableStateOf(false) }
    val isEditMode = formState.mode == ReviewMode.EDIT
    val screenTitle = if (isEditMode) "Edit Transaction" else "Review Transaction"

    val selectedWalletObj = wallets.firstOrNull {
        it.name.equals(formState.selectedWalletName, ignoreCase = true)
    }

    val walletDisplayLabel = when {
        formState.selectedWalletName == null -> "Tanpa Wallet (Tidak Potong Saldo)"
        selectedWalletObj != null -> {
            if (formState.mode == ReviewMode.DEBT_REVIEW) selectedWalletObj.name
            else "${selectedWalletObj.name} (${CurrencyFormatter.formatIdr(selectedWalletObj.balance, useDotSeparator = true)})"
        }
        else -> formState.selectedWalletName
    }

    val orderedCategories = remember(categories, formState.mode) {
        if (formState.mode == ReviewMode.DEBT_REVIEW) {
            val priority = listOf("Hutang", "Bon", "Food")
            categories.sortedBy { cat ->
                val idx = priority.indexOfFirst { it.equals(cat.name, ignoreCase = true) }
                if (idx >= 0) idx else 100
            }
        } else categories
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorSurface)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = screenTitle, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ColorTextMain)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(ColorSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onCloseClick() },
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(icon = FinFlowIcon.CLOSE, tint = ColorTextMain, size = 16.dp)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SegmentedSwitcher(
            options = listOf("Expense", "Income"),
            selectedIndex = if (formState.isIncomeTab) 1 else 0,
            onSelect = { idx -> onToggleIncomeExpense(idx == 1) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        val currencyTransformation = remember { CurrencyVisualTransformation("Rp ") }

        AppTextField(
            label = "TITLE",
            value = formState.title,
            onValueChange = onTitleChange,
            placeholder = "",
            useOutlineStyle = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppTextField(
                label = "AMOUNT",
                value = formState.amountInput,
                onValueChange = onAmountChange,
                placeholder = "Rp 0",
                useOutlineStyle = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = currencyTransformation,
                modifier = Modifier.weight(1f)
            )
            TransactionDateField(
                label = "DATE",
                dateText = formState.dateInput,
                onDateSelected = onDateChange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "WALLET",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = ColorTextMuted,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                    .border(1.dp, ColorBorder, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { walletMenuExpanded = true }
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = walletDisplayLabel, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ColorTextMain)
                VectorIcon(icon = FinFlowIcon.CHEVRON_DOWN, tint = ColorTextMuted, size = 16.dp)
            }

            WalletDropdownMenu(
                expanded = walletMenuExpanded,
                onDismissRequest = { walletMenuExpanded = false },
                wallets = wallets,
                selectedWalletName = formState.selectedWalletName,
                menuWidth = maxWidth,
                showNoWalletOption = !formState.isIncomeTab && (
                    formState.selectedCategoryName.equals("Bon", ignoreCase = true) ||
                        formState.selectedCategoryName.equals("Hutang", ignoreCase = true)
                    ),
                onSelectNoWallet = {
                    onSelectWallet(null)
                    walletMenuExpanded = false
                },
                onSelectWallet = { w ->
                    onSelectWallet(w.name)
                    walletMenuExpanded = false
                }
            )
        }

        val isDebtRecordMode = !formState.isIncomeTab && (
            formState.selectedCategoryName.equals("Hutang", ignoreCase = true) ||
                formState.selectedCategoryName.equals("Bon", ignoreCase = true)
            )
        if (isDebtRecordMode) {
            WalletDebtModeHint(
                selectedWalletName = formState.selectedWalletName,
                onSwitchToNoWallet = { onSelectWallet(null) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        CategoryDropdown(
            selectedCategoryName = formState.selectedCategoryName,
            isExpanded = formState.isCategoryDropdownExpanded,
            onToggleExpand = onToggleCategoryDropdown,
            searchQuery = formState.categorySearchQuery,
            onSearchQueryChange = onCategorySearchQueryChange,
            categories = orderedCategories,
            onSelectCategory = onSelectCategory,
            onCreateCustomCategory = onCreateCustomCategory
        )

        Spacer(modifier = Modifier.height(16.dp))

        AppTextField(
            label = "NOTE",
            value = formState.note,
            onValueChange = onNoteChange,
            useOutlineStyle = true
        )

        if (!formState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = formState.errorMessage, fontSize = 12.sp, color = ColorExpense, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (isEditMode) {
            AppPrimaryButton(text = "Save Changes", onClick = onSaveClick)
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ColorExpenseBg)
                    .clickable { onDeleteClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Delete Transaction", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ColorExpense)
            }
        } else {
            AppPrimaryButton(text = "Save Transaction", onClick = onSaveClick)
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(24.dp))
    }
}
