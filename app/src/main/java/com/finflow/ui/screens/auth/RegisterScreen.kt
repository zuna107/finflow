package com.finflow.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AppOutlineButton
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.AppTextField
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorPrimaryLight
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onRegisterClick: () -> Unit,
    onGoogleSignUpClick: () -> Unit,
    onSwitchToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currencyMenuExpanded by remember { mutableStateOf(false) }
    val currencies = listOf(
        "IDR - Indonesian Rupiah (Rp)",
        "USD - US Dollar ($)",
        "SGD - Singapore Dollar (S$)"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorSurface)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(ColorPrimaryLight, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            VectorIcon(
                icon = FinFlowIcon.WALLET,
                tint = ColorPrimary,
                size = 24.dp
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Create your account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = ColorTextMain
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Start tracking receipts and wallets in seconds.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = ColorTextMuted
        )

        Spacer(modifier = Modifier.height(22.dp))
        SegmentedSwitcher(
            options = listOf("Sign In", "Create Account"),
            selectedIndex = 1,
            onSelect = { index ->
                if (index == 0) onSwitchToLogin()
            }
        )

        Spacer(modifier = Modifier.height(22.dp))
        AppTextField(
            label = "FULL NAME",
            value = uiState.fullName,
            onValueChange = onFullNameChange,
            leadingIcon = FinFlowIcon.USER
        )

        Spacer(modifier = Modifier.height(16.dp))
        AppTextField(
            label = "EMAIL",
            value = uiState.email,
            onValueChange = onEmailChange,
            leadingIcon = FinFlowIcon.MAIL
        )

        Spacer(modifier = Modifier.height(16.dp))
        AppTextField(
            label = "PASSWORD",
            value = uiState.password,
            onValueChange = onPasswordChange,
            leadingIcon = FinFlowIcon.LOCK,
            trailingIcon = if (uiState.isPasswordVisible) FinFlowIcon.EYE else FinFlowIcon.EYE_OFF,
            onTrailingIconClick = onTogglePasswordVisibility,
            rightLabelText = "Min. 8 characters",
            rightLabelColor = ColorTextMuted,
            isPassword = true,
            passwordVisible = uiState.isPasswordVisible
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "PRIMARY CURRENCY",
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
                    .clip(RoundedCornerShape(14.dp))
                    .background(ColorSecondaryBg)
                    .clickable { currencyMenuExpanded = true }
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VectorIcon(
                        icon = FinFlowIcon.BANKNOTE,
                        tint = ColorTextMuted,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = uiState.primaryCurrency,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorTextMain
                    )
                }
                VectorIcon(
                    icon = FinFlowIcon.CHEVRON_DOWN,
                    tint = ColorTextMuted,
                    size = 16.dp
                )
            }

            DropdownMenu(
                expanded = currencyMenuExpanded,
                onDismissRequest = { currencyMenuExpanded = false },
                offset = DpOffset(0.dp, 6.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = ColorSurface,
                tonalElevation = 0.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, ColorBorder),
                modifier = Modifier.width(maxWidth)
            ) {
                currencies.forEachIndexed { index, currency ->
                    val isSelected = currency == uiState.primaryCurrency
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currency,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) ColorPrimary else ColorTextMain
                                )
                                if (isSelected) {
                                    VectorIcon(icon = FinFlowIcon.CHECK, tint = ColorPrimary, size = 16.dp)
                                }
                            }
                        },
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) ColorPrimaryLight.copy(alpha = 0.45f) else Color.Transparent),
                        onClick = {
                            onCurrencyChange(currency)
                            currencyMenuExpanded = false
                        }
                    )
                    if (index < currencies.lastIndex) {
                        HorizontalDivider(
                            color = ColorBorder.copy(alpha = 0.35f),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = uiState.errorMessage,
                fontSize = 12.sp,
                color = ColorExpense,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        AppPrimaryButton(
            text = "Create Account",
            onClick = onRegisterClick,
            enabled = !uiState.isLoading
        )

        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = ColorBorder)
            Text(
                text = "OR",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorTextMuted,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = ColorBorder)
        }

        Spacer(modifier = Modifier.height(22.dp))
        AppOutlineButton(
            text = "Sign up with Google",
            onClick = onGoogleSignUpClick,
            leadingContent = { com.finflow.ui.components.GoogleLogo() }
        )

        Spacer(modifier = Modifier.navigationBarsPadding().height(16.dp))
    }
}
