package com.finflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class FinFlowIcon {
    WALLET,
    BUILDING_BANK,
    CREDIT_CARD,
    BANKNOTE,
    COINS_INCOME,
    UTENSILS,
    CAR,
    SHOPPING_BAG,
    BOOK_OPEN,
    TRENDING_UP,
    GRID,
    HOME,
    REPORT_BAR,
    PLUS,
    CLOSE,
    CHEVRON_LEFT,
    CHEVRON_RIGHT,
    CHEVRON_DOWN,
    SEARCH,
    CHECK,
    TRASH,
    CAMERA,
    IMAGE_GALLERY,
    FOLDER,
    MIC,
    PENCIL,
    LOGOUT,
    MAIL,
    LOCK,
    EYE_OFF,
    EYE,
    USER,
    DOWNLOAD,
    SWAP,
    ZAP,
    SHIELD,
    INFO,
    ARROW_RIGHT,
    SETTINGS,
    GOOGLE
}

@Composable
fun VectorIcon(
    icon: FinFlowIcon,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    strokeWidthDp: Dp = 1.8.dp
) {
    val strokeWidthPx = with(LocalDensity.current) { strokeWidthDp.toPx() }
    val stroke = remember(strokeWidthPx) {
        Stroke(
            width = strokeWidthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    }
    Canvas(modifier = modifier.size(size)) {
        if (!drawFinanceOrCategoryIcon(icon, tint, stroke)) {
            drawUiActionIcon(icon, tint, stroke)
        }
    }
}

fun mapIconNameToFinFlowIcon(iconName: String): FinFlowIcon {
    return when (iconName.lowercase()) {
        "building_bank" -> FinFlowIcon.BUILDING_BANK
        "wallet" -> FinFlowIcon.WALLET
        "credit_card" -> FinFlowIcon.CREDIT_CARD
        "banknote" -> FinFlowIcon.BANKNOTE
        "utensils", "food" -> FinFlowIcon.UTENSILS
        "car", "transport" -> FinFlowIcon.CAR
        "shopping_bag", "shopping" -> FinFlowIcon.SHOPPING_BAG
        "book_open", "hutang", "bon", "education" -> FinFlowIcon.BOOK_OPEN
        "trending_up", "investment", "investment_return" -> FinFlowIcon.TRENDING_UP
        "zap", "bills" -> FinFlowIcon.ZAP
        else -> FinFlowIcon.GRID
    }
}
