package com.example.ronniepad.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawRonniepadPattern(
    patternId: String,
    patternColor: Color,
    patternScale: Float
) {
    val scale = patternScale.coerceIn(1.0f, 3.0f)
    when (patternId) {
        "dots" -> drawDotsPattern(patternColor, scale)
        "grid" -> drawGridPattern(patternColor, scale)
        "notebooks" -> drawNotebookPattern(patternColor, scale)
        "stripes" -> drawStripesPattern(patternColor, scale)
        "hearts" -> drawHeartsPattern(patternColor, scale)
        "sparkles" -> drawSparklesPattern(patternColor, scale)
        "stars" -> drawStarsPattern(patternColor, scale)
        "leaves" -> drawLeavesPattern(patternColor, scale)
        "flowers" -> drawFlowersPattern(patternColor, scale)
        "moon" -> drawMoonPattern(patternColor, scale)
        "paws" -> drawPawsPattern(patternColor, scale)
    }
}

private fun DrawScope.drawDotsPattern(color: Color, scale: Float) {
    val step = 28.dp.toPx() * scale
    val radius = 2.8.dp.toPx() * scale
    var y = step / 2f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX
        while (x < size.width + step) {
            drawCircle(color = color, radius = radius, center = Offset(x, y))
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.drawGridPattern(color: Color, scale: Float) {
    val step = 24.dp.toPx() * scale
    val stroke = (1.1.dp.toPx() * scale).coerceAtMost(2.6.dp.toPx())
    var x = 0f
    while (x < size.width) {
        drawLine(color = color, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = stroke)
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawLine(color = color, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = stroke)
        y += step
    }
}

private fun DrawScope.drawNotebookPattern(color: Color, scale: Float) {
    val lineGap = 24.dp.toPx() * scale
    val stroke = (1.1.dp.toPx() * scale).coerceAtMost(2.4.dp.toPx())
    val marginX = 36.dp.toPx() * scale
    val spiralX = 14.dp.toPx() * scale

    // Margen vertical doble de cuaderno
    drawLine(
        color = color.copy(alpha = (color.alpha * 1.35f).coerceAtMost(0.45f)),
        start = Offset(marginX, 0f),
        end = Offset(marginX, size.height),
        strokeWidth = stroke * 1.25f
    )
    drawLine(
        color = color.copy(alpha = (color.alpha * 0.85f).coerceAtMost(0.35f)),
        start = Offset(marginX + 3.dp.toPx(), 0f),
        end = Offset(marginX + 3.dp.toPx(), size.height),
        strokeWidth = stroke * 0.8f
    )

    var y = lineGap
    while (y < size.height + lineGap) {
        // Renglón horizontal
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = stroke
        )
        // Agujero + espiral lateral de cuaderno
        drawCircle(
            color = color.copy(alpha = (color.alpha * 1.2f).coerceAtMost(0.42f)),
            radius = 3.2.dp.toPx() * scale.coerceAtMost(1.8f),
            center = Offset(spiralX, y - lineGap * 0.45f),
            style = Stroke(width = stroke)
        )
        y += lineGap
    }
}

private fun DrawScope.drawStripesPattern(color: Color, scale: Float) {
    val step = 24.dp.toPx() * scale
    val stroke = 1.7.dp.toPx() * scale
    var startX = -size.height
    while (startX < size.width + size.height) {
        drawLine(
            color = color,
            start = Offset(startX, 0f),
            end = Offset(startX + size.height * 0.65f, size.height),
            strokeWidth = stroke
        )
        startX += step
    }
}

private fun DrawScope.drawHeartsPattern(color: Color, scale: Float) {
    val step = 40.dp.toPx() * scale
    val hs = 4.8.dp.toPx() * scale
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.3f
        while (x < size.width + step) {
            val path = Path().apply {
                moveTo(x, y + hs * 0.7f)
                cubicTo(x - hs * 1.4f, y - hs * 0.3f, x - hs * 0.6f, y - hs * 1.3f, x, y - hs * 0.4f)
                cubicTo(x + hs * 0.6f, y - hs * 1.3f, x + hs * 1.4f, y - hs * 0.3f, x, y + hs * 0.7f)
                close()
            }
            drawPath(path = path, color = color)
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.drawSparklesPattern(color: Color, scale: Float) {
    val step = 42.dp.toPx() * scale
    val arm = 5.0.dp.toPx() * scale
    val stroke = (1.5.dp.toPx() * scale).coerceAtMost(3.5.dp.toPx())
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.4f
        while (x < size.width + step) {
            drawLine(color, Offset(x - arm, y), Offset(x + arm, y), stroke)
            drawLine(color, Offset(x, y - arm), Offset(x, y + arm), stroke)
            drawCircle(color, radius = 1.5.dp.toPx() * scale, center = Offset(x + step * 0.35f, y + step * 0.2f))
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.drawStarsPattern(color: Color, scale: Float) {
    val step = 44.dp.toPx() * scale
    val outerR = 5.8.dp.toPx() * scale
    val innerR = 2.6.dp.toPx() * scale
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.35f
        while (x < size.width + step) {
            val starPath = Path()
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * (PI / 5.0)
                val r = if (i % 2 == 0) outerR else innerR
                val px = x + (r * cos(angle)).toFloat()
                val py = y + (r * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
            }
            starPath.close()
            drawPath(starPath, color = color)
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.drawLeavesPattern(color: Color, scale: Float) {
    val step = 46.dp.toPx() * scale
    val leafLen = 10.dp.toPx() * scale
    val leafWidth = 4.5.dp.toPx() * scale
    val stemStroke = (1.1.dp.toPx() * scale).coerceAtMost(2.4.dp.toPx())
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.35f
        var col = 0
        while (x < size.width + step) {
            val tilt = if ((row + col) % 2 == 0) -28f else 28f
            rotate(degrees = tilt, pivot = Offset(x, y)) {
                val leafPath = Path().apply {
                    moveTo(x, y + leafLen * 0.55f)
                    quadraticTo(x - leafWidth, y, x, y - leafLen * 0.55f)
                    quadraticTo(x + leafWidth, y, x, y + leafLen * 0.55f)
                    close()
                }
                drawPath(leafPath, color = color)
                drawLine(
                    color = color.copy(alpha = (color.alpha * 1.4f).coerceAtMost(0.45f)),
                    start = Offset(x, y + leafLen * 0.72f),
                    end = Offset(x, y - leafLen * 0.42f),
                    strokeWidth = stemStroke
                )
            }
            x += step
            col++
        }
        y += step
        row++
    }
}

private fun DrawScope.drawFlowersPattern(color: Color, scale: Float) {
    val step = 46.dp.toPx() * scale
    val petalDist = 3.6.dp.toPx() * scale
    val petalRadius = 2.6.dp.toPx() * scale
    val centerRadius = 1.8.dp.toPx() * scale
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.35f
        while (x < size.width + step) {
            for (i in 0 until 5) {
                val angle = -PI / 2.0 + i * (2.0 * PI / 5.0)
                val px = x + (petalDist * cos(angle)).toFloat()
                val py = y + (petalDist * sin(angle)).toFloat()
                drawCircle(color = color, radius = petalRadius, center = Offset(px, py))
            }
            drawCircle(
                color = color.copy(alpha = (color.alpha * 1.45f).coerceAtMost(0.48f)),
                radius = centerRadius,
                center = Offset(x, y)
            )
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.drawMoonPattern(color: Color, scale: Float) {
    val step = 48.dp.toPx() * scale
    val r = 5.6.dp.toPx() * scale
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.35f
        while (x < size.width + step) {
            rotate(degrees = -22f, pivot = Offset(x, y)) {
                val moonPath = Path().apply {
                    moveTo(x + r * 0.25f, y - r)
                    cubicTo(x - r * 0.95f, y - r * 0.7f, x - r * 0.95f, y + r * 0.7f, x + r * 0.25f, y + r)
                    cubicTo(x - r * 0.35f, y + r * 0.55f, x - r * 0.35f, y - r * 0.55f, x + r * 0.25f, y - r)
                    close()
                }
                drawPath(moonPath, color = color)
            }
            drawCircle(
                color = color,
                radius = 1.4.dp.toPx() * scale,
                center = Offset(x + r * 1.15f, y - r * 0.55f)
            )
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.drawPawsPattern(color: Color, scale: Float) {
    val step = 48.dp.toPx() * scale
    val padW = 5.8.dp.toPx() * scale
    val padH = 4.6.dp.toPx() * scale
    val toeR = 1.55.dp.toPx() * scale
    var y = step * 0.5f
    var row = 0
    while (y < size.height + step) {
        val offsetX = if (row % 2 == 0) 0f else step / 2f
        var x = offsetX + step * 0.35f
        var col = 0
        while (x < size.width + step) {
            val tilt = if ((row + col) % 2 == 0) -14f else 14f
            rotate(degrees = tilt, pivot = Offset(x, y)) {
                // Almohadilla principal
                drawOval(
                    color = color,
                    topLeft = Offset(x - padW / 2f, y - padH * 0.1f),
                    size = Size(padW, padH)
                )
                // Cuatro deditos de perrito/gatito
                drawCircle(color = color, radius = toeR, center = Offset(x - padW * 0.52f, y - padH * 0.38f))
                drawCircle(color = color, radius = toeR, center = Offset(x - padW * 0.18f, y - padH * 0.72f))
                drawCircle(color = color, radius = toeR, center = Offset(x + padW * 0.18f, y - padH * 0.72f))
                drawCircle(color = color, radius = toeR, center = Offset(x + padW * 0.52f, y - padH * 0.38f))
            }
            x += step
            col++
        }
        y += step
        row++
    }
}
