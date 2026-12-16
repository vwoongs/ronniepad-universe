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
import com.example.ronniepad.data.local.GuestPreferences
import com.example.ronniepad.data.local.LocalGuestRepository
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
import com.example.ronniepad.ui.screens.ProfileScreen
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
    isGuestMode: Boolean,
    localGuestRepo: LocalGuestRepository,
    guestPrefs: GuestPreferences,
    onGuestModeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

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

    val readyUser = (uiState as? RonniepadUiState.Ready)?.user
    RonniepadTheme(
        themeId = readyUser?.profileThemeId ?: "coquette_pink",
        themeShadeMode = readyUser?.themeShadeMode ?: "light",
        themeAccentId = readyUser?.themeAccentId ?: "pink",
        largeTextEnabled = readyUser?.largeTextEnabled ?: false,
        highContrastEnabled = readyUser?.highContrastEnabled ?: false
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
                                        onMoveSelectedToStorage = viewModel::moveSelectedToFirstFreeStorage,
                                        onGenerate = viewModel::generateFrom,
                                        onMultiplierChange = viewModel::setMultiplier,
                                        onSetPriorityChain = viewModel::setPriorityChain,
                                        onOrganize = viewModel::organizeBoard,
                                        onSellSelected = viewModel::sellSelectedItem,
                                        onDeliverOrder = viewModel::deliverOrder,
                                        onRejectOrder = viewModel::rejectOrder,
                                        onDismissCelebration = viewModel::dismissOrderCelebration,
                                        onWatchEnergyAd = launchRewardedAd
                                    )
                                    RonniepadTab.STORIES -> StoriesScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        trueRouteCelebration = trueRouteCelebration,
                                        onUnlockBranch = viewModel::unlockStoryBranch,
                                        onRecordChoice = viewModel::recordStoryChoice,
                                        onCompleteEpisode = viewModel::completeStoryEpisode,
                                        onDismissTrueRouteCelebration = viewModel::dismissTrueRouteCelebration,
                                        onSelectCompanionForRoom = { compId ->
                                            viewModel.selectActiveCompanion(compId)
                                            currentTab = RonniepadTab.HOME
                                        }
                                    )
                                    RonniepadTab.PROFILE -> ProfileScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        onSelectTheme = viewModel::selectProfileTheme,
                                        onSelectBoyThemeAccent = viewModel::selectThemeAccent,
                                        onSelectRonnieSkin = viewModel::selectRonnieSkin,
                                        onUpdateProfileMedia = viewModel::updateProfileMedia,
                                        onUpdateRelationship = viewModel::updateRelationshipStatus,
                                        onUpdateProfile = viewModel::updateProfile
                                    )
                                    RonniepadTab.MORE -> MoreScreen(
                                        user = state.user,
                                        companionsProgress = state.companions,
                                        hasPendingSync = state.hasPendingSync,
                                        isGuestMode = isGuestMode,
                                        notes = state.notes,
                                        nowEpochMs = nowEpochMs,
                                        initialDestination = moreInitialDest,
                                        initialGiftTab = moreInitialGiftTab,
                                        billingState = billingState,
                                        adLoadState = adLoadState,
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
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (showProfileViewer) {
                        ProfileViewerDialog(
                            user = state.user,
                            companionsProgress = state.companions,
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
