package com.finflow.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

internal fun DrawScope.drawUiActionIcon(
    icon: FinFlowIcon,
    tint: Color,
    stroke: Stroke
) {
    val w = size.width
    val h = size.height
    when (icon) {
        FinFlowIcon.HOME -> {
            val p = Path().apply {
                moveTo(w * 0.16f, h * 0.45f)
                lineTo(w * 0.50f, h * 0.16f)
                lineTo(w * 0.84f, h * 0.45f)
                lineTo(w * 0.84f, h * 0.84f)
                lineTo(w * 0.16f, h * 0.84f)
                close()
            }
            drawPath(p, color = tint, style = stroke)
            drawRoundRect(tint, Offset(w * 0.40f, h * 0.56f), Size(w * 0.20f, h * 0.28f), CornerRadius(w * 0.03f), stroke)
        }
        FinFlowIcon.REPORT_BAR -> {
            drawLine(tint, Offset(w * 0.24f, h * 0.82f), Offset(w * 0.24f, h * 0.54f), stroke.width * 1.2f, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.82f), Offset(w * 0.50f, h * 0.22f), stroke.width * 1.2f, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.76f, h * 0.82f), Offset(w * 0.76f, h * 0.42f), stroke.width * 1.2f, StrokeCap.Round)
        }
        FinFlowIcon.PLUS -> {
            drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.80f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), stroke.width, StrokeCap.Round)
        }
        FinFlowIcon.CLOSE -> {
            drawLine(tint, Offset(w * 0.26f, h * 0.26f), Offset(w * 0.74f, h * 0.74f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.74f, h * 0.26f), Offset(w * 0.26f, h * 0.74f), stroke.width, StrokeCap.Round)
        }
        FinFlowIcon.CHEVRON_LEFT -> {
            val p = Path().apply {
                moveTo(w * 0.62f, h * 0.24f)
                lineTo(w * 0.36f, h * 0.50f)
                lineTo(w * 0.62f, h * 0.76f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.CHEVRON_RIGHT -> {
            val p = Path().apply {
                moveTo(w * 0.38f, h * 0.24f)
                lineTo(w * 0.64f, h * 0.50f)
                lineTo(w * 0.38f, h * 0.76f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.CHEVRON_DOWN -> {
            val p = Path().apply {
                moveTo(w * 0.26f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.62f)
                lineTo(w * 0.74f, h * 0.38f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.SEARCH -> {
            drawCircle(tint, radius = w * 0.26f, center = Offset(w * 0.44f, h * 0.44f), style = stroke)
            drawLine(tint, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.84f, h * 0.84f), stroke.width, StrokeCap.Round)
        }
        FinFlowIcon.CHECK -> {
            val p = Path().apply {
                moveTo(w * 0.20f, h * 0.52f)
                lineTo(w * 0.42f, h * 0.74f)
                lineTo(w * 0.80f, h * 0.28f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.TRASH -> {
            drawLine(tint, Offset(w * 0.20f, h * 0.26f), Offset(w * 0.80f, h * 0.26f), stroke.width, StrokeCap.Round)
            drawRoundRect(tint, Offset(w * 0.28f, h * 0.26f), Size(w * 0.44f, h * 0.58f), CornerRadius(w * 0.06f), stroke)
            drawLine(tint, Offset(w * 0.40f, h * 0.16f), Offset(w * 0.60f, h * 0.16f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.42f, h * 0.42f), Offset(w * 0.42f, h * 0.68f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.58f, h * 0.42f), Offset(w * 0.58f, h * 0.68f), stroke.width, StrokeCap.Round)
        }
        FinFlowIcon.CAMERA -> {
            val p = Path().apply {
                moveTo(w * 0.14f, h * 0.34f)
                lineTo(w * 0.30f, h * 0.34f)
                lineTo(w * 0.38f, h * 0.22f)
                lineTo(w * 0.62f, h * 0.22f)
                lineTo(w * 0.70f, h * 0.34f)
                lineTo(w * 0.86f, h * 0.34f)
                lineTo(w * 0.86f, h * 0.78f)
                lineTo(w * 0.14f, h * 0.78f)
                close()
            }
            drawPath(p, color = tint, style = stroke)
            drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.56f), style = stroke)
        }
        FinFlowIcon.IMAGE_GALLERY -> {
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.64f), CornerRadius(w * 0.10f), stroke)
            drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.34f, h * 0.38f), style = stroke)
            val p = Path().apply {
                moveTo(w * 0.18f, h * 0.74f)
                lineTo(w * 0.44f, h * 0.52f)
                lineTo(w * 0.62f, h * 0.66f)
                lineTo(w * 0.74f, h * 0.56f)
                lineTo(w * 0.84f, h * 0.70f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.FOLDER -> {
            val p = Path().apply {
                moveTo(w * 0.14f, h * 0.26f)
                lineTo(w * 0.40f, h * 0.26f)
                lineTo(w * 0.48f, h * 0.36f)
                lineTo(w * 0.86f, h * 0.36f)
                lineTo(w * 0.86f, h * 0.78f)
                lineTo(w * 0.14f, h * 0.78f)
                close()
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.MIC -> {
            drawRoundRect(tint, Offset(w * 0.36f, h * 0.16f), Size(w * 0.28f, h * 0.44f), CornerRadius(w * 0.14f), stroke)
            val arc = Path().apply {
                moveTo(w * 0.24f, h * 0.46f)
                quadraticTo(w * 0.50f, h * 0.78f, w * 0.76f, h * 0.46f)
            }
            drawPath(arc, color = tint, style = stroke)
            drawLine(tint, Offset(w * 0.50f, h * 0.66f), Offset(w * 0.50f, h * 0.84f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.34f, h * 0.84f), Offset(w * 0.66f, h * 0.84f), stroke.width, StrokeCap.Round)
        }
        FinFlowIcon.PENCIL -> {
            val p = Path().apply {
                moveTo(w * 0.20f, h * 0.80f)
                lineTo(w * 0.34f, h * 0.76f)
                lineTo(w * 0.78f, h * 0.32f)
                lineTo(w * 0.68f, h * 0.22f)
                lineTo(w * 0.24f, h * 0.66f)
                close()
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.LOGOUT -> {
            val p = Path().apply {
                moveTo(w * 0.46f, h * 0.20f)
                lineTo(w * 0.22f, h * 0.20f)
                lineTo(w * 0.22f, h * 0.80f)
                lineTo(w * 0.46f, h * 0.80f)
            }
            drawPath(p, color = tint, style = stroke)
            drawLine(tint, Offset(w * 0.38f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), stroke.width, StrokeCap.Round)
            val arrow = Path().apply {
                moveTo(w * 0.66f, h * 0.34f)
                lineTo(w * 0.82f, h * 0.50f)
                lineTo(w * 0.66f, h * 0.66f)
            }
            drawPath(arrow, color = tint, style = stroke)
        }
        FinFlowIcon.MAIL -> {
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.52f), CornerRadius(w * 0.08f), stroke)
            val flap = Path().apply {
                moveTo(w * 0.16f, h * 0.28f)
                lineTo(w * 0.50f, h * 0.54f)
                lineTo(w * 0.84f, h * 0.28f)
            }
            drawPath(flap, color = tint, style = stroke)
        }
        FinFlowIcon.LOCK -> {
            drawRoundRect(tint, Offset(w * 0.22f, h * 0.46f), Size(w * 0.56f, h * 0.38f), CornerRadius(w * 0.08f), stroke)
            val shackle = Path().apply {
                moveTo(w * 0.34f, h * 0.46f)
                lineTo(w * 0.34f, h * 0.32f)
                quadraticTo(w * 0.50f, h * 0.14f, w * 0.66f, h * 0.32f)
                lineTo(w * 0.66f, h * 0.46f)
            }
            drawPath(shackle, color = tint, style = stroke)
        }
        FinFlowIcon.EYE, FinFlowIcon.EYE_OFF -> {
            val eye = Path().apply {
                moveTo(w * 0.12f, h * 0.50f)
                quadraticTo(w * 0.50f, h * 0.18f, w * 0.88f, h * 0.50f)
                quadraticTo(w * 0.50f, h * 0.82f, w * 0.12f, h * 0.50f)
            }
            drawPath(eye, color = tint, style = stroke)
            drawCircle(tint, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
            if (icon == FinFlowIcon.EYE_OFF) {
                drawLine(tint, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.82f, h * 0.82f), stroke.width, StrokeCap.Round)
            }
        }
        FinFlowIcon.USER -> {
            drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.34f), style = stroke)
            val shoulders = Path().apply {
                moveTo(w * 0.22f, h * 0.82f)
                quadraticTo(w * 0.50f, h * 0.56f, w * 0.78f, h * 0.82f)
            }
            drawPath(shoulders, color = tint, style = stroke)
        }
        FinFlowIcon.DOWNLOAD -> {
            drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.64f), stroke.width, StrokeCap.Round)
            val arrow = Path().apply {
                moveTo(w * 0.34f, h * 0.48f)
                lineTo(w * 0.50f, h * 0.64f)
                lineTo(w * 0.66f, h * 0.48f)
            }
            drawPath(arrow, color = tint, style = stroke)
            val tray = Path().apply {
                moveTo(w * 0.20f, h * 0.68f)
                lineTo(w * 0.20f, h * 0.82f)
                lineTo(w * 0.80f, h * 0.82f)
                lineTo(w * 0.80f, h * 0.68f)
            }
            drawPath(tray, color = tint, style = stroke)
        }
        FinFlowIcon.SWAP -> {
            val p = Path().apply {
                moveTo(w * 0.24f, h * 0.36f)
                lineTo(w * 0.76f, h * 0.36f)
                lineTo(w * 0.62f, h * 0.22f)
                moveTo(w * 0.76f, h * 0.64f)
                lineTo(w * 0.24f, h * 0.64f)
                lineTo(w * 0.38f, h * 0.78f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.ZAP -> {
            val p = Path().apply {
                moveTo(w * 0.56f, h * 0.14f)
                lineTo(w * 0.24f, h * 0.54f)
                lineTo(w * 0.50f, h * 0.54f)
                lineTo(w * 0.44f, h * 0.86f)
                lineTo(w * 0.76f, h * 0.46f)
                lineTo(w * 0.50f, h * 0.46f)
                close()
            }
            drawPath(p, color = tint)
        }
        FinFlowIcon.SHIELD -> {
            val p = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.80f, h * 0.26f)
                lineTo(w * 0.80f, h * 0.52f)
                quadraticTo(w * 0.80f, h * 0.76f, w * 0.50f, h * 0.88f)
                quadraticTo(w * 0.20f, h * 0.76f, w * 0.20f, h * 0.52f)
                lineTo(w * 0.20f, h * 0.26f)
                close()
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.INFO -> {
            drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
            drawCircle(tint, radius = stroke.width * 0.6f, center = Offset(w * 0.50f, h * 0.50f))
        }
        FinFlowIcon.ARROW_RIGHT -> {
            drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), stroke.width, StrokeCap.Round)
            val p = Path().apply {
                moveTo(w * 0.58f, h * 0.30f)
                lineTo(w * 0.80f, h * 0.50f)
                lineTo(w * 0.58f, h * 0.70f)
            }
            drawPath(p, color = tint, style = stroke)
        }
        FinFlowIcon.SETTINGS -> {
            val cx = w * 0.50f
            val cy = h * 0.50f
            drawCircle(tint, radius = w * 0.13f, center = Offset(cx, cy), style = stroke)
            val gear = Path()
            val teeth = 6
            val steps = teeth * 24
            for (i in 0..steps) {
                val angle = -Math.PI / 2.0 + (2.0 * Math.PI * i / steps)
                // Smooth cosine-shaped 6-tooth continuous gear contour (HoYoLAB style)
                val wave = kotlin.math.cos(teeth * (angle + Math.PI / 2.0))
                val shaped = wave * 0.85 + kotlin.math.cos(3.0 * teeth * (angle + Math.PI / 2.0)) * 0.15
                val r = w * (0.34f + 0.065f * shaped.toFloat())
                val x = cx + (kotlin.math.cos(angle) * r).toFloat()
                val y = cy + (kotlin.math.sin(angle) * r).toFloat()
                if (i == 0) gear.moveTo(x, y) else gear.lineTo(x, y)
            }
            gear.close()
            drawPath(gear, color = tint, style = stroke)
        }
        FinFlowIcon.GOOGLE -> {
            drawLine(tint, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.50f, h * 0.50f), stroke.width, StrokeCap.Round)
            drawArc(tint, 25f, 300f, false, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), style = stroke)
        }
        else -> Unit
    }
}
