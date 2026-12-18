package com.example.ronniepad.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.ui.theme.LocalRonniepadAppearance
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.RonniepadPalette

/**
 * Resolves the background brush for Solid / Gradient mode.
 */
fun ronniepadBackgroundBrush(
    palette: RonniepadPalette,
    appearance: ThemeAppearancePrefs
): Brush {
    if (appearance.backgroundStyleType != "gradient") {
        return SolidColor(palette.background)
    }
    val start = Color(appearance.backgroundGradientStartArgb)
    val end = Color(appearance.backgroundGradientEndArgb)
    return when (appearance.backgroundGradientType) {
        "horizontal" -> Brush.horizontalGradient(listOf(start, end))
        "diagonal" -> Brush.linearGradient(
            colors = listOf(start, end),
            start = Offset.Zero,
            end = Offset(1200f, 1600f)
        )
        "radial" -> Brush.radialGradient(colors = listOf(start, end))
        else -> Brush.verticalGradient(listOf(start, end))
    }
}

/**
 * Resolves the user's selected minimalist solid or gradient button brush.
 */
fun ronniepadButtonBrush(
    palette: RonniepadPalette,
    appearance: ThemeAppearancePrefs,
    overridePrimary: Color? = null,
    overrideSecondary: Color? = null
): Brush {
    val c1 = overridePrimary ?: if (appearance.useCustomButtonColors) {
        Color(appearance.customButtonPrimaryArgb)
    } else {
        palette.primary
    }
    val c2 = overrideSecondary ?: if (appearance.useCustomButtonColors) {
        Color(appearance.customButtonSecondaryArgb)
    } else {
        palette.secondary
    }
    if (appearance.buttonStyleType == "solid") {
        return SolidColor(c1)
    }
    return when (appearance.buttonGradientType) {
        "vertical" -> Brush.verticalGradient(listOf(c1, c2))
        "diagonal" -> Brush.linearGradient(
            colors = listOf(c1, c2),
            start = Offset.Zero,
            end = Offset(520f, 220f)
        )
        else -> Brush.horizontalGradient(listOf(c1, c2))
    }
}

fun ronniepadContrastOnBrush(
    palette: RonniepadPalette,
    appearance: ThemeAppearancePrefs,
    overridePrimary: Color? = null,
    overrideSecondary: Color? = null
): Color {
    val c1 = overridePrimary ?: if (appearance.useCustomButtonColors) Color(appearance.customButtonPrimaryArgb) else palette.primary
    val c2 = overrideSecondary ?: if (appearance.useCustomButtonColors) Color(appearance.customButtonSecondaryArgb) else palette.secondary
    val avg = if (appearance.buttonStyleType == "solid") c1 else androidx.compose.ui.graphics.lerp(c1, c2, 0.5f)
    val luma = 0.299f * avg.red + 0.587f * avg.green + 0.114f * avg.blue
    return if (luma > 0.68f) Color(0xFF2B1E2E) else Color.White
}

/**
 * Renders the user's chosen background (Solid, Gradient with selectable direction, or personal
 * Gallery photo) layered subtly with an optional cute/deco Canvas pattern.
 */
@Composable
fun RonniepadPatternBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val context = LocalContext.current
    val basePatternTone = if (palette.isDark) {
        androidx.compose.ui.graphics.lerp(palette.primary, Color.White, 0.22f)
    } else {
        androidx.compose.ui.graphics.lerp(palette.primary, palette.textPrimary, 0.40f)
    }
    val patternColor = basePatternTone.copy(alpha = if (palette.isDark) 0.20f else 0.16f)
    val bgBrush = remember(palette, appearance.backgroundStyleType, appearance.backgroundGradientType, appearance.backgroundGradientStartArgb, appearance.backgroundGradientEndArgb) {
        ronniepadBackgroundBrush(palette, appearance)
    }
    val galleryBitmap = remember(appearance.backgroundStyleType, appearance.backgroundImageFileName) {
        if (appearance.backgroundStyleType == "image" && appearance.backgroundImageFileName.isNotBlank()) {
            ProfileMediaStorage.loadLocalBitmap(context, appearance.backgroundImageFileName)
        } else null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        if (galleryBitmap != null) {
            Image(
                bitmap = galleryBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background.copy(alpha = if (palette.isDark) 0.42f else 0.24f))
            )
        }

        val patternScale = appearance.patternScale.coerceIn(1.0f, 3.0f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRonniepadPattern(
                        patternId = appearance.patternId,
                        patternColor = patternColor,
                        patternScale = patternScale
                    )
                },
            content = content
        )
    }
}

/**
 * Modern minimalist colorful button with user-customizable solid or gradient fill.
 */
@Composable
fun RonniepadActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    overridePrimary: Color? = null,
    overrideSecondary: Color? = null,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val brush = remember(palette, appearance, overridePrimary, overrideSecondary) {
        ronniepadButtonBrush(palette, appearance, overridePrimary, overrideSecondary)
    }
    val onBrush = remember(palette, appearance, overridePrimary, overrideSecondary) {
        ronniepadContrastOnBrush(palette, appearance, overridePrimary, overrideSecondary)
    }

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.46f)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = BorderStroke(1.dp, onBrush.copy(alpha = 0.26f)),
        shadowElevation = if (enabled) 3.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .background(brush)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = onBrush,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = onBrush,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Minimalist pill button for compact secondary actions or soft tinted controls.
 */
@Composable
fun RonniepadSoftPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = LocalRonniepadPalette.current.primary
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = palette.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Unified, simple and clean title recuadro styled identically to the app's button editor
 * (solid or gradient + custom colors) with centered text directly over the container and no extra divisions.
 */
@Composable
fun RonniepadSectionBanner(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    icon: ImageVector? = null,
    accentColor: Color? = null,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    val appearance = LocalRonniepadAppearance.current
    val effectiveOverride = if (appearance.useCustomButtonColors || accentColor == palette.primary || accentColor == palette.secondary) {
        null
    } else {
        accentColor
    }
    val brush = remember(palette, appearance, effectiveOverride) {
        ronniepadButtonBrush(palette, appearance, overridePrimary = effectiveOverride)
    }
    val onBanner = remember(palette, appearance, effectiveOverride) {
        ronniepadContrastOnBrush(palette, appearance, overridePrimary = effectiveOverride)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, onBanner.copy(alpha = 0.25f)),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (leading != null) {
                Box(modifier = Modifier.align(Alignment.CenterStart)) {
                    CompositionLocalProvider(LocalContentColor provides onBanner) {
                        leading()
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (leading != null || trailing != null) 46.dp else 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = onBanner,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = onBanner.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (trailing != null) {
                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    CompositionLocalProvider(LocalContentColor provides onBanner) {
                        trailing()
                    }
                }
            }
        }
    }
}

/**
 * Clean collapsible accordion card for customization & settings groups so screens stay uncluttered.
 */
@Composable
fun RonniepadCollapsibleCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accentColor: Color = LocalRonniepadPalette.current.primary,
    initiallyExpanded: Boolean = false,
    headerTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, if (expanded) accentColor.copy(alpha = 0.45f) else palette.border)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { expanded = !expanded }
                    .let { m -> if (headerTag != null) m.testTag(headerTag) else m }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Contraer $title" else "Expandir $title",
                    tint = accentColor
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = palette.border.copy(alpha = 0.7f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = content
                    )
                }
            }
        }
    }
}

