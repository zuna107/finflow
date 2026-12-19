package com.finflow.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AnimatedModalOverlay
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
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSignInClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onSwitchToRegister: () -> Unit,
    onResetEmailChange: (String) -> Unit,
    onSendResetLink: () -> Unit,
    onDismissForgotPassword: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            // Brand Badge 48x48dp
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
                text = "Sign in to FinFlow",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter your credentials to access your wallets.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = ColorTextMuted
            )

            Spacer(modifier = Modifier.height(22.dp))
            SegmentedSwitcher(
                options = listOf("Sign In", "Create Account"),
                selectedIndex = 0,
                onSelect = { index ->
                    if (index == 1) onSwitchToRegister()
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
            AppTextField(
                label = "EMAIL",
                value = uiState.email,
                onValueChange = onEmailChange,
                leadingIcon = FinFlowIcon.MAIL
            )

            Spacer(modifier = Modifier.height(18.dp))
            AppTextField(
                label = "PASSWORD",
                value = uiState.password,
                onValueChange = onPasswordChange,
                leadingIcon = FinFlowIcon.LOCK,
                trailingIcon = if (uiState.isPasswordVisible) FinFlowIcon.EYE else FinFlowIcon.EYE_OFF,
                onTrailingIconClick = onTogglePasswordVisibility,
                rightLabelText = "Forgot password?",
                rightLabelColor = ColorPrimary,
                onRightLabelClick = onForgotPasswordClick,
                isPassword = true,
                passwordVisible = uiState.isPasswordVisible
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = uiState.errorMessage,
                    fontSize = 12.sp,
                    color = ColorExpense,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(26.dp))
            AppPrimaryButton(
                text = "Sign In",
                onClick = onSignInClick,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))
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

            Spacer(modifier = Modifier.height(24.dp))
            AppOutlineButton(
                text = "Continue with Google",
                onClick = onGoogleSignInClick,
                leadingContent = { com.finflow.ui.components.GoogleLogo() }
            )

            Spacer(modifier = Modifier.navigationBarsPadding().height(16.dp))
        }

        AnimatedModalOverlay(visible = uiState.showForgotPasswordSheet) {
            ForgotPasswordSheet(
                resetEmail = uiState.resetEmail,
                onResetEmailChange = onResetEmailChange,
                resetSuccessMessage = uiState.resetSuccessMessage,
                resetErrorMessage = uiState.errorMessage,
                onSendResetLink = onSendResetLink,
                onDismiss = onDismissForgotPassword
            )
        }
    }
}
