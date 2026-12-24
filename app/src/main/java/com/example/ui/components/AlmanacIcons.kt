package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.strokeStyle(strokeWidthDp: Dp = 1.75.dp) = Stroke(
    width = strokeWidthDp.toPx(),
    cap = StrokeCap.Round,
    join = StrokeJoin.Round
)

private fun DrawScope.p(x: Float, y: Float) = Offset(x / 24f * size.width, y / 24f * size.height)
private fun DrawScope.sx(v: Float) = v / 24f * size.width
private fun DrawScope.sy(v: Float) = v / 24f * size.height

@Composable
fun AlmanacCalendarIcon(color: Color, modifier: Modifier = Modifier.size(22.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawRoundRect(
            color = color,
            topLeft = p(3.5f, 5f),
            size = Size(sx(17f), sy(15.5f)),
            cornerRadius = CornerRadius(sx(2.5f), sy(2.5f)),
            style = st
        )
        drawLine(color, p(3.5f, 9.5f), p(20.5f, 9.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(8f, 3f), p(8f, 6.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(16f, 3f), p(16f, 6.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawCircle(color, radius = sx(1.3f), center = p(8.5f, 14f))
        drawLine(color, p(12f, 14f), p(16.5f, 14f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(7.5f, 17.5f), p(12.5f, 17.5f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacDeepamIcon(color: Color, modifier: Modifier = Modifier.size(22.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        // Flame teardrop
        val flame = Path().apply {
            moveTo(sx(12f), sy(3f))
            cubicTo(sx(14.8f), sy(6.2f), sx(15.2f), sy(9f), sx(12f), sy(11f))
            cubicTo(sx(8.8f), sy(9f), sx(9.2f), sy(6.2f), sx(12f), sy(3f))
            close()
        }
        drawPath(flame, color, style = st)
        // Bowl
        val bowl = Path().apply {
            moveTo(sx(3.5f), sy(13.5f))
            lineTo(sx(20.5f), sy(13.5f))
            cubicTo(sx(20f), sy(17.5f), sx(16.5f), sy(19f), sx(12f), sy(19f))
            cubicTo(sx(7.5f), sy(19f), sx(4f), sy(17.5f), sx(3.5f), sy(13.5f))
            close()
        }
        drawPath(bowl, color, style = st)
        // Base line
        drawLine(color, p(8f, 21f), p(16f, 21f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacKalashIcon(color: Color, modifier: Modifier = Modifier.size(22.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        // Coconut dome
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = p(8.5f, 3.2f),
            size = Size(sx(7f), sy(6.5f)),
            style = st
        )
        // Side mango leaves
        val leftLeaf = Path().apply {
            moveTo(sx(8.5f), sy(8.5f))
            quadraticTo(sx(4.5f), sy(6.8f), sx(3.8f), sy(10.5f))
            quadraticTo(sx(6.2f), sy(10.8f), sx(8.5f), sy(9.2f))
        }
        val rightLeaf = Path().apply {
            moveTo(sx(15.5f), sy(8.5f))
            quadraticTo(sx(19.5f), sy(6.8f), sx(20.2f), sy(10.5f))
            quadraticTo(sx(17.8f), sy(10.8f), sx(15.5f), sy(9.2f))
        }
        drawPath(leftLeaf, color, style = st)
        drawPath(rightLeaf, color, style = st)
        // Pot neck rim
        drawLine(color, p(8.5f, 9f), p(15.5f, 9f), strokeWidth.toPx(), StrokeCap.Round)
        // Pot body
        val pot = Path().apply {
            moveTo(sx(9f), sy(9f))
            cubicTo(sx(6f), sy(11.5f), sx(5.2f), sy(16f), sx(8f), sy(19.5f))
            lineTo(sx(16f), sy(19.5f))
            cubicTo(sx(18.8f), sy(16f), sx(18f), sy(11.5f), sx(15f), sy(9f))
        }
        drawPath(pot, color, style = st)
        // Pot base
        drawLine(color, p(8.5f, 21f), p(15.5f, 21f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacCrescentStarIcon(color: Color, modifier: Modifier = Modifier.size(22.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        val moon = Path().apply {
            moveTo(sx(15.8f), sy(4.2f))
            arcTo(
                rect = Rect(sx(3.5f), sy(4f), sx(19.5f), sy(20f)),
                startAngleDegrees = -55f,
                sweepAngleDegrees = -230f,
                forceMoveTo = false
            )
            cubicTo(sx(13.8f), sy(17.2f), sx(12.2f), sy(10.8f), sx(15.8f), sy(4.2f))
            close()
        }
        drawPath(moon, color, style = st)
        // Minimal 4-point star
        val cx = 17.5f
        val cy = 8f
        drawLine(color, p(cx, cy - 2.3f), p(cx, cy + 2.3f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(cx - 2.3f, cy), p(cx + 2.3f, cy), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacSettingsIcon(color: Color, modifier: Modifier = Modifier.size(22.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = color, radius = sx(3.1f), center = Offset(cx, cy), style = st)
        // 8 clean rounded spokes / gear perimeter
        val rInner = sx(6.6f)
        val rOuter = sx(8.6f)
        val path = Path()
        for (i in 0 until 8) {
            val baseAngle = (i * 45.0) * PI / 180.0
            val a1 = baseAngle - 0.19
            val a2 = baseAngle - 0.08
            val a3 = baseAngle + 0.08
            val a4 = baseAngle + 0.19
            val p1 = Offset(cx + (rInner * cos(a1)).toFloat(), cy + (rInner * sin(a1)).toFloat())
            val p2 = Offset(cx + (rOuter * cos(a2)).toFloat(), cy + (rOuter * sin(a2)).toFloat())
            val p3 = Offset(cx + (rOuter * cos(a3)).toFloat(), cy + (rOuter * sin(a3)).toFloat())
            val p4 = Offset(cx + (rInner * cos(a4)).toFloat(), cy + (rInner * sin(a4)).toFloat())
            if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
            path.lineTo(p2.x, p2.y)
            path.lineTo(p3.x, p3.y)
            path.lineTo(p4.x, p4.y)
        }
        path.close()
        drawPath(path, color, style = st)
    }
}

@Composable
fun AlmanacChevronRightIcon(color: Color, modifier: Modifier = Modifier.size(18.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(sx(9.5f), sy(6f))
            lineTo(sx(15.5f), sy(12f))
            lineTo(sx(9.5f), sy(18f))
        }
        drawPath(path, color, style = strokeStyle(strokeWidth))
    }
}

@Composable
fun AlmanacChevronLeftIcon(color: Color, modifier: Modifier = Modifier.size(18.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(sx(14.5f), sy(6f))
            lineTo(sx(8.5f), sy(12f))
            lineTo(sx(14.5f), sy(18f))
        }
        drawPath(path, color, style = strokeStyle(strokeWidth))
    }
}

@Composable
fun AlmanacClockIcon(color: Color, modifier: Modifier = Modifier.size(20.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawCircle(color, radius = sx(8.5f), center = p(12f, 12f), style = st)
        drawLine(color, p(12f, 7f), p(12f, 12f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(12f, 12f), p(15.5f, 14f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacNoteIcon(color: Color, modifier: Modifier = Modifier.size(20.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawRoundRect(
            color = color,
            topLeft = p(4.5f, 4f),
            size = Size(sx(15f), sy(16f)),
            cornerRadius = CornerRadius(sx(2f), sy(2f)),
            style = st
        )
        drawLine(color, p(8f, 9f), p(16f, 9f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(8f, 13f), p(16f, 13f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(8f, 16.5f), p(12.5f, 16.5f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacShareIcon(color: Color, modifier: Modifier = Modifier.size(18.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        drawCircle(color, sx(2.2f), p(17.5f, 6f), style = strokeStyle(strokeWidth))
        drawCircle(color, sx(2.2f), p(6.5f, 12f), style = strokeStyle(strokeWidth))
        drawCircle(color, sx(2.2f), p(17.5f, 18f), style = strokeStyle(strokeWidth))
        drawLine(color, p(8.5f, 11f), p(15.5f, 7f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(8.5f, 13f), p(15.5f, 17f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacLocationIcon(color: Color, modifier: Modifier = Modifier.size(16.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        val pin = Path().apply {
            moveTo(sx(12f), sy(20.5f))
            cubicTo(sx(12f), sy(20.5f), sx(5.5f), sy(14.5f), sx(5.5f), sy(10f))
            arcTo(Rect(sx(5.5f), sy(3.5f), sx(18.5f), sy(16.5f)), 180f, 180f, false)
            cubicTo(sx(18.5f), sy(14.5f), sx(12f), sy(20.5f), sx(12f), sy(20.5f))
            close()
        }
        drawPath(pin, color, style = st)
        drawCircle(color, sx(2.2f), p(12f, 10f), style = st)
    }
}

@Composable
fun AlmanacGpsIcon(color: Color, modifier: Modifier = Modifier.size(18.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawCircle(color, sx(6.5f), p(12f, 12f), style = st)
        drawCircle(color, sx(2.2f), p(12f, 12f), style = st)
        drawLine(color, p(12f, 2.5f), p(12f, 5.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(12f, 18.5f), p(12f, 21.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(2.5f, 12f), p(5.5f, 12f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(18.5f, 12f), p(21.5f, 12f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacSearchIcon(color: Color, modifier: Modifier = Modifier.size(18.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawCircle(color, sx(6.8f), p(10.5f, 10.5f), style = st)
        drawLine(color, p(15.5f, 15.5f), p(20.5f, 20.5f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun AlmanacCheckIcon(color: Color, modifier: Modifier = Modifier.size(18.dp), strokeWidth: Dp = 1.9.dp) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(sx(5f), sy(12.5f))
            lineTo(sx(10f), sy(17.5f))
            lineTo(sx(19f), sy(7f))
        }
        drawPath(path, color, style = strokeStyle(strokeWidth))
    }
}

@Composable
fun AlmanacMonthGridIcon(color: Color, modifier: Modifier = Modifier.size(20.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawRoundRect(
            color, p(3.5f, 4.5f), Size(sx(17f), sy(15f)),
            CornerRadius(sx(2f), sy(2f)), style = st
        )
        drawLine(color, p(3.5f, 9.5f), p(20.5f, 9.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(9.2f, 9.5f), p(9.2f, 19.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(14.8f, 9.5f), p(14.8f, 19.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(3.5f, 14.5f), p(20.5f, 14.5f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

// Muhurtham Category Icons (1.75px rounded monochrome stroke — no hearts/emojis!)
@Composable
fun MuhurthamMarriageIcon(color: Color, modifier: Modifier = Modifier.size(16.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        drawCircle(color, radius = sx(5.2f), center = p(9f, 13f), style = st)
        drawCircle(color, radius = sx(5.2f), center = p(15f, 13f), style = st)
        drawLine(color, p(10.5f, 6.2f), p(12f, 4.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(13.5f, 6.2f), p(12f, 4.5f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

@Composable
fun MuhurthamHomeIcon(color: Color, modifier: Modifier = Modifier.size(16.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        val roof = Path().apply {
            moveTo(sx(3.5f), sy(11.5f))
            lineTo(sx(12f), sy(4.5f))
            lineTo(sx(20.5f), sy(11.5f))
        }
        drawPath(roof, color, style = st)
        val body = Path().apply {
            moveTo(sx(6f), sy(10.5f))
            lineTo(sx(6f), sy(19.5f))
            lineTo(sx(18f), sy(19.5f))
            lineTo(sx(18f), sy(10.5f))
        }
        drawPath(body, color, style = st)
        drawRoundRect(color, p(10.2f, 14f), Size(sx(3.6f), sy(5.5f)), CornerRadius(sx(0.8f), sy(0.8f)), style = st)
    }
}

@Composable
fun MuhurthamNamingIcon(color: Color, modifier: Modifier = Modifier.size(16.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        // Minimal cradle arc + lotus/name mark
        drawArc(
            color = color,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = p(3.5f, 7f),
            size = Size(sx(17f), sy(12.5f)),
            style = st
        )
        drawLine(color, p(5f, 12.5f), p(19f, 12.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawLine(color, p(7.5f, 19.5f), p(16.5f, 19.5f), strokeWidth.toPx(), StrokeCap.Round)
        drawCircle(color, radius = sx(2f), center = p(12f, 7.5f), style = st)
    }
}

@Composable
fun MuhurthamVehicleIcon(color: Color, modifier: Modifier = Modifier.size(16.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        val body = Path().apply {
            moveTo(sx(4f), sy(16.5f))
            lineTo(sx(4f), sy(12f))
            lineTo(sx(6.8f), sy(7.5f))
            lineTo(sx(17.2f), sy(7.5f))
            lineTo(sx(20f), sy(12f))
            lineTo(sx(20f), sy(16.5f))
            close()
        }
        drawPath(body, color, style = st)
        drawLine(color, p(4.5f, 12f), p(19.5f, 12f), strokeWidth.toPx(), StrokeCap.Round)
        drawCircle(color, sx(1.8f), p(8f, 16.5f), style = st)
        drawCircle(color, sx(1.8f), p(16f, 16.5f), style = st)
    }
}

@Composable
fun MuhurthamBookIcon(color: Color, modifier: Modifier = Modifier.size(16.dp), strokeWidth: Dp = 1.75.dp) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        val book = Path().apply {
            moveTo(sx(12f), sy(7f))
            cubicTo(sx(9f), sy(5f), sx(5.5f), sy(5f), sx(3.5f), sy(6.5f))
            lineTo(sx(3.5f), sy(18f))
            cubicTo(sx(5.5f), sy(16.5f), sx(9f), sy(16.5f), sx(12f), sy(18.5f))
            cubicTo(sx(15f), sy(16.5f), sx(18.5f), sy(16.5f), sx(20.5f), sy(18f))
            lineTo(sx(20.5f), sy(6.5f))
            cubicTo(sx(18.5f), sy(5f), sx(15f), sy(5f), sx(12f), sy(7f))
            close()
        }
        drawPath(book, color, style = st)
        drawLine(color, p(12f, 7f), p(12f, 18.5f), strokeWidth.toPx(), StrokeCap.Round)
    }
}

/**
 * Refined monochrome Deepam line drawing for the flat Festivals header card.
 */
@Composable
fun DeepamHeaderLineArt(color: Color, accentColor: Color, modifier: Modifier = Modifier.size(64.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val stThin = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Subtle aura rays around flame
        val fx = w * 0.50f
        val fy = h * 0.25f
        drawLine(accentColor.copy(alpha = 0.55f), Offset(fx, h * 0.04f), Offset(fx, h * 0.11f), stThin.width, StrokeCap.Round)
        drawLine(accentColor.copy(alpha = 0.45f), Offset(fx - w * 0.16f, h * 0.14f), Offset(fx - w * 0.10f, h * 0.19f), stThin.width, StrokeCap.Round)
        drawLine(accentColor.copy(alpha = 0.45f), Offset(fx + w * 0.16f, h * 0.14f), Offset(fx + w * 0.10f, h * 0.19f), stThin.width, StrokeCap.Round)
        drawLine(accentColor.copy(alpha = 0.35f), Offset(fx - w * 0.24f, h * 0.29f), Offset(fx - w * 0.16f, h * 0.30f), stThin.width, StrokeCap.Round)
        drawLine(accentColor.copy(alpha = 0.35f), Offset(fx + w * 0.24f, h * 0.29f), Offset(fx + w * 0.16f, h * 0.30f), stThin.width, StrokeCap.Round)

        // Outer flame
        val flame = Path().apply {
            moveTo(fx, h * 0.15f)
            cubicTo(w * 0.62f, h * 0.27f, w * 0.62f, h * 0.40f, fx, h * 0.46f)
            cubicTo(w * 0.38f, h * 0.40f, w * 0.38f, h * 0.27f, fx, h * 0.15f)
            close()
        }
        drawPath(flame, accentColor, style = st)

        // Inner wick tear
        val inner = Path().apply {
            moveTo(fx, h * 0.28f)
            cubicTo(w * 0.54f, h * 0.34f, w * 0.54f, h * 0.41f, fx, h * 0.44f)
            cubicTo(w * 0.46f, h * 0.41f, w * 0.46f, h * 0.34f, fx, h * 0.28f)
        }
        drawPath(inner, accentColor.copy(alpha = 0.6f), style = stThin)

        // Brass oil bowl
        val bowl = Path().apply {
            moveTo(w * 0.16f, h * 0.53f)
            quadraticTo(w * 0.50f, h * 0.49f, w * 0.84f, h * 0.53f)
            cubicTo(w * 0.80f, h * 0.68f, w * 0.66f, h * 0.72f, fx, h * 0.72f)
            cubicTo(w * 0.34f, h * 0.72f, w * 0.20f, h * 0.68f, w * 0.16f, h * 0.53f)
            close()
        }
        drawPath(bowl, color, style = st)

        // Decorative waist ring
        drawLine(color, Offset(w * 0.43f, h * 0.72f), Offset(w * 0.57f, h * 0.72f), st.width, StrokeCap.Round)
        // Pedestal stem
        drawLine(color, Offset(w * 0.45f, h * 0.72f), Offset(w * 0.41f, h * 0.86f), st.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.55f, h * 0.72f), Offset(w * 0.59f, h * 0.86f), st.width, StrokeCap.Round)
        // Base plate
        drawLine(color, Offset(w * 0.28f, h * 0.86f), Offset(w * 0.72f, h * 0.86f), st.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.34f, h * 0.92f), Offset(w * 0.66f, h * 0.92f), stThin.width, StrokeCap.Round)
    }
}

/**
 * 12 Custom 1.75px monochrome zodiac line glyphs (no emojis!).
 */
@Composable
fun ZodiacLineGlyph(
    rasiId: String,
    color: Color,
    modifier: Modifier = Modifier.size(20.dp),
    strokeWidth: Dp = 1.75.dp
) {
    Canvas(modifier = modifier) {
        val st = strokeStyle(strokeWidth)
        when (rasiId) {
            "mesha" -> {
                // Aries ram horns
                val path = Path().apply {
                    moveTo(sx(12f), sy(19f))
                    lineTo(sx(12f), sy(9.5f))
                    cubicTo(sx(12f), sy(5f), sx(6f), sy(4.5f), sx(5f), sy(8.5f))
                    moveTo(sx(12f), sy(9.5f))
                    cubicTo(sx(12f), sy(5f), sx(18f), sy(4.5f), sx(19f), sy(8.5f))
                }
                drawPath(path, color, style = st)
            }
            "vrishabha" -> {
                // Taurus circle + horns
                drawCircle(color, sx(5.2f), p(12f, 14.5f), style = st)
                val horns = Path().apply {
                    moveTo(sx(6f), sy(5.5f))
                    cubicTo(sx(6.5f), sy(10f), sx(17.5f), sy(10f), sx(18f), sy(5.5f))
                }
                drawPath(horns, color, style = st)
            }
            "mithuna" -> {
                // Gemini twins pillars
                val top = Path().apply {
                    moveTo(sx(5.5f), sy(5.5f))
                    quadraticTo(sx(12f), sy(8.2f), sx(18.5f), sy(5.5f))
                }
                val bot = Path().apply {
                    moveTo(sx(5.5f), sy(18.5f))
                    quadraticTo(sx(12f), sy(15.8f), sx(18.5f), sy(18.5f))
                }
                drawPath(top, color, style = st)
                drawPath(bot, color, style = st)
                drawLine(color, p(9.2f, 7f), p(9.2f, 17f), strokeWidth.toPx(), StrokeCap.Round)
                drawLine(color, p(14.8f, 7f), p(14.8f, 17f), strokeWidth.toPx(), StrokeCap.Round)
            }
            "karkataka" -> {
                // Cancer 69 curves
                drawCircle(color, sx(2.8f), p(7.5f, 8.8f), style = st)
                drawCircle(color, sx(2.8f), p(16.5f, 15.2f), style = st)
                val a1 = Path().apply {
                    moveTo(sx(7.5f), sy(6f))
                    quadraticTo(sx(14f), sy(4.5f), sx(18.5f), sy(9.2f))
                }
                val a2 = Path().apply {
                    moveTo(sx(16.5f), sy(18f))
                    quadraticTo(sx(10f), sy(19.5f), sx(5.5f), sy(14.8f))
                }
                drawPath(a1, color, style = st)
                drawPath(a2, color, style = st)
            }
            "simha" -> {
                // Leo loop & sweeping tail
                drawCircle(color, sx(3f), p(7.8f, 15.2f), style = st)
                val tail = Path().apply {
                    moveTo(sx(10.5f), sy(13.5f))
                    cubicTo(sx(9.5f), sy(6.5f), sx(16.5f), sy(4.5f), sx(17.5f), sy(10.5f))
                    cubicTo(sx(18f), sy(14.5f), sx(16f), sy(18.5f), sx(19.2f), sy(17.8f))
                }
                drawPath(tail, color, style = st)
            }
            "kanya" -> {
                // Virgo M with loop
                val m = Path().apply {
                    moveTo(sx(4.5f), sy(7f))
                    lineTo(sx(4.5f), sy(17f))
                    moveTo(sx(4.5f), sy(9f))
                    cubicTo(sx(6f), sy(6f), sx(9.2f), sy(6.5f), sx(9.2f), sy(10f))
                    lineTo(sx(9.2f), sy(17f))
                    moveTo(sx(9.2f), sy(9f))
                    cubicTo(sx(10.8f), sy(6f), sx(14f), sy(6.5f), sx(14f), sy(10f))
                    lineTo(sx(14f), sy(17f))
                    cubicTo(sx(14f), sy(19.5f), sx(18.5f), sy(18.5f), sx(18.5f), sy(13f))
                    cubicTo(sx(18.5f), sy(9f), sx(15.5f), sy(10.5f), sx(14f), sy(15f))
                }
                drawPath(m, color, style = st)
            }
            "tula" -> {
                // Libra balanced scales
                drawLine(color, p(4.5f, 17.5f), p(19.5f, 17.5f), strokeWidth.toPx(), StrokeCap.Round)
                val arch = Path().apply {
                    moveTo(sx(4.5f), sy(13.5f))
                    lineTo(sx(8.2f), sy(13.5f))
                    arcTo(Rect(sx(8.2f), sy(6.8f), sx(15.8f), sy(14.4f)), 180f, 180f, false)
                    lineTo(sx(19.5f), sy(13.5f))
                }
                drawPath(arch, color, style = st)
            }
            "vrischika" -> {
                // Scorpio M with arrow tail
                val sc = Path().apply {
                    moveTo(sx(4.5f), sy(7.5f))
                    lineTo(sx(4.5f), sy(16.5f))
                    moveTo(sx(4.5f), sy(9.2f))
                    cubicTo(sx(6f), sy(6f), sx(9.2f), sy(6.5f), sx(9.2f), sy(10f))
                    lineTo(sx(9.2f), sy(16.5f))
                    moveTo(sx(9.2f), sy(9.2f))
                    cubicTo(sx(10.8f), sy(6f), sx(14f), sy(6.5f), sx(14f), sy(10f))
                    lineTo(sx(14f), sy(16f))
                    quadraticTo(sx(15.2f), sy(19f), sx(18.8f), sy(16f))
                    moveTo(sx(16.2f), sy(15.6f))
                    lineTo(sx(19f), sy(15.8f))
                    lineTo(sx(18.2f), sy(18.4f))
                }
                drawPath(sc, color, style = st)
            }
            "dhanu" -> {
                // Sagittarius arrow
                drawLine(color, p(5.5f, 18.5f), p(18.5f, 5.5f), strokeWidth.toPx(), StrokeCap.Round)
                val head = Path().apply {
                    moveTo(sx(12.5f), sy(5.5f))
                    lineTo(sx(18.5f), sy(5.5f))
                    lineTo(sx(18.5f), sy(11.5f))
                }
                drawPath(head, color, style = st)
                drawLine(color, p(7.2f, 11.2f), p(12.8f, 16.8f), strokeWidth.toPx(), StrokeCap.Round)
            }
            "makara" -> {
                // Capricorn curved tail
                val mk = Path().apply {
                    moveTo(sx(5f), sy(7f))
                    lineTo(sx(8.2f), sy(14.5f))
                    lineTo(sx(11.5f), sy(7f))
                    lineTo(sx(13.5f), sy(15f))
                    cubicTo(sx(14.5f), sy(18.5f), sx(19f), sy(18f), sx(18.8f), sy(13.5f))
                    cubicTo(sx(18.5f), sy(10.5f), sx(14.8f), sy(11f), sx(14.2f), sy(14.2f))
                }
                drawPath(mk, color, style = st)
            }
            "kumbha" -> {
                // Aquarius double water waves
                val w1 = Path().apply {
                    moveTo(sx(4f), sy(10f))
                    lineTo(sx(7.2f), sy(7.2f))
                    lineTo(sx(10.4f), sy(10f))
                    lineTo(sx(13.6f), sy(7.2f))
                    lineTo(sx(16.8f), sy(10f))
                    lineTo(sx(20f), sy(7.2f))
                }
                val w2 = Path().apply {
                    moveTo(sx(4f), sy(16.2f))
                    lineTo(sx(7.2f), sy(13.4f))
                    lineTo(sx(10.4f), sy(16.2f))
                    lineTo(sx(13.6f), sy(13.4f))
                    lineTo(sx(16.8f), sy(16.2f))
                    lineTo(sx(20f), sy(13.4f))
                }
                drawPath(w1, color, style = st)
                drawPath(w2, color, style = st)
            }
            else -> {
                // Meena (Pisces) twin arcs + crossbar
                val l = Path().apply {
                    moveTo(sx(6.8f), sy(5f))
                    quadraticTo(sx(11f), sy(12f), sx(6.8f), sy(19f))
                }
                val r = Path().apply {
                    moveTo(sx(17.2f), sy(5f))
                    quadraticTo(sx(13f), sy(12f), sx(17.2f), sy(19f))
                }
                drawPath(l, color, style = st)
                drawPath(r, color, style = st)
                drawLine(color, p(5f, 12f), p(19f, 12f), strokeWidth.toPx(), StrokeCap.Round)
            }
        }
    }
}
