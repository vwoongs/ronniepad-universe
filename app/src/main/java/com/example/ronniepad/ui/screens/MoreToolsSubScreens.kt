package com.example.ronniepad.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Texture
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.ShopCatalog
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.monetization.AdLoadState
import com.example.ronniepad.monetization.BillingUiState
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadCollapsibleCard
import com.example.ronniepad.ui.components.RonniepadPatternBackground
import com.example.ronniepad.ui.components.RonniepadSectionBanner
import com.example.ronniepad.ui.theme.GemPurpleColor
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor
import java.time.LocalDate
import kotlin.math.roundToLong

@Composable
fun MoreHeader(title: String, onBack: () -> Unit) {
    RonniepadSectionBanner(
        title = title,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        leading = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("more_sub_back")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver a More",
                    tint = LocalContentColor.current
                )
            }
        }
    )
}

@Composable
fun ShopSubScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    billingState: BillingUiState,
    adLoadState: AdLoadState,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onBuyIapPack: (String) -> Unit,
    onBuyCoinItem: (String) -> Unit,
    onClaimDailyGift: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onRedeemCode: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var codeInput by remember { mutableStateOf("") }
    val today = remember { LocalDate.now().toString() }
    val claimedToday = user.lastDailyGiftDate == today

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MoreHeader("Tienda y Regalos ♡", onBack)
            TabRow(selectedTabIndex = selectedTab, containerColor = palette.surface) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tienda", textAlign = TextAlign.Center) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Diario", textAlign = TextAlign.Center) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Anuncios", textAlign = TextAlign.Center) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Códigos", textAlign = TextAlign.Center) }
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ThemedMiniBannerHeader(
                                        icon = Icons.Filled.Diamond,
                                        title = "Paquetes Opcionales (Google Play Billing)",
                                        accentColor = GemPurpleColor
                                    )
                                    Text(
                                        text = billingState.statusMessage
                                            ?: "Las compras son 100% opcionales. Las Rutas Verdaderas y CGs solo se ganan jugando ♡",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }

                        items(ShopCatalog.iapPacks, key = { it.productId }) { pack ->
                            val storeDetails = billingState.productsById[pack.productId]
                            val priceLabel = storeDetails?.oneTimePurchaseOfferDetails?.formattedPrice
                                ?: pack.fallbackPriceLabel
                            Card(
                                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = palette.surface),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = GemPurpleColor, modifier = Modifier.size(32.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pack.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                                        Text(pack.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                    }
                                    RonniepadActionButton(
                                        text = priceLabel,
                                        onClick = { onBuyIapPack(pack.productId) },
                                        modifier = Modifier.testTag("buy_iap_${pack.productId}"),
                                        overridePrimary = GemPurpleColor,
                                        cornerRadius = 14.dp
                                    )
                                }
                            }
                        }

                        item {
                            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).padding(top = 4.dp)) {
                                ThemedMiniBannerHeader(
                                    icon = Icons.Filled.Storefront,
                                    title = "Boutique con Monedas Principales",
                                    accentColor = palette.primary
                                )
                            }
                        }

                        items(ShopCatalog.coinShopItems, key = { it.id }) { item ->
                            val owned = when (item.category) {
                                "outfit" -> item.targetId in user.unlockedOutfits
                                "sticker" -> item.targetId in user.unlockedStickers
                                else -> item.targetId in user.unlockedFurniture
                            }
                            ShopCatalogRow(
                                item = item,
                                owned = owned,
                                canAfford = user.coins >= item.priceCoins,
                                priceContent = {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = GoldCoinColor, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("${item.priceCoins}")
                                },
                                accentColor = palette.primary,
                                onBuy = { onBuyCoinItem(item.id) }
                            )
                        }

                        item {
                            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).padding(top = 6.dp)) {
                                ThemedMiniBannerHeader(
                                    icon = Icons.Filled.AutoAwesome,
                                    title = "Boutique Especial de los Chicos",
                                    accentColor = palette.secondary
                                )
                            }
                        }

                        items(ShopCatalog.specialBoyShopItems, key = { it.id }) { item ->
                            val comp = CompanionsCatalog.byId(item.currencyCompanionId ?: "jasper")
                            val balance = companionsProgress[comp.id]?.specialCoins ?: 0L
                            val owned = when (item.category) {
                                "outfit" -> item.targetId in user.unlockedOutfits
                                "sticker" -> item.targetId in user.unlockedStickers
                                else -> item.targetId in user.unlockedFurniture
                            }
                            ShopCatalogRow(
                                item = item,
                                owned = owned,
                                canAfford = balance >= item.priceCoins,
                                extraBadge = "${comp.currencyEmoji} ${comp.currencyName} (Tienes: $balance)",
                                priceContent = {
                                    Text("${item.priceCoins} ${comp.currencyEmoji}")
                                },
                                accentColor = comp.effectiveColor(),
                                onBuy = { onBuyCoinItem(item.id) }
                            )
                        }
                    }
                }
                1 -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gift_box),
                            contentDescription = "Regalo diario",
                            modifier = Modifier.size(180.dp).clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = if (claimedToday) "¡Ya abriste tu regalo de hoy! ♡" else "¡Reclama tu regalo diario!",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Incluye +150 monedas, +25 gemas y +20 energía.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        RonniepadActionButton(
                            text = if (claimedToday) "Reclamado hoy" else "Obtener regalo ♡",
                            icon = Icons.Filled.CardGiftcard,
                            enabled = !claimedToday,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).testTag("claim_daily_gift_button"),
                            cornerRadius = 16.dp,
                            onClick = onClaimDailyGift
                        )
                    }
                }
                2 -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = GoldCoinColor, modifier = Modifier.size(48.dp))
                                Text(
                                    text = "Anuncio con Recompensa (AdMob)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Mira un video corto opcional y gana +30 de energía al instante.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                val statusText = when (adLoadState) {
                                    AdLoadState.Ready -> "Anuncio listo para reproducir ♡"
                                    AdLoadState.Loading -> "Cargando anuncio de AdMob..."
                                    AdLoadState.Idle -> "Toca para cargar y reproducir"
                                    is AdLoadState.Unavailable -> adLoadState.reason
                                }
                                Text(statusText, style = MaterialTheme.typography.labelSmall, color = palette.primary, textAlign = TextAlign.Center)
                                RonniepadActionButton(
                                    text = "Ver Ad (+30 ⚡)",
                                    icon = Icons.Filled.PlayCircle,
                                    modifier = Modifier.fillMaxWidth().testTag("watch_ad_button"),
                                    cornerRadius = 16.dp,
                                    onClick = onWatchRewardedAd
                                )
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Canjear código promocional",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Prueba códigos como RONNIEPAD, COZYGIFT o JASPERLOVE ♡",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                                OutlinedTextField(
                                    value = codeInput,
                                    onValueChange = { codeInput = it },
                                    label = { Text("Código") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("redeem_code_input")
                                )
                                RonniepadActionButton(
                                    text = "Canjear ♡",
                                    enabled = codeInput.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().testTag("redeem_code_button"),
                                    cornerRadius = 16.dp,
                                    onClick = { onRedeemCode(codeInput); codeInput = "" }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopCatalogRow(
    item: com.example.ronniepad.model.InGameShopItem,
    owned: Boolean,
    canAfford: Boolean,
    extraBadge: String? = null,
    priceContent: @Composable () -> Unit,
    accentColor: Color,
    onBuy: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                if (extraBadge != null) {
                    Text(extraBadge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accentColor)
                }
            }
            if (owned) {
                Surface(shape = RoundedCornerShape(12.dp), color = MintSuccess.copy(alpha = 0.16f)) {
                    Text(
                        text = "Tuyo ♡",
                        style = MaterialTheme.typography.labelMedium,
                        color = MintSuccess,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("buy_coin_${item.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        priceContent()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSubScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc> = emptyMap(),
    hasPendingSync: Boolean,
    isGuestMode: Boolean,
    appearance: ThemeAppearancePrefs = ThemeAppearancePrefs(),
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit = {},
    onBack: () -> Unit,
    onUpdateSettings: (Boolean, Boolean, Long, Boolean, Boolean, String, String) -> Unit,
    onConnectGoogleAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    fun pushSettings(
        sound: Boolean = user.soundEnabled,
        anim: Boolean = user.animationsEnabled,
        vol: Long = user.volumeLevel,
        largeText: Boolean = user.largeTextEnabled,
        highContrast: Boolean = user.highContrastEnabled,
        shade: String = user.themeShadeMode,
        accent: String = user.themeAccentId
    ) {
        onUpdateSettings(sound, anim, vol, largeText, highContrast, shade, accent)
    }

    RonniepadPatternBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            MoreHeader("Ajustes, Temas y Accesibilidad", onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Modo Sencillo / Avanzado: Temas, Fondos (Sólido/Gradiente/Galería), Botones, Patrones, Fuentes y Accesibilidad
                item {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsAppearanceSection(
                                user = user,
                                appearance = appearance,
                                companionsProgress = companionsProgress,
                                onUpdateAppearance = onUpdateAppearance,
                                onPushSettings = { s, a, v, lt, hc, sh, ac ->
                                    onUpdateSettings(s, a, v, lt, hc, sh, ac)
                                }
                            )
                        }
                    }
                }

                // 2. Audio y Efectos (plegable)
                item {
                    RonniepadCollapsibleCard(
                        title = "Sonido, Volumen y Efectos",
                        subtitle = "Volumen ${user.volumeLevel}% • Audio, animaciones y háptico",
                        icon = Icons.Filled.VolumeUp,
                        accentColor = palette.primary,
                        initiallyExpanded = false,
                        headerTag = "settings_section_audio",
                        modifier = Modifier.widthIn(max = 640.dp)
                    ) {
                        Text("Volumen general: ${user.volumeLevel}%", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        Slider(
                            value = user.volumeLevel.toFloat(),
                            onValueChange = { pushSettings(vol = it.roundToLong().coerceIn(0L, 100L)) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(thumbColor = palette.primary, activeTrackColor = palette.primary),
                            modifier = Modifier.testTag("settings_volume_slider")
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Efectos de sonido", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("Melodías suaves e interacciones", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Switch(checked = user.soundEnabled, onCheckedChange = { pushSettings(sound = it) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Animaciones y destellos", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("Transiciones y efectos en habitación/tablero", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Switch(checked = user.animationsEnabled, onCheckedChange = { pushSettings(anim = it) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Feedback háptico suave", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("Vibración ligera al combinar o tocar botones", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Switch(
                                checked = appearance.hapticFeedbackEnabled,
                                onCheckedChange = { h -> onUpdateAppearance { it.copy(hapticFeedbackEnabled = h) } }
                            )
                        }
                    }
                }

                // 3. Estado de Partida Guardada y Sincronización Web PWA
                item {
                    val moduleSyncState by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.syncState.collectAsStateWithLifecycle()
                    val lastSynced by com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.lastSyncedLabel.collectAsStateWithLifecycle()
                    Card(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(if (hasPendingSync) Icons.Filled.CheckCircle else Icons.Filled.CloudDone, contentDescription = null, tint = palette.primary)
                                Column {
                                    Text("Estado de la partida guardada", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                                    Text(
                                        text = when {
                                            isGuestMode -> "Guardado local en este dispositivo (Modo Invitado)."
                                            hasPendingSync || moduleSyncState == com.example.ronniepad.data.firebase.CloudSyncState.SYNCING ->
                                                "Sincronizando todos tus módulos con la nube…"
                                            moduleSyncState == com.example.ronniepad.data.firebase.CloudSyncState.OFFLINE_OR_ERROR ->
                                                "Cambios guardados en local; se subirán al volver la conexión."
                                            lastSynced.isNotBlank() ->
                                                "App y Web sincronizadas en tiempo real (última: $lastSynced)."
                                            else -> "Partida y módulos sincronizados en la nube."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surfaceVariant.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Versión Web complementaria (PWA)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.primary
                                    )
                                    Text(
                                        text = "Todos tus datos (perfil, habitación, merge, pedidos, historias, diario, ciclo, citas, calendario, posts y MyWorld) se sincronizan automáticamente al entrar con tu misma cuenta de Google en la web.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (isGuestMode) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Respaldo opcional en la nube ♡", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                                Text("Inicia sesión con Google cuando quieras para subir tu progreso local a la nube.", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                                RonniepadActionButton(
                                    text = "Iniciar sesión con Google y guardar",
                                    modifier = Modifier.fillMaxWidth().testTag("settings_connect_google_button"),
                                    cornerRadius = 16.dp,
                                    onClick = onConnectGoogleAccount
                                )
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).heightIn(min = 50.dp).testTag("sign_out_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Volver a la pantalla de bienvenida", textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    item {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).heightIn(min = 52.dp).testTag("sign_out_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Cerrar sesión de Google", textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
