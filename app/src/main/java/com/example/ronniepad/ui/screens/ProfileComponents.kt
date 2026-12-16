package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess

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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.34f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = if (palette.isDark) 0.24f else 0.16f),
                            palette.surface.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
            if (trailing != null) trailing()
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
                                color = taggedBoy.signatureColor,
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
                                        color = resolved.signatureColor,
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

@Composable
fun BoyTagMiniProfileDialog(
    companion: CompanionInfo,
    progress: CompanionProgressDoc,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(2.dp, companion.signatureColor)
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
                        color = companion.signatureColor
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.textSecondary)
                    }
                }
                Image(
                    painter = painterResource(id = companion.portraitRes),
                    contentDescription = companion.name,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .border(3.dp, companion.signatureColor, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = companion.archetype,
                    style = MaterialTheme.typography.labelLarge,
                    color = companion.signatureColor
                )
                Text(
                    text = companion.roleSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textPrimary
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
                            color = if (progress.trueRouteCompleted) MintSuccess else companion.signatureColor
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = companion.signatureColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cerrar")
                }
            }
        }
    }
}

@Composable
fun ProfileViewerDialog(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val favComp = CompanionsCatalog.byId(user.favoriteCharacterId)
    val skin = CustomizationCatalog.ronnieSkinById(user.ronnieSkinId)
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
                                text = "Vista previa del Blog",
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
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(palette.primary.copy(alpha = 0.3f), palette.secondary.copy(alpha = 0.3f))
                                            )
                                        )
                                ) {
                                    ProfileBannerImage(
                                        user = user,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ProfileAvatarImage(
                                        user = user,
                                        size = 82.dp,
                                        borderColor = palette.primary
                                    )
                                    Text(
                                        text = user.displayName,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "@${user.username} • ${user.pronouns}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                    if (user.blogSubtitle.isNotBlank()) {
                                        Text(
                                            text = user.blogSubtitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.primary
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
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.surfaceVariant,
                                        border = BorderStroke(1.dp, palette.border)
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                            Text(user.bioStatus, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = favComp.signatureColor.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, favComp.signatureColor.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = null,
                                                tint = favComp.signatureColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Situación sentimental",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary
                                                )
                                                ClickableRelationshipStatusText(
                                                    user = user,
                                                    onBoyTagClick = { inspectedBoy = it }
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Skin activa: ${skin.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        BlogReadOnlySectionCard(
                            icon = Icons.Filled.Person,
                            title = user.aboutTitle,
                            body = user.aboutMe,
                            accent = palette.primary
                        )
                    }
                    item {
                        BlogReadOnlySectionCard(
                            icon = Icons.Filled.MusicNote,
                            title = user.hobbiesTitle,
                            body = user.hobbies,
                            accent = palette.secondary
                        )
                    }
                    item {
                        BlogReadOnlySectionCard(
                            icon = Icons.Filled.AutoAwesome,
                            title = user.favoritesTitle,
                            body = user.favorites,
                            accent = favComp.signatureColor
                        )
                    }
                    if (user.customSectionBody.isNotBlank()) {
                        item {
                            BlogReadOnlySectionCard(
                                icon = Icons.Filled.Bookmark,
                                title = user.customSectionTitle,
                                body = user.customSectionBody,
                                accent = palette.primary
                            )
                        }
                    }
                    item {
                        BlogReadOnlySectionCard(
                            icon = Icons.Filled.CollectionsBookmark,
                            title = "Colección del Perfil",
                            body = "${user.unlockedOutfits.size} conjuntos • ${user.unlockedFurniture.size} muebles • ${user.unlockedStickers.size} stickers • ${user.unlockedCGs.size} CGs",
                            accent = palette.secondary
                        )
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ThemedMiniBannerHeader(
                                    icon = Icons.Filled.LocalLibrary,
                                    title = "Expresiones de ${user.displayName}",
                                    accentColor = palette.primary
                                )
                                val expressions = listOf(
                                    "Neutral" to R.drawable.img_expr_neutral,
                                    "Feliz" to R.drawable.img_expr_happy,
                                    "Tímida" to R.drawable.img_expr_shy,
                                    "Sorpresa" to R.drawable.img_expr_surprised
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(expressions) { (label, resId) ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Image(
                                                painter = painterResource(id = resId),
                                                contentDescription = label,
                                                modifier = Modifier
                                                    .size(76.dp)
                                                    .clip(RoundedCornerShape(14.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                        }
                                    }
                                }
                            }
                        }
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
            onDismiss = { inspectedBoy = null }
        )
    }
}

@Composable
private fun BlogReadOnlySectionCard(
    icon: ImageVector,
    title: String,
    body: String,
    accent: Color
) {
    val palette = LocalRonniepadPalette.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemedMiniBannerHeader(icon = icon, title = title, accentColor = accent)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
