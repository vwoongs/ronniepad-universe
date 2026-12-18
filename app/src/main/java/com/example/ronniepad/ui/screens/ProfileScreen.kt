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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ProfilePostsRules
import com.example.ronniepad.data.local.ProfileTwitterPost
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadCollapsibleCard
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.theme.AllRonniepadThemeAccents
import com.example.ronniepad.ui.theme.LocalRonniepadBoyColors
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.RonniepadProfileThemes
import com.example.ronniepad.ui.theme.effectiveColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    posts: List<ProfileTwitterPost> = emptyList(),
    hiddenGalleryImages: Set<String> = emptySet(),
    boyCustomStatuses: Map<String, String> = emptyMap(),
    onToggleHideGalleryItem: (String) -> Unit = {},
    onSetAllGalleryHidden: ((List<String>, Boolean) -> Unit)? = null,
    onCreatePost: (body: String, tag: String, imageFileName: String) -> Boolean = { _, _, _ -> false },
    onUpdatePost: (postId: String, body: String, tag: String, imageFileName: String) -> Unit = { _, _, _, _ -> },
    onDeletePost: (String) -> Unit = {},
    onTogglePostPin: (String) -> Unit = {},
    onTogglePostLike: (String) -> Unit = {},
    onTogglePostRepost: (String) -> Unit = {},
    onTogglePostBookmark: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onSelectTheme: (String) -> Unit,
    onSelectBoyThemeAccent: (String) -> Unit,
    onSelectRonnieSkin: (String) -> Unit,
    onUpdateProfileMedia: (iconType: String, iconValue: String, bannerType: String, bannerValue: String) -> Unit,
    onUpdateRelationship: (mode: String, companionId: String, customText: String) -> Unit,
    onSetBoyRelationshipStatus: (companionId: String, statusText: String) -> Unit = { _, _ -> },
    onUpdateUsername: ((String) -> Unit)? = null,
    onUpdateDisplayName: ((String) -> Unit)? = null,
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
    val maxPosts = ProfilePostsRules.maxPostsForLevel(user.playerLevel)
    val canCreateMorePosts = posts.size < maxPosts
    val completedBoys = remember(companionsProgress) {
        CompanionsCatalog.companions.filter { companionsProgress[it.id]?.trueRouteCompleted == true }
    }

    var showEditBlogDialog by remember { mutableStateOf(false) }
    var showEditUsernameDialog by remember { mutableStateOf(false) }
    var showEditCharacterNameDialog by remember { mutableStateOf(false) }
    var showMediaStudioDialog by remember { mutableStateOf(false) }
    var showRelationshipDialog by remember { mutableStateOf(false) }
    var showReadOnlyPreview by remember { mutableStateOf(false) }
    var showPostComposer by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<ProfileTwitterPost?>(null) }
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
            // 1. Facebook-style Profile Hero Card (Cover + Overlapping Avatar + Quick Metrics + Actions)
            item {
                ProfileFacebookHeaderCard(
                    user = user,
                    postsCount = posts.size,
                    maxPosts = maxPosts,
                    modifier = Modifier.widthIn(max = 700.dp),
                    onEditDisplayNameClick = { showEditCharacterNameDialog = true },
                    onEditUsernameClick = { showEditUsernameDialog = true },
                    topRightOverlay = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                Text("Vista", textAlign = TextAlign.Center)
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
                                Icon(Icons.Filled.Edit, contentDescription = "Editar perfil", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Editar", textAlign = TextAlign.Center)
                            }
                        }
                    },
                    actionsContent = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RonniepadActionButton(
                                text = if (canCreateMorePosts) "Nuevo Post" else "Límite ($maxPosts)",
                                icon = Icons.Filled.EditNote,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("new_profile_post_button"),
                                cornerRadius = 14.dp,
                                onClick = {
                                    if (canCreateMorePosts) {
                                        editingPost = null
                                        showPostComposer = true
                                    } else {
                                        onShowMessage("Límite de $maxPosts posts alcanzado. Sube al nivel ${user.playerLevel + 1} para desbloquear +5 posts ♡")
                                    }
                                }
                            )
                            OutlinedButton(
                                onClick = { showMediaStudioDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_media_studio_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f)),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = palette.primary, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Foto y Portada", color = palette.primary, textAlign = TextAlign.Center)
                            }
                        }
                    }
                )
            }

            // 2. Facebook-style Profile Intro / Details Card (live-updated by Edit Profile!)
            item {
                ProfileFacebookIntroCard(
                    user = user,
                    onBoyTagClick = { inspectedBoy = it },
                    modifier = Modifier.widthIn(max = 700.dp),
                    onEditProfileClick = { showEditBlogDialog = true },
                    onEditRelationshipClick = { showRelationshipDialog = true }
                )
            }

            // Galería de Ronnie (Expresiones + Fotos de Posts con Gestión Visible/Oculta)
            item {
                ProfileGallerySection(
                    user = user,
                    posts = posts,
                    hiddenGalleryImages = hiddenGalleryImages,
                    onToggleHideGalleryItem = onToggleHideGalleryItem,
                    onSetAllGalleryHidden = onSetAllGalleryHidden,
                    isEditable = true,
                    modifier = Modifier.widthIn(max = 700.dp)
                )
            }

            // 3. Collapsible Customization Menus (closed by default)
            item {
                RonniepadCollapsibleCard(
                    title = "Skin base de Ronnie",
                    subtitle = "3 estilos globales de tu avatar",
                    icon = Icons.Filled.Face,
                    accentColor = palette.primary,
                    initiallyExpanded = false,
                    modifier = Modifier.widthIn(max = 700.dp)
                ) {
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
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = skin.styleTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = skinColor,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                RonniepadCollapsibleCard(
                    title = "Tema del Perfil y App",
                    subtitle = "Estilos clásicos y paletas de los chicos",
                    icon = Icons.Filled.Palette,
                    accentColor = palette.secondary,
                    initiallyExpanded = false,
                    modifier = Modifier.widthIn(max = 700.dp)
                ) {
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
                    val boyColors = LocalRonniepadBoyColors.current
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AllRonniepadThemeAccents.filter { it.id.startsWith("boy_") }.forEach { accent ->
                            val selected = user.themeAccentId == accent.id
                            val boyId = accent.id.removePrefix("boy_")
                            val displaySwatch = boyColors[boyId] ?: accent.primary
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectBoyThemeAccent(accent.id) },
                                leadingIcon = {
                                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(displaySwatch))
                                },
                                label = { Text(accent.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }

            // 4. Twitter-Style Posts Section Header + Quick Composer + Limit Counter
            item {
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Publicaciones (estilo Twitter)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = if (canCreateMorePosts) {
                                        "Nivel ${user.playerLevel}: ${maxPosts - posts.size} disponibles · +5 al subir al Nv.${user.playerLevel + 1}"
                                    } else {
                                        "Límite alcanzado. Sube al nivel ${user.playerLevel + 1} para crear 5 posts más ♡"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canCreateMorePosts) palette.textSecondary else palette.primary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${posts.size} / $maxPosts",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (posts.size.toFloat() / maxPosts.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = palette.primary,
                            trackColor = palette.surfaceVariant
                        )

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (canCreateMorePosts) {
                                        editingPost = null
                                        showPostComposer = true
                                    } else {
                                        onShowMessage("Límite de $maxPosts posts alcanzado. Sube al nivel ${user.playerLevel + 1} para desbloquear +5 posts ♡")
                                    }
                                }
                                .testTag("quick_post_composer_strip"),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceVariant.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProfileAvatarImage(
                                    user = user,
                                    size = 34.dp,
                                    borderColor = palette.primary
                                )
                                Text(
                                    text = if (canCreateMorePosts) {
                                        "¿Qué está pasando hoy, ${user.displayName}? ♡"
                                    } else {
                                        "Sube a Nv.${user.playerLevel + 1} para escribir +5 posts..."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (canCreateMorePosts) palette.primary else palette.border
                                ) {
                                    Text(
                                        text = "Postear",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (canCreateMorePosts) Color.White else palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (posts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 700.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Aún no tienes posts publicados",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Comparte estados, pensamientos o fotos como en Twitter. Empiezas con 5 espacios y obtienes +5 por cada nivel que subas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    ProfileTwitterPostCard(
                        user = user,
                        post = post,
                        modifier = Modifier.widthIn(max = 700.dp),
                        onToggleLike = { onTogglePostLike(post.id) },
                        onToggleRepost = { onTogglePostRepost(post.id) },
                        onToggleBookmark = { onTogglePostBookmark(post.id) },
                        onTogglePin = { onTogglePostPin(post.id) },
                        onEditClick = {
                            editingPost = post
                            showPostComposer = true
                        },
                        onDeleteClick = { onDeletePost(post.id) }
                    )
                }
            }
        }
    }

    if (showReadOnlyPreview) {
        ProfileViewerDialog(
            user = user,
            companionsProgress = companionsProgress,
            posts = posts,
            hiddenGalleryImages = hiddenGalleryImages,
            boyCustomStatuses = boyCustomStatuses,
            onToggleHideGalleryItem = onToggleHideGalleryItem,
            onToggleLike = onTogglePostLike,
            onToggleRepost = onTogglePostRepost,
            onToggleBookmark = onTogglePostBookmark,
            onDismiss = { showReadOnlyPreview = false }
        )
    }

    val boyPopup = inspectedBoy
    if (boyPopup != null) {
        BoyTagMiniProfileDialog(
            companion = boyPopup,
            progress = companionsProgress[boyPopup.id] ?: CompanionProgressDoc(companionId = boyPopup.id),
            user = user,
            boyCustomStatuses = boyCustomStatuses,
            onPlayerTagClick = { inspectedBoy = null },
            onDismiss = { inspectedBoy = null }
        )
    }

    if (showPostComposer) {
        ProfilePostComposerDialog(
            user = user,
            initialPost = editingPost,
            currentCount = posts.size,
            maxPosts = maxPosts,
            onDismiss = {
                showPostComposer = false
                editingPost = null
            },
            onSave = { body, tag, imageFileName ->
                val target = editingPost
                if (target != null) {
                    onUpdatePost(target.id, body, tag, imageFileName)
                    showPostComposer = false
                    editingPost = null
                } else {
                    val created = onCreatePost(body, tag, imageFileName)
                    if (created) {
                        showPostComposer = false
                        editingPost = null
                    }
                }
            }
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
            boyCustomStatuses = boyCustomStatuses,
            onSave = { mode, compId, customTxt, updatedBoyStatuses ->
                onUpdateRelationship(mode, compId, customTxt)
                updatedBoyStatuses.forEach { (boyId, statusTxt) ->
                    onSetBoyRelationshipStatus(boyId, statusTxt)
                }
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

    if (showEditUsernameDialog) {
        EditMyworldUsernameDialog(
            currentUsername = user.username,
            currentDisplayName = user.displayName,
            onDismiss = { showEditUsernameDialog = false },
            onSave = { newUsername ->
                if (onUpdateUsername != null) {
                    onUpdateUsername(newUsername)
                } else {
                    onUpdateProfile(
                        user.displayName, newUsername, user.blogSubtitle, user.bioStatus, user.pronouns,
                        user.aboutTitle, user.aboutMe, user.hobbiesTitle, user.hobbies,
                        user.favoritesTitle, user.favorites, user.customSectionTitle, user.customSectionBody,
                        user.favoriteCharacterId, user.equippedTitle
                    )
                }
                showEditUsernameDialog = false
            }
        )
    }

    if (showEditCharacterNameDialog) {
        EditCharacterNameDialog(
            currentDisplayName = user.displayName,
            currentUsername = user.username,
            onDismiss = { showEditCharacterNameDialog = false },
            onSave = { newDisplayName ->
                if (onUpdateDisplayName != null) {
                    onUpdateDisplayName(newDisplayName)
                } else {
                    onUpdateProfile(
                        newDisplayName, user.username, user.blogSubtitle, user.bioStatus, user.pronouns,
                        user.aboutTitle, user.aboutMe, user.hobbiesTitle, user.hobbies,
                        user.favoritesTitle, user.favorites, user.customSectionTitle, user.customSectionBody,
                        user.favoriteCharacterId, user.equippedTitle
                    )
                }
                showEditCharacterNameDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePostComposerDialog(
    user: UserStateDoc,
    initialPost: ProfileTwitterPost?,
    currentCount: Int,
    maxPosts: Int,
    onDismiss: () -> Unit,
    onSave: (body: String, tag: String, imageFileName: String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var body by remember(initialPost) { mutableStateOf(initialPost?.body ?: "") }
    var tag by remember(initialPost) { mutableStateOf(initialPost?.tag ?: "") }
    var imageFileName by remember(initialPost) { mutableStateOf(initialPost?.imageFileName ?: "") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "post")
            if (saved != null) {
                imageFileName = saved
            }
        }
    }
    val previewBmp = remember(imageFileName) {
        if (imageFileName.isNotBlank()) ProfileMediaStorage.loadLocalBitmap(context, imageFileName) else null
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.border)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.EditNote,
                        title = if (initialPost == null) "Nuevo Post" else "Editar Post",
                        accentColor = palette.primary,
                        subtitle = if (initialPost == null) {
                            "Espacio ${currentCount + 1} de $maxPosts (Nv.${user.playerLevel})"
                        } else {
                            "@${user.username}"
                        }
                    )
                }

                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileAvatarImage(
                            user = user,
                            size = 40.dp,
                            borderColor = palette.primary
                        )
                        Column {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "@${user.username}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it.take(ProfilePostsRules.MAX_POST_CHARS) },
                        label = { Text("¿Qué está pasando?") },
                        placeholder = { Text("Escribe un post estilo Twitter...") },
                        minLines = 3,
                        maxLines = 6,
                        supportingText = {
                            Text("${body.length}/${ProfilePostsRules.MAX_POST_CHARS} caracteres")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_composer_body_input")
                    )
                }

                item {
                    Text(
                        text = "Etiqueta opcional:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProfilePostsRules.suggestedTags.forEach { preset ->
                            val selected = tag.equals(preset, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { tag = if (selected) "" else preset },
                                label = { Text("#$preset") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = tag,
                        onValueChange = { tag = it.removePrefix("#").take(ProfilePostsRules.MAX_TAG_CHARS) },
                        label = { Text("Hashtag personalizado (opcional)") },
                        prefix = { Text("#") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    if (previewBmp != null) {
                        Image(
                            bitmap = previewBmp,
                            contentDescription = "Foto adjunta al post",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, palette.border, RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("post_attach_image_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (previewBmp == null) "Adjuntar foto" else "Cambiar foto", textAlign = TextAlign.Center)
                        }
                        if (previewBmp != null) {
                            OutlinedButton(
                                onClick = { imageFileName = "" },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Quitar foto", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Cancelar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        Button(
                            onClick = { onSave(body, tag, imageFileName) },
                            enabled = body.isNotBlank() || imageFileName.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("post_composer_publish_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (initialPost == null) "Publicar" else "Guardar",
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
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
                            Text("Subir foto", textAlign = TextAlign.Center)
                        }
                        OutlinedButton(
                            onClick = { onSelectAvatar("skin", user.ronnieSkinId) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Usar Skin", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
                                        .border(if (selected) 2.5.dp else 1.dp, comp.effectiveColor(), CircleShape),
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
                        Text("Subir banner desde tu galería", textAlign = TextAlign.Center)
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
                                        .border(if (selected) 2.5.dp else 1.dp, comp.effectiveColor(), RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Text("CG ${comp.name}", style = MaterialTheme.typography.labelSmall, color = comp.effectiveColor())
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
    boyCustomStatuses: Map<String, String>,
    onSave: (String, String, String, Map<String, String>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var mode by remember { mutableStateOf(user.relationshipMode) }
    var compId by remember { mutableStateOf(user.relationshipCompanionId) }
    var customText by remember { mutableStateOf(user.relationshipCustomText) }
    val hasSeason1 = completedBoys.isNotEmpty()
    var showEditBoyStatus by remember { mutableStateOf(false) }
    var selectedEditBoyId by remember(completedBoys) {
        mutableStateOf(
            completedBoys.firstOrNull { it.id == user.relationshipCompanionId }?.id
                ?: completedBoys.firstOrNull()?.id.orEmpty()
        )
    }
    var boyStatusDrafts by remember(boyCustomStatuses, completedBoys) {
        mutableStateOf(
            completedBoys.associate { b -> b.id to boyCustomStatuses[b.id].orEmpty() }
        )
    }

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
                                    selectedEditBoyId = compId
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
                                    onClick = {
                                        compId = c.id
                                        if (completedBoys.any { it.id == c.id }) {
                                            selectedEditBoyId = c.id
                                        }
                                    },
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
                                        selectedEditBoyId = b.id
                                    },
                                    label = { Text("+ @${b.name}") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
                if (hasSeason1 && (mode == "Personalizada" || mode == "En una relación con")) {
                    item {
                        val currentEditBoy = completedBoys.firstOrNull { it.id == selectedEditBoyId } ?: completedBoys.first()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.dp,
                                if (showEditBoyStatus) currentEditBoy.effectiveColor().copy(alpha = 0.6f) else palette.border
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = showEditBoyStatus,
                                    onClick = { showEditBoyStatus = !showEditBoyStatus },
                                    label = {
                                        Text(
                                            text = "Editar estado de @${currentEditBoy.name}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("edit_boy_relationship_toggle")
                                )
                                if (showEditBoyStatus) {
                                    if (completedBoys.size > 1) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            completedBoys.forEach { b ->
                                                FilterChip(
                                                    selected = selectedEditBoyId == b.id,
                                                    onClick = { selectedEditBoyId = b.id },
                                                    label = { Text("@${b.name}") },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                )
                                            }
                                        }
                                    }
                                    val draft = boyStatusDrafts[currentEditBoy.id].orEmpty()
                                    OutlinedTextField(
                                        value = draft,
                                        onValueChange = { txt ->
                                            boyStatusDrafts = boyStatusDrafts.toMutableMap().apply {
                                                put(currentEditBoy.id, txt.take(120))
                                            }
                                        },
                                        label = { Text("Estado de @${currentEditBoy.name}") },
                                        placeholder = { Text("En una relación con @${user.username}") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("boy_relationship_custom_input")
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                val current = boyStatusDrafts[currentEditBoy.id].orEmpty()
                                                val next = if (current.isBlank()) "@${user.username}" else "$current @${user.username}"
                                                boyStatusDrafts = boyStatusDrafts.toMutableMap().apply {
                                                    put(currentEditBoy.id, next.take(120))
                                                }
                                            },
                                            label = { Text("+ @${user.username}") },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                        if (draft.isNotBlank()) {
                                            FilterChip(
                                                selected = false,
                                                onClick = {
                                                    boyStatusDrafts = boyStatusDrafts.toMutableMap().apply {
                                                        put(currentEditBoy.id, "")
                                                    }
                                                },
                                                label = { Text("Limpiar") },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Si lo dejas vacío y está en relación contigo, mostrará: \"En una relación con @${user.username}\".",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Cancelar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        Button(
                            onClick = { onSave(mode, compId, customText, boyStatusDrafts) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_relationship_button")
                        ) {
                            Text("Guardar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.Edit,
                        title = "Personalizar Blog y Perfil",
                        accentColor = palette.primary
                    )
                }
                item {
                    RonniepadCollapsibleCard(
                        title = "Identidad y Estado",
                        subtitle = "Nombre, @usuario, pronombres y frase",
                        icon = Icons.Filled.Person,
                        accentColor = palette.primary,
                        initiallyExpanded = false
                    ) {
                        OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Nombre del personaje / perfil") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = username, onValueChange = { username = it.removePrefix("@") }, label = { Text("Usuario en Myworld (@)") }, prefix = { Text("@") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = blogSubtitle, onValueChange = { blogSubtitle = it }, label = { Text("Subtítulo del Blog") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bioStatus, onValueChange = { bioStatus = it }, label = { Text("Estado / Frase principal") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = pronouns, onValueChange = { pronouns = it }, label = { Text("Pronombres") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
                item {
                    RonniepadCollapsibleCard(
                        title = "Detalles del Perfil (Facebook)",
                        subtitle = "Sobre mí, pasatiempos, favoritos y destacado",
                        icon = Icons.Filled.Bookmark,
                        accentColor = palette.secondary,
                        initiallyExpanded = false
                    ) {
                        OutlinedTextField(value = aboutTitle, onValueChange = { aboutTitle = it }, label = { Text("Título Sobre mí") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = aboutMe, onValueChange = { aboutMe = it }, label = { Text("Texto Sobre mí") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = hobbiesTitle, onValueChange = { hobbiesTitle = it }, label = { Text("Título Pasatiempos") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = hobbies, onValueChange = { hobbies = it }, label = { Text("Texto Pasatiempos") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = favoritesTitle, onValueChange = { favoritesTitle = it }, label = { Text("Título Favoritos") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = favorites, onValueChange = { favorites = it }, label = { Text("Texto Favoritos") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = customTitle, onValueChange = { customTitle = it }, label = { Text("Título detalle destacado") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = customBody, onValueChange = { customBody = it }, label = { Text("Texto detalle destacado") }, modifier = Modifier.fillMaxWidth())
                    }
                }
                item {
                    RonniepadCollapsibleCard(
                        title = "Chico Favorito y Título",
                        subtitle = "Acento sentimental e insignia equipada",
                        icon = Icons.Filled.Favorite,
                        accentColor = palette.primary,
                        initiallyExpanded = false
                    ) {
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
                        if (user.unlockedTitles.isNotEmpty()) {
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
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Cancelar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
                            Text("Guardar", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}
