package com.finflow.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorExpense
import com.finflow.ui.theme.ColorIncome
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun ForgotPasswordSheet(
    resetEmail: String,
    onResetEmailChange: (String) -> Unit,
    resetSuccessMessage: String?,
    resetErrorMessage: String? = null,
    onSendResetLink: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = "Reset Password",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextMain
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .border(1.dp, ColorBorder, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    VectorIcon(icon = FinFlowIcon.CLOSE, tint = ColorTextMain, size = 16.dp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter your account email and we will send a recovery link.",
                fontSize = 13.sp,
                color = ColorTextMuted
            )

            Spacer(modifier = Modifier.height(18.dp))
            AppTextField(
                label = "EMAIL",
                value = resetEmail,
                onValueChange = onResetEmailChange,
                leadingIcon = FinFlowIcon.MAIL
            )

            if (!resetErrorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = resetErrorMessage,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorExpense
                )
            }

            if (!resetSuccessMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = resetSuccessMessage,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorIncome
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            AppPrimaryButton(
                text = "Send Recovery Link",
                onClick = onSendResetLink
            )
            Spacer(modifier = Modifier.navigationBarsPadding().height(12.dp))
        }
    }
}
