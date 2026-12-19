package com.finflow.ui.screens.settings

import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.ui.components.AppPrimaryButton
import com.finflow.ui.components.FinFlowIcon
import com.finflow.ui.components.SegmentedSwitcher
import com.finflow.ui.components.VectorIcon
import com.finflow.ui.screens.dashboard.DashboardUiState
import com.finflow.ui.theme.ColorBgApp
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted
import com.finflow.widget.FinFlowWidgetUpdater
import com.finflow.widget.OverviewWidgetProvider
import com.finflow.widget.QuickActionsWidgetProvider
import kotlinx.coroutines.launch

private data class WidgetSlideInfo(
    val chipLabel: String,
    val title: String,
    val description: String,
    val providerClass: Class<out AppWidgetProvider>
)

@Composable
fun WidgetSetupScreen(
    uiState: DashboardUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val slides = listOf(
        WidgetSlideInfo(
            chipLabel = "Aksi Cepat (4x2)",
            title = "Widget Aksi Cepat (4x2)",
            description = "Voice membuka pop-up langsung di layar utama tanpa masuk aplikasi. Scan & Manual langsung menuju halaman input.",
            providerClass = QuickActionsWidgetProvider::class.java
        ),
        WidgetSlideInfo(
            chipLabel = "Ringkasan (4x4)",
            title = "Widget Ringkasan & Transaksi",
            description = "Menampilkan tanggal hari ini, total saldo, arus kas, serta 3 transaksi terbaru langsung di layar utama.",
            providerClass = OverviewWidgetProvider::class.java
        )
    )

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { slides.size })
    val activeSlide = slides[pagerState.currentPage]

    LaunchedEffect(Unit) {
        FinFlowWidgetUpdater.pinSuccessEvents.collect {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            runCatching { context.startActivity(homeIntent) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBgApp)
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        // Centered Top Header (Gambar 3 & 4 style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ColorSurface)
                    .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                VectorIcon(icon = FinFlowIcon.CHEVRON_LEFT, tint = ColorTextMain, size = 18.dp)
            }
            Text(
                text = "Tambahkan Widget",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Top Selector Tab (SegmentedSwitcher matching app-wide tabs)
        SegmentedSwitcher(
            options = slides.map { it.chipLabel },
            selectedIndex = pagerState.currentPage,
            onSelect = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Active Widget Title & Description
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = activeSlide.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMain,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = activeSlide.description,
                fontSize = 12.sp,
                color = ColorTextMuted,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
        }

        // Slideable Widget Preview Carousel
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (page == 0) {
                    QuickActionsPreviewCard(
                        balance = uiState.currentBalance,
                        income = uiState.totalIncomeMonth,
                        expense = uiState.totalExpenseMonth
                    )
                } else {
                    OverviewPreviewCard(
                        balance = uiState.currentBalance,
                        income = uiState.totalIncomeMonth,
                        expense = uiState.totalExpenseMonth,
                        recentTxs = uiState.todayTransactions.take(3)
                    )
                }
            }
        }

        // Pager Indicator Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) ColorPrimary else ColorBorder)
                )
            }
        }

        // Bottom Primary Add Button
        AppPrimaryButton(
            text = "+ Tambahkan Widget",
            onClick = { pinOrExplain(context, activeSlide.providerClass) },
            backgroundColor = ColorPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .clip(RoundedCornerShape(100.dp))
        )
    }
}

private fun <T : AppWidgetProvider> pinOrExplain(
    context: Context,
    providerClass: Class<T>
) {
    val launched = FinFlowWidgetUpdater.requestPinWidget(context, providerClass)
    if (!launched) {
        Toast.makeText(
            context,
            "Tekan lama layar utama > Widget > FinFlow untuk memasang widget",
            Toast.LENGTH_LONG
        ).show()
    }
}
