package com.finflow.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: FinFlowIcon? = null,
    trailingIcon: FinFlowIcon? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    rightLabelText: String? = null,
    rightLabelColor: Color = ColorTextMuted,
    onRightLabelClick: (() -> Unit)? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    useOutlineStyle: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    readOnly: Boolean = false
) {
    Column(modifier = modifier) {
        if (label.isNotEmpty() || rightLabelText != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMuted,
                    letterSpacing = 0.5.sp
                )
                if (rightLabelText != null) {
                    Text(
                        text = rightLabelText,
                        fontSize = 12.sp,
                        fontWeight = if (rightLabelColor == ColorPrimary) FontWeight.SemiBold else FontWeight.Medium,
                        color = rightLabelColor,
                        modifier = if (onRightLabelClick != null) {
                            Modifier.clickable { onRightLabelClick() }
                        } else {
                            Modifier
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        val containerColor = if (useOutlineStyle) Color(0xFFF8FAFC) else ColorSecondaryBg
        val shape = RoundedCornerShape(14.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(containerColor, shape)
                .then(
                    if (useOutlineStyle) {
                        Modifier.border(1.dp, ColorBorder, shape)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    VectorIcon(
                        icon = leadingIcon,
                        tint = ColorTextMuted,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = ColorTextMuted
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        readOnly = readOnly,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = ColorTextMain,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        visualTransformation = if (isPassword && !passwordVisible) {
                            PasswordVisualTransformation()
                        } else {
                            visualTransformation
                        },
                        keyboardOptions = keyboardOptions,
                        cursorBrush = SolidColor(ColorPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = if (onTrailingIconClick != null) {
                            Modifier.clickable { onTrailingIconClick() }
                        } else {
                            Modifier
                        }
                    ) {
                        VectorIcon(
                            icon = trailingIcon,
                            tint = ColorTextMuted,
                            size = 18.dp
                        )
                    }
                }
            }
        }
    }
}
