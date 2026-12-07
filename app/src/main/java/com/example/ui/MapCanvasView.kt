package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.PlaceEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MapCanvasView(
    places: List<PlaceEntity>,
    selectedDay: DayOfWeek,
    onPlaceClick: (PlaceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val xMin = -8500f
    val xMax = 1500f
    val yMin = -3000f
    val yMax = 8000f
    val pad = 60f
    val span = 680f

    fun toSvgX(ew: Float): Float = pad + ((ew - xMin) / (xMax - xMin)) * span
    fun toSvgY(ns: Float): Float = pad + ((yMax - ns) / (yMax - yMin)) * span

    fun matchesDay(industryHours: String, dayOfWeek: DayOfWeek): Boolean {
        val fullDay = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        return industryHours.contains(fullDay, ignoreCase = true) ||
               (dayOfWeek == DayOfWeek.SUNDAY && industryHours.contains("Sun", ignoreCase = true)) ||
               (dayOfWeek == DayOfWeek.MONDAY && industryHours.contains("Mon", ignoreCase = true)) ||
               (dayOfWeek == DayOfWeek.TUESDAY && industryHours.contains("Tue", ignoreCase = true)) ||
               (dayOfWeek == DayOfWeek.WEDNESDAY && industryHours.contains("Wed", ignoreCase = true)) ||
               (dayOfWeek == DayOfWeek.THURSDAY && industryHours.contains("Thu", ignoreCase = true)) ||
               (dayOfWeek == DayOfWeek.FRIDAY && industryHours.contains("Fri", ignoreCase = true)) ||
               (dayOfWeek == DayOfWeek.SATURDAY && industryHours.contains("Sat", ignoreCase = true))
    }

    val today = LocalDate.now().dayOfWeek

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(places) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        val width = size.width.toFloat()
                        val height = size.height.toFloat()
                        val dim = minOf(width, height)
                        val baseSize = 800f
                        val canvasScale = dim / baseSize

                        val svgX = tapOffset.x / canvasScale
                        val svgY = tapOffset.y / canvasScale

                        for (p in places) {
                            val px = toSvgX(p.ew.toFloat())
                            val py = toSvgY(p.ns.toFloat())
                            val dx = svgX - px
                            val dy = svgY - py
                            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                            if (distance < 50f) {
                                onPlaceClick(p)
                                break
                            }
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val dim = minOf(width, height)
            val baseSize = 800f
            val canvasScale = dim / baseSize

            drawContext.transform.scale(canvasScale, canvasScale, Offset.Zero)

            val parchment = Color(0xFFf3e5c3)
            val lakeColor = Color(0xFFdfd5b8)
            val borderColor = Color(0xFF5c4028)
            val innerBorderColor = Color(0xFF8c6b48)
            val gridColor = Color(0xFF9e8260)
            val darkBrown = Color(0xFF2b1b0e)
            val redPin = Color(0xFF8b1e1e)
            val goldHighlight = Color(0xFFb8860b)
            val bigBlackXColor = Color.Black

            // 1. Parchment background
            drawRect(color = parchment, size = Size(800f, 800f))
            drawRect(
                color = borderColor,
                topLeft = Offset(16f, 16f),
                size = Size(768f, 768f),
                style = Stroke(width = 3f)
            )
            drawRect(
                color = innerBorderColor,
                topLeft = Offset(22f, 22f),
                size = Size(756f, 756f),
                style = Stroke(width = 1f)
            )

            // 2. Lake Michigan
            val lakePath = Path().apply {
                moveTo(655f, 22f)
                lineTo(778f, 22f)
                lineTo(778f, 778f)
                lineTo(710f, 778f)
                quadraticBezierTo(685f, 620f, 668f, 500f)
                quadraticBezierTo(658f, 410f, 652f, 300f)
                close()
            }
            drawPath(lakePath, color = lakeColor)
            drawPath(lakePath, color = borderColor, style = Stroke(width = 2.5f))

            // 3. Grid lines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f))
            for (ns in -2000..7000 step 1000) {
                if (ns == 0) continue
                val y = toSvgY(ns.toFloat())
                drawLine(
                    color = gridColor,
                    start = Offset(pad, y),
                    end = Offset(655f, y),
                    strokeWidth = 1f,
                    pathEffect = dashEffect,
                    alpha = 0.65f
                )
            }

            for (ew in -8000..0 step 1000) {
                if (ew == 0) continue
                val x = toSvgX(ew.toFloat())
                drawLine(
                    color = gridColor,
                    start = Offset(x, pad),
                    end = Offset(x, 740f),
                    strokeWidth = 1f,
                    pathEffect = dashEffect,
                    alpha = 0.65f
                )
            }

            // Milwaukee Ave
            drawLine(
                color = gridColor,
                start = Offset(toSvgX(-400f), toSvgY(300f)),
                end = Offset(toSvgX(-7500f), toSvgY(6800f)),
                strokeWidth = 1.2f,
                pathEffect = dashEffect,
                alpha = 0.7f
            )

            // Chicago River
            val riverStroke = Stroke(width = 3.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
            val riverPath = Path().apply {
                moveTo(656f, toSvgY(400f))
                lineTo(toSvgX(-400f), toSvgY(400f))
            }
            drawPath(riverPath, color = borderColor, style = riverStroke)

            val nbPath = Path().apply {
                moveTo(toSvgX(-400f), toSvgY(400f))
                quadraticBezierTo(toSvgX(-1200f), toSvgY(2000f), toSvgX(-2800f), toSvgY(7200f))
            }
            drawPath(nbPath, color = borderColor, style = riverStroke)

            val sbPath = Path().apply {
                moveTo(toSvgX(-400f), toSvgY(400f))
                quadraticBezierTo(toSvgX(-600f), toSvgY(-1000f), toSvgX(-3500f), toSvgY(-2600f))
            }
            drawPath(sbPath, color = borderColor, style = riverStroke)

            // 4. State & Madison (0,0) axes
            val sx = toSvgX(0f)
            val my = toSvgY(0f)
            drawLine(color = darkBrown, start = Offset(sx, pad), end = Offset(sx, 740f), strokeWidth = 2.8f)
            drawLine(color = darkBrown, start = Offset(pad, my), end = Offset(665f, my), strokeWidth = 2.8f)
            drawCircle(color = redPin, radius = 5f, center = Offset(sx, my))
            drawCircle(color = darkBrown, radius = 5f, center = Offset(sx, my), style = Stroke(width = 1.5f))

            // 5. Compass Rose
            drawCompassRose(715f, 95f, borderColor, darkBrown)

            // 6. Plotted X Marks: TONIGHT'S INDUSTRY NIGHT = BIG BLACK X HOT SPOT, selected day = pirate X, others = small red X
            for (p in places) {
                val px = toSvgX(p.ew.toFloat())
                val py = toSvgY(p.ns.toFloat())
                val isTonight = matchesDay(p.industryHours, today)
                val isActiveSelectedDay = matchesDay(p.industryHours, selectedDay)

                if (isTonight) {
                    // BIG BLACK X HOT SPOT FOR TONIGHT!
                    val xSize = 16f
                    drawLine(
                        color = goldHighlight,
                        start = Offset(px - xSize - 1f, py - xSize - 1f),
                        end = Offset(px + xSize + 1f, py + xSize + 1f),
                        strokeWidth = 7f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = goldHighlight,
                        start = Offset(px + xSize + 1f, py - xSize - 1f),
                        end = Offset(px - xSize - 1f, py + xSize + 1f),
                        strokeWidth = 7f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = bigBlackXColor,
                        start = Offset(px - xSize, py - xSize),
                        end = Offset(px + xSize, py + xSize),
                        strokeWidth = 6f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = bigBlackXColor,
                        start = Offset(px + xSize, py - xSize),
                        end = Offset(px - xSize, py + xSize),
                        strokeWidth = 6f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                } else if (isActiveSelectedDay) {
                    // Pirate X for selected day
                    val xSize = 13f
                    drawLine(
                        color = goldHighlight,
                        start = Offset(px - xSize, py - xSize),
                        end = Offset(px + xSize, py + xSize),
                        strokeWidth = 5f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = goldHighlight,
                        start = Offset(px + xSize, py - xSize),
                        end = Offset(px - xSize, py + xSize),
                        strokeWidth = 5f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                } else {
                    // Small red X
                    val xSize = 7f
                    drawLine(
                        color = redPin,
                        start = Offset(px - xSize, py - xSize),
                        end = Offset(px + xSize, py + xSize),
                        strokeWidth = 2.5f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = redPin,
                        start = Offset(px + xSize, py - xSize),
                        end = Offset(px - xSize, py + xSize),
                        strokeWidth = 2.5f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCompassRose(cx: Float, cy: Float, strokeColor: Color, fillColor: Color) {
    drawCircle(color = strokeColor, radius = 28f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
    val starPath = Path().apply {
        moveTo(cx, cy - 34f)
        lineTo(cx + 5f, cy - 5f)
        lineTo(cx + 34f, cy)
        lineTo(cx + 5f, cy + 5f)
        lineTo(cx, cy + 34f)
        lineTo(cx - 5f, cy + 5f)
        lineTo(cx - 34f, cy)
        lineTo(cx - 5f, cy - 5f)
        close()
    }
    drawPath(starPath, color = fillColor, alpha = 0.85f)
}
