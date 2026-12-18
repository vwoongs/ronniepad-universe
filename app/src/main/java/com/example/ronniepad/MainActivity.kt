package com.example.ronniepad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ronniepad.data.firebase.RonniepadRepository
import com.example.ronniepad.data.local.AdminConfig
import com.example.ronniepad.data.local.GuestPreferences
import com.example.ronniepad.data.local.LocalGuestRepository
import com.example.ronniepad.data.local.ProfilePostsRules
import com.example.ronniepad.data.local.ProfilePostsStore
import com.example.ronniepad.data.local.ProfileTwitterPost
import com.example.ronniepad.data.local.ThemeAppearanceStore
import com.example.ronniepad.monetization.AdMobRewardedManager
import com.example.ronniepad.monetization.PlayBillingManager
import com.example.ronniepad.ui.auth.AuthScreen
import com.example.ronniepad.ui.auth.findActivity
import com.example.ronniepad.ui.auth.onGoogleSignInClicked
import com.example.ronniepad.ui.auth.signOutFromRonniepad
import com.example.ronniepad.ui.components.EnergyStatusDialog
import com.example.ronniepad.ui.components.RonniepadBottomBar
import com.example.ronniepad.ui.components.RonniepadNavigationRail
import com.example.ronniepad.ui.components.RonniepadTab
import com.example.ronniepad.ui.components.RonniepadTopBar
import com.example.ronniepad.ui.screens.HomeRoomScreen
import com.example.ronniepad.ui.screens.MergeScreen
import com.example.ronniepad.ui.screens.MoreScreen
import com.example.ronniepad.ui.screens.MoreToolDestination
import com.example.ronniepad.ui.screens.MyworldScreen
import com.example.ronniepad.ui.screens.ProfileViewerDialog
import com.example.ronniepad.ui.screens.StoriesScreen
import com.example.ronniepad.ui.theme.RonniepadTheme
import com.example.ronniepad.ui.viewmodel.RonniepadUiState
import com.example.ronniepad.ui.viewmodel.RonniepadViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RonniepadRoot()
        }
    }
}

private fun FirebaseAuth.observeCurrentUser() = callbackFlow<FirebaseUser?> {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
private fun RonniepadRoot() {
    val appContext = LocalContext.current.applicationContext
    val guestPrefs = remember(appContext) { GuestPreferences(appContext) }
    val localGuestRepo = remember(appContext) { LocalGuestRepository(appContext) }

    var isGuestMode by remember { mutableStateOf(guestPrefs.isGuestMode) }
    val currentUser by remember { Firebase.auth.observeCurrentUser() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val activeUser = currentUser
    when {
        activeUser != null -> {
            key(activeUser.uid) {
                RonniepadAuthenticatedShell(
                    uid = activeUser.uid,
                    displayName = activeUser.displayName,
                    activeUserEmail = activeUser.email,
                    isGuestMode = false,
                    localGuestRepo = localGuestRepo,
                    guestPrefs = guestPrefs,
                    onGuestModeChanged = { guest ->
                        guestPrefs.isGuestMode = guest
                        isGuestMode = guest
                    }
                )
            }
        }
        isGuestMode -> {
            key(LocalGuestRepository.GUEST_USER_ID) {
                RonniepadAuthenticatedShell(
                    uid = LocalGuestRepository.GUEST_USER_ID,
                    displayName = "Ronnie",
                    activeUserEmail = null,
                    isGuestMode = true,
                    localGuestRepo = localGuestRepo,
                    guestPrefs = guestPrefs,
                    onGuestModeChanged = { guest ->
                        guestPrefs.isGuestMode = guest
                        isGuestMode = guest
                    }
                )
            }
        }
        else -> {
            RonniepadTheme {
                AuthScreen(
                    onAuthSuccess = {
                        guestPrefs.isGuestMode = false
                        isGuestMode = false
                    },
                    onContinueAsGuest = {
                        guestPrefs.isGuestMode = true
                        isGuestMode = true
                    }
                )
            }
        }
    }
}

@Composable
private fun RonniepadAuthenticatedShell(
    uid: String,
    displayName: String?,
    activeUserEmail: String?,
    isGuestMode: Boolean,
    localGuestRepo: LocalGuestRepository,
    guestPrefs: GuestPreferences,
    onGuestModeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val appearanceStore = remember(appContext) { ThemeAppearanceStore(appContext) }
    val appearance by appearanceStore.state.collectAsStateWithLifecycle()
    val profilePostsStore = remember(appContext, uid) { ProfilePostsStore(appContext, uid) }
    val cycleStore = remember(appContext) { com.example.ronniepad.data.local.CycleTrackerStore(appContext) }
    val cycleState by cycleStore.state.collectAsStateWithLifecycle()
    val calendarStore = remember(appContext) { com.example.ronniepad.data.local.CalendarRemindersStore(appContext) }
    val calendarState by calendarStore.state.collectAsStateWithLifecycle()
    val myworldStore = remember(appContext, uid) { com.example.ronniepad.data.local.MyworldStore(appContext, uid) }
    val myworldTweets by myworldStore.tweets.collectAsStateWithLifecycle()
    val customAvatars by myworldStore.customAvatars.collectAsStateWithLifecycle()
    val customBanners by myworldStore.customBanners.collectAsStateWithLifecycle()
    val hiddenGalleryImages by myworldStore.hiddenGalleryImages.collectAsStateWithLifecycle()
    val boyRelationshipStatuses by myworldStore.boyRelationshipStatuses.collectAsStateWithLifecycle()
    val acknowledgedNotificationIds by myworldStore.acknowledgedNotifications.collectAsStateWithLifecycle()
    val isCreatorAdmin = remember(isGuestMode, activeUserEmail) {
        !isGuestMode && AdminConfig.isAdminEmail(activeUserEmail)
    }

    if (!isGuestMode) {
        val cloudSyncManager = remember(appContext, uid, activeUserEmail) {
            com.example.ronniepad.data.firebase.RonniepadCloudSyncManager(
                context = appContext,
                userId = uid,
                userEmail = activeUserEmail
            )
        }
        DisposableEffect(cloudSyncManager) {
            cloudSyncManager.start()
            onDispose { cloudSyncManager.stop() }
        }
        val appearanceRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.appearanceRevision.collectAsStateWithLifecycle()
        val cycleRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.cycleRevision.collectAsStateWithLifecycle()
        val calendarRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.calendarRevision.collectAsStateWithLifecycle()
        val profilePostsRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.profilePostsRevision.collectAsStateWithLifecycle()
        val myworldRev by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.myworldRevision.collectAsStateWithLifecycle()
        LaunchedEffect(appearanceRev) { if (appearanceRev > 0L) appearanceStore.reloadFromDisk() }
        LaunchedEffect(cycleRev) { if (cycleRev > 0L) cycleStore.reloadFromDisk() }
        LaunchedEffect(calendarRev) { if (calendarRev > 0L) calendarStore.reloadFromDisk() }
        LaunchedEffect(profilePostsRev) { if (profilePostsRev > 0L) profilePostsStore.reloadFromDisk() }
        LaunchedEffect(myworldRev) { if (myworldRev > 0L) myworldStore.reloadFromDisk() }
    }

    val globalAdminPosts by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.globalMyworldPosts.collectAsStateWithLifecycle()
    LaunchedEffect(globalAdminPosts) {
        if (globalAdminPosts.isNotEmpty()) {
            myworldStore.mergeGlobalAdminPosts(globalAdminPosts)
        }
    }

    val ronnieMyworldPosts = remember(myworldTweets) {
        myworldTweets
            .filter { it.authorId == "ronnie" && it.replyToTweetId == null }
            .map { tweet ->
            ProfileTwitterPost(
                id = tweet.id,
                body = tweet.body,
                tag = tweet.tag,
                imageFileName = tweet.imageFileNames.firstOrNull() ?: "",
                imageFileNames = tweet.imageFileNames,
                createdAtEpochMs = tweet.createdAtEpochMs,
                liked = tweet.likedByRonnie,
                likesCount = tweet.likesCount,
                reposted = false,
                repostsCount = (tweet.likesCount / 4).coerceAtLeast(0),
                bookmarked = tweet.bookmarkedByRonnie,
                isPinned = tweet.isPinned
            )
        }
    }

    val viewModel: RonniepadViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                if (isGuestMode) {
                    RonniepadViewModel(
                        repository = localGuestRepo,
                        currentUserId = LocalGuestRepository.GUEST_USER_ID,
                        initialDisplayName = displayName
                    )
                } else {
                    RonniepadViewModel(
                        repository = RonniepadRepository(
                            db = RonniepadRepository.createConfiguredFirestore(appContext)
                        ),
                        currentUserId = uid,
                        initialDisplayName = displayName,
                        guestSnapshotToMigrate = localGuestRepo.exportSnapshot(),
                        onGuestMigratedToCloud = {
                            scope.launch {
                                localGuestRepo.clearLocalGuestData()
                            }
                        }
                    )
                }
            }
        }
    )

    val adManager = remember(appContext) { AdMobRewardedManager(appContext) }
    val billingManager = remember(appContext, viewModel) {
        PlayBillingManager(appContext) { productId, purchaseToken ->
            viewModel.creditVerifiedIapPurchase(productId, purchaseToken)
        }
    }

    DisposableEffect(adManager, billingManager) {
        adManager.initializeAndPreload()
        billingManager.startConnection()
        onDispose {
            billingManager.endConnection()
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val selectedCellId by viewModel.selectedBoardCellId.collectAsStateWithLifecycle()
    val multiplier by viewModel.multiplier.collectAsStateWithLifecycle()
    val priorityChainByGen by viewModel.priorityChainByGen.collectAsStateWithLifecycle()
    val sortOrder by viewModel.boardSortOrder.collectAsStateWithLifecycle()
    val orderCelebration by viewModel.orderCelebration.collectAsStateWithLifecycle()
    val trueRouteCelebration by viewModel.trueRouteCelebration.collectAsStateWithLifecycle()
    val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
    val adLoadState by adManager.adState.collectAsStateWithLifecycle()
    val billingState by billingManager.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }
    LaunchedEffect(billingState.statusMessage) {
        val msg = billingState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            billingManager.clearMessage()
        }
    }

    var currentTab by remember { mutableStateOf(RonniepadTab.HOME) }
    var pendingStoryMapCompanionId by remember { mutableStateOf<String?>(null) }
    var moreInitialDest by remember { mutableStateOf(MoreToolDestination.HUB) }
    var moreInitialGiftTab by remember { mutableIntStateOf(0) }
    var showCloudInviteBanner by remember { mutableStateOf(!guestPrefs.cloudBannerDismissed) }
    var showProfileViewer by remember { mutableStateOf(false) }
    var showEnergyDialog by remember { mutableStateOf(false) }
    var isFullScreenPomodoro by remember { mutableStateOf(false) }

    LaunchedEffect(currentTab) {
        if (currentTab != RonniepadTab.MORE) {
            isFullScreenPomodoro = false
        }
    }

    val connectGoogleAccount: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                onGuestModeChanged(false)
            },
            onAuthError = { msg ->
                viewModel.showToast(msg)
            },
            scope = scope
        )
    }

    if (currentTab != RonniepadTab.HOME && !isFullScreenPomodoro) {
        BackHandler {
            currentTab = RonniepadTab.HOME
        }
    }

    val readyState = uiState as? RonniepadUiState.Ready
    val readyUser = readyState?.user
    val readyCompanions = readyState?.companions ?: emptyMap()
    RonniepadTheme(
        themeId = readyUser?.profileThemeId ?: "coquette_pink",
        themeShadeMode = readyUser?.themeShadeMode ?: "medium",
        themeAccentId = readyUser?.themeAccentId ?: "pink",
        largeTextEnabled = readyUser?.largeTextEnabled ?: false,
        highContrastEnabled = readyUser?.highContrastEnabled ?: false,
        appearance = appearance,
        companionsProgress = readyCompanions
    ) {
        when (val state = uiState) {
            RonniepadUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Preparando tu habitación en Ronniepad ♡",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            is RonniepadUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = {
                            if (isGuestMode) {
                                onGuestModeChanged(false)
                            } else {
                                signOutFromRonniepad(credentialManager, scope)
                            }
                        }) {
                            Text("Cambiar cuenta")
                        }
                    }
                }
            }
            is RonniepadUiState.Ready -> {
                val effectiveEnergy = viewModel.effectiveEnergy(state.user, nowEpochMs)
                val secsNext = viewModel.secondsToNextEnergy(state.user, nowEpochMs)
                val hideSystemBarsForPomodoro = isFullScreenPomodoro && currentTab == RonniepadTab.MORE

                val launchRewardedAd = {
                    val activity = context.findActivity()
                    if (activity != null) {
                        adManager.showRewardedAd(
                            activity = activity,
                            onRewardEarned = { viewModel.grantRewardedAdEnergy() },
                            onUnavailable = { reason -> viewModel.showToast(reason) }
                        )
                    } else {
                        viewModel.showToast("No se pudo abrir el anuncio en esta pantalla.")
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            if (!hideSystemBarsForPomodoro) {
                                RonniepadTopBar(
                                    user = state.user,
                                    companionsProgress = state.companions,
                                    effectiveEnergy = effectiveEnergy,
                                    secondsToNextEnergy = secsNext,
                                    hasPendingSync = state.hasPendingSync,
                                    isGuestMode = isGuestMode,
                                    onProfileClick = { showProfileViewer = true },
                                    onEnergyClick = { showEnergyDialog = true },
                                    onWatchEnergyAd = launchRewardedAd,
                                    onSelectPreferredCurrency = viewModel::setPreferredCurrency,
                                    onOpenShop = {
                                        moreInitialDest = MoreToolDestination.SHOP
                                        currentTab = RonniepadTab.MORE
                                    },
                                    onSettingsClick = {
                                        moreInitialDest = MoreToolDestination.SETTINGS
                                        currentTab = RonniepadTab.MORE
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            if (!useRail && !hideSystemBarsForPomodoro) {
                                RonniepadBottomBar(
                                    currentRoute = currentTab.route,
                                    onSelectTab = { tab ->
                                        if (tab == RonniepadTab.MORE) {
                                            moreInitialDest = MoreToolDestination.HUB
                                        }
                                        currentTab = tab
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (hideSystemBarsForPomodoro) Modifier else Modifier.padding(innerPadding))
                        ) {
                            if (useRail && !hideSystemBarsForPomodoro) {
                                RonniepadNavigationRail(
                                    currentRoute = currentTab.route,
                                    onSelectTab = { tab ->
                                        if (tab == RonniepadTab.MORE) {
                                            moreInitialDest = MoreToolDestination.HUB
                                        }
                                        currentTab = tab
                                    }
                                )
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                when (currentTab) {
                                    RonniepadTab.HOME -> HomeRoomScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        boardCells = state.boardCells,
                                        roomName = appearance.roomName,
                                        cycleState = cycleState,
                                        onUpdateRoomName = { newName ->
                                            val clean = newName.trim().take(24).ifBlank { "A cozy place" }
                                            appearanceStore.update { it.copy(roomName = clean) }
                                        },
                                        isGuestMode = isGuestMode,
                                        showCloudInviteBanner = showCloudInviteBanner,
                                        onConnectGoogleAccount = connectGoogleAccount,
                                        onDismissCloudInvite = {
                                            guestPrefs.cloudBannerDismissed = true
                                            showCloudInviteBanner = false
                                        },
                                        onToggleRonnie = viewModel::toggleRonnieVisibility,
                                        onToggleCompanion = viewModel::toggleCompanionVisibility,
                                        onSelectRonnieSkin = viewModel::selectRonnieSkin,
                                        onSelectCompanion = viewModel::selectActiveCompanion,
                                        onEquipCompanionOutfit = viewModel::equipCompanionOutfit,
                                        onEquipOutfit = viewModel::equipOutfitBundle,
                                        onEquipGarment = viewModel::equipIndividualGarment,
                                        onEquipFurniture = viewModel::equipFurniture,
                                        onPlaceSticker = viewModel::placeStickerInRoom,
                                        onMoveSticker = viewModel::movePlacedSticker,
                                        onRemoveSticker = viewModel::removePlacedSticker,
                                        onInteract = viewModel::interactWithCompanion,
                                        onGiftItem = viewModel::giftBoardItemToCompanion
                                    )
                                    RonniepadTab.MERGE -> MergeScreen(
                                        user = state.user,
                                        effectiveEnergy = effectiveEnergy,
                                        secondsToNextEnergy = secsNext,
                                        nowEpochMs = nowEpochMs,
                                        boardCells = state.boardCells,
                                        orders = state.orders,
                                        selectedCellId = selectedCellId,
                                        multiplier = multiplier,
                                        priorityChainByGen = priorityChainByGen,
                                        sortOrder = sortOrder,
                                        storageCapacity = viewModel.storageCapacityForLevel(state.user.playerLevel),
                                        storageSlotIndex = viewModel::storageSlotIndex,
                                        celebration = orderCelebration,
                                        canFulfill = { order -> viewModel.canFulfillOrder(order, state.boardCells, nowEpochMs) },
                                        onCellTap = viewModel::onCellTapped,
                                        onCellDrag = { sr, sc, tr, tc ->
                                            viewModel.onBoardItemDragged(sr, sc, tr, tc, appearance.mergeBoardSimplified)
                                        },
                                        onMoveSelectedToStorage = viewModel::moveSelectedToFirstFreeStorage,
                                        onGenerate = { genId -> viewModel.generateFrom(genId, appearance.mergeBoardSimplified) },
                                        onMultiplierChange = viewModel::setMultiplier,
                                        onSetPriorityChain = viewModel::setPriorityChain,
                                        onOrganize = { viewModel.organizeBoard(appearance.mergeBoardSimplified) },
                                        onSellSelected = viewModel::sellSelectedItem,
                                        onDeliverOrder = viewModel::deliverOrder,
                                        onRejectOrder = viewModel::rejectOrder,
                                        onDismissCelebration = viewModel::dismissOrderCelebration,
                                        onWatchEnergyAd = launchRewardedAd,
                                        isSimplifiedBoard = appearance.mergeBoardSimplified,
                                        simplifiedBoardAlertMessage = viewModel.simplifiedBoardOverflowAlert.collectAsStateWithLifecycle().value,
                                        onToggleSimplifiedBoard = {
                                            viewModel.toggleSimplifiedBoard(appearance.mergeBoardSimplified) { next ->
                                                appearanceStore.update { it.copy(mergeBoardSimplified = next) }
                                            }
                                        },
                                        onDismissSimplifiedBoardAlert = viewModel::dismissSimplifiedBoardAlert,
                                        onUpdateAppearance = { transform -> appearanceStore.update(transform) }
                                    )
                                    RonniepadTab.STORIES -> StoriesScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        trueRouteCelebration = trueRouteCelebration,
                                        isCreatorAdmin = isCreatorAdmin,
                                        appearance = appearance,
                                        initialMapCompanionId = pendingStoryMapCompanionId,
                                        onConsumeInitialMapCompanion = { pendingStoryMapCompanionId = null },
                                        onUpdateAppearance = { transform -> appearanceStore.update(transform) },
                                        onUnlockBranch = viewModel::unlockStoryBranch,
                                        onRecordChoice = viewModel::recordStoryChoice,
                                        onCompleteEpisode = viewModel::completeStoryEpisode,
                                        onDismissTrueRouteCelebration = viewModel::dismissTrueRouteCelebration,
                                        onSelectCompanionForRoom = { compId ->
                                            viewModel.selectActiveCompanion(compId)
                                            currentTab = RonniepadTab.HOME
                                        }
                                    )
                                    RonniepadTab.PROFILE -> MyworldScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        tweets = myworldTweets,
                                        profilePosts = ronnieMyworldPosts,
                                        customAvatars = customAvatars,
                                        customBanners = customBanners,
                                        hiddenGalleryImages = hiddenGalleryImages,
                                        boyCustomStatuses = boyRelationshipStatuses,
                                        orders = state.orders,
                                        calendarState = calendarState,
                                        cycleState = cycleState,
                                        acknowledgedNotificationIds = acknowledgedNotificationIds,
                                        onToggleNotificationAck = { key ->
                                            val checked = myworldStore.toggleNotificationAcknowledged(key)
                                            if (checked) {
                                                viewModel.showToast("Marcado como listo ♡")
                                            }
                                        },
                                        onOpenStoryRoute = { compId ->
                                            pendingStoryMapCompanionId = compId
                                            currentTab = RonniepadTab.STORIES
                                        },
                                        onToggleHideGalleryItem = myworldStore::toggleGalleryImageHidden,
                                        onSetAllGalleryHidden = myworldStore::setAllGalleryImagesHidden,
                                        isCreatorAdmin = isCreatorAdmin,
                                        onPublishPost = { body, tag, images, isPrivate, visibleBoyIds ->
                                            val eligibleBoys = state.companions.filter { (_, prog) -> prog.affinityLevel > 2 }.keys.toList()
                                            myworldStore.publishRonniePost(
                                                body = body,
                                                tag = tag,
                                                images = images,
                                                eligibleBoyIds = eligibleBoys,
                                                playerLevel = state.user.playerLevel,
                                                isPrivate = isPrivate,
                                                visibleBoyIds = visibleBoyIds
                                            )
                                            viewModel.showToast(if (isPrivate) "Post privado guardado ♡" else "Post publicado en Myworld ♡")
                                        },
                                        onUpdatePost = { tweetId, body, tag, images ->
                                            myworldStore.updateRonniePost(tweetId, body, tag, images)
                                            viewModel.showToast("Post actualizado ♡")
                                        },
                                        onAdminPublish = { authorId, authorType, body, tag, images, replyOptions, replyAffinities, scriptedReplies ->
                                            myworldStore.adminPublishPost(authorId, authorType, body, tag, images, replyOptions, replyAffinities, scriptedReplies)
                                            viewModel.showToast("Publicación oficial enviada a todos ✨")
                                        },
                                        onReplyToBoy = { tweetId, replyText, boyName, boyId, affinityGain, chosenOptionIndex ->
                                            val triggered = myworldStore.replyToBoyTweet(tweetId, replyText, boyName, chosenOptionIndex)
                                            viewModel.addCompanionAffinity(boyId, affinityGain)
                                            val extra = if (triggered.isNotEmpty()) {
                                                " · También respondió ${triggered.joinToString { "@$it" }} 💬"
                                            } else ""
                                            viewModel.showToast("Respuesta enviada a $boyName (+$affinityGain Afinidad) ♡$extra")
                                        },
                                        onEvaluateTimeTriggers = {
                                            val spawnedCount = myworldStore.evaluateTimeTriggeredReplies()
                                            if (spawnedCount > 0) {
                                                viewModel.showToast("¡Hay $spawnedCount nueva(s) respuesta(s) en Myworld! 💬")
                                            }
                                        },
                                        onToggleLike = myworldStore::toggleLike,
                                        onToggleBookmark = myworldStore::toggleBookmark,
                                        onTogglePin = myworldStore::togglePin,
                                        onDeleteTweet = myworldStore::deleteTweet,
                                        onSetBoyAvatar = myworldStore::setBoyCustomAvatar,
                                        onSetBoyBanner = { compId, bannerVal ->
                                            myworldStore.setBoyCustomBanner(compId, bannerVal)
                                            viewModel.showToast(
                                                if (bannerVal.isBlank()) "Banner restaurado al predeterminado"
                                                else "Banner recomendado guardado ♡"
                                            )
                                        },
                                        onSelectTheme = viewModel::selectProfileTheme,
                                        onSelectBoyThemeAccent = viewModel::selectThemeAccent,
                                        onSelectRonnieSkin = viewModel::selectRonnieSkin,
                                        onUpdateProfileMedia = viewModel::updateProfileMedia,
                                        onUpdateRelationship = viewModel::updateRelationshipStatus,
                                        onSetBoyRelationshipStatus = myworldStore::setBoyRelationshipStatus,
                                        onUpdateUsername = viewModel::updateUsername,
                                        onUpdateDisplayName = viewModel::updateDisplayName,
                                        onShowMessage = viewModel::showToast,
                                        onUpdateProfile = viewModel::updateProfile
                                    )
                                    RonniepadTab.MORE -> MoreScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        hasPendingSync = state.hasPendingSync,
                                        isGuestMode = isGuestMode,
                                        isCreatorAdmin = isCreatorAdmin,
                                        notes = state.notes,
                                        nowEpochMs = nowEpochMs,
                                        initialDestination = moreInitialDest,
                                        initialGiftTab = moreInitialGiftTab,
                                        billingState = billingState,
                                        adLoadState = adLoadState,
                                        cycleStore = cycleStore,
                                        appearance = appearance,
                                        onUpdateAppearance = { transform -> appearanceStore.update(transform) },
                                        onDestinationHandled = {
                                            moreInitialDest = MoreToolDestination.HUB
                                        },
                                        onFullScreenModeChanged = { full ->
                                            isFullScreenPomodoro = full
                                        },
                                        onBuyIapPack = { productId ->
                                            val activity = context.findActivity()
                                            if (activity != null) {
                                                billingManager.launchPurchase(activity, productId)
                                            } else {
                                                viewModel.showToast("No se pudo iniciar Google Play Billing.")
                                            }
                                        },
                                        onBuyCoinItem = viewModel::buyCoinShopItem,
                                        onClaimDailyGift = viewModel::claimDailyGift,
                                        onWatchRewardedAd = launchRewardedAd,
                                        onRedeemCode = viewModel::redeemPromoCode,
                                        onSelectPomodoroMode = viewModel::setPomodoroMode,
                                        onStartOrStopPomodoro = viewModel::startOrStopPomodoro,
                                        onAddNote = viewModel::addNote,
                                        onTogglePinNote = viewModel::togglePinNote,
                                        onDeleteNote = viewModel::deleteNote,
                                        onUpdateSettings = viewModel::updateSettings,
                                        onConnectGoogleAccount = connectGoogleAccount,
                                        onSignOut = {
                                            if (isGuestMode) {
                                                onGuestModeChanged(false)
                                            } else {
                                                signOutFromRonniepad(credentialManager, scope)
                                            }
                                        },
                                        onShowMessage = viewModel::showToast
                                    )
                                }
                            }
                        }
                    }

                    if (showProfileViewer) {
                        ProfileViewerDialog(
                            user = state.user,
                            companionsProgress = state.companions,
                            posts = ronnieMyworldPosts,
                            hiddenGalleryImages = hiddenGalleryImages,
                            boyCustomStatuses = boyRelationshipStatuses,
                            onToggleHideGalleryItem = myworldStore::toggleGalleryImageHidden,
                            onToggleLike = myworldStore::toggleLike,
                            onToggleRepost = { id -> myworldStore.toggleLike(id) },
                            onToggleBookmark = myworldStore::toggleBookmark,
                            onDismiss = { showProfileViewer = false }
                        )
                    }

                    if (showEnergyDialog) {
                        EnergyStatusDialog(
                            user = state.user,
                            effectiveEnergy = effectiveEnergy,
                            secondsToNextEnergy = secsNext,
                            onWatchAd = launchRewardedAd,
                            onDismiss = { showEnergyDialog = false }
                        )
                    }
                }
            }
        }
    }
}
