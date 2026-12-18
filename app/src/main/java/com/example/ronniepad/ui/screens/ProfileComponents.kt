package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ProfilePostsRules
import com.example.ronniepad.data.local.ProfileTwitterPost
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.ronniepadButtonBrush
import com.example.ronniepad.ui.components.ronniepadContrastOnBrush
import com.example.ronniepad.ui.theme.LocalRonniepadAppearance
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileAvatarImage(
    user: UserStateDoc,
    size: Dp,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localBmp = remember(user.profileIconType, user.profileIconValue) {
        if (user.profileIconType == "local") {
            ProfileMediaStorage.loadLocalBitmap(context, user.profileIconValue)
        } else null
    }
    val mod = modifier
        .size(size)
        .clip(CircleShape)
        .border(2.5.dp, borderColor, CircleShape)

    if (localBmp != null) {
        Image(
            bitmap = localBmp,
            contentDescription = "Avatar de ${user.displayName}",
            modifier = mod,
            contentScale = ContentScale.Crop
        )
    } else {
        val resId = when (user.profileIconType) {
            "character" -> CompanionsCatalog.byId(user.profileIconValue).portraitRes
            else -> CustomizationCatalog.ronnieSkinById(user.ronnieSkinId).avatarRes
        }
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Avatar de ${user.displayName}",
            modifier = mod,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ProfileBannerImage(
    user: UserStateDoc,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localBmp = remember(user.profileBannerType, user.profileBannerValue) {
        if (user.profileBannerType == "local") {
            ProfileMediaStorage.loadLocalBitmap(context, user.profileBannerValue)
        } else null
    }
    if (localBmp != null) {
        Image(
            bitmap = localBmp,
            contentDescription = "Banner del blog",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        val resId = when (user.profileBannerType) {
            "cg" -> {
                val boyId = user.profileBannerValue.removeSuffix("_true_cg")
                CompanionsCatalog.byId(boyId).trueCgRes ?: R.drawable.img_cg_jasper_beloved
            }
            else -> CustomizationCatalog.bannerPresetById(user.profileBannerValue).bannerRes
        }
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Banner del blog",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ThemedMiniBannerHeader(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    subtitle: String? = null,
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
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, onBanner.copy(alpha = 0.24f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (trailing != null) 42.dp else 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = onBanner,
                    textAlign = TextAlign.Center
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = onBanner.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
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

@Composable
fun ClickableRelationshipStatusText(
    user: UserStateDoc,
    onBoyTagClick: (CompanionInfo) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val taggedBoy = CompanionsCatalog.byId(user.relationshipCompanionId)

    val annotated = buildAnnotatedString {
        when (user.relationshipMode) {
            "Soltera", "Es Complicado", "¿Qué es eso?", "No me interesa" -> {
                append(user.relationshipMode)
            }
            "Enamorada de", "En una relación con" -> {
                append("${user.relationshipMode} ")
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "boy_${taggedBoy.id}",
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = taggedBoy.effectiveColor(),
                                fontWeight = FontWeight.ExtraBold,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                    ) { onBoyTagClick(taggedBoy) }
                ) {
                    append("@${taggedBoy.name}")
                }
            }
            else -> {
                val raw = user.relationshipCustomText.ifBlank { user.relationshipMode }
                val tagPattern = Regex("@(J\\.T\\.|Jasper|Johannes|June|Jiwan|Dante)", RegexOption.IGNORE_CASE)
                var cursor = 0
                tagPattern.findAll(raw).forEach { match ->
                    if (match.range.first > cursor) {
                        append(raw.substring(cursor, match.range.first))
                    }
                    val token = match.value
                    val resolved = CompanionsCatalog.companions.firstOrNull {
                        it.name.equals(token.removePrefix("@"), ignoreCase = true)
                    }
                    if (resolved != null) {
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "boy_${resolved.id}",
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = resolved.effectiveColor(),
                                        fontWeight = FontWeight.ExtraBold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                )
                            ) { onBoyTagClick(resolved) }
                        ) {
                            append("@${resolved.name}")
                        }
                    } else {
                        append(token)
                    }
                    cursor = match.range.last + 1
                }
                if (cursor < raw.length) {
                    append(raw.substring(cursor))
                }
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    )
}

data class ResolvedBoyRelationship(
    val rawText: String,
    val isInRelationshipWithPlayer: Boolean
)

fun resolveBoyRelationshipStatus(
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    user: UserStateDoc,
    boyCustomStatuses: Map<String, String> = emptyMap()
): ResolvedBoyRelationship {
    val meetsRequirements = progress.trueRouteCompleted
    val isDirectPartner = meetsRequirements &&
        user.relationshipMode == "En una relación con" &&
        user.relationshipCompanionId == companion.id
    val isMentionedInCustom = meetsRequirements &&
        user.relationshipMode == "Personalizada" &&
        user.relationshipCustomText.contains("@${companion.name}", ignoreCase = true)

    val customForBoy = boyCustomStatuses[companion.id]?.trim().orEmpty()
    val inRelationship = isDirectPartner || isMentionedInCustom ||
        (meetsRequirements && user.relationshipMode == "Personalizada" && customForBoy.isNotBlank())

    if (inRelationship) {
        val text = if (customForBoy.isNotBlank()) {
            customForBoy
        } else {
            "En una relación con @${user.username}"
        }
        return ResolvedBoyRelationship(rawText = text, isInRelationshipWithPlayer = true)
    }

    if (user.relationshipMode == "Enamorada de" && user.relationshipCompanionId == companion.id && progress.affinityLevel >= 3L) {
        return ResolvedBoyRelationship(
            rawText = "Soltero • Muy atento a @${user.username}",
            isInRelationshipWithPlayer = false
        )
    }

    val defaultStatus = when (companion.id) {
        "jasper" -> if (progress.affinityLevel >= 5L) "Soltero • Guardando lugar especial" else "Soltero • Enfocado en su código"
        "johannes" -> if (progress.affinityLevel >= 5L) "Soltero • Pensando en alguien dulce" else "Soltero • Soñando en pastel"
        "june" -> if (progress.affinityLevel >= 5L) "Soltero • Abriendo su refugio" else "Soltero • En calma y lectura"
        "jiwan" -> if (progress.affinityLevel >= 5L) "Soltero • Mirando las estrellas contigo" else "Soltero • Reservado"
        "dante" -> if (progress.affinityLevel >= 5L) "Soltero • Esperando un reto digno" else "Soltero • Sin compromiso"
        "jt" -> if (progress.affinityLevel >= 5L) "Soltero • Escribiendo sobre ti" else "Soltero • Entre capítulos"
        else -> "Soltero"
    }
    return ResolvedBoyRelationship(rawText = defaultStatus, isInRelationshipWithPlayer = false)
}

@Composable
fun BoyRelationshipStatusBar(
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    user: UserStateDoc,
    boyCustomStatuses: Map<String, String> = emptyMap(),
    modifier: Modifier = Modifier,
    onPlayerTagClick: (() -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    val resolved = remember(companion.id, progress.trueRouteCompleted, progress.affinityLevel, user.relationshipMode, user.relationshipCompanionId, user.relationshipCustomText, user.username, boyCustomStatuses) {
        resolveBoyRelationshipStatus(companion, progress, user, boyCustomStatuses)
    }

    val resolvedText = resolved.rawText
        .replace("{{@player}}", "@${user.username}")
        .replace(Regex("(?i)@ronnie(?![A-Za-z0-9_.])"), "@${user.username}")

    val playerHandle = "@${user.username}"
    val annotated = buildAnnotatedString {
        var cursor = 0
        val regex = Regex("@[A-Za-z0-9_.]+")
        for (match in regex.findAll(resolvedText)) {
            if (match.range.first > cursor) {
                append(resolvedText.substring(cursor, match.range.first))
            }
            val token = match.value
            val isPlayerToken = token.equals(playerHandle, ignoreCase = true)
            if (isPlayerToken && onPlayerTagClick != null) {
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "player_${user.username}",
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = palette.primary,
                                fontWeight = FontWeight.ExtraBold,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                    ) { onPlayerTagClick() }
                ) {
                    append(token)
                }
            } else if (isPlayerToken) {
                pushStyle(SpanStyle(color = palette.primary, fontWeight = FontWeight.ExtraBold))
                append(token)
                pop()
            } else {
                append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < resolvedText.length) {
            append(resolvedText.substring(cursor))
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth().testTag("boy_relationship_bar_${companion.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (resolved.isInRelationshipWithPlayer) {
            companion.effectiveColor().copy(alpha = 0.13f)
        } else {
            palette.surfaceVariant.copy(alpha = 0.72f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (resolved.isInRelationshipWithPlayer) {
                companion.effectiveColor().copy(alpha = 0.55f)
            } else {
                palette.border
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (resolved.isInRelationshipWithPlayer) companion.effectiveColor() else companion.effectiveColor().copy(alpha = 0.22f),
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (resolved.isInRelationshipWithPlayer) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = if (resolved.isInRelationshipWithPlayer) Color.White else companion.effectiveColor(),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Situación sentimental",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                )
            }
        }
    }
}

@Composable
fun BoyTagMiniProfileDialog(
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    user: UserStateDoc = UserStateDoc(),
    boyCustomStatuses: Map<String, String> = emptyMap(),
    onPlayerTagClick: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(2.dp, companion.effectiveColor())
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "@${companion.name}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = companion.effectiveColor()
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.textSecondary)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                ) {
                    Image(
                        painter = painterResource(id = companion.bannerRes ?: R.drawable.img_jasper_banner),
                        contentDescription = "Banner de ${companion.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(102.dp)
                            .align(Alignment.TopCenter)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        shape = CircleShape,
                        color = palette.surface,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(92.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = companion.portraitRes),
                                contentDescription = companion.name,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, companion.effectiveColor(), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
                Text(
                    text = companion.archetype,
                    style = MaterialTheme.typography.labelLarge,
                    color = companion.effectiveColor()
                )
                Text(
                    text = companion.roleSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                BoyRelationshipStatusBar(
                    companion = companion,
                    progress = progress,
                    user = user,
                    boyCustomStatuses = boyCustomStatuses,
                    onPlayerTagClick = onPlayerTagClick
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = "Afinidad Nv.${progress.affinityLevel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (progress.trueRouteCompleted) "T.1 Completada" else "Ruta en curso",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (progress.trueRouteCompleted) MintSuccess else companion.effectiveColor()
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.effectiveColor()),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cerrar")
                }
            }
        }
    }
}

@Composable
fun ProfileFacebookHeaderCard(
    user: UserStateDoc,
    postsCount: Int,
    maxPosts: Int,
    modifier: Modifier = Modifier,
    topRightOverlay: (@Composable () -> Unit)? = null,
    onEditDisplayNameClick: (() -> Unit)? = null,
    onEditUsernameClick: (() -> Unit)? = null,
    actionsContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    val collectionCount = user.unlockedOutfits.size +
        user.unlockedFurniture.size +
        user.unlockedStickers.size +
        user.unlockedCGs.size

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Facebook-style cover banner + overlapping circular profile photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    palette.primary.copy(alpha = 0.4f),
                                    palette.secondary.copy(alpha = 0.35f)
                                )
                            )
                        )
                ) {
                    ProfileBannerImage(
                        user = user,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (topRightOverlay != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            topRightOverlay()
                        }
                    }
                }

                // Crisp ring separating avatar from cover image (classic Facebook look)
                Surface(
                    shape = CircleShape,
                    color = palette.surface,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(96.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ProfileAvatarImage(
                            user = user,
                            size = 88.dp,
                            borderColor = palette.primary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    if (onEditDisplayNameClick != null) {
                        IconButton(
                            onClick = onEditDisplayNameClick,
                            modifier = Modifier.testTag("edit_character_name_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Editar nombre del personaje",
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (onEditUsernameClick != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onEditUsernameClick)
                                .testTag("edit_profile_username_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "@${user.username}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.primary
                                )
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Editar usuario de Myworld",
                                    tint = palette.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "• ${user.pronouns}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    } else {
                        Text(
                            text = "@${user.username} • ${user.pronouns}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (user.blogSubtitle.isNotBlank()) {
                    Text(
                        text = user.blogSubtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primary,
                        textAlign = TextAlign.Center
                    )
                }

                if (user.equippedTitle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.primary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = user.equippedTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (user.bioStatus.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = user.bioStatus,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                // Facebook-style quick profile metrics bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FacebookMetricCell(
                            value = "Nv.${user.playerLevel}",
                            label = "Nivel",
                            accent = palette.primary,
                            modifier = Modifier.weight(1f)
                        )
                        FacebookMetricCell(
                            value = "$postsCount/$maxPosts",
                            label = "Posts",
                            accent = palette.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        FacebookMetricCell(
                            value = "$collectionCount",
                            label = "Colección",
                            accent = palette.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (actionsContent != null) {
                    Spacer(Modifier.height(4.dp))
                    actionsContent()
                }
            }
        }
    }
}

@Composable
private fun FacebookMetricCell(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )
    }
}

@Composable
fun ProfileFacebookIntroCard(
    user: UserStateDoc,
    onBoyTagClick: (CompanionInfo) -> Unit,
    modifier: Modifier = Modifier,
    onEditProfileClick: (() -> Unit)? = null,
    onEditRelationshipClick: (() -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    val favComp = CompanionsCatalog.byId(user.favoriteCharacterId)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Detalles del perfil",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Tu presentación estilo Facebook",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
                if (onEditProfileClick != null) {
                    OutlinedButton(
                        onClick = onEditProfileClick,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("edit_intro_details_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Editar info", textAlign = TextAlign.Center)
                    }
                }
            }

            // Situación sentimental row (highlights favorite boy tag while keeping card cohesive)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = favComp.effectiveColor().copy(alpha = 0.09f),
                border = BorderStroke(1.dp, favComp.effectiveColor().copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = favComp.effectiveColor(),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Situación sentimental",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            ClickableRelationshipStatusText(
                                user = user,
                                onBoyTagClick = onBoyTagClick
                            )
                        }
                    }
                    if (onEditRelationshipClick != null) {
                        OutlinedButton(
                            onClick = onEditRelationshipClick,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("edit_relationship_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text("Cambiar")
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.border.copy(alpha = 0.55f))

            FacebookDetailRow(
                icon = Icons.Filled.Person,
                label = user.aboutTitle,
                value = user.aboutMe.ifBlank { "Completa tu presentación en Editar perfil" },
                accentColor = palette.primary,
                onClick = onEditProfileClick
            )
            HorizontalDivider(color = palette.border.copy(alpha = 0.45f))

            FacebookDetailRow(
                icon = Icons.Filled.MusicNote,
                label = user.hobbiesTitle,
                value = user.hobbies.ifBlank { "Agrega tus pasatiempos favoritos" },
                accentColor = palette.secondary,
                onClick = onEditProfileClick
            )
            HorizontalDivider(color = palette.border.copy(alpha = 0.45f))

            FacebookDetailRow(
                icon = Icons.Filled.AutoAwesome,
                label = user.favoritesTitle,
                value = user.favorites.ifBlank { "Comparte tus cosas favoritas" },
                accentColor = palette.primary,
                onClick = onEditProfileClick
            )

            if (user.customSectionBody.isNotBlank() || onEditProfileClick != null) {
                HorizontalDivider(color = palette.border.copy(alpha = 0.45f))
                FacebookDetailRow(
                    icon = Icons.Filled.Bookmark,
                    label = user.customSectionTitle,
                    value = user.customSectionBody.ifBlank { "Toca aquí para añadir un detalle destacado a tu perfil" },
                    accentColor = palette.secondary,
                    onClick = onEditProfileClick
                )
            }

            HorizontalDivider(color = palette.border.copy(alpha = 0.45f))
            FacebookDetailRow(
                icon = Icons.Filled.CollectionsBookmark,
                label = "Mi Colección",
                value = "${user.unlockedOutfits.size} conjuntos • ${user.unlockedFurniture.size} muebles • ${user.unlockedStickers.size} stickers • ${user.unlockedCGs.size} CGs",
                accentColor = palette.primary,
                onClick = null
            )
        }
    }
}

@Composable
private fun FacebookDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    onClick: (() -> Unit)?
) {
    val palette = LocalRonniepadPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onClick)
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                } else {
                    Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                }
            ),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.13f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
fun ProfileViewerDialog(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    posts: List<ProfileTwitterPost> = emptyList(),
    hiddenGalleryImages: Set<String> = emptySet(),
    boyCustomStatuses: Map<String, String> = emptyMap(),
    onToggleHideGalleryItem: (String) -> Unit = {},
    onToggleLike: (String) -> Unit = {},
    onToggleRepost: (String) -> Unit = {},
    onToggleBookmark: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val maxPosts = ProfilePostsRules.maxPostsForLevel(user.playerLevel)
    var inspectedBoy by remember { mutableStateOf<CompanionInfo?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            shape = RoundedCornerShape(28.dp),
            color = palette.background,
            border = BorderStroke(1.5.dp, palette.border)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = palette.primary)
                        Column {
                            Text(
                                text = "Vista previa del Perfil",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Modo solo lectura • Nv.${user.playerLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("profile_viewer_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar visor", tint = palette.textPrimary)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ProfileFacebookHeaderCard(
                            user = user,
                            postsCount = posts.size,
                            maxPosts = maxPosts
                        )
                    }

                    item {
                        ProfileFacebookIntroCard(
                            user = user,
                            onBoyTagClick = { inspectedBoy = it }
                        )
                    }

                    item {
                        ThemedMiniBannerHeader(
                            icon = Icons.Filled.AutoAwesome,
                            title = "Publicaciones (${posts.size}/$maxPosts)",
                            accentColor = palette.primary,
                            subtitle = "Posts estilo Twitter"
                        )
                    }

                    if (posts.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Text(
                                    text = "Todavía no hay posts publicados en este perfil.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(posts, key = { it.id }) { post ->
                            ProfileTwitterPostCard(
                                user = user,
                                post = post,
                                onToggleLike = { onToggleLike(post.id) },
                                onToggleRepost = { onToggleRepost(post.id) },
                                onToggleBookmark = { onToggleBookmark(post.id) }
                            )
                        }
                    }

                    item {
                        ProfileGallerySection(
                            user = user,
                            posts = posts,
                            hiddenGalleryImages = hiddenGalleryImages,
                            onToggleHideGalleryItem = onToggleHideGalleryItem,
                            isEditable = false
                        )
                    }
                }
            }
        }
    }

    val boy = inspectedBoy
    if (boy != null) {
        BoyTagMiniProfileDialog(
            companion = boy,
            progress = companionsProgress[boy.id] ?: CompanionProgressDoc(companionId = boy.id),
            user = user,
            boyCustomStatuses = boyCustomStatuses,
            onPlayerTagClick = { inspectedBoy = null },
            onDismiss = { inspectedBoy = null }
        )
    }
}

@Composable
fun ProfileTwitterPostCard(
    user: UserStateDoc,
    post: ProfileTwitterPost,
    modifier: Modifier = Modifier,
    onToggleLike: () -> Unit = {},
    onToggleRepost: () -> Unit = {},
    onToggleBookmark: () -> Unit = {},
    onTogglePin: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }

    val postBitmap = remember(post.imageFileName) {
        if (post.imageFileName.isNotBlank()) {
            ProfileMediaStorage.loadLocalBitmap(context, post.imageFileName)
        } else null
    }
    val timeLabel = remember(post.createdAtEpochMs) {
        formatPostRelativeTime(post.createdAtEpochMs)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_post_${post.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(
            width = if (post.isPinned) 1.5.dp else 1.dp,
            color = if (post.isPinned) palette.primary.copy(alpha = 0.5f) else palette.border
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (post.isPinned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Post fijado",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                ProfileAvatarImage(
                    user = user,
                    size = 42.dp,
                    borderColor = palette.primary.copy(alpha = 0.72f)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "@${user.username} · $timeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (onEditClick != null || onDeleteClick != null || onTogglePin != null) {
                            Box {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier.testTag("post_menu_${post.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "Opciones del post",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    if (onTogglePin != null) {
                                        DropdownMenuItem(
                                            text = { Text(if (post.isPinned) "Desfijar post" else "Fijar arriba") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (post.isPinned) Icons.Outlined.PushPin else Icons.Filled.PushPin,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                showMenu = false
                                                onTogglePin()
                                            }
                                        )
                                    }
                                    if (onEditClick != null) {
                                        DropdownMenuItem(
                                            text = { Text("Editar post") },
                                            leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                            onClick = {
                                                showMenu = false
                                                onEditClick()
                                            }
                                        )
                                    }
                                    if (onDeleteClick != null) {
                                        DropdownMenuItem(
                                            text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Filled.Delete,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            onClick = {
                                                showMenu = false
                                                onDeleteClick()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (post.tag.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "#${post.tag}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (post.body.isNotBlank()) {
                        Text(
                            text = post.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }

                    if (post.imageFileNames.isNotEmpty()) {
                        TweetImageCollage(post.imageFileNames)
                    } else if (postBitmap != null) {
                        Image(
                            bitmap = postBitmap,
                            contentDescription = "Foto del post",
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, palette.border, RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onToggleRepost)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Repeat,
                                contentDescription = "Repostear",
                                tint = if (post.reposted) MintSuccess else palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${post.repostsCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (post.reposted) MintSuccess else palette.textSecondary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onToggleLike)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (post.liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Me gusta",
                                tint = if (post.liked) palette.primary else palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${post.likesCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (post.liked) palette.primary else palette.textSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onToggleBookmark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (post.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Guardar post",
                                tint = if (post.bookmarked) palette.primary else palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatPostRelativeTime(createdAtEpochMs: Long): String {
    if (createdAtEpochMs <= 0L) return "Ahora"
    val diffMs = (System.currentTimeMillis() - createdAtEpochMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    return when {
        mins < 1L -> "Ahora"
        mins < 60L -> "${mins}m"
        hours < 24L -> "${hours}h"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(createdAtEpochMs))
    }
}

data class RonnieGalleryItem(
    val id: String,
    val title: String,
    val resId: Int? = null,
    val imageFileName: String? = null
)

@Composable
fun ProfileGallerySection(
    user: UserStateDoc,
    posts: List<ProfileTwitterPost>,
    hiddenGalleryImages: Set<String>,
    onToggleHideGalleryItem: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSetAllGalleryHidden: ((List<String>, Boolean) -> Unit)? = null,
    isEditable: Boolean = true
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var showManageDialog by remember { mutableStateOf(false) }
    var inspectedGalleryItem by remember { mutableStateOf<RonnieGalleryItem?>(null) }

    val baseItems = remember {
        listOf(
            RonnieGalleryItem("expr_neutral", "Neutral", resId = R.drawable.img_expr_neutral),
            RonnieGalleryItem("expr_happy", "Feliz", resId = R.drawable.img_expr_happy),
            RonnieGalleryItem("expr_shy", "Tímida", resId = R.drawable.img_expr_shy),
            RonnieGalleryItem("expr_surprised", "Sorpresa", resId = R.drawable.img_expr_surprised)
        )
    }

    val unlockedCgItems = remember(user.unlockedCGs) {
        user.unlockedCGs.distinct().map { cgId ->
            val comp = CompanionsCatalog.byId(cgId.removeSuffix("_true_cg"))
            RonnieGalleryItem(
                id = "cg_$cgId",
                title = "CG ${comp.name}",
                resId = comp.trueCgRes ?: R.drawable.img_cg_jasper_beloved
            )
        }
    }

    val postImages = remember(posts) {
        posts.flatMap { post ->
            if (post.imageFileNames.isNotEmpty()) post.imageFileNames
            else if (post.imageFileName.isNotBlank()) listOf(post.imageFileName)
            else emptyList()
        }.distinct().mapIndexed { idx, fileName ->
            RonnieGalleryItem(
                id = fileName,
                title = "Foto #${idx + 1}",
                imageFileName = fileName
            )
        }
    }

    val allItems = remember(baseItems, unlockedCgItems, postImages) {
        baseItems + unlockedCgItems + postImages
    }
    val visibleItems = remember(allItems, hiddenGalleryImages) {
        allItems.filterNot { hiddenGalleryImages.contains(it.id) }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemedMiniBannerHeader(
                    icon = Icons.Filled.PhotoLibrary,
                    title = "Galería de ${user.displayName}",
                    accentColor = palette.primary,
                    subtitle = if (visibleItems.isEmpty()) "0 visibles (oculta)" else "${visibleItems.size} de ${allItems.size} fotos visibles"
                )
                if (isEditable) {
                    TextButton(
                        onClick = { showManageDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("manage_gallery_button")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Editar", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (visibleItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isEditable) {
                            "Galería vacía (todas las imágenes están ocultas). Toca \"Editar\" para volver a mostrarlas."
                        } else {
                            "Galería vacía"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(visibleItems, key = { it.id }) { item ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { inspectedGalleryItem = item }
                                .padding(2.dp)
                        ) {
                            val bmp = remember(item.imageFileName) {
                                if (item.imageFileName != null) {
                                    ProfileMediaStorage.loadLocalBitmap(context, item.imageFileName)
                                } else null
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier.size(76.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else if (item.resId != null) {
                                    Image(
                                        painter = painterResource(id = item.resId),
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    val previewItem = inspectedGalleryItem
    if (previewItem != null) {
        val isHidden = hiddenGalleryImages.contains(previewItem.id)
        val bmp = remember(previewItem.imageFileName) {
            if (previewItem.imageFileName != null) {
                ProfileMediaStorage.loadLocalBitmap(context, previewItem.imageFileName)
            } else null
        }
        Dialog(onDismissRequest = { inspectedGalleryItem = null }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = previewItem.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        IconButton(onClick = { inspectedGalleryItem = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.textPrimary)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 300.dp)
                    ) {
                        if (bmp != null) {
                            Image(bitmap = bmp, contentDescription = previewItem.title, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else if (previewItem.resId != null) {
                            Image(painter = painterResource(id = previewItem.resId), contentDescription = previewItem.title, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                    if (isEditable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onToggleHideGalleryItem(previewItem.id)
                                    inspectedGalleryItem = null
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = if (isHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHidden) "Mostrar" else "Ocultar")
                            }
                            Button(
                                onClick = { inspectedGalleryItem = null },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Cerrar")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManageDialog && isEditable) {
        ManageGalleryDialog(
            allItems = allItems,
            hiddenGalleryImages = hiddenGalleryImages,
            onToggleHide = onToggleHideGalleryItem,
            onSetAllHidden = onSetAllGalleryHidden,
            onDismiss = { showManageDialog = false }
        )
    }
}

@Composable
private fun ManageGalleryDialog(
    allItems: List<RonnieGalleryItem>,
    hiddenGalleryImages: Set<String>,
    onToggleHide: (String) -> Unit,
    onSetAllHidden: ((List<String>, Boolean) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val allIds = remember(allItems) { allItems.map { it.id } }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.PhotoLibrary,
                        title = "Editar Galería",
                        accentColor = palette.primary,
                        subtitle = "Elige qué fotos mostrar u ocultar"
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.textPrimary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (onSetAllHidden != null) {
                                onSetAllHidden(allIds, true)
                            } else {
                                allItems.forEach { item ->
                                    if (!hiddenGalleryImages.contains(item.id)) onToggleHide(item.id)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Ocultar todas", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    }
                    OutlinedButton(
                        onClick = {
                            if (onSetAllHidden != null) {
                                onSetAllHidden(allIds, false)
                            } else {
                                allItems.forEach { item ->
                                    if (hiddenGalleryImages.contains(item.id)) onToggleHide(item.id)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Mostrar todas", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allItems, key = { it.id }) { item ->
                        val isHidden = hiddenGalleryImages.contains(item.id)
                        val isVisible = !isHidden
                        val bmp = remember(item.imageFileName) {
                            if (item.imageFileName != null) {
                                ProfileMediaStorage.loadLocalBitmap(context, item.imageFileName)
                            } else null
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isHidden) palette.surfaceVariant.copy(alpha = 0.5f) else palette.surfaceVariant,
                            border = BorderStroke(1.dp, if (isHidden) palette.border else palette.primary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleHide(item.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    if (bmp != null) {
                                        Image(bitmap = bmp, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    } else if (item.resId != null) {
                                        Image(painter = painterResource(id = item.resId), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isHidden) palette.textSecondary else palette.textPrimary
                                    )
                                    Text(
                                        text = if (isHidden) "Oculta" else "Visible en tu galería",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isHidden) palette.textSecondary else palette.primary
                                    )
                                }
                                Switch(
                                    checked = isVisible,
                                    onCheckedChange = { onToggleHide(item.id) }
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Listo")
                }
            }
        }
    }
}

@Composable
fun EditMyworldUsernameDialog(
    currentUsername: String,
    currentDisplayName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var usernameInput by remember(currentUsername) { mutableStateOf(currentUsername) }
    val previewSanitized = usernameInput.trim()
        .removePrefix("@")
        .replace(" ", "_")
        .replace(Regex("[^A-Za-z0-9_.]"), "")
        .take(30)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemedMiniBannerHeader(
                    icon = Icons.Filled.Edit,
                    title = "Usuario en Myworld (@)",
                    accentColor = palette.primary,
                    subtitle = "Distinto a tu nombre de personaje ($currentDisplayName)"
                )
                Text(
                    text = "Tu @usuario aparece en todos tus tweets, perfil y menciones de los chicos. Puedes editarlo de forma independiente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it.removePrefix("@").take(30) },
                    label = { Text("Nombre de usuario en Myworld") },
                    prefix = { Text("@") },
                    singleLine = true,
                    supportingText = {
                        Text(
                            text = if (previewSanitized.isNotBlank()) "Se mostrará como @$previewSanitized" else "Solo letras, números, . y _",
                            color = palette.primary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_myworld_username_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = { onSave(usernameInput) },
                        enabled = previewSanitized.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_myworld_username_button")
                    ) {
                        Text("Guardar @")
                    }
                }
            }
        }
    }
}

@Composable
fun EditCharacterNameDialog(
    currentDisplayName: String,
    currentUsername: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var nameInput by remember(currentDisplayName) { mutableStateOf(currentDisplayName) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemedMiniBannerHeader(
                    icon = Icons.Filled.Person,
                    title = "Nombre del Personaje",
                    accentColor = palette.secondary,
                    subtitle = "Distinto a tu @usuario (@$currentUsername)"
                )
                Text(
                    text = "Este es el nombre visible de tu personaje en la habitación, barra superior y cabecera del perfil.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(40) },
                    label = { Text("Nombre del personaje / perfil") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_character_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = { onSave(nameInput) },
                        enabled = nameInput.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_character_name_button")
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

@Composable
fun TweetImageCollage(imageFileNames: List<String>) {
    val context = LocalContext.current
    val bitmaps = remember(imageFileNames) {
        imageFileNames.mapNotNull { ProfileMediaStorage.loadLocalBitmap(context, it) }
    }
    if (bitmaps.isEmpty()) return

    when (bitmaps.size) {
        1 -> {
            Image(
                bitmap = bitmaps[0],
                contentDescription = "Imagen",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
        }
        2 -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                bitmaps.forEach { bmp ->
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        else -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(bitmap = bitmaps[0], contentDescription = null, modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    Image(bitmap = bitmaps[1], contentDescription = null, modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                }
                if (bitmaps.size >= 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(bitmap = bitmaps[2], contentDescription = null, modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                        Image(bitmap = bitmaps[3], contentDescription = null, modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    }
                }
            }
        }
    }
}

