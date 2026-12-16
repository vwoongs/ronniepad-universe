package com.example.ronniepad.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.ui.theme.LocalRonniepadAppearance
import com.example.ronniepad.ui.theme.LocalRonniepadPalette

/**
 * Renders the user's selected background color together with a subtle decorative Canvas pattern
 * (none, dots, hearts, grid, stripes, sparkles) matching the active theme palette.
 */
@Composable
fun RonniepadPatternBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val patternColor = palette.primary.copy(alpha = if (palette.isDark) 0.11f else 0.08f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .drawBehind {
                when (appearance.patternId) {
                    "dots" -> {
                        val step = 28.dp.toPx()
                        var y = step / 2f
                        var row = 0
                        while (y < size.height + step) {
                            val offsetX = if (row % 2 == 0) 0f else step / 2f
                            var x = offsetX
                            while (x < size.width + step) {
                                drawCircle(
                                    color = patternColor,
                                    radius = 2.6.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                x += step
                            }
                            y += step
                            row++
                        }
                    }
                    "grid" -> {
                        val step = 26.dp.toPx()
                        val stroke = 0.8.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(
                                color = patternColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = stroke
                            )
                            x += step
                        }
                        var y = 0f
                        while (y < size.height) {
                            drawLine(
                                color = patternColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = stroke
                            )
                            y += step
                        }
                    }
                    "stripes" -> {
                        val step = 24.dp.toPx()
                        val stroke = 1.6.dp.toPx()
                        var startX = -size.height
                        while (startX < size.width + size.height) {
                            drawLine(
                                color = patternColor,
                                start = Offset(startX, 0f),
                                end = Offset(startX + size.height * 0.65f, size.height),
                                strokeWidth = stroke
                            )
                            startX += step
                        }
                    }
                    "hearts" -> {
                        val step = 40.dp.toPx()
                        val hs = 4.2.dp.toPx()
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
                                drawPath(path = path, color = patternColor)
                                x += step
                            }
                            y += step
                            row++
                        }
                    }
                    "sparkles" -> {
                        val step = 42.dp.toPx()
                        val arm = 4.5.dp.toPx()
                        val stroke = 1.3.dp.toPx()
                        var y = step * 0.5f
                        var row = 0
                        while (y < size.height + step) {
                            val offsetX = if (row % 2 == 0) 0f else step / 2f
                            var x = offsetX + step * 0.4f
                            while (x < size.width + step) {
                                drawLine(patternColor, Offset(x - arm, y), Offset(x + arm, y), stroke)
                                drawLine(patternColor, Offset(x, y - arm), Offset(x, y + arm), stroke)
                                drawCircle(patternColor, radius = 1.2.dp.toPx(), center = Offset(x + step * 0.35f, y + step * 0.2f))
                                x += step
                            }
                            y += step
                            row++
                        }
                    }
                }
            },
        content = content
    )
}

/**
 * Distinct accent-tinted banner for section titles and subtitles so headings stand out cleanly
 * from both light/dark backgrounds and decorative patterns.
 */
@Composable
fun RonniepadSectionBanner(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = LocalRonniepadPalette.current.primary,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.34f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = if (palette.isDark) 0.24f else 0.16f),
                            palette.surface.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            ),
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
    }
}
