package com.finflow.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // White Bottom Bar surface with top rounded corners and navigation bars filler
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
                .background(ColorSurface, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTabItem(
                    label = "Home",
                    icon = FinFlowIcon.HOME,
                    selected = currentRoute == Screen.Dashboard.route,
                    onClick = { onNavigate(Screen.Dashboard.route) },
                    modifier = Modifier.weight(1f)
                )

                NavTabItem(
                    label = "Debt",
                    icon = FinFlowIcon.BOOK_OPEN,
                    selected = currentRoute == Screen.DebtReport.route,
                    onClick = { onNavigate(Screen.DebtReport.route) },
                    modifier = Modifier.weight(1f)
                )

                // Center spacer for Floating Action Button
                Spacer(modifier = Modifier.width(64.dp))

                NavTabItem(
                    label = "Report",
                    icon = FinFlowIcon.REPORT_BAR,
                    selected = currentRoute == Screen.Report.route,
                    onClick = { onNavigate(Screen.Report.route) },
                    modifier = Modifier.weight(1f)
                )

                NavTabItem(
                    label = "Wallets",
                    icon = FinFlowIcon.WALLET,
                    selected = currentRoute == Screen.ManageWallets.route,
                    onClick = { onNavigate(Screen.ManageWallets.route) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Extends white background cleanly through the system navigation bar (Back/Home/Recents buttons)
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        // Center Floating Action Button (+) using hardware Surface elevation
        Surface(
            onClick = onFabClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(56.dp),
            shape = CircleShape,
            color = ColorPrimary,
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                VectorIcon(
                    icon = FinFlowIcon.PLUS,
                    tint = Color.White,
                    size = 22.dp,
                    strokeWidthDp = 2.2.dp
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: FinFlowIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (selected) ColorPrimary else ColorTextMuted,
        animationSpec = tween(durationMillis = 180),
        label = "navTabTint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navTabScale"
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        VectorIcon(
            icon = icon,
            tint = tint,
            size = 20.dp,
            modifier = Modifier.scale(iconScale)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint
        )
    }
}
