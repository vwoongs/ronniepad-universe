package com.example.ronniepad.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.screens.ProfileAvatarImage
import com.example.ronniepad.ui.theme.EnergyAmberColor
import com.example.ronniepad.ui.theme.GemPurpleColor
import com.example.ronniepad.ui.theme.GoldCoinColor
import com.example.ronniepad.ui.theme.LocalRonniepadPalette

@Composable
fun RonniepadTopBar(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    effectiveEnergy: Long,
    secondsToNextEnergy: Long,
    hasPendingSync: Boolean,
    isGuestMode: Boolean = false,
    onProfileClick: () -> Unit,
    onEnergyClick: () -> Unit,
    onSelectPreferredCurrency: (String) -> Unit,
    onOpenShop: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var showCurrencyMenu by remember { mutableStateOf(false) }

    val preferredBoy = if (user.preferredCurrencyId != "coins" && user.preferredCurrencyId != "gems") {
        CompanionsCatalog.companions.firstOrNull { it.id == user.preferredCurrencyId }
    } else null

    Surface(
        color = palette.surface.copy(alpha = 0.95f),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. User Icon + Level (opens read-only Profile Blog Viewer!)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surfaceVariant.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onProfileClick)
                    .testTag("topbar_profile_button")
            ) {
                Row(
                    modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileAvatarImage(
                        user = user,
                        size = 32.dp,
                        borderColor = palette.primary
                    )
                    Column {
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Nv.${user.playerLevel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.primary
                            )
                            Icon(
                                imageVector = when {
                                    isGuestMode -> Icons.Filled.CloudOff
                                    hasPendingSync -> Icons.Filled.CloudUpload
                                    else -> Icons.Filled.CloudDone
                                },
                                contentDescription = when {
                                    isGuestMode -> "Modo invitado local"
                                    hasPendingSync -> "Sincronizando"
                                    else -> "Guardado en la nube"
                                },
                                tint = palette.secondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // 2. Energy Box + 3. Currency Dropdown Box ("Mostrar primero" + '+') + 4. Settings Gear
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Energy Pill
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onEnergyClick)
                        .testTag("topbar_energy"),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceVariant,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Energía",
                            tint = EnergyAmberColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "$effectiveEnergy/${user.maxEnergy}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                            if (secondsToNextEnergy > 0L) {
                                val mm = (secondsToNextEnergy / 60L).toString().padStart(2, '0')
                                val ss = (secondsToNextEnergy % 60L).toString().padStart(2, '0')
                                Text(
                                    text = "$mm:$ss",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = palette.primary
                                )
                            }
                        }
                    }
                }

                // Coin / Currency Box with Collapsible '+' Menu + "Mostrar primero" pin
                Box {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showCurrencyMenu = true }
                            .testTag("topbar_coins"),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceVariant,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            when {
                                user.preferredCurrencyId == "gems" -> {
                                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = GemPurpleColor, modifier = Modifier.size(15.dp))
                                    Text("${user.gems}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                                }
                                preferredBoy != null -> {
                                    val bal = companionsProgress[preferredBoy.id]?.specialCoins ?: 0L
                                    Text(preferredBoy.currencyEmoji, fontSize = 14.sp)
                                    Text("$bal", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = preferredBoy.signatureColor)
                                }
                                else -> {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = GoldCoinColor, modifier = Modifier.size(15.dp))
                                    Text("${user.coins}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Ver todas las monedas", tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = showCurrencyMenu,
                        onDismissRequest = { showCurrencyMenu = false },
                        containerColor = palette.surface
                    ) {
                        Text(
                            text = "Monedas (toca 📌 Mostrar primero)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        CurrencyDropdownRow(
                            leadingEmoji = null,
                            iconTint = GoldCoinColor,
                            label = "Monedas principales",
                            amount = "${user.coins}",
                            pinned = user.preferredCurrencyId == "coins",
                            onPinClick = {
                                onSelectPreferredCurrency("coins")
                                showCurrencyMenu = false
                            }
                        )
                        CurrencyDropdownRow(
                            leadingEmoji = null,
                            iconTint = GemPurpleColor,
                            isDiamond = true,
                            label = "Gemas",
                            amount = "${user.gems}",
                            pinned = user.preferredCurrencyId == "gems",
                            onPinClick = {
                                onSelectPreferredCurrency("gems")
                                showCurrencyMenu = false
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = palette.border)
                        CompanionsCatalog.companions.forEach { comp ->
                            val bal = companionsProgress[comp.id]?.specialCoins ?: 0L
                            CurrencyDropdownRow(
                                leadingEmoji = comp.currencyEmoji,
                                iconTint = comp.signatureColor,
                                label = comp.currencyName,
                                amount = "$bal",
                                pinned = user.preferredCurrencyId == comp.id,
                                onPinClick = {
                                    onSelectPreferredCurrency(comp.id)
                                    showCurrencyMenu = false
                                }
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = palette.border)
                        DropdownMenuItem(
                            text = { Text("Ir a la Tienda ♡", fontWeight = FontWeight.Bold, color = palette.primary) },
                            onClick = {
                                showCurrencyMenu = false
                                onOpenShop()
                            }
                        )
                    }
                }

                // 4. Settings Gear
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("topbar_settings")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Ajustes",
                        tint = palette.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyDropdownRow(
    leadingEmoji: String?,
    iconTint: Color,
    isDiamond: Boolean = false,
    label: String,
    amount: String,
    pinned: Boolean,
    onPinClick: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    DropdownMenuItem(
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (leadingEmoji != null) {
                        Text(leadingEmoji, fontSize = 15.sp)
                    } else {
                        Icon(
                            imageVector = if (isDiamond) Icons.Filled.Diamond else Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                        Text(amount, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = iconTint)
                    }
                }
                Icon(
                    imageVector = if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = "Mostrar primero",
                    tint = if (pinned) palette.primary else palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        },
        onClick = onPinClick
    )
}
