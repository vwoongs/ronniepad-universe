package com.example.ronniepad.ui.screens

import android.content.Context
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ProfilePostsRules
import com.example.ronniepad.data.local.ProfileTwitterPost
import com.example.ronniepad.data.local.ScriptedReplyRule
import com.example.ronniepad.data.local.CalendarRemindersState
import com.example.ronniepad.data.local.CycleTrackerState
import com.example.ronniepad.data.local.MyworldTweet
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.model.NpcInfo
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadCollapsibleCard
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.theme.LocalRonniepadBoyColors
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun resolveBoyAvatar(
    context: Context,
    companion: CompanionInfo,
    customAvatarVal: String?
): Pair<ImageBitmap?, Int> {
    if (customAvatarVal.isNullOrBlank()) {
        return null to companion.portraitRes
    }
    return when (customAvatarVal) {
        "preset:portrait" -> null to companion.portraitRes
        "preset:happy" -> null to companion.happyRes
        "preset:study" -> null to (companion.studyRes ?: companion.portraitRes)
        "preset:vn" -> null to companion.vnPortraitRes
        "preset:cg" -> null to (companion.trueCgRes ?: companion.portraitRes)
        else -> {
            val bmp = ProfileMediaStorage.loadLocalBitmap(context, customAvatarVal)
            if (bmp != null) bmp to 0 else null to companion.portraitRes
        }
    }
}

internal fun resolveBoyBanner(
    context: Context,
    companion: CompanionInfo,
    customBannerVal: String?
): Pair<ImageBitmap?, Int> {
    val defaultRes = companion.bannerRes ?: R.drawable.img_jasper_banner
    if (customBannerVal.isNullOrBlank() || customBannerVal == "preset:default") {
        return null to defaultRes
    }
    if (customBannerVal.startsWith("cg:")) {
        val key = customBannerVal.removePrefix("cg:")
        val res = when (key) {
            "room" -> R.drawable.img_my_room_scene
            "study" -> companion.studyRes ?: R.drawable.img_pomodoro_desk
            "vn" -> companion.vnPortraitRes
            "beloved" -> companion.trueCgRes ?: R.drawable.img_cg_jasper_beloved
            else -> {
                val boyId = key.removeSuffix("_true_cg")
                CompanionsCatalog.byId(boyId).trueCgRes ?: R.drawable.img_cg_jasper_beloved
            }
        }
        return null to res
    }
    val bmp = ProfileMediaStorage.loadLocalBitmap(context, customBannerVal)
    return if (bmp != null) bmp to 0 else null to defaultRes
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyworldScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    tweets: List<MyworldTweet>,
    profilePosts: List<ProfileTwitterPost>,
    customAvatars: Map<String, String>,
    customBanners: Map<String, String> = emptyMap(),
    hiddenGalleryImages: Set<String> = emptySet(),
    boyCustomStatuses: Map<String, String> = emptyMap(),
    orders: List<LoveOrderDoc> = emptyList(),
    calendarState: CalendarRemindersState = CalendarRemindersState(),
    cycleState: CycleTrackerState = CycleTrackerState(),
    acknowledgedNotificationIds: Set<String> = emptySet(),
    onToggleNotificationAck: (String) -> Unit = {},
    onOpenStoryRoute: (String) -> Unit = {},
    onToggleHideGalleryItem: (String) -> Unit = {},
    onSetAllGalleryHidden: ((List<String>, Boolean) -> Unit)? = null,
    isCreatorAdmin: Boolean,
    onPublishPost: (body: String, tag: String, images: List<String>, isPrivate: Boolean, visibleBoyIds: List<String>) -> Unit,
    onUpdatePost: (tweetId: String, body: String, tag: String, images: List<String>) -> Unit = { _, _, _, _ -> },
    onAdminPublish: (
        authorId: String,
        authorType: String,
        body: String,
        tag: String,
        images: List<String>,
        replyOptions: List<String>,
        replyAffinities: List<Long>,
        scriptedReplies: List<ScriptedReplyRule>
    ) -> Unit,
    onReplyToBoy: (tweetId: String, replyText: String, companionName: String, companionId: String, affinityGain: Long, chosenOptionIndex: Int) -> Unit,
    onEvaluateTimeTriggers: () -> Unit = {},
    onToggleLike: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteTweet: (String) -> Unit,
    onSetBoyAvatar: (companionId: String, avatarValue: String) -> Unit,
    onSetBoyBanner: (companionId: String, bannerValue: String) -> Unit = { _, _ -> },
    onSelectTheme: (String) -> Unit,
    onSelectBoyThemeAccent: (String) -> Unit,
    onSelectRonnieSkin: (String) -> Unit,
    onUpdateProfileMedia: (iconType: String, iconValue: String, bannerType: String, bannerValue: String) -> Unit,
    onUpdateRelationship: (mode: String, companionId: String, customText: String) -> Unit,
    onSetBoyRelationshipStatus: (companionId: String, statusText: String) -> Unit = { _, _ -> },
    onUpdateUsername: (String) -> Unit = {},
    onUpdateDisplayName: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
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
    var tabIndex by remember { mutableIntStateOf(0) } // 0: Para ti, 1: Chicos y NPCs, 2: Guardados, 3: Mi Perfil
    var showComposer by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var viewingAuthorProfile by remember { mutableStateOf<String?>(null) }
    var viewingThreadTweetId by remember { mutableStateOf<String?>(null) }

    // Evaluate time-delayed scripted character/NPC replies on open and every 30s
    LaunchedEffect(Unit) {
        while (true) {
            onEvaluateTimeTriggers()
            delay(30_000L)
        }
    }

    val maxPosts = ProfilePostsRules.maxPostsForLevel(user.playerLevel)
    val canCreateMorePosts = profilePosts.size < maxPosts

    val filteredTweets = remember(tweets, tabIndex) {
        when (tabIndex) {
            1 -> tweets.filter { it.authorType == "boy" || it.authorType == "npc" }
            2 -> tweets.filter { it.bookmarkedByRonnie }
            else -> tweets.filterNot { it.isPrivate && it.authorId != "ronnie" }
        }
    }

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Myworld Top Header Bar (Facebook / Twitter social style)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.surface,
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.primary.copy(alpha = 0.14f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "Logo de Myworld",
                                        tint = palette.primary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "MYWORLD",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isCreatorAdmin) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.primary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { showAdminDialog = true }
                                        .testTag("myworld_admin_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.AdminPanelSettings,
                                            contentDescription = "Admin Studio",
                                            tint = palette.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Admin",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.primary
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (canCreateMorePosts) {
                                        showComposer = true
                                    } else {
                                        onShowMessage("Límite de $maxPosts posts alcanzado. Sube al nivel ${user.playerLevel + 1} para desbloquear +5 posts ♡")
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canCreateMorePosts) palette.primary else palette.border
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("myworld_compose_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (canCreateMorePosts) "Postear" else "${profilePosts.size}/$maxPosts",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Clean Twitter/X-style Navigation Tabs
                    TabRow(
                        selectedTabIndex = tabIndex,
                        containerColor = palette.surface,
                        contentColor = palette.primary,
                        indicator = { tabPositions ->
                            if (tabIndex in tabPositions.indices) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                                    height = 3.dp,
                                    color = palette.primary
                                )
                            }
                        },
                        divider = {
                            HorizontalDivider(color = palette.border.copy(alpha = 0.7f))
                        }
                    ) {
                        Tab(
                            selected = tabIndex == 0,
                            onClick = { tabIndex = 0 },
                            selectedContentColor = palette.textPrimary,
                            unselectedContentColor = palette.textSecondary,
                            text = {
                                Text(
                                    "Para ti",
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (tabIndex == 0) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        )
                        Tab(
                            selected = tabIndex == 1,
                            onClick = { tabIndex = 1 },
                            selectedContentColor = palette.textPrimary,
                            unselectedContentColor = palette.textSecondary,
                            text = {
                                Text(
                                    "Chicos",
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (tabIndex == 1) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        )
                        Tab(
                            selected = tabIndex == 2,
                            onClick = { tabIndex = 2 },
                            selectedContentColor = palette.textPrimary,
                            unselectedContentColor = palette.textSecondary,
                            text = {
                                Text(
                                    "Guardados",
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (tabIndex == 2) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        )
                        Tab(
                            selected = tabIndex == 3,
                            onClick = { tabIndex = 3 },
                            selectedContentColor = palette.textPrimary,
                            unselectedContentColor = palette.textSecondary,
                            text = {
                                Text(
                                    "Perfil",
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (tabIndex == 3) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        )
                    }
                }
            }

            if (tabIndex == 3) {
                // Tab 3 renders Ronnie's Facebook/Twitter profile view directly via ProfileScreen
                ProfileScreen(
                    user = user,
                    companionsProgress = companionsProgress,
                    posts = profilePosts,
                    hiddenGalleryImages = hiddenGalleryImages,
                    boyCustomStatuses = boyCustomStatuses,
                    onToggleHideGalleryItem = onToggleHideGalleryItem,
                    onSetAllGalleryHidden = onSetAllGalleryHidden,
                    onCreatePost = { body, tag, img ->
                        if (!canCreateMorePosts) {
                            onShowMessage("Límite de $maxPosts posts alcanzado. Sube al nivel ${user.playerLevel + 1} para desbloquear +5 posts ♡")
                            false
                        } else {
                            onPublishPost(body, tag, if (img.isNotBlank()) listOf(img) else emptyList(), false, emptyList())
                            true
                        }
                    },
                    onUpdatePost = { postId, body, tag, img ->
                        onUpdatePost(postId, body, tag, if (img.isNotBlank()) listOf(img) else emptyList())
                    },
                    onDeletePost = onDeleteTweet,
                    onTogglePostPin = onTogglePin,
                    onTogglePostLike = onToggleLike,
                    onTogglePostRepost = {},
                    onTogglePostBookmark = onToggleBookmark,
                    onShowMessage = onShowMessage,
                    onSelectTheme = onSelectTheme,
                    onSelectBoyThemeAccent = onSelectBoyThemeAccent,
                    onSelectRonnieSkin = onSelectRonnieSkin,
                    onUpdateProfileMedia = onUpdateProfileMedia,
                    onUpdateRelationship = onUpdateRelationship,
                    onSetBoyRelationshipStatus = onSetBoyRelationshipStatus,
                    onUpdateUsername = onUpdateUsername,
                    onUpdateDisplayName = onUpdateDisplayName,
                    onUpdateProfile = onUpdateProfile
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (tabIndex == 0) {
                        item(key = "inline_composer_strip") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 680.dp)
                                    .clickable {
                                        if (canCreateMorePosts) {
                                            showComposer = true
                                        } else {
                                            onShowMessage("Límite de $maxPosts posts alcanzado. Sube al nivel ${user.playerLevel + 1} para desbloquear +5 posts ♡")
                                        }
                                    }
                                    .testTag("myworld_inline_composer"),
                                color = palette.surface
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        ProfileAvatarImage(user = user, size = 40.dp, borderColor = palette.primary)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = palette.surfaceVariant.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, palette.border),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "¿Qué está pasando hoy?",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.AddPhotoAlternate,
                                            contentDescription = "Publicar con foto",
                                            tint = palette.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    HorizontalDivider(color = palette.border.copy(alpha = 0.75f))
                                }
                            }
                        }
                    }

                    if (filteredTweets.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 680.dp),
                                color = palette.surface
                            ) {
                                Text(
                                    text = "No hay publicaciones en esta sección.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 32.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredTweets, key = { it.id }) { tweet ->
                            val replyCount = remember(tweets, tweet.id) {
                                countThreadDescendants(tweets, tweet.id)
                            }
                            MyworldTweetCard(
                                tweet = tweet,
                                replyCount = replyCount,
                                user = user,
                                companionsProgress = companionsProgress,
                                customAvatars = customAvatars,
                                onOpenThread = { viewingThreadTweetId = tweet.id },
                                onAuthorClick = { authorId -> viewingAuthorProfile = authorId },
                                onToggleLike = { onToggleLike(tweet.id) },
                                onToggleBookmark = { onToggleBookmark(tweet.id) },
                                onTogglePin = { onTogglePin(tweet.id) },
                                onDelete = { onDeleteTweet(tweet.id) },
                                onReply = { text, affinity, optIdx ->
                                    val boyName = CompanionsCatalog.byId(tweet.authorId).name
                                    onReplyToBoy(tweet.id, text, boyName, tweet.authorId, affinity, optIdx)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        MyworldPostComposerDialog(
            user = user,
            companionsProgress = companionsProgress,
            currentPostsCount = profilePosts.size,
            maxPosts = maxPosts,
            onDismiss = { showComposer = false },
            onPublish = { body, tag, images, isPrivate, visibleBoyIds ->
                onPublishPost(body, tag, images, isPrivate, visibleBoyIds)
                showComposer = false
            }
        )
    }

    if (showAdminDialog && isCreatorAdmin) {
        MyworldAdminStudioDialog(
            onDismiss = { showAdminDialog = false },
            onPublish = { authorId, authorType, body, tag, images, replyOptions, replyAffinities, scriptedReplies ->
                onAdminPublish(authorId, authorType, body, tag, images, replyOptions, replyAffinities, scriptedReplies)
                showAdminDialog = false
            }
        )
    }

    val threadAnchorId = viewingThreadTweetId
    if (threadAnchorId != null) {
        val threadData = remember(tweets, threadAnchorId) {
            computeMyworldThread(tweets, threadAnchorId)
        }
        if (threadData != null) {
            MyworldThreadDialog(
                thread = threadData,
                user = user,
                companionsProgress = companionsProgress,
                customAvatars = customAvatars,
                onAuthorClick = { authorId ->
                    viewingThreadTweetId = null
                    viewingAuthorProfile = authorId
                },
                onToggleLike = onToggleLike,
                onToggleBookmark = onToggleBookmark,
                onReply = onReplyToBoy,
                onDismiss = { viewingThreadTweetId = null }
            )
        } else {
            viewingThreadTweetId = null
        }
    }

    val authorToView = viewingAuthorProfile
    if (authorToView != null) {
        AuthorProfileModalDialog(
            authorId = authorToView,
            user = user,
            companionsProgress = companionsProgress,
            customAvatars = customAvatars,
            customBanners = customBanners,
            boyCustomStatuses = boyCustomStatuses,
            orders = orders,
            tweets = tweets,
            calendarState = calendarState,
            cycleState = cycleState,
            acknowledgedNotificationIds = acknowledgedNotificationIds,
            onToggleNotificationAck = onToggleNotificationAck,
            onOpenStoryRoute = { compId ->
                viewingAuthorProfile = null
                onOpenStoryRoute(compId)
            },
            onSetBoyAvatar = onSetBoyAvatar,
            onSetBoyBanner = onSetBoyBanner,
            onSwitchAuthorProfile = { nextAuthorId -> viewingAuthorProfile = nextAuthorId },
            onOpenMyProfile = {
                viewingAuthorProfile = null
                tabIndex = 3
            },
            onDismiss = { viewingAuthorProfile = null }
        )
    }
}

private data class AuthorDisplay(
    val name: String,
    val subtitle: String,
    val resId: Int,
    val accentColor: Color
)

@Composable
private fun MyworldTweetCard(
    tweet: MyworldTweet,
    replyCount: Int = 0,
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    customAvatars: Map<String, String>,
    onOpenThread: () -> Unit = {},
    onAuthorClick: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onReply: (String, Long, Int) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    var showCustomReplyField by remember { mutableStateOf(false) }
    var customReplyInput by remember { mutableStateOf("") }

    val boyColors = LocalRonniepadBoyColors.current
    val comp = remember(tweet.authorId) {
        CompanionsCatalog.companions.firstOrNull { it.id == tweet.authorId }
    }
    val compColor = comp?.effectiveColor()
    val npcColor = remember(tweet.authorId, tweet.authorType) {
        if (tweet.authorType == "npc") CompanionsCatalog.npcById(tweet.authorId)?.effectiveColor() else null
    }

    val authorInfo = remember(tweet.authorId, tweet.authorType, user, comp, compColor, npcColor, palette.primary, palette.secondary) {
        when (tweet.authorType) {
            "boy" -> {
                val c = comp ?: CompanionsCatalog.byId(tweet.authorId)
                AuthorDisplay(c.name, c.archetype, c.portraitRes, compColor ?: c.signatureColor)
            }
            "npc" -> {
                val n = CompanionsCatalog.npcById(tweet.authorId)
                AuthorDisplay(n?.name ?: "Vecino", n?.role ?: "NPC", n?.avatarRes ?: R.drawable.img_npc_mika, npcColor ?: palette.primary)
            }
            "news" -> AuthorDisplay("CozyNews", "Noticias del Barrio", R.drawable.img_gift_box, palette.secondary)
            else -> AuthorDisplay(user.displayName, "@${user.username}", 0, palette.primary)
        }
    }

    val customAvatar = customAvatars[tweet.authorId]
    val (resolvedBmp, resolvedRes) = remember(customAvatar, comp) {
        if (comp != null) {
            resolveBoyAvatar(context, comp, customAvatar)
        } else {
            val bmp = if (!customAvatar.isNullOrBlank()) ProfileMediaStorage.loadLocalBitmap(context, customAvatar) else null
            bmp to (if (bmp == null) authorInfo.resId else 0)
        }
    }

    val affinityLevel = companionsProgress[tweet.authorId]?.affinityLevel ?: 1L
    val canCustomReply = affinityLevel >= 5L
    val timeLabel = formatRelativeTime(tweet.createdAtEpochMs)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .clickable(onClick = onOpenThread)
            .testTag("myworld_tweet_${tweet.id}"),
        color = if (tweet.isPinned) palette.primary.copy(alpha = 0.045f) else palette.surface
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            if (tweet.isPinned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Anunciado / Fijado",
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
                // Author Avatar (clickable to view profile modal!)
                Surface(
                    shape = CircleShape,
                    color = authorInfo.accentColor.copy(alpha = 0.2f),
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable { onAuthorClick(tweet.authorId) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (tweet.authorType == "ronnie") {
                            ProfileAvatarImage(user = user, size = 42.dp, borderColor = palette.primary)
                        } else if (resolvedBmp != null) {
                            Image(bitmap = resolvedBmp, contentDescription = authorInfo.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else if (resolvedRes > 0) {
                            Image(painter = painterResource(id = resolvedRes), contentDescription = authorInfo.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = authorInfo.accentColor)
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            val authorHandle = if (tweet.authorType == "ronnie") "@${user.username}" else "@${tweet.authorId}"
                            Text(
                                text = authorInfo.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onAuthorClick(tweet.authorId) }
                            )
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = authorInfo.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$authorHandle · $timeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (tweet.authorId == "ronnie") {
                            Box {
                                IconButton(onClick = { showMenu = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text(if (tweet.isPinned) "Desfijar" else "Fijar") },
                                        leadingIcon = { Icon(if (tweet.isPinned) Icons.Outlined.PushPin else Icons.Filled.PushPin, contentDescription = null) },
                                        onClick = { showMenu = false; onTogglePin() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                        onClick = { showMenu = false; onDelete() }
                                    )
                                }
                            }
                        }
                    }

                    if (tweet.replyToTweetId != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.primary.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenThread)
                        ) {
                            Text(
                                text = "↩ Respuesta en hilo · Toca para ver conversación",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (tweet.tag.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = authorInfo.accentColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "#${tweet.tag}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = authorInfo.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (tweet.body.isNotBlank()) {
                        val formattedBody = remember(tweet.body, user.username, palette.primary, palette.secondary, boyColors) {
                            buildMyworldMentionAnnotatedString(
                                rawBody = tweet.body,
                                user = user,
                                playerAccent = palette.primary,
                                otherAccent = palette.secondary,
                                boyColors = boyColors,
                                onMentionClick = onAuthorClick
                            )
                        }
                        Text(
                            text = formattedBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }

                    // Image Grid (Facebook-style 1, 2, or 4 images collage)
                    if (tweet.imageFileNames.isNotEmpty()) {
                        TweetImageCollage(imageFileNames = tweet.imageFileNames)
                    }

                    // Boy preset reply options (if tweet has options and user hasn't replied yet)
                    if (tweet.authorType == "boy" && !tweet.hasReplied && tweet.replyOptions.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Responder a ${authorInfo.name}:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            tweet.replyOptions.forEachIndexed { idx, opt ->
                                val gain = tweet.replyAffinities.getOrNull(idx) ?: 15L
                                OutlinedButton(
                                    onClick = { onReply(opt, gain, idx) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(opt, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Custom reply option for affinity > 5
                    if (tweet.authorType == "boy" && !tweet.hasReplied && canCustomReply) {
                        if (!showCustomReplyField) {
                            TextButton(
                                onClick = { showCustomReplyField = true },
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) {
                                Text("✍️ Escribir respuesta personalizada (Af. Nv.$affinityLevel)", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedTextField(
                                    value = customReplyInput,
                                    onValueChange = { customReplyInput = it.take(200) },
                                    placeholder = { Text("Escribe tu respuesta...") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { showCustomReplyField = false }, modifier = Modifier.weight(1f)) {
                                        Text("Cancelar")
                                    }
                                    Button(
                                        onClick = {
                                            if (customReplyInput.isNotBlank()) {
                                                onReply(customReplyInput.trim(), 25L, -1)
                                                customReplyInput = ""
                                                showCustomReplyField = false
                                            }
                                        },
                                        enabled = customReplyInput.isNotBlank(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Enviar (+25 Af.)")
                                    }
                                }
                            }
                        }
                    }

                    if (tweet.hasReplied) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceVariant
                        ) {
                            Text(
                                text = "✓ Ya respondiste a este tweet ♡",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MintSuccess,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Interactive Likes bar for Ronnie's post: clicking a boy's name opens their profile!
                    if (tweet.authorId == "ronnie" && tweet.likedByBoyIds.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "A ",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            tweet.likedByBoyIds.forEachIndexed { idx, boyId ->
                                val boy = CompanionsCatalog.byId(boyId)
                                Text(
                                    text = boy.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = boy.effectiveColor(),
                                    modifier = Modifier.clickable { onAuthorClick(boyId) }
                                )
                                if (idx < tweet.likedByBoyIds.size - 1) {
                                    Text(
                                        text = ", ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Text(
                                text = if (tweet.likedByBoyIds.size == 1) " le gusta esto ♡" else " les gusta esto ♡",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }

                    // Footer actions row (Thread, Repeat, Like & Bookmark)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenThread)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubbleOutline,
                                contentDescription = "Ver hilo",
                                tint = if (replyCount > 0) palette.primary else palette.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (replyCount > 0) "$replyCount" else "Hilo",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (replyCount > 0) palette.primary else palette.textSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Repeat, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
                            Text("${tweet.likesCount / 4}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleLike)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (tweet.likedByRonnie) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Me gusta",
                                tint = if (tweet.likedByRonnie) palette.primary else palette.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${tweet.likesCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tweet.likedByRonnie) palette.primary else palette.textSecondary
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
                                imageVector = if (tweet.bookmarkedByRonnie) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Guardar favorito",
                                tint = if (tweet.bookmarkedByRonnie) palette.primary else palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            }
            HorizontalDivider(color = palette.border.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun AuthorProfileModalDialog(
    authorId: String,
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    customAvatars: Map<String, String>,
    customBanners: Map<String, String> = emptyMap(),
    boyCustomStatuses: Map<String, String> = emptyMap(),
    orders: List<LoveOrderDoc> = emptyList(),
    tweets: List<MyworldTweet> = emptyList(),
    calendarState: CalendarRemindersState = CalendarRemindersState(),
    cycleState: CycleTrackerState = CycleTrackerState(),
    acknowledgedNotificationIds: Set<String> = emptySet(),
    onToggleNotificationAck: (String) -> Unit = {},
    onOpenStoryRoute: (String) -> Unit = {},
    onSetBoyAvatar: (String, String) -> Unit,
    onSetBoyBanner: (String, String) -> Unit = { _, _ -> },
    onSwitchAuthorProfile: (String) -> Unit = {},
    onOpenMyProfile: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val isRonnie = authorId == "ronnie"
    val comp = CompanionsCatalog.companions.firstOrNull { it.id == authorId }
    val npc = CompanionsCatalog.npcById(authorId)
    val progress = companionsProgress[authorId] ?: CompanionProgressDoc(companionId = authorId)
    val canSuggestAvatar = progress.affinityLevel >= 2L
    val canSuggestBanner = progress.affinityLevel > 7L
    val headerHandle = if (isRonnie) user.username else authorId

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && comp != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "boy_avatar_${comp.id}")
            if (saved != null) {
                onSetBoyAvatar(comp.id, saved)
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && comp != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "boy_banner_${comp.id}")
            if (saved != null) {
                onSetBoyBanner(comp.id, saved)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .wrapContentHeight()
                .testTag("author_profile_modal_$authorId"),
            shape = RoundedCornerShape(26.dp),
            color = palette.background,
            border = BorderStroke(1.5.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Perfil de @$headerHandle",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.textPrimary)
                    }
                }

                if (isRonnie) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.primary)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp)
                            ) {
                                ProfileBannerImage(
                                    user = user,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(122.dp)
                                        .align(Alignment.TopCenter)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = palette.surface,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(96.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        ProfileAvatarImage(user = user, size = 88.dp, borderColor = palette.primary)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.primary
                                )
                                Text(
                                    text = "@${user.username} • Nv.${user.playerLevel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textSecondary
                                )
                                if (user.bioStatus.isNotBlank()) {
                                    Text(
                                        text = user.bioStatus,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Button(
                                    onClick = onOpenMyProfile,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Ir a Mi Perfil", textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                } else if (comp != null) {
                    val customAv = customAvatars[comp.id]
                    val (resolvedBmp, resolvedRes) = remember(customAv, comp) {
                        resolveBoyAvatar(context, comp, customAv)
                    }
                    val customBanner = customBanners[comp.id]
                    val (bannerBmp, bannerResId) = remember(customBanner, comp) {
                        resolveBoyBanner(context, comp, customBanner)
                    }

                    val compAccent = comp.effectiveColor()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, compAccent)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Cover banner predeterminado (o recomendado) + avatar superpuesto
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .align(Alignment.TopCenter)
                                        .background(compAccent.copy(alpha = 0.22f))
                                ) {
                                    if (bannerBmp != null) {
                                        Image(
                                            bitmap = bannerBmp,
                                            contentDescription = "Banner de ${comp.name}",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else if (bannerResId > 0) {
                                        Image(
                                            painter = painterResource(id = bannerResId),
                                            contentDescription = "Banner de ${comp.name}",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = palette.surface,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(96.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Surface(
                                            shape = CircleShape,
                                            color = compAccent.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .size(88.dp)
                                                .border(3.dp, compAccent, CircleShape)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (resolvedBmp != null) {
                                                    Image(bitmap = resolvedBmp, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                                } else if (resolvedRes > 0) {
                                                    Image(painter = painterResource(id = resolvedRes), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                            Text(
                                text = comp.name,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = compAccent
                            )
                            Text(
                                text = comp.archetype,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textSecondary
                            )
                            Text(
                                text = comp.roleSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            // 1. Situación sentimental arriba junto a los detalles del perfil
                            BoyRelationshipStatusBar(
                                companion = comp,
                                progress = progress,
                                user = user,
                                boyCustomStatuses = boyCustomStatuses,
                                onPlayerTagClick = { onSwitchAuthorProfile("ronnie") }
                            )

                            // 2. Detalles del perfil: Afinidad, estado de ruta y acceso rápido al mapa de ruta
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surfaceVariant,
                                border = BorderStroke(1.dp, compAccent.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Afinidad: Nv.${progress.affinityLevel}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (progress.trueRouteCompleted) "Ruta completada ♡" else "Ruta en curso",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = compAccent
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onOpenStoryRoute(comp.id) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_boy_profile_open_route_${comp.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = compAccent,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoStories,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if (progress.completedEpisodes.isNotEmpty()) "Continuar" else "Ver ruta",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // 3. Notificaciones y pendientes debajo de los detalles del perfil
                            val pendingNotifs = remember(comp.id, user.activeCompanionId, orders, tweets, calendarState, cycleState) {
                                buildBoyPendingNotifications(
                                    boyId = comp.id,
                                    isActiveCompanion = user.activeCompanionId == comp.id,
                                    orders = orders,
                                    tweets = tweets,
                                    calendarState = calendarState,
                                    cycleState = cycleState
                                )
                            }
                            if (pendingNotifs.isNotEmpty()) {
                                BoyPendingNotificationsCard(
                                    boyName = comp.name,
                                    accentColor = compAccent,
                                    items = pendingNotifs,
                                    acknowledgedIds = acknowledgedNotificationIds,
                                    onToggleAcknowledge = onToggleNotificationAck
                                )
                            }

                            if (canSuggestAvatar) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Sugerir Foto de Perfil (Af. Nv.${progress.affinityLevel} ≥ 2):",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.primary
                                )

                                // Preset photo options from the game
                                val presetOptions = listOf(
                                    Triple("Original", "preset:portrait", comp.portraitRes),
                                    Triple("Sonrisa", "preset:happy", comp.happyRes),
                                    Triple("Estudio", "preset:study", comp.studyRes ?: comp.portraitRes),
                                    Triple("Retrato VN", "preset:vn", comp.vnPortraitRes),
                                    Triple("Ilustración CG", "preset:cg", comp.trueCgRes ?: comp.portraitRes)
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(presetOptions) { (label, key, resId) ->
                                        val isSelected = customAv == key || (customAv.isNullOrBlank() && key == "preset:portrait")
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSetBoyAvatar(comp.id, key) }
                                                .padding(2.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) compAccent else palette.border),
                                                modifier = Modifier.size(54.dp)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = resId),
                                                    contentDescription = label,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (isSelected) compAccent else palette.textSecondary)
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Subir de galería")
                                    }
                                    if (!customAv.isNullOrBlank()) {
                                        OutlinedButton(
                                            onClick = { onSetBoyAvatar(comp.id, "") },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Restaurar original", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Sube a Afinidad Nv. 2 con ${comp.name} para poder sugerirle una foto de perfil personalizada ♡",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }

                            HorizontalDivider(color = palette.border.copy(alpha = 0.6f))

                            if (canSuggestBanner) {
                                Text(
                                    text = "Recomendar Banner (Af. Nv.${progress.affinityLevel} > 7):",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = compAccent
                                )

                                val bannerPresetOptions = remember(comp.id, user.unlockedCGs) {
                                    buildList {
                                        add(Triple("Original", "preset:default", comp.bannerRes ?: R.drawable.img_jasper_banner))
                                        user.unlockedCGs.distinct().forEach { cgId ->
                                            val cgComp = CompanionsCatalog.byId(cgId.removeSuffix("_true_cg"))
                                            add(
                                                Triple(
                                                    "CG ${cgComp.name}",
                                                    "cg:$cgId",
                                                    cgComp.trueCgRes ?: R.drawable.img_cg_jasper_beloved
                                                )
                                            )
                                        }
                                        if (user.unlockedCGs.none { it == "${comp.id}_true_cg" }) {
                                            add(
                                                Triple(
                                                    "CG Historia",
                                                    "cg:beloved",
                                                    comp.trueCgRes ?: R.drawable.img_cg_jasper_beloved
                                                )
                                            )
                                        }
                                        val studyRes = comp.studyRes
                                        if (studyRes != null) {
                                            add(Triple("Estudio", "cg:study", studyRes))
                                        }
                                        add(Triple("Escena VN", "cg:vn", comp.vnPortraitRes))
                                        add(Triple("Habitación", "cg:room", R.drawable.img_my_room_scene))
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(bannerPresetOptions, key = { it.second }) { (label, key, resId) ->
                                        val isSelected = customBanner == key || (customBanner.isNullOrBlank() && key == "preset:default")
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSetBoyBanner(comp.id, if (key == "preset:default") "" else key) }
                                                .padding(2.dp)
                                                .testTag("btn_boy_banner_opt_$key")
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) compAccent else palette.border),
                                                modifier = Modifier
                                                    .width(86.dp)
                                                    .height(50.dp)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = resId),
                                                    contentDescription = label,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (isSelected) compAccent else palette.textSecondary, maxLines = 1)
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_boy_banner_gallery_${comp.id}"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Banner de galería")
                                    }
                                    if (!customBanner.isNullOrBlank()) {
                                        OutlinedButton(
                                            onClick = { onSetBoyBanner(comp.id, "") },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Original", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Alcanza más de Afinidad Nv. 7 (Nv. 8+) con ${comp.name} para recomendarle un banner de CGs o galería ♡",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        }
                    }
                } else if (npc != null) {
                    val npcAccent = npc.effectiveColor()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, npcAccent)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = npc.bannerRes ?: R.drawable.img_my_room_scene),
                                    contentDescription = "Banner de ${npc.name}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .align(Alignment.TopCenter),
                                    contentScale = ContentScale.Crop
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = palette.surface,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(96.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Surface(
                                            shape = CircleShape,
                                            color = npcAccent.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .size(88.dp)
                                                .border(3.dp, npcAccent, CircleShape)
                                        ) {
                                            Image(painter = painterResource(id = npc.avatarRes), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        }
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(npc.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = npcAccent)
                                Text(npc.role, style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                                Text(npc.bio, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyworldPostComposerDialog(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    currentPostsCount: Int,
    maxPosts: Int,
    onDismiss: () -> Unit,
    onPublish: (body: String, tag: String, images: List<String>, isPrivate: Boolean, visibleBoyIds: List<String>) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var images by remember { mutableStateOf<List<String>>(emptyList()) }
    var isPrivate by remember { mutableStateOf(false) }
    var visibleBoyIds by remember { mutableStateOf<List<String>>(emptyList()) }

    val eligibleBoys = remember(companionsProgress) {
        companionsProgress.filter { (_, p) -> p.affinityLevel > 2 }.keys.toList()
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "myworld_post")
            if (saved != null) {
                if (images.size < 4) {
                    images = images + saved
                }
            }
        }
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
                        icon = Icons.Filled.Edit,
                        title = "Nuevo Post en Myworld",
                        accentColor = palette.primary,
                        subtitle = "Espacio ${currentPostsCount + 1} de $maxPosts (Nv.${user.playerLevel})"
                    )
                }

                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileAvatarImage(user = user, size = 38.dp, borderColor = palette.primary)
                        Column {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "@${user.username}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.primary
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it.take(1000) },
                        label = { Text("¿Qué estás pensando hoy?") },
                        placeholder = { Text("Escribe un post de hasta 1000 caracteres...") },
                        minLines = 4,
                        maxLines = 8,
                        supportingText = { Text("${body.length}/1000 caracteres") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Etiqueta o Hashtag:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Mood ♡", "Gaming", "Estudio", "Diario", "Música", "Cozy").forEach { preset ->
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
                        onValueChange = { tag = it.removePrefix("#").take(30) },
                        label = { Text("Hashtag personalizado") },
                        prefix = { Text("#") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (images.isNotEmpty()) {
                    item {
                        Text("Fotos adjuntas (${images.size}/4):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(images) { imgName ->
                                val bmp = ProfileMediaStorage.loadLocalBitmap(context, imgName)
                                if (bmp != null) {
                                    Box {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(1.dp, palette.border, RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        IconButton(
                                            onClick = { images = images.filterNot { it == imgName } },
                                            modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "Eliminar", tint = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    if (images.size < 4) {
                        OutlinedButton(
                            onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Añadir foto (1, 2 o 4 collages)")
                        }
                    }
                }

                // Privacy and Visibility Controls
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Privacidad y Reacciones:",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = !isPrivate,
                                    onClick = { isPrivate = false },
                                    label = { Text("🌐 Público") }
                                )
                                FilterChip(
                                    selected = isPrivate,
                                    onClick = { isPrivate = true },
                                    label = { Text("🔒 En Privado") }
                                )
                            }
                            if (isPrivate) {
                                Text(
                                    text = "Tu post será privado: no recibirá likes automáticos ni comentarios de los chicos.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            } else if (eligibleBoys.isNotEmpty()) {
                                Text(
                                    text = "Solo visible para @ (chicos con Afinidad > 2):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = visibleBoyIds.isEmpty(),
                                        onClick = { visibleBoyIds = emptyList() },
                                        label = { Text("Todos (${eligibleBoys.size})") }
                                    )
                                    eligibleBoys.forEach { bId ->
                                        val boy = CompanionsCatalog.byId(bId)
                                        val isSelected = visibleBoyIds.contains(bId)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                visibleBoyIds = if (isSelected) visibleBoyIds - bId else visibleBoyIds + bId
                                            },
                                            label = { Text("@${boy.name}") }
                                        )
                                    }
                                }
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
                            onClick = { onPublish(body, tag, images, isPrivate, visibleBoyIds) },
                            enabled = body.isNotBlank() || images.isNotEmpty(),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Publicar")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyworldAdminStudioDialog(
    onDismiss: () -> Unit,
    onPublish: (
        authorId: String,
        authorType: String,
        body: String,
        tag: String,
        images: List<String>,
        replyOptions: List<String>,
        replyAffinities: List<Long>,
        scriptedReplies: List<ScriptedReplyRule>
    ) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var selectedAuthorId by remember { mutableStateOf("jasper") }
    var selectedAuthorType by remember { mutableStateOf("boy") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("CozyNews") }

    var opt1 by remember { mutableStateOf("") }
    var aff1 by remember { mutableStateOf("20") }
    var opt2 by remember { mutableStateOf("") }
    var aff2 by remember { mutableStateOf("15") }
    var opt3 by remember { mutableStateOf("") }
    var aff3 by remember { mutableStateOf("10") }
    var scriptedReplies by remember { mutableStateOf<List<ScriptedReplyRule>>(emptyList()) }

    val authors = remember {
        CompanionsCatalog.companions.map { Triple(it.id, "boy", it.name) } +
            Triple("ronniepad_news", "news", "CozyNews (Noticias)") +
            CompanionsCatalog.npcs.map { Triple(it.id, "npc", "${it.name} (${it.role})") }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(2.dp, palette.primary)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ThemedMiniBannerHeader(
                        icon = Icons.Filled.AdminPanelSettings,
                        title = "Admin Feed Studio",
                        accentColor = palette.primary,
                        subtitle = "Publica tweets e hilos automáticos"
                    )
                }

                item {
                    Text("Selecciona el perfil emisor:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        authors.forEach { (id, type, label) ->
                            val selected = selectedAuthorId == id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedAuthorId = id
                                    selectedAuthorType = type
                                },
                                label = { Text(label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it.take(1000) },
                        label = { Text("Contenido del Tweet oficial") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = tag,
                        onValueChange = { tag = it.removePrefix("#").take(30) },
                        label = { Text("Hashtag (ej. CozyNews)") },
                        prefix = { Text("#") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (selectedAuthorType == "boy") {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Opciones de respuesta (+Afinidad para Ronnie):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it.take(120) }, placeholder = { Text("Respuesta 1") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = aff1, onValueChange = { aff1 = it.filter { c -> c.isDigit() }.take(3) }, placeholder = { Text("+Af") }, modifier = Modifier.width(70.dp), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it.take(120) }, placeholder = { Text("Respuesta 2") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = aff2, onValueChange = { aff2 = it.filter { c -> c.isDigit() }.take(3) }, placeholder = { Text("+Af") }, modifier = Modifier.width(70.dp), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = opt3, onValueChange = { opt3 = it.take(120) }, placeholder = { Text("Respuesta 3") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = aff3, onValueChange = { aff3 = it.filter { c -> c.isDigit() }.take(3) }, placeholder = { Text("+Af") }, modifier = Modifier.width(70.dp), singleLine = true)
                                }
                            }
                        }
                    }
                }

                item {
                    val activeOpts = listOf(opt1.trim(), opt2.trim(), opt3.trim()).filter { it.isNotBlank() }
                    ScriptedRepliesAdminEditor(
                        availableAuthors = authors,
                        hasReplyOptions = if (selectedAuthorType == "boy") activeOpts else emptyList(),
                        rules = scriptedReplies,
                        onRulesChange = { scriptedReplies = it }
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = {
                                if (body.isNotBlank()) {
                                    val rOpts = listOf(opt1.trim(), opt2.trim(), opt3.trim()).filter { it.isNotBlank() }
                                    val rAffs = listOf(aff1.toLongOrNull() ?: 20L, aff2.toLongOrNull() ?: 15L, aff3.toLongOrNull() ?: 10L).take(rOpts.size)
                                    onPublish(selectedAuthorId, selectedAuthorType, body, tag, emptyList(), rOpts, rAffs, scriptedReplies)
                                }
                            },
                            enabled = body.isNotBlank(),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Publicar Oficial")
                        }
                    }
                }
            }
        }
    }
}

private fun buildMyworldMentionAnnotatedString(
    rawBody: String,
    user: UserStateDoc,
    playerAccent: Color,
    otherAccent: Color,
    boyColors: Map<String, Color> = emptyMap(),
    onMentionClick: (String) -> Unit
): AnnotatedString {
    val playerHandle = "@${user.username}"
    val resolved = rawBody
        .replace("{{@player}}", playerHandle)
        .replace(Regex("(?i)@ronnie(?![A-Za-z0-9_.])"), playerHandle)

    val mentionRegex = Regex("@[A-Za-z0-9_.]+")
    return buildAnnotatedString {
        var cursor = 0
        for (match in mentionRegex.findAll(resolved)) {
            val start = match.range.first
            val end = match.range.last + 1
            if (start > cursor) {
                append(resolved.substring(cursor, start))
            }
            val token = match.value
            val handleNoAt = token.removePrefix("@")
            val targetAuthorId = when {
                handleNoAt.equals(user.username, ignoreCase = true) -> "ronnie"
                CompanionsCatalog.companions.any { it.id.equals(handleNoAt, ignoreCase = true) } ->
                    CompanionsCatalog.companions.first { it.id.equals(handleNoAt, ignoreCase = true) }.id
                CompanionsCatalog.npcById(handleNoAt.lowercase()) != null -> handleNoAt.lowercase()
                handleNoAt.equals("ronniepad_news", ignoreCase = true) -> "ronniepad_news"
                else -> null
            }

            if (targetAuthorId != null) {
                val color = when {
                    targetAuthorId == "ronnie" -> playerAccent
                    boyColors.containsKey(targetAuthorId) -> boyColors[targetAuthorId]!!
                    CompanionsCatalog.companions.any { it.id == targetAuthorId } ->
                        CompanionsCatalog.companions.first { it.id == targetAuthorId }.signatureColor
                    CompanionsCatalog.npcById(targetAuthorId) != null ->
                        CompanionsCatalog.npcById(targetAuthorId)!!.effectiveColor()
                    else -> otherAccent
                }
                val link = LinkAnnotation.Clickable(
                    tag = "mention_$targetAuthorId",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = color,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.None
                        )
                    ),
                    linkInteractionListener = { onMentionClick(targetAuthorId) }
                )
                withLink(link) {
                    append(token)
                }
            } else {
                append(token)
            }
            cursor = end
        }
        if (cursor < resolved.length) {
            append(resolved.substring(cursor))
        }
    }
}

private fun formatRelativeTime(createdAtEpochMs: Long): String {
    if (createdAtEpochMs <= 0L) return "Ahora"
    val diffMs = (System.currentTimeMillis() - createdAtEpochMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1L -> "Ahora"
        mins < 60L -> "${mins}m"
        hours < 24L -> "${hours}h"
        days < 7L -> "${days}d"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(createdAtEpochMs))
    }
}
