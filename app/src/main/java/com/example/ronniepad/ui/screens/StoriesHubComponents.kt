package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor

data class StoryCompanionRowStats(
    val comp: CompanionInfo,
    val progress: CompanionProgressDoc,
    val totalCount: Int,
    val pct: Int,
    val badgeText: String,
    val lastActivityMs: Long,
    val catalogIndex: Int
)

fun sortStoryEntries(
    entries: List<StoryCompanionRowStats>,
    sortMode: String
): List<StoryCompanionRowStats> = when (sortMode) {
    "progress" -> entries.sortedWith(
        compareByDescending<StoryCompanionRowStats> { it.pct }
            .thenByDescending { it.progress.completedEpisodes.size }
            .thenBy { it.catalogIndex }
    )
    "recent" -> entries
        .filter { it.lastActivityMs > 0L }
        .sortedWith(
            compareByDescending<StoryCompanionRowStats> { it.lastActivityMs }
                .thenByDescending { it.progress.completedEpisodes.size }
                .thenBy { it.catalogIndex }
        )
    else -> entries.sortedWith(
        compareByDescending<StoryCompanionRowStats> { it.progress.affinityLevel }
            .thenByDescending { it.progress.affinityPoints }
            .thenBy { it.catalogIndex }
    )
}

private fun pinnedBannerMeta(comp: CompanionInfo): Pair<String, Color> = when (comp.id) {
    "jasper" -> "Acceso VIP · Código & Romance" to Color(0xFF3E2368)
    "johannes" -> "Acceso Dulce · Devoción Pastel" to Color(0xFF6B4D30)
    "june" -> "Refugio Tranquilo · Té & Calma" to Color(0xFF1E563B)
    "jiwan" -> "Rincón Lunar · Misterio Suave" to Color(0xFF364152)
    "dante" -> "Audiencia Real · Estrategia & Honor" to Color(0xFF1F3D66)
    "jt" -> "Escena Estelar · Tinta & Pasión" to Color(0xFF6E2525)
    else -> "Acceso rápido fijado" to Color(0xFF4B2D52)
}

@Composable
fun PinnedStoryQuickAccessBanner(
    entry: StoryCompanionRowStats,
    onOpenRoute: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val comp = entry.comp
    val accent = comp.effectiveColor()
    val (vibeLabel, deepTint) = pinnedBannerMeta(comp)
    val prog = entry.progress

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenRoute)
            .testTag("pinned_boy_banner"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f)),
        shadowElevation = 5.dp,
        color = deepTint
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Soft bespoke background artwork if the boy has a banner image
            val bannerRes = comp.bannerRes
            if (bannerRes != null) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.30f)
                )
            } else {
                // Subtle decorative watermark emoji for boys without a banner image
                Text(
                    text = comp.currencyEmoji,
                    fontSize = 96.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = 16.dp, y = 4.dp)
                        .alpha(0.18f)
                )
            }

            // Atmospheric gradient scrim so text always stays crisp and legible
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                deepTint.copy(alpha = 0.94f),
                                accent.copy(alpha = 0.68f),
                                deepTint.copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Image(
                            painter = painterResource(id = comp.portraitRes),
                            contentDescription = comp.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = vibeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "${comp.name} ${comp.currencyEmoji}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "“${comp.roomGreeting}”",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onUnpin,
                        modifier = Modifier.testTag("btn_unpin_story_banner")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Desfijar acceso rápido",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nv.${prog.affinityLevel} ♡",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${prog.completedEpisodes.size}/${entry.totalCount} (${entry.pct}%)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { entry.pct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f)
                        )
                    }

                    Button(
                        onClick = onOpenRoute,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_pinned_story"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = deepTint
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = if (prog.completedEpisodes.isNotEmpty()) "Continuar" else "Leer",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StoriesFilterAndViewBar(
    sortMode: String,
    viewMode: String,
    onSelectSort: (String) -> Unit,
    onSelectView: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val sortOptions = listOf(
        "affinity" to "Afinidad",
        "progress" to "Progreso",
        "recent" to "Recientes"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            sortOptions.forEach { (id, label) ->
                val selected = sortMode == id
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSort(id) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primary.copy(alpha = 0.18f),
                        selectedLabelColor = palette.primary,
                        containerColor = palette.surface.copy(alpha = 0.85f),
                        labelColor = palette.textSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = palette.border,
                        selectedBorderColor = palette.primary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stories_sort_$id")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val isGrid = viewMode != "list"
                IconButton(
                    onClick = { onSelectView("grid") },
                    modifier = Modifier.testTag("stories_view_grid")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GridView,
                        contentDescription = "Vista de cuadrícula",
                        tint = if (isGrid) palette.primary else palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onSelectView("list") },
                    modifier = Modifier.testTag("stories_view_list")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ViewAgenda,
                        contentDescription = "Vista de lista",
                        tint = if (!isGrid) palette.primary else palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StoryCompanionGridCard(
    entry: StoryCompanionRowStats,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val comp = entry.comp
    val prog = entry.progress
    val accent = comp.effectiveColor()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("story_card_${comp.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(if (isPinned) 2.dp else 1.5.dp, accent.copy(alpha = if (isPinned) 0.9f else 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPinned) 5.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = comp.portraitRes),
                    contentDescription = comp.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(comp.currencyEmoji, fontSize = 11.sp)
                        Text(
                            text = "${prog.specialCoins}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Nv.${prog.affinityLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            Text(
                text = comp.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 1
            )
            Text(
                text = "T.1 • ${prog.completedEpisodes.size}/${entry.totalCount} (${entry.pct}%)",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1
            )
            LinearProgressIndicator(
                progress = { entry.pct / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = palette.surfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = entry.badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("btn_pin_story_${comp.id}")
                ) {
                    Icon(
                        imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (isPinned) "Desfijar a ${comp.name}" else "Fijar a ${comp.name} como acceso rápido",
                        tint = if (isPinned) accent else palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StoryCompanionListCard(
    entry: StoryCompanionRowStats,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val comp = entry.comp
    val prog = entry.progress
    val accent = comp.effectiveColor()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("story_card_${comp.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(if (isPinned) 2.dp else 1.5.dp, accent.copy(alpha = if (isPinned) 0.9f else 0.42f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPinned) 4.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = comp.portraitRes),
                contentDescription = comp.name,
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${comp.name} ${comp.currencyEmoji}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = entry.badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = comp.archetype,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Nv.${prog.affinityLevel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "${comp.currencyEmoji} ${prog.specialCoins}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                    Text(
                        text = "${prog.completedEpisodes.size}/${entry.totalCount} (${entry.pct}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }

                LinearProgressIndicator(
                    progress = { entry.pct / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = palette.surfaceVariant
                )
            }

            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.testTag("btn_pin_story_${comp.id}")
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (isPinned) "Desfijar a ${comp.name}" else "Fijar a ${comp.name} como acceso rápido",
                    tint = if (isPinned) accent else palette.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
