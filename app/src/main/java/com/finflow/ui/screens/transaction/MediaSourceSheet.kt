package com.finflow.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain

@Composable
fun MediaSourceSheet(
    onPhotoLibraryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onChooseFileClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(312.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ColorSurface)
                .clickable(
                    enabled = false,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .padding(vertical = 10.dp)
        ) {
            MediaSourceRow(
                label = "Photo Library",
                icon = FinFlowIcon.IMAGE_GALLERY,
                onClick = onPhotoLibraryClick
            )
            HorizontalDivider(
                color = ColorBorder.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            MediaSourceRow(
                label = "Take Photo",
                icon = FinFlowIcon.CAMERA,
                onClick = onTakePhotoClick
            )
            HorizontalDivider(
                color = ColorBorder.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            MediaSourceRow(
                label = "Choose File",
                icon = FinFlowIcon.FOLDER,
                onClick = onChooseFileClick
            )
        }
    }
}

@Composable
private fun MediaSourceRow(
    label: String,
    icon: FinFlowIcon,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VectorIcon(
            icon = icon,
            tint = ColorTextMain,
            size = 22.dp
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = ColorTextMain
        )
    }
}
