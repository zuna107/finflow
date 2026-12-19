package com.finflow.ui.screens.wallet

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.AppTextField
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.components.WalletDropdownMenu
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.utils.CurrencyFormatter

@Composable
fun WalletTransferSheet(
    uiState: WalletUiState,
    onBackClick: () -> Unit,
    onSwapWallets: () -> Unit,
    onSelectSourceWallet: (String) -> Unit,
    onSelectDestinationWallet: (String) -> Unit,
    onAmountInputChange: (String) -> Unit,
    onSelectAmount: (Double) -> Unit,
    onNoteChange: (String) -> Unit,
    onConfirmTransfer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val form = uiState.transferForm
    val sourceWallet = uiState.wallets.firstOrNull { it.id == form.sourceWalletId }
        ?: uiState.wallets.firstOrNull()
    val destWallet = uiState.wallets.firstOrNull { it.id == form.destinationWalletId }
        ?: uiState.wallets.getOrNull(1) ?: sourceWallet

    var sourceDropdownExpanded by remember { mutableStateOf(false) }
    var destDropdownExpanded by remember { mutableStateOf(false) }

    val quickAmounts = listOf(
        50000.0 to "Rp 50k",
        100000.0 to "Rp 100k",
        150000.0 to "Rp 150k",
        500000.0 to "Rp 500k"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Header: < | Transfer Funds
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
                text = "Transfer Funds",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (sourceWallet != null) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        TransferWalletCard(
                            headerLabel = "FROM SOURCE WALLET",
                            walletName = sourceWallet.name,
                            balanceLabel = "Available: ${CurrencyFormatter.formatIdr(sourceWallet.balance, useDotSeparator = true)}",
                            colorHex = sourceWallet.colorHex,
                            iconName = sourceWallet.iconName,
                            onClick = { sourceDropdownExpanded = true }
                        )
                        WalletDropdownMenu(
                            expanded = sourceDropdownExpanded,
                            onDismissRequest = { sourceDropdownExpanded = false },
                            wallets = uiState.wallets,
                            selectedWalletId = sourceWallet.id,
                            menuWidth = maxWidth,
                            onSelectWallet = { w ->
                                onSelectSourceWallet(w.id)
                                sourceDropdownExpanded = false
                            }
                        )
                    }
                }

                if (destWallet != null) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        TransferWalletCard(
                            headerLabel = "TO DESTINATION WALLET",
                            walletName = destWallet.name,
                            balanceLabel = "Current Balance: ${CurrencyFormatter.formatIdr(destWallet.balance, useDotSeparator = true)}",
                            colorHex = destWallet.colorHex,
                            iconName = destWallet.iconName,
                            onClick = { destDropdownExpanded = true }
                        )
                        WalletDropdownMenu(
                            expanded = destDropdownExpanded,
                            onDismissRequest = { destDropdownExpanded = false },
                            wallets = uiState.wallets,
                            selectedWalletId = destWallet.id,
                            menuWidth = maxWidth,
                            onSelectWallet = { w ->
                                onSelectDestinationWallet(w.id)
                                destDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(ColorPrimary)
                    .clickable { onSwapWallets() },
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(icon = FinFlowIcon.SWAP, tint = Color.White, size = 18.dp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TransferAmountCard(
            amountInput = form.amountInput,
            currentAmount = form.amount,
            quickAmounts = quickAmounts,
            onAmountInputChange = onAmountInputChange,
            onSelectAmount = onSelectAmount
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColorSurface, RoundedCornerShape(20.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            AppTextField(
                label = "NOTE (OPTIONAL)",
                value = form.note,
                onValueChange = onNoteChange,
                useOutlineStyle = true
            )

            Spacer(modifier = Modifier.height(14.dp))
            val srcShortName = sourceWallet?.name?.removePrefix("Bank ") ?: "Source"
            val dstShortName = destWallet?.name?.removePrefix("Bank ") ?: "Destination"
            val srcAfter = (sourceWallet?.balance ?: 0.0) - form.amount
            val dstAfter = (destWallet?.balance ?: 0.0) + form.amount

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "$srcShortName After Transfer", fontSize = 13.sp, color = ColorTextMuted)
                Text(
                    text = CurrencyFormatter.formatIdr(srcAfter, useDotSeparator = true),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "$dstShortName After Transfer", fontSize = 13.sp, color = ColorTextMuted)
                Text(
                    text = CurrencyFormatter.formatIdr(dstAfter, useDotSeparator = true),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorIncome
                )
            }
        }

        if (!form.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = form.errorMessage, fontSize = 12.sp, color = ColorExpense, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(20.dp))

        AppPrimaryButton(
            text = "Confirm Transfer ${CurrencyFormatter.formatIdr(form.amount, useDotSeparator = true)}",
            onClick = onConfirmTransfer,
            trailingIcon = FinFlowIcon.ARROW_RIGHT
        )

        Spacer(modifier = Modifier.navigationBarsPadding().height(24.dp))
    }
}
