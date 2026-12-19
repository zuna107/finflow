package com.finflow.ui.screens.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.CurrencyVisualTransformation
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.components.mapIconNameToFinFlowIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.ui.theme.parseHexColor
import com.finflow.utils.CurrencyFormatter

@Composable
internal fun TransferWalletCard(
    headerLabel: String,
    walletName: String,
    balanceLabel: String,
    colorHex: String,
    iconName: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(parseHexColor(colorHex))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = headerLabel,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.72f),
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(
                    icon = mapIconNameToFinFlowIcon(iconName),
                    tint = Color.White,
                    size = 20.dp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = walletName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = balanceLabel,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
            VectorIcon(
                icon = FinFlowIcon.CHEVRON_DOWN,
                tint = Color.White,
                size = 16.dp
            )
        }
    }
}

@Composable
internal fun TransferAmountCard(
    amountInput: String,
    currentAmount: Double,
    quickAmounts: List<Pair<Double, String>>,
    onAmountInputChange: (String) -> Unit,
    onSelectAmount: (Double) -> Unit
) {
    val currencyTransformation = remember { CurrencyVisualTransformation("Rp ") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorSurface, RoundedCornerShape(20.dp))
            .border(1.dp, ColorBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Text(
            text = "TRANSFER AMOUNT (IDR)",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = ColorTextMuted,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (amountInput.isEmpty()) {
                Text(
                    text = "Rp 0",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMuted
                )
            }
            BasicTextField(
                value = amountInput,
                onValueChange = onAmountInputChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = currencyTransformation,
                cursorBrush = SolidColor(ColorPrimary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = ColorBorder.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickAmounts.forEach { (value, label) ->
                val isSelected = currentAmount == value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) ColorPrimaryLight else Color(0xFFF8FAFC))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) ColorPrimary else ColorBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectAmount(value) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) ColorPrimary else Color(0xFF475569)
                    )
                }
            }
        }
    }
}
