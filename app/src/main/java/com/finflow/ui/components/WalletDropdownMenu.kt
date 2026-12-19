package com.finflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Wallet
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.ui.theme.parseHexColor
import com.finflow.utils.CurrencyFormatter

@Composable
fun WalletDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    wallets: List<Wallet>,
    selectedWalletId: String? = null,
    selectedWalletName: String? = null,
    menuWidth: Dp = 280.dp,
    showNoWalletOption: Boolean = false,
    onSelectNoWallet: (() -> Unit)? = null,
    onSelectWallet: (Wallet) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = DpOffset(0.dp, 6.dp),
        shape = RoundedCornerShape(16.dp),
        containerColor = ColorSurface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, ColorBorder),
        modifier = Modifier.widthIn(min = 240.dp).width(menuWidth)
    ) {
        if (showNoWalletOption && onSelectNoWallet != null) {
            val isNoneSelected = selectedWalletId == null && selectedWalletName == null
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tanpa Wallet (Tidak Potong Saldo)",
                            fontSize = 14.sp,
                            fontWeight = if (isNoneSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isNoneSelected) ColorPrimary else ColorTextMain
                        )
                        if (isNoneSelected) {
                            VectorIcon(icon = FinFlowIcon.CHECK, tint = ColorPrimary, size = 16.dp)
                        }
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isNoneSelected) ColorPrimaryLight.copy(alpha = 0.45f) else Color.Transparent),
                onClick = onSelectNoWallet
            )
            if (wallets.isNotEmpty()) {
                HorizontalDivider(
                    color = ColorBorder.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        wallets.forEachIndexed { index, wallet ->
            val isSelected = (selectedWalletId != null && wallet.id == selectedWalletId) ||
                (selectedWalletName != null && wallet.name.equals(selectedWalletName, ignoreCase = true))

            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(parseHexColor(wallet.colorHex), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            VectorIcon(
                                icon = mapIconNameToFinFlowIcon(wallet.iconName),
                                tint = Color.White,
                                size = 16.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = wallet.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) ColorPrimary else ColorTextMain
                            )
                            Text(
                                text = CurrencyFormatter.formatIdr(wallet.balance, useDotSeparator = true),
                                fontSize = 12.sp,
                                color = ColorTextMuted
                            )
                        }
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            VectorIcon(icon = FinFlowIcon.CHECK, tint = ColorPrimary, size = 16.dp)
                        }
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) ColorPrimaryLight.copy(alpha = 0.45f) else Color.Transparent),
                onClick = { onSelectWallet(wallet) }
            )
            if (index < wallets.lastIndex) {
                HorizontalDivider(
                    color = ColorBorder.copy(alpha = 0.35f),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
fun WalletDebtModeHint(
    selectedWalletName: String?,
    onSwitchToNoWallet: () -> Unit
) {
    Spacer(modifier = Modifier.height(8.dp))
    if (selectedWalletName == null) {
        Text(
            text = "Mode hutang tempo dulu: tercatat di Debt Report tanpa memotong saldo wallet.",
            fontSize = 11.sp,
            color = ColorTextMuted
        )
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Saldo wallet akan dipotong.",
                fontSize = 11.sp,
                color = ColorTextMuted
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ColorPrimaryLight)
                    .clickable { onSwitchToNoWallet() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Tanpa Wallet (Hutang Lama)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorPrimary
                )
            }
        }
    }
}
