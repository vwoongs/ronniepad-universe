package com.example.ronniepad.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.theme.AllRonniepadThemeAccents
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.RonniepadProfileThemes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    onSelectTheme: (String) -> Unit,
    onSelectBoyThemeAccent: (String) -> Unit,
    onSelectRonnieSkin: (String) -> Unit,
    onUpdateProfileMedia: (iconType: String, iconValue: String, bannerType: String, bannerValue: String) -> Unit,
    onUpdateRelationship: (mode: String, companionId: String, customText: String) -> Unit,
    onUpdateProfile: (
        displayName: String,
        username: String,
        blogSubtitle: String,
        bioStatus: String,
        pronouns: String,
        aboutTitle: String,
        aboutMe: String,
        hobbiesTitle: String,
        hobbies: String,
        favoritesTitle: String,
        favorites: String,
        customSectionTitle: String,
        customSectionBody: String,
        favoriteCharacterId: String,
        equippedTitle: String
    ) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val favComp = CompanionsCatalog.byId(user.favoriteCharacterId)
    val completedBoys = remember(companionsProgress) {
        CompanionsCatalog.companions.filter { companionsProgress[it.id]?.trueRouteCompleted == true }
    }

    var showEditBlogDialog by remember { mutableStateOf(false) }
    var showMediaStudioDialog by remember { mutableStateOf(false) }
    var showRelationshipDialog by remember { mutableStateOf(false) }
    var showReadOnlyPreview by remember { mutableStateOf(false) }
    var inspectedBoy by remember { mutableStateOf<CompanionInfo?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "avatar")
            if (saved != null) {
                onUpdateProfileMedia("local", saved, user.profileBannerType, user.profileBannerValue)
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "banner")
            if (saved != null) {
                onUpdateProfileMedia(user.profileIconType, user.profileIconValue, "local", saved)
            }
        }
    }

    RonniepadPatternBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        // Blog Hero Header Card (Banner + Avatar + Blog Title + Clickable Situación Sentimental)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.primary.copy(alpha = 0.4f), palette.secondary.copy(alpha = 0.35f))
                                )
                            )
                    ) {
                        ProfileBannerImage(
                            user = user,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showReadOnlyPreview = true },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("preview_blog_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.surface.copy(alpha = 0.92f),
                                    contentColor = palette.secondary
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = "Vista previa", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Vista")
                            }
                            OutlinedButton(
                                onClick = { showEditBlogDialog = true },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("edit_profile_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.surface.copy(alpha = 0.92f),
                                    contentColor = palette.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar blog", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Editar")
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProfileAvatarImage(
                            user = user,
                            size = 86.dp,
                            borderColor = palette.primary
                        )
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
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
                            Text(
                                text = user.bioStatus,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        // Situación sentimental card (Love and Deepspace style + clickable @Boy tag!)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = favComp.signatureColor.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, favComp.signatureColor.copy(alpha = 0.32f))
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = favComp.signatureColor,
                                        modifier = Modifier.size(28.dp)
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
                                            onBoyTagClick = { inspectedBoy = it }
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showRelationshipDialog = true },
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

                        // Blog Icon & Banner studio button (local upload, character avatars, CG banners)
                        OutlinedButton(
                            onClick = { showMediaStudioDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_media_studio_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Personalizar Foto de Perfil y Banner del Blog", color = palette.primary)
                        }
                    }
                }
            }
        }

        // 3 Ronnie Base Skins Selector (defines her base sprite across all screens!)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.Face,
                        title = "Skin base de Ronnie (3 estilos globales)",
                        accentColor = palette.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomizationCatalog.ronnieSkins.forEach { skin ->
                            val selected = user.ronnieSkinId == skin.id
                            val skinColor = Color(skin.baseAccentHex)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectRonnieSkin(skin.id) }
                                    .testTag("profile_skin_${skin.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) skinColor.copy(alpha = 0.14f) else palette.surfaceVariant,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) skinColor else palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = skin.avatarRes),
                                        contentDescription = skin.name,
                                        modifier = Modifier.size(54.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(
                                        text = skin.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = skin.styleTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = skinColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Blog & App Theme Selector (8 classic themes + 6 Boy Special Themes)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.Palette,
                        title = "Tema del Blog, Herramientas y App",
                        accentColor = palette.secondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RonniepadProfileThemes, key = { it.id }) { theme ->
                            val selected = user.profileThemeId == theme.id
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectTheme(theme.id) }
                                    .testTag("theme_${theme.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = theme.surfaceVariant,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) theme.primary else theme.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(theme.primary))
                                    Text(theme.label, style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
                                    if (selected) {
                                        Icon(Icons.Filled.Check, contentDescription = "Activo", tint = theme.primary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = "Temas especiales según los chicos:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AllRonniepadThemeAccents.filter { it.id.startsWith("boy_") }.forEach { accent ->
                            val selected = user.themeAccentId == accent.id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectBoyThemeAccent(accent.id) },
                                leadingIcon = {
                                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(accent.primary))
                                },
                                label = { Text(accent.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        // Editable Blog Sections with themed mini-banners + vector icons
        item {
            BlogSectionEditableCard(
                icon = Icons.Filled.Person,
                title = user.aboutTitle,
                body = user.aboutMe,
                accentColor = palette.primary,
                onEditClick = { showEditBlogDialog = true }
            )
        }
        item {
            BlogSectionEditableCard(
                icon = Icons.Filled.MusicNote,
                title = user.hobbiesTitle,
                body = user.hobbies,
                accentColor = palette.secondary,
                onEditClick = { showEditBlogDialog = true }
            )
        }
        item {
            BlogSectionEditableCard(
                icon = Icons.Filled.AutoAwesome,
                title = user.favoritesTitle,
                body = user.favorites,
                accentColor = favComp.signatureColor,
                onEditClick = { showEditBlogDialog = true }
            )
        }
        item {
            BlogSectionEditableCard(
                icon = Icons.Filled.Bookmark,
                title = user.customSectionTitle,
                body = user.customSectionBody.ifBlank { "Toca Editar para escribir tu entrada personalizada del blog." },
                accentColor = palette.primary,
                onEditClick = { showEditBlogDialog = true }
            )
        }
        item {
            BlogSectionEditableCard(
                icon = Icons.Filled.CollectionsBookmark,
                title = "Mi Colección",
                body = "${user.unlockedOutfits.size} conjuntos • ${user.unlockedFurniture.size} muebles • ${user.unlockedStickers.size} stickers • ${user.unlockedCGs.size} CGs especiales",
                accentColor = palette.secondary,
                onEditClick = null
            )
        }
    }
    }

    if (showReadOnlyPreview) {
        ProfileViewerDialog(
            user = user,
            companionsProgress = companionsProgress,
            onDismiss = { showReadOnlyPreview = false }
        )
    }

    val boyPopup = inspectedBoy
    if (boyPopup != null) {
        BoyTagMiniProfileDialog(
            companion = boyPopup,
            progress = companionsProgress[boyPopup.id] ?: CompanionProgressDoc(companionId = boyPopup.id),
            onDismiss = { inspectedBoy = null }
        )
    }

    if (showMediaStudioDialog) {
        BlogMediaStudioDialog(
            user = user,
            onPickLocalAvatar = {
                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onPickLocalBanner = {
                bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onSelectAvatar = { type, valId ->
                onUpdateProfileMedia(type, valId, user.profileBannerType, user.profileBannerValue)
            },
            onSelectBanner = { type, valId ->
                onUpdateProfileMedia(user.profileIconType, user.profileIconValue, type, valId)
            },
            onDismiss = { showMediaStudioDialog = false }
        )
    }

    if (showRelationshipDialog) {
        RelationshipStatusDialog(
            user = user,
            completedBoys = completedBoys,
            onSave = { mode, compId, customTxt ->
                onUpdateRelationship(mode, compId, customTxt)
                showRelationshipDialog = false
            },
            onDismiss = { showRelationshipDialog = false }
        )
    }

    if (showEditBlogDialog) {
        EditBlogProfileDialog(
            user = user,
            onDismiss = { showEditBlogDialog = false },
            onSave = { dn, un, sub, bio, pr, at, am, ht, hb, ft, fav, ct, cb, favChar, title ->
                onUpdateProfile(dn, un, sub, bio, pr, at, am, ht, hb, ft, fav, ct, cb, favChar, title)
                showEditBlogDialog = false
            }
        )
    }
}

@Composable
private fun BlogSectionEditableCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    accentColor: Color,
    onEditClick: (() -> Unit)?
) {
    val palette = LocalRonniepadPalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 700.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemedMiniBannerHeader(
                icon = icon,
                title = title,
                accentColor = accentColor,
                trailing = if (onEditClick != null) {
                    {
                        OutlinedButton(
                            onClick = onEditClick,
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar $title", modifier = Modifier.size(14.dp))
                        }
                    }
                } else null
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun BlogMediaStudioDialog(
    user: UserStateDoc,
    onPickLocalAvatar: () -> Unit,
    onPickLocalBanner: () -> Unit,
    onSelectAvatar: (String, String) -> Unit,
    onSelectBanner: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.Image,
                        title = "Estudio Visual del Blog",
                        accentColor = palette.primary
                    )
                }
                item {
                    Text("Icono de Perfil:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPickLocalAvatar,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("upload_local_avatar_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Subir foto")
                        }
                        OutlinedButton(
                            onClick = { onSelectAvatar("skin", user.ronnieSkinId) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Usar Skin")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CompanionsCatalog.companions, key = { it.id }) { comp ->
                            val selected = user.profileIconType == "character" && user.profileIconValue == comp.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectAvatar("character", comp.id) }
                                    .padding(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = comp.portraitRes),
                                    contentDescription = comp.name,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .border(if (selected) 2.5.dp else 1.dp, comp.signatureColor, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Text(comp.name, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                            }
                        }
                    }
                }
                item {
                    Text("Banner del Blog:", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = onPickLocalBanner,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("upload_local_banner_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Subir banner desde tu galería")
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CustomizationCatalog.profileBannerPresets, key = { it.id }) { preset ->
                            val selected = user.profileBannerType == "preset" && user.profileBannerValue == preset.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectBanner("preset", preset.id) }
                            ) {
                                Image(
                                    painter = painterResource(id = preset.bannerRes),
                                    contentDescription = preset.name,
                                    modifier = Modifier
                                        .width(108.dp)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(if (selected) 2.5.dp else 1.dp, if (selected) palette.primary else palette.border, RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Text(preset.name, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                        }
                        items(user.unlockedCGs) { cgId ->
                            val comp = CompanionsCatalog.byId(cgId.removeSuffix("_true_cg"))
                            val selected = user.profileBannerType == "cg" && user.profileBannerValue == cgId
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectBanner("cg", cgId) }
                            ) {
                                Image(
                                    painter = painterResource(id = comp.trueCgRes ?: R.drawable.img_cg_jasper_beloved),
                                    contentDescription = "CG ${comp.name}",
                                    modifier = Modifier
                                        .width(108.dp)
                                        .height(60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(if (selected) 2.5.dp else 1.dp, comp.signatureColor, RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Text("CG ${comp.name}", style = MaterialTheme.typography.labelSmall, color = comp.signatureColor)
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Listo")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelationshipStatusDialog(
    user: UserStateDoc,
    completedBoys: List<CompanionInfo>,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var mode by remember { mutableStateOf(user.relationshipMode) }
    var compId by remember { mutableStateOf(user.relationshipCompanionId) }
    var customText by remember { mutableStateOf(user.relationshipCustomText) }
    val hasSeason1 = completedBoys.isNotEmpty()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.Favorite,
                        title = "Situación Sentimental",
                        accentColor = palette.primary
                    )
                }
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val baseOptions = listOf("Soltera", "Es Complicado", "¿Qué es eso?", "No me interesa", "Enamorada de")
                        baseOptions.forEach { opt ->
                            FilterChip(
                                selected = mode == opt,
                                onClick = { mode = opt },
                                label = { Text(opt) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                        if (hasSeason1) {
                            FilterChip(
                                selected = mode == "En una relación con",
                                onClick = {
                                    mode = "En una relación con"
                                    if (completedBoys.none { it.id == compId }) {
                                        compId = completedBoys.first().id
                                    }
                                },
                                label = { Text("En una relación con") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = mode == "Personalizada",
                                onClick = { mode = "Personalizada" },
                                label = { Text("Personalizada") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
                if (!hasSeason1) {
                    item {
                        Text(
                            text = "Tip: Termina la Temporada 1 de un chico para desbloquear \"En una relación con @Chico\" y texto personalizado con @menciones.",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
                if (mode == "Enamorada de" || mode == "En una relación con") {
                    val candidates = if (mode == "En una relación con") completedBoys else CompanionsCatalog.companions
                    item {
                        Text("Selecciona al chico:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            candidates.forEach { c ->
                                FilterChip(
                                    selected = compId == c.id,
                                    onClick = { compId = c.id },
                                    label = { Text("@${c.name}") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
                if (mode == "Personalizada" && hasSeason1) {
                    item {
                        OutlinedTextField(
                            value = customText,
                            onValueChange = { customText = it.take(120) },
                            label = { Text("Escribe tu estado (usa @Nombre para etiquetar)") },
                            modifier = Modifier.fillMaxWidth().testTag("relationship_custom_input")
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            completedBoys.forEach { b ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        val next = if (customText.isBlank()) "@${b.name}" else "$customText @${b.name}"
                                        customText = next.take(120)
                                    },
                                    label = { Text("+ @${b.name}") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = { onSave(mode, compId, customText) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_relationship_button")
                        ) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditBlogProfileDialog(
    user: UserStateDoc,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var displayName by remember { mutableStateOf(user.displayName) }
    var username by remember { mutableStateOf(user.username) }
    var blogSubtitle by remember { mutableStateOf(user.blogSubtitle) }
    var bioStatus by remember { mutableStateOf(user.bioStatus) }
    var pronouns by remember { mutableStateOf(user.pronouns) }
    var aboutTitle by remember { mutableStateOf(user.aboutTitle) }
    var aboutMe by remember { mutableStateOf(user.aboutMe) }
    var hobbiesTitle by remember { mutableStateOf(user.hobbiesTitle) }
    var hobbies by remember { mutableStateOf(user.hobbies) }
    var favoritesTitle by remember { mutableStateOf(user.favoritesTitle) }
    var favorites by remember { mutableStateOf(user.favorites) }
    var customTitle by remember { mutableStateOf(user.customSectionTitle) }
    var customBody by remember { mutableStateOf(user.customSectionBody) }
    var favChar by remember { mutableStateOf(user.favoriteCharacterId) }
    var equippedTitle by remember { mutableStateOf(user.equippedTitle) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.Edit,
                        title = "Personalizar Blog y Perfil",
                        accentColor = palette.primary
                    )
                }
                item { OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Nombre del Blog / Perfil") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Usuario (@)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = blogSubtitle, onValueChange = { blogSubtitle = it }, label = { Text("Subtítulo del Blog") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = bioStatus, onValueChange = { bioStatus = it }, label = { Text("Estado / Frase principal") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = pronouns, onValueChange = { pronouns = it }, label = { Text("Pronombres") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = aboutTitle, onValueChange = { aboutTitle = it }, label = { Text("Título sección 1") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = aboutMe, onValueChange = { aboutMe = it }, label = { Text("Contenido sección 1") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = hobbiesTitle, onValueChange = { hobbiesTitle = it }, label = { Text("Título sección 2") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = hobbies, onValueChange = { hobbies = it }, label = { Text("Contenido sección 2") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = favoritesTitle, onValueChange = { favoritesTitle = it }, label = { Text("Título sección 3") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = favorites, onValueChange = { favorites = it }, label = { Text("Contenido sección 3") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = customTitle, onValueChange = { customTitle = it }, label = { Text("Título sección libre") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = customBody, onValueChange = { customBody = it }, label = { Text("Texto o entrada libre del blog") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Text("Chico favorito del banner", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CompanionsCatalog.companions) { c ->
                            FilterChip(
                                selected = favChar == c.id,
                                onClick = { favChar = c.id },
                                label = { Text(c.name) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
                if (user.unlockedTitles.isNotEmpty()) {
                    item {
                        Text("Título equipado", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(user.unlockedTitles) { t ->
                                FilterChip(
                                    selected = equippedTitle == t,
                                    onClick = { equippedTitle = if (equippedTitle == t) "" else t },
                                    label = { Text(t) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = {
                                onSave(
                                    displayName, username, blogSubtitle, bioStatus, pronouns,
                                    aboutTitle, aboutMe, hobbiesTitle, hobbies,
                                    favoritesTitle, favorites, customTitle, customBody,
                                    favChar, equippedTitle
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_profile_button")
                        ) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}
