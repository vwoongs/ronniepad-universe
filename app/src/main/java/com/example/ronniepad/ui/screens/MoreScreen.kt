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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.monetization.AdLoadState
import com.example.ronniepad.monetization.BillingUiState
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.DanteBlue
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.JasperPurple
import com.example.ronniepad.ui.theme.JtRed
import com.example.ronniepad.ui.theme.JuneGreen
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

enum class MoreToolDestination {
    HUB, SHOP, GIFTS, CALENDAR, NOTES, POMODORO, CALCULATOR, FOLLOW, SETTINGS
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
    onDestinationHandled: () -> Unit,
    onFullScreenModeChanged: (Boolean) -> Unit = {},
    onBuyIapPack: (String) -> Unit,
    onBuyCoinItem: (String) -> Unit,
    onClaimDailyGift: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onRedeemCode: (String) -> Unit,
    onSelectPomodoroMode: (String) -> Unit,
    onStartOrStopPomodoro: (String) -> Unit,
    onAddNote: (String, String) -> Unit,
    onTogglePinNote: (PlayerNoteDoc) -> Unit,
    onDeleteNote: (String) -> Unit,
    onUpdateSettings: (Boolean, Boolean, Long, Boolean, Boolean, String, String) -> Unit,
    onConnectGoogleAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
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
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onBuyIapPack = onBuyIapPack,
            onBuyCoinItem = onBuyCoinItem
        )
        MoreToolDestination.GIFTS -> GiftsRewardsSubScreen(
            user = user,
            initialTab = initialGiftTab,
            adLoadState = adLoadState,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onClaimDailyGift = onClaimDailyGift,
            onWatchRewardedAd = onWatchRewardedAd,
            onRedeemCode = onRedeemCode
        )
        MoreToolDestination.POMODORO -> PomodoroSubScreen(
            user = user,
            nowEpochMs = nowEpochMs,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onSelectMode = onSelectPomodoroMode,
            onStartOrStop = onStartOrStopPomodoro
        )
        MoreToolDestination.NOTES -> NotesSubScreen(
            notes = notes,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onAddNote = onAddNote,
            onTogglePin = onTogglePinNote,
            onDeleteNote = onDeleteNote
        )
        MoreToolDestination.CALENDAR -> CalendarSubScreen(
            user = user,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() }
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
            hasPendingSync = hasPendingSync,
            isGuestMode = isGuestMode,
            onBack = { currentDest = MoreToolDestination.HUB; onDestinationHandled() },
            onUpdateSettings = onUpdateSettings,
            onConnectGoogleAccount = onConnectGoogleAccount,
            onSignOut = onSignOut
        )
        MoreToolDestination.HUB -> {
            val tiles = remember(palette.primary, palette.secondary) {
                listOf(
                    MoreMenuTile(MoreToolDestination.SHOP, "Tienda", "Boutique y paquetes", Icons.Filled.Storefront, palette.primary),
                    MoreMenuTile(MoreToolDestination.GIFTS, "Regalos", "Diario, ads y códigos", Icons.Filled.CardGiftcard, GoldCoinColor),
                    MoreMenuTile(MoreToolDestination.CALENDAR, "Calendario", "Eventos y check-in", Icons.Filled.CalendarMonth, DanteBlue),
                    MoreMenuTile(MoreToolDestination.NOTES, "Notas", "Diario y apuntes", Icons.Filled.EditNote, JuneGreen),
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
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RonniepadSectionBanner(
                    eyebrow = "COZY TOOLS",
                    title = "More ♡",
                    subtitle = "Herramientas modernas y minimalistas a juego con tu tema",
                    icon = Icons.Filled.Settings,
                    accentColor = palette.primary,
                    modifier = Modifier.widthIn(max = 700.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Featured Full-Screen Pomodoro Strip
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
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.primary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Modo Enfoque Pantalla Completa",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Estudio, Ejercicio o Trabajo con Ronnie o los chicos",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = palette.primary)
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
                                modifier = Modifier.padding(16.dp),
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
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = tile.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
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
}

@Composable
private fun CalendarSubScreen(user: UserStateDoc, onBack: () -> Unit) {
    val palette = LocalRonniepadPalette.current
    val today = remember { LocalDate.now() }
    val monthName = today.month.getDisplayName(TextStyle.FULL, Locale("es", "ES"))
        .replaceFirstChar { it.uppercase() }
    val checkedInToday = user.lastDailyGiftDate == today.toString()

    RonniepadPatternBackground {
    Column(modifier = Modifier.fillMaxSize()) {
        MoreHeader("Calendario ♡", onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.primary,
                            modifier = Modifier.size(62.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = monthName.take(3).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "${today.dayOfMonth}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "$monthName ${today.year}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (checkedInToday) MintSuccess else GoldCoinColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (checkedInToday) "Check-in diario completado" else "Regalo diario disponible en Regalos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }
            item {
                CalendarEventCard("Festival de Lavanda", "Pedidos especiales de Jasper y Johannes con bonos extra", JasperPurple)
            }
            item {
                CalendarEventCard("Tarde de Repostería", "Mika y Elliot buscan objetos de Tesoros y Neceseres", GoldCoinColor)
            }
            item {
                CalendarEventCard("Club de Lectura Sereno", "June y J.T. recomiendan sesiones de enfoque de 25 min", JuneGreen)
            }
        }
    }
    }
}

@Composable
private fun CalendarEventCard(title: String, desc: String, accent: Color) {
    val palette = LocalRonniepadPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(width = 6.dp, height = 38.dp).clip(RoundedCornerShape(4.dp)).background(accent))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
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
                                containerColor = when {
                                    isClear -> palette.secondary.copy(alpha = 0.16f)
                                    isOp -> palette.primary.copy(alpha = 0.18f)
                                    else -> palette.surface
                                },
                                contentColor = when {
                                    isClear -> palette.secondary
                                    isOp -> palette.primary
                                    else -> palette.textPrimary
                                }
                            ),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text(key, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
            Button(
                onClick = { evaluate() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("=", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
    }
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
