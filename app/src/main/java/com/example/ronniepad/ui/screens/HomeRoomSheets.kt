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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.catalog.MergeCatalog
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.FurnitureSlot
import com.example.ronniepad.model.GarmentSlot
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RonnieWardrobeSheet(
    user: UserStateDoc,
    onToggleRonnie: () -> Unit,
    onSelectRonnieSkin: (String) -> Unit,
    onEquipOutfit: (String) -> Unit,
    onEquipGarment: (GarmentSlot, String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var selectedSlot by remember { mutableStateOf(GarmentSlot.HAIR) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Armario de Ronnie ♡",
                style = MaterialTheme.typography.titleLarge,
                color = palette.secondary
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Mostrar", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                Switch(
                    checked = user.showRonnie,
                    onCheckedChange = { onToggleRonnie() },
                    modifier = Modifier.testTag("sheet_toggle_ronnie")
                )
            }
        }

        Text("Skin base de Ronnie (toda la app)", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CustomizationCatalog.ronnieSkins, key = { it.id }) { skin ->
                val active = user.ronnieSkinId == skin.id
                Surface(
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectRonnieSkin(skin.id) }
                        .testTag("pick_ronnie_skin_${skin.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) palette.surfaceVariant else palette.background,
                    border = BorderStroke(if (active) 2.dp else 1.dp, if (active) palette.primary else palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = skin.avatarRes),
                            contentDescription = skin.name,
                            modifier = Modifier.size(34.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(skin.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(skin.styleTag, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.textSecondary, maxLines = 1)
                        }
                    }
                }
            }
        }

        Text("Conjuntos completos", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(CustomizationCatalog.outfits, key = { it.id }) { outfit ->
                val unlocked = outfit.id in user.unlockedOutfits
                val equipped = user.equippedOutfitId == outfit.id
                Surface(
                    modifier = Modifier
                        .width(172.dp)
                        .heightIn(min = 68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onEquipOutfit(outfit.id) }
                        .testTag("equip_outfit_${outfit.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (equipped) palette.surfaceVariant else palette.background,
                    border = BorderStroke(1.5.dp, if (equipped) palette.primary else palette.border)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(outfit.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            if (!unlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Bloqueado", modifier = Modifier.size(14.dp), tint = palette.textSecondary)
                            }
                        }
                        Text(outfit.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 2)
                    }
                }
            }
        }

        Text("Editar peinado y prendas", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GarmentSlot.entries) { slot ->
                FilterChip(
                    selected = selectedSlot == slot,
                    onClick = { selectedSlot = slot },
                    label = { Text(slot.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CustomizationCatalog.garments.filter { it.slot == selectedSlot }.forEach { garment ->
                val isSelected = when (selectedSlot) {
                    GarmentSlot.HAIR -> user.equippedHairId == garment.id
                    GarmentSlot.TOP -> user.equippedTopId == garment.id
                    GarmentSlot.BOTTOM -> user.equippedBottomId == garment.id
                    GarmentSlot.SHOES -> user.equippedShoesId == garment.id
                    GarmentSlot.ACCESSORY -> user.equippedAccessoryId == garment.id
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { onEquipGarment(selectedSlot, garment.id) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(garment.colorHex))
                                .border(1.dp, palette.border, CircleShape)
                        )
                    },
                    label = { Text(garment.name) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("garment_${garment.id}")
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanionWardrobeSheet(
    user: UserStateDoc,
    activeCompanion: CompanionInfo,
    companionsProgress: Map<String, CompanionProgressDoc>,
    boardCells: List<BoardCellDoc>,
    onToggleCompanion: () -> Unit,
    onSelectCompanion: (String) -> Unit,
    onEquipCompanionOutfit: (String, String) -> Unit,
    onTalk: () -> Unit,
    onGift: (BoardCellDoc) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val currentOutfit = CustomizationCatalog.companionOutfitFor(activeCompanion.id, user.companionOutfits)

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Compañero & Vestuario ♡",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.secondary
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mostrar", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                    Switch(
                        checked = user.showCompanion,
                        onCheckedChange = { onToggleCompanion() },
                        modifier = Modifier.testTag("sheet_toggle_companion")
                    )
                }
            }
        }

        item {
            Text("Elegir chico en la habitación", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(CompanionsCatalog.companions, key = { it.id }) { comp ->
                    val prog = companionsProgress[comp.id] ?: CompanionProgressDoc(companionId = comp.id)
                    val selected = comp.id == activeCompanion.id
                    Surface(
                        modifier = Modifier
                            .width(120.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectCompanion(comp.id) }
                            .testTag("pick_companion_${comp.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) palette.surfaceVariant else palette.background,
                        border = BorderStroke(1.5.dp, if (selected) comp.effectiveColor() else palette.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = comp.portraitRes),
                                contentDescription = comp.name,
                                modifier = Modifier.size(50.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Text(comp.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text("♡ Nv.${prog.affinityLevel}", style = MaterialTheme.typography.labelSmall, color = comp.effectiveColor())
                        }
                    }
                }
            }
        }

        item {
            Text("Ropa exclusiva de ${activeCompanion.name}", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomizationCatalog.outfitsForCompanion(activeCompanion.id).forEach { outfit ->
                    FilterChip(
                        selected = currentOutfit.id == outfit.id,
                        onClick = { onEquipCompanionOutfit(activeCompanion.id, outfit.id) },
                        leadingIcon = { Text(outfit.badgeEmoji) },
                        label = { Text(outfit.name) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("comp_outfit_${outfit.id}")
                    )
                }
            }
        }

        item {
            Button(
                onClick = onTalk,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("companion_talk_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = activeCompanion.effectiveColor())
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Conversar con ${activeCompanion.name} (+5 ♡)")
            }
        }

        item {
            Text("Regalar objeto del tablero Merge", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            if (boardCells.isEmpty()) {
                Text(
                    "No tienes objetos ahora. Visita el tablero Merge para crear regalos ♡",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(boardCells.take(12), key = { it.id }) { cell ->
                        val tierDef = MergeCatalog.tierDef(cell.chainId, cell.tier.toInt())
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onGift(cell) },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(tierDef?.emoji ?: "🎁", style = MaterialTheme.typography.titleLarge)
                                Text(tierDef?.name ?: cell.chainId, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(12.dp), tint = activeCompanion.effectiveColor())
                                    Text("+${cell.tier * 8} ♡", style = MaterialTheme.typography.labelSmall, color = activeCompanion.effectiveColor())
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
fun FurnitureClosetSheet(
    user: UserStateDoc,
    onEquipFurniture: (FurnitureSlot, String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var selectedSlot by remember { mutableStateOf(FurnitureSlot.BED) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Armario de Muebles Fijos ♡", style = MaterialTheme.typography.titleLarge, color = palette.secondary)
        Text(
            "Los muebles se colocan en su sitio fijo de la habitación y reemplazan al anterior.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(FurnitureSlot.entries) { slot ->
                FilterChip(
                    selected = selectedSlot == slot,
                    onClick = { selectedSlot = slot },
                    label = { Text(slot.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
        val itemsForSlot = CustomizationCatalog.furniture.filter { it.slot == selectedSlot }
        LazyColumn(
            modifier = Modifier.heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(itemsForSlot, key = { "${selectedSlot.name}_${it.id}" }) { furn ->
                val unlocked = furn.id == "none" || furn.id in user.unlockedFurniture
                val equipped = when (selectedSlot) {
                    FurnitureSlot.BED -> user.bedFurnitureId == furn.id
                    FurnitureSlot.WALL -> user.wallFurnitureId == furn.id
                    FurnitureSlot.PLANT -> user.plantFurnitureId == furn.id
                    FurnitureSlot.RUG -> user.rugFurnitureId == furn.id
                    FurnitureSlot.LAMP -> user.lampFurnitureId == furn.id
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onEquipFurniture(selectedSlot, furn.id) }
                        .testTag("furn_${selectedSlot.name.lowercase()}_${furn.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (equipped) palette.surfaceVariant else palette.background,
                    border = BorderStroke(1.5.dp, if (equipped) palette.primary else palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(furn.primaryHex))
                                .border(1.5.dp, Color(furn.accentHex), RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(furn.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(
                                furn.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = when {
                                equipped -> "En uso"
                                unlocked -> "Poner"
                                else -> "Tienda"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (equipped) palette.primary else palette.textSecondary
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
fun StickersClosetSheet(
    user: UserStateDoc,
    onPlaceSticker: (String) -> Unit,
    onRemovePlacedSticker: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val placed = remember(user.placedStickers) {
        CustomizationCatalog.parsePlacedStickers(user.placedStickers)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Armario de Accesorios / Stickers ♡", style = MaterialTheme.typography.titleLarge, color = palette.secondary)
        Text(
            "Colócalos en la habitación y arrástralos con tu dedo a cualquier lugar libremente.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )

        if (placed.isNotEmpty()) {
            Text("Colocados ahora (${placed.size})", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(placed, key = { it.placementId }) { p ->
                    val def = CustomizationCatalog.stickerById(p.stickerId)
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onRemovePlacedSticker(p.placementId) },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(def?.emoji ?: "✨", fontSize = 18.sp)
                            Text(def?.name ?: p.stickerId, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                            Icon(Icons.Filled.Close, contentDescription = "Quitar", modifier = Modifier.size(16.dp), tint = palette.secondary)
                        }
                    }
                }
            }
        }

        Text("Tu colección guardada", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        LazyColumn(
            modifier = Modifier.heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CustomizationCatalog.stickers, key = { it.id }) { stk ->
                val unlocked = stk.id in user.unlockedStickers
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onPlaceSticker(stk.id) }
                        .testTag("closet_sticker_${stk.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.background,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(stk.bgHex),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(stk.emoji, fontSize = 20.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stk.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(stk.category, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        if (unlocked) {
                            Surface(shape = RoundedCornerShape(12.dp), color = palette.primary) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("Colocar", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Lock, contentDescription = "En tienda", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                Text("${stk.priceCoins} 🪙", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}
