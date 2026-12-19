package com.finflow.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

internal fun DrawScope.drawFinanceOrCategoryIcon(
    icon: FinFlowIcon,
    tint: Color,
    stroke: Stroke
): Boolean {
    val w = size.width
    val h = size.height
    when (icon) {
        FinFlowIcon.WALLET -> {
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.58f), CornerRadius(w * 0.12f), stroke)
            drawLine(tint, Offset(w * 0.14f, h * 0.36f), Offset(w * 0.86f, h * 0.36f), stroke.width, StrokeCap.Round)
            drawRoundRect(tint, Offset(w * 0.62f, h * 0.46f), Size(w * 0.24f, h * 0.18f), CornerRadius(w * 0.06f), stroke)
        }
        FinFlowIcon.BUILDING_BANK -> {
            drawRoundRect(tint, Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.64f), CornerRadius(w * 0.06f), stroke)
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.42f), Size(w * 0.14f, h * 0.40f), CornerRadius(w * 0.04f), stroke)
            drawRoundRect(tint, Offset(w * 0.72f, h * 0.42f), Size(w * 0.14f, h * 0.40f), CornerRadius(w * 0.04f), stroke)
            drawLine(tint, Offset(w * 0.10f, h * 0.82f), Offset(w * 0.90f, h * 0.82f), stroke.width, StrokeCap.Round)
            for (row in 0..2) {
                val yPos = h * (0.32f + row * 0.15f)
                drawLine(tint, Offset(w * 0.42f, yPos), Offset(w * 0.58f, yPos), stroke.width, StrokeCap.Round)
            }
        }
        FinFlowIcon.CREDIT_CARD -> {
            drawRoundRect(tint, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.52f), CornerRadius(w * 0.10f), stroke)
            drawLine(tint, Offset(w * 0.12f, h * 0.42f), Offset(w * 0.88f, h * 0.42f), stroke.width, StrokeCap.Round)
        }
        FinFlowIcon.BANKNOTE -> {
            drawRoundRect(tint, Offset(w * 0.12f, h * 0.26f), Size(w * 0.76f, h * 0.48f), CornerRadius(w * 0.08f), stroke)
            drawCircle(tint, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
        }
        FinFlowIcon.COINS_INCOME -> {
            drawCircle(tint, radius = w * 0.22f, center = Offset(w * 0.40f, h * 0.40f), style = stroke)
            drawCircle(tint, radius = w * 0.22f, center = Offset(w * 0.60f, h * 0.60f), style = stroke)
        }
        FinFlowIcon.UTENSILS -> {
            drawLine(tint, Offset(w * 0.34f, h * 0.20f), Offset(w * 0.34f, h * 0.80f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.24f, h * 0.20f), Offset(w * 0.24f, h * 0.42f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.44f, h * 0.20f), Offset(w * 0.44f, h * 0.42f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.24f, h * 0.42f), Offset(w * 0.44f, h * 0.42f), stroke.width, StrokeCap.Round)
            val knife = Path().apply {
                moveTo(w * 0.66f, h * 0.20f)
                lineTo(w * 0.66f, h * 0.80f)
                moveTo(w * 0.66f, h * 0.20f)
                quadraticTo(w * 0.80f, h * 0.28f, w * 0.76f, h * 0.50f)
                lineTo(w * 0.66f, h * 0.50f)
            }
            drawPath(knife, color = tint, style = stroke)
        }
        FinFlowIcon.CAR -> {
            val body = Path().apply {
                moveTo(w * 0.16f, h * 0.56f)
                lineTo(w * 0.26f, h * 0.34f)
                lineTo(w * 0.74f, h * 0.34f)
                lineTo(w * 0.84f, h * 0.56f)
                lineTo(w * 0.84f, h * 0.72f)
                lineTo(w * 0.16f, h * 0.72f)
                close()
            }
            drawPath(body, color = tint, style = stroke)
            drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.30f, h * 0.72f), style = stroke)
            drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.70f, h * 0.72f), style = stroke)
        }
        FinFlowIcon.SHOPPING_BAG -> {
            drawRoundRect(tint, Offset(w * 0.20f, h * 0.34f), Size(w * 0.60f, h * 0.48f), CornerRadius(w * 0.08f), stroke)
            val handle = Path().apply {
                moveTo(w * 0.36f, h * 0.34f)
                quadraticTo(w * 0.50f, h * 0.14f, w * 0.64f, h * 0.34f)
            }
            drawPath(handle, color = tint, style = stroke)
        }
        FinFlowIcon.BOOK_OPEN -> {
            val p = Path().apply {
                moveTo(w * 0.50f, h * 0.26f)
                quadraticTo(w * 0.32f, h * 0.20f, w * 0.14f, h * 0.26f)
                lineTo(w * 0.14f, h * 0.76f)
                quadraticTo(w * 0.32f, h * 0.70f, w * 0.50f, h * 0.76f)
                quadraticTo(w * 0.68f, h * 0.70f, w * 0.86f, h * 0.76f)
                lineTo(w * 0.86f, h * 0.26f)
                quadraticTo(w * 0.68f, h * 0.20f, w * 0.50f, h * 0.26f)
                moveTo(w * 0.50f, h * 0.26f)
                lineTo(w * 0.50f, h * 0.76f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.TRENDING_UP -> {
            val p = Path().apply {
                moveTo(w * 0.16f, h * 0.68f)
                lineTo(w * 0.42f, h * 0.44f)
                lineTo(w * 0.58f, h * 0.58f)
                lineTo(w * 0.84f, h * 0.32f)
                moveTo(w * 0.64f, h * 0.32f)
                lineTo(w * 0.84f, h * 0.32f)
                lineTo(w * 0.84f, h * 0.52f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.GRID -> {
            val s = w * 0.28f
            drawRoundRect(tint, Offset(w * 0.16f, h * 0.16f), Size(s, s), CornerRadius(w * 0.05f), stroke)
            drawRoundRect(tint, Offset(w * 0.56f, h * 0.16f), Size(s, s), CornerRadius(w * 0.05f), stroke)
            drawRoundRect(tint, Offset(w * 0.16f, h * 0.56f), Size(s, s), CornerRadius(w * 0.05f), stroke)
            drawRoundRect(tint, Offset(w * 0.56f, h * 0.56f), Size(s, s), CornerRadius(w * 0.05f), stroke)
        }
        else -> return false
    }
    return true
}
