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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.ShopCatalog
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.monetization.AdLoadState
import com.example.ronniepad.monetization.BillingUiState
import com.example.ronniepad.ui.theme.GemPurpleColor
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.RonniepadBoyThemeAccents
import com.example.ronniepad.ui.theme.RonniepadThemeAccents
import java.time.LocalDate
import kotlin.math.roundToLong

@Composable
fun MoreHeader(title: String, onBack: () -> Unit) {
    val palette = LocalRonniepadPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("more_sub_back")) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver a More",
                tint = palette.textPrimary
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary
        )
    }
}

@Composable
fun ShopSubScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    billingState: BillingUiState,
    onBack: () -> Unit,
    onBuyIapPack: (String) -> Unit,
    onBuyCoinItem: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        MoreHeader("Tienda Ronniepad ♡", onBack)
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
                    colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Paquetes Opcionales (Google Play Billing)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary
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
                        Button(
                            onClick = { onBuyIapPack(pack.productId) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("buy_iap_${pack.productId}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GemPurpleColor)
                        ) {
                            Text(priceLabel)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Boutique con Monedas Principales",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).padding(top = 6.dp)
                )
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
                Text(
                    text = "Boutique Especial de los Chicos",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp).padding(top = 8.dp)
                )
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
                    accentColor = comp.signatureColor,
                    onBuy = { onBuyCoinItem(item.id) }
                )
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
                    Text("Tuyo ♡", style = MaterialTheme.typography.labelMedium, color = MintSuccess, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            } else {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("buy_coin_${item.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    priceContent()
                }
            }
        }
    }
}

@Composable
fun GiftsRewardsSubScreen(
    user: UserStateDoc,
    initialTab: Int,
    adLoadState: AdLoadState,
    onBack: () -> Unit,
    onClaimDailyGift: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onRedeemCode: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var tabIdx by remember(initialTab) { mutableIntStateOf(initialTab) }
    var codeInput by remember { mutableStateOf("") }
    val today = remember { LocalDate.now().toString() }
    val claimedToday = user.lastDailyGiftDate == today

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        MoreHeader("Regalos & Recompensas ♡", onBack)
        TabRow(selectedTabIndex = tabIdx, containerColor = palette.surface) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("Diario") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("Anuncios") })
            Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("Códigos") })
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (tabIdx) {
                0 -> {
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
                    Text("Incluye +150 monedas, +25 gemas y +20 energía.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, textAlign = TextAlign.Center)
                    Button(
                        onClick = onClaimDailyGift,
                        enabled = !claimedToday,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).heightIn(min = 52.dp).testTag("claim_daily_gift_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(if (claimedToday) "Reclamado hoy" else "Obtener regalo ♡")
                    }
                }
                1 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = GoldCoinColor, modifier = Modifier.size(48.dp))
                            Text("Anuncio con Recompensa (AdMob)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                            Text("Mira un video corto opcional y gana +30 de energía al instante.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, textAlign = TextAlign.Center)
                            val statusText = when (adLoadState) {
                                AdLoadState.Ready -> "Anuncio listo para reproducir ♡"
                                AdLoadState.Loading -> "Cargando anuncio de AdMob..."
                                AdLoadState.Idle -> "Toca para cargar y reproducir"
                                is AdLoadState.Unavailable -> adLoadState.reason
                            }
                            Text(statusText, style = MaterialTheme.typography.labelSmall, color = palette.primary, textAlign = TextAlign.Center)
                            Button(
                                onClick = onWatchRewardedAd,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("watch_ad_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Ver Ad (+30 ⚡)")
                            }
                        }
                    }
                }
                else -> {
                    Card(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Canjear código promocional", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                            Text("Prueba códigos como RONNIEPAD, COZYGIFT o JASPERLOVE ♡", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            OutlinedTextField(value = codeInput, onValueChange = { codeInput = it }, label = { Text("Código") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("redeem_code_input"))
                            Button(
                                onClick = { onRedeemCode(codeInput); codeInput = "" },
                                enabled = codeInput.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("redeem_code_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Canjear ♡")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotesSubScreen(
    notes: List<PlayerNoteDoc>,
    onBack: () -> Unit,
    onAddNote: (String, String) -> Unit,
    onTogglePin: (PlayerNoteDoc) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        MoreHeader("Notas & Diario ♡", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título de la nota") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("note_title_input"))
                        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Escribe tus ideas o recordatorios...") }, modifier = Modifier.fillMaxWidth().testTag("note_content_input"))
                        Button(
                            onClick = { onAddNote(title.ifBlank { "Nota rápida ♡" }, content); title = ""; content = "" },
                            enabled = content.isNotBlank() || title.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_note_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Guardar nota")
                        }
                    }
                }
            }

            items(notes, key = { it.id }) { note ->
                val accent = if (note.pinned) palette.primary else palette.secondary
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, accent.copy(alpha = if (note.pinned) 0.7f else 0.3f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .background(accent.copy(alpha = 0.65f))
                        )
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                                Text(note.content, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            IconButton(onClick = { onTogglePin(note) }) {
                                Icon(if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin, contentDescription = "Fijar nota", tint = palette.primary)
                            }
                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar nota", tint = MaterialTheme.colorScheme.error)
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
fun SettingsSubScreen(
    user: UserStateDoc,
    hasPendingSync: Boolean,
    isGuestMode: Boolean,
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

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        MoreHeader("Ajustes y Cuenta", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Audio y Efectos
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = palette.primary)
                            Text("Sonido, Volumen y Efectos", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        }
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
                    }
                }
            }

            // Accesibilidad y Tema (Claro / Medio / Oscuro + 8 colores base + 6 Temas de los Chicos)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = palette.primary)
                            Text("Apariencia, Chicos y Accesibilidad", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Texto más grande", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("Mejora la lectura en diálogos y menú", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Switch(checked = user.largeTextEnabled, onCheckedChange = { pushSettings(largeText = it) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Alto contraste", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("Bordes y tipografía más marcados", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Switch(checked = user.highContrastEnabled, onCheckedChange = { pushSettings(highContrast = it) })
                        }
                        Text("Modo de brillo del tema:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("light" to "Claro", "medium" to "Medio", "dark" to "Oscuro").forEach { (shadeId, label) ->
                                FilterChip(
                                    selected = user.themeShadeMode == shadeId,
                                    onClick = { pushSettings(shade = shadeId) },
                                    label = { Text(label) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_shade_$shadeId")
                                )
                            }
                        }
                        Text("Colores base:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RonniepadThemeAccents.forEach { accent ->
                                AccentSwatchButton(
                                    accent = accent,
                                    selected = user.themeAccentId == accent.id,
                                    onClick = { pushSettings(accent = accent.id) }
                                )
                            }
                        }
                        Text("Temas especiales según los chicos:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RonniepadBoyThemeAccents.forEach { accent ->
                                AccentSwatchButton(
                                    accent = accent,
                                    selected = user.themeAccentId == accent.id,
                                    onClick = { pushSettings(accent = accent.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Estado de Partida Guardada
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(if (hasPendingSync) Icons.Filled.CheckCircle else Icons.Filled.CloudDone, contentDescription = null, tint = palette.primary)
                        Column {
                            Text("Estado de la partida guardada", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                            Text(
                                text = when {
                                    isGuestMode -> "Guardado local en este dispositivo (Modo Invitado)."
                                    hasPendingSync -> "Guardado localmente (sincronizando al recuperar conexión)."
                                    else -> "Partida sincronizada y respaldada en la nube."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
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
                            Button(
                                onClick = onConnectGoogleAccount,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("settings_connect_google_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Iniciar sesión con Google y guardar")
                            }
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
                        Text("Volver a la pantalla de bienvenida")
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
                        Text("Cerrar sesión de Google")
                    }
                }
            }
        }
    }
}

@Composable
private fun AccentSwatchButton(
    accent: com.example.ronniepad.ui.theme.ThemeAccentOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("settings_accent_${accent.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent.primary else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accent.primary)
                    .border(1.dp, Color.White, CircleShape)
            )
            Text(accent.label, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
        }
    }
}
