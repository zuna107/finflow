package com.finflow.ui.screens.wallet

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import com.finflow.ui.components.AppOutlineButton
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.components.mapIconNameToFinFlowIcon
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.ui.theme.parseHexColor
import com.finflow.utils.CurrencyFormatter

@Composable
fun ManageWalletsScreen(
    uiState: WalletUiState,
    onOpenAddWallet: () -> Unit,
    onWalletCardClick: (Wallet) -> Unit,
    modifier: Modifier = Modifier
) {
    val topStatusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topStatusPadding + 20.dp, bottom = 112.dp)
        ) {
            item(key = "wallets_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "My Wallets",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextMain
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ColorSurface, RoundedCornerShape(20.dp))
                            .border(1.dp, ColorBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL ASSETS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ColorTextMuted,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "${uiState.wallets.size} Wallets",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorTextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CurrencyFormatter.formatIdr(uiState.totalAssets, useDotSeparator = true),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextMain
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AppOutlineButton(
                        text = "+ Add Wallet",
                        onClick = onOpenAddWallet
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            if (uiState.wallets.isEmpty()) {
                item(key = "wallets_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada wallet.\nTekan + Add Wallet di atas untuk menambahkan dompet baru.",
                            fontSize = 13.sp,
                            color = ColorTextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = uiState.wallets,
                    key = { it.id }
                ) { wallet ->
                    WalletItemCard(
                        wallet = wallet,
                        onClick = { onWalletCardClick(wallet) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            item(key = "wallets_nav_spacer") {
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun WalletItemCard(
    wallet: Wallet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColor = parseHexColor(wallet.colorHex)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardColor)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(
                icon = mapIconNameToFinFlowIcon(wallet.iconName),
                tint = Color.White,
                size = 22.dp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = wallet.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = wallet.subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.78f)
            )
        }

        Text(
            text = CurrencyFormatter.formatIdr(wallet.balance, useDotSeparator = true),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
