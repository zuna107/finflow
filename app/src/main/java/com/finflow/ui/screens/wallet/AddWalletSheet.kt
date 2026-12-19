package com.finflow.ui.screens.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.AppTextField
import com.finflow.ui.components.CurrencyVisualTransformation
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddWalletSheet(
    formState: AddWalletFormState,
    onSelectType: (WalletType) -> Unit,
    onNameChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onSelectColor: (String) -> Unit,
    onSaveWallet: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val types = listOf(WalletType.E_WALLET, WalletType.BANK, WalletType.CASH)
    val selectedIndex = types.indexOf(formState.selectedType).coerceAtLeast(0)
    var showCustomColorPicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(ColorSurface)
                .clickable(enabled = false) {}
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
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
                    text = "Add Wallet",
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

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "TYPE",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorTextMuted,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            SegmentedSwitcher(
                options = types.map { it.label },
                selectedIndex = selectedIndex,
                onSelect = { idx -> onSelectType(types[idx]) }
            )

            Spacer(modifier = Modifier.height(18.dp))
            val currencyTransformation = remember { CurrencyVisualTransformation("Rp ") }

            AppTextField(
                label = "WALLET NAME",
                value = formState.walletName,
                onValueChange = onNameChange,
                placeholder = "",
                useOutlineStyle = true
            )

            Spacer(modifier = Modifier.height(16.dp))
            AppTextField(
                label = "INITIAL BALANCE",
                value = formState.initialBalanceInput,
                onValueChange = onBalanceChange,
                placeholder = "Rp 0",
                useOutlineStyle = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = currencyTransformation
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "COLOR",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorTextMuted,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isCustomSelected = Wallet.COLOR_TOKENS.none {
                    it.equals(formState.selectedColorHex, ignoreCase = true)
                }
                Wallet.COLOR_TOKENS.forEach { hex ->
                    val isSelected = hex.equals(formState.selectedColorHex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .clickable { onSelectColor(hex) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            VectorIcon(
                                icon = FinFlowIcon.CHECK,
                                tint = Color.White,
                                size = 16.dp
                            )
                        }
                    }
                }
                if (isCustomSelected) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(formState.selectedColorHex))
                            .clickable { showCustomColorPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        VectorIcon(
                            icon = FinFlowIcon.CHECK,
                            tint = Color.White,
                            size = 16.dp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ColorSecondaryBg)
                        .border(1.dp, ColorBorder, CircleShape)
                        .clickable { showCustomColorPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(
                        icon = FinFlowIcon.PLUS,
                        tint = ColorTextMain,
                        size = 16.dp
                    )
                }
            }

            if (showCustomColorPicker) {
                WalletColorPickerDialog(
                    initialHex = formState.selectedColorHex,
                    onConfirmColor = { chosenHex ->
                        onSelectColor(chosenHex)
                        showCustomColorPicker = false
                    },
                    onDismiss = { showCustomColorPicker = false }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            AppPrimaryButton(
                text = "Save Wallet",
                onClick = onSaveWallet
            )
            Spacer(modifier = Modifier.navigationBarsPadding().height(12.dp))
        }
    }
}
