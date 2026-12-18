package com.example.ronniepad.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.local.CycleTrackerStore
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.monetization.AdLoadState
import com.example.ronniepad.monetization.BillingUiState
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.theme.DanteBlue
import com.example.ronniepad.ui.theme.JasperPurple
import com.example.ronniepad.ui.theme.JtRed
import com.example.ronniepad.ui.theme.JuneGreen
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import java.util.Locale

enum class MoreToolDestination {
    HUB, SHOP, CYCLE, CALENDAR, NOTES, POMODORO, CALCULATOR, FOLLOW, SETTINGS
}

private data class MoreMenuTile(
    val dest: MoreToolDestination,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun MoreScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    hasPendingSync: Boolean,
    isGuestMode: Boolean,
    notes: List<PlayerNoteDoc>,
    nowEpochMs: Long,
    initialDestination: MoreToolDestination,
    initialGiftTab: Int,
    billingState: BillingUiState,
    adLoadState: AdLoadState,
    cycleStore: CycleTrackerStore,
    appearance: ThemeAppearancePrefs = ThemeAppearancePrefs(),
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit = {},
    onDestinationHandled: () -> Unit,
    onFullScreenModeChanged: (Boolean) -> Unit = {},
    onBuyIapPack: (String) -> Unit,
    onBuyCoinItem: (String) -> Unit,
    onClaimDailyGift: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onRedeemCode: (String) -> Unit,
    onSelectPomodoroMode: (String) -> Unit,
    onStartOrStopPomodoro: (String) -> Unit,
    onAddNote: (String, String, (String) -> Unit) -> Unit,
    onTogglePinNote: (PlayerNoteDoc) -> Unit,
    onDeleteNote: (String) -> Unit,
    onUpdateSettings: (Boolean, Boolean, Long, Boolean, Boolean, String, String) -> Unit,
    onConnectGoogleAccount: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val palette = LocalRonniepadPalette.current
    val cycleState by cycleStore.state.collectAsStateWithLifecycle()
    var currentDest by remember(initialDestination) { mutableStateOf(initialDestination) }

    LaunchedEffect(currentDest) {
        onFullScreenModeChanged(currentDest == MoreToolDestination.POMODORO)
    }

    if (currentDest != MoreToolDestination.HUB) {
        BackHandler {
            currentDest = MoreToolDestination.HUB
            onDestinationHandled()
        }
    }

    when (currentDest) {
        MoreToolDestination.SHOP -> ShopSubScreen(
            user = user,
            companionsProgress = companionsProgress,
            billingState = billingState,
            adLoadState = adLoadState,
            initialTab = initialGiftTab,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onBuyIapPack = onBuyIapPack,
            onBuyCoinItem = onBuyCoinItem,
            onClaimDailyGift = onClaimDailyGift,
            onWatchRewardedAd = onWatchRewardedAd,
            onRedeemCode = onRedeemCode
        )
        MoreToolDestination.CYCLE -> CycleTrackerSubScreen(
            user = user,
            cycleStore = cycleStore,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onStatusMessage = onShowMessage
        )
        MoreToolDestination.POMODORO -> PomodoroSubScreen(
            user = user,
            companionsProgress = companionsProgress,
            nowEpochMs = nowEpochMs,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onSelectMode = onSelectPomodoroMode,
            onStartOrStop = onStartOrStopPomodoro
        )
        MoreToolDestination.NOTES -> JournalNotesSubScreen(
            notes = notes,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onAddNote = onAddNote,
            onTogglePin = onTogglePinNote,
            onDeleteNote = onDeleteNote
        )
        MoreToolDestination.CALENDAR -> CalendarRemindersSubScreen(
            user = user,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onStatusMessage = onShowMessage
        )
        MoreToolDestination.CALCULATOR -> CalculatorSubScreen(
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() }
        )
        MoreToolDestination.FOLLOW -> FollowSubScreen(
            user = user,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() }
        )
        MoreToolDestination.SETTINGS -> SettingsSubScreen(
            user = user,
            companionsProgress = companionsProgress,
            hasPendingSync = hasPendingSync,
            isGuestMode = isGuestMode,
            appearance = appearance,
            onUpdateAppearance = onUpdateAppearance,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onUpdateSettings = onUpdateSettings,
            onConnectGoogleAccount = onConnectGoogleAccount,
            onSignOut = onSignOut
        )
        MoreToolDestination.HUB -> {
            val tiles = remember(palette.primary, palette.secondary, cycleState.isModuleEnabled, cycleState.isMedicalModuleEnabled) {
                listOf(
                    MoreMenuTile(MoreToolDestination.SHOP, "Tienda y Regalos", "Boutique, diario, ads y códigos", Icons.Filled.Storefront, palette.primary),
                    MoreMenuTile(
                        MoreToolDestination.CYCLE,
                        "Ciclo y Cuidado",
                        if (cycleState.isModuleEnabled || cycleState.isMedicalModuleEnabled) "Activo • Recordatorios" else "Opcional • Desactivado",
                        Icons.Filled.WaterDrop,
                        Color(0xFFE56B8D)
                    ),
                    MoreMenuTile(MoreToolDestination.CALENDAR, "Calendario y\nRecordatorios", "Google, eventos y avisos", Icons.Filled.CalendarMonth, DanteBlue),
                    MoreMenuTile(MoreToolDestination.NOTES, "Diario y Notas", "Stickers, fotos y texto", Icons.Filled.EditNote, JuneGreen),
                    MoreMenuTile(MoreToolDestination.POMODORO, "Pomodoro", "Estudio, gym y trabajo", Icons.Filled.Timer, JasperPurple),
                    MoreMenuTile(MoreToolDestination.CALCULATOR, "Calculadora", "Cuentas minimalistas", Icons.Filled.Calculate, JtRed),
                    MoreMenuTile(MoreToolDestination.FOLLOW, "Comunidad", "Sobre Ronniepad", Icons.Filled.Favorite, palette.secondary),
                    MoreMenuTile(MoreToolDestination.SETTINGS, "Ajustes", "Tema, audio y nube", Icons.Filled.Settings, MintSuccess)
                )
            }
            RonniepadPatternBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Featured Full-Screen Pomodoro Strip (Centered)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { currentDest = MoreToolDestination.POMODORO }
                        .testTag("more_featured_pomodoro"),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.primary,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "Modo Enfoque Pantalla Completa",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "Estudio, Ejercicio o Trabajo con Ronnie o los chicos",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f).widthIn(max = 700.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tiles, key = { it.dest.name }) { tile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { currentDest = tile.dest }
                                .testTag("more_tile_${tile.dest.name.lowercase()}"),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, tile.accentColor.copy(alpha = 0.34f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = tile.accentColor.copy(alpha = 0.14f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.title,
                                            tint = tile.accentColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = tile.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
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
    }
}

@Composable
private fun CalculatorSubScreen(onBack: () -> Unit) {
    val palette = LocalRonniepadPalette.current
    var display by remember { mutableStateOf("0") }
    var leftVal by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }

    fun pressDigit(d: String) {
        display = if (resetOnNext || display == "0") {
            resetOnNext = false
            if (d == ".") "0." else d
        } else {
            if (d == "." && display.contains('.')) display else display + d
        }
    }

    fun evaluate() {
        val a = leftVal ?: return
        val b = display.toDoubleOrNull() ?: return
        val res = when (pendingOp) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b == 0.0) Double.NaN else a / b
            else -> b
        }
        display = if (res.isNaN()) "Error"
        else if (res % 1.0 == 0.0) res.toLong().toString()
        else String.format(Locale.US, "%.4f", res).trimEnd('0').trimEnd('.')
        leftVal = null
        pendingOp = null
        resetOnNext = true
    }

    fun pressOp(op: String) {
        if (leftVal != null && !resetOnNext) evaluate()
        leftVal = display.toDoubleOrNull()
        pendingOp = op
        resetOnNext = true
    }

    RonniepadPatternBackground {
    Column(modifier = Modifier.fillMaxSize()) {
        MoreHeader("Calculadora ♡", onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.End) {
                    if (pendingOp != null && leftVal != null) {
                        Text(
                            text = "${leftVal?.toString()?.removeSuffix(".0")} $pendingOp",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.primary
                        )
                    }
                    Text(
                        text = display,
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        textAlign = TextAlign.End
                    )
                }
            }
            val rows = listOf(
                listOf("7", "8", "9", "÷"),
                listOf("4", "5", "6", "×"),
                listOf("1", "2", "3", "-"),
                listOf("C", "0", ".", "+")
            )
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+")
                        val isClear = key == "C"
                        val containerColor = when {
                            isClear -> palette.secondary
                            isOp -> palette.primary
                            else -> palette.surfaceVariant
                        }
                        val contentColor = when {
                            isClear || isOp -> calcContrastTextColor(containerColor)
                            else -> palette.textPrimary
                        }
                        Button(
                            onClick = {
                                when (key) {
                                    "C" -> { display = "0"; leftVal = null; pendingOp = null }
                                    "+", "-", "×", "÷" -> pressOp(key)
                                    else -> pressDigit(key)
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = containerColor,
                                contentColor = contentColor
                            ),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            RonniepadActionButton(
                text = "=",
                onClick = { evaluate() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                cornerRadius = 18.dp
            )
        }
    }
    }
}

private fun calcContrastTextColor(background: Color): Color {
    val luma = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    return if (luma > 0.65f) Color(0xFF2B1E2E) else Color.White
}

@Composable
private fun FollowSubScreen(user: UserStateDoc, onBack: () -> Unit) {
    val palette = LocalRonniepadPalette.current
    val skin = CustomizationCatalog.ronnieSkinById(user.ronnieSkinId)
    RonniepadPatternBackground {
    Column(modifier = Modifier.fillMaxSize()) {
        MoreHeader("Comunidad Ronniepad ♡", onBack)
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = skin.portraitRes),
                contentDescription = "Ronniepad",
                modifier = Modifier.size(160.dp).clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop
            )
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ronniepad ♡ — \"A little space for all the things you love.\"",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                    Text(
                        text = "Un refugio visual pastel donde coleccionas momentos con Jasper, Johannes, June, Jiwan, Dante y J.T. ♡",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
    }
}
