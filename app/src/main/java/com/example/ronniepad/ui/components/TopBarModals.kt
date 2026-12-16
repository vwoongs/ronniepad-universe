package com.example.ronniepad.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.theme.EnergyAmberColor
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.viewmodel.RonniepadViewModel

@Composable
fun EnergyStatusDialog(
    user: UserStateDoc,
    effectiveEnergy: Long,
    secondsToNextEnergy: Long,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val ratio = (effectiveEnergy.toFloat() / user.maxEnergy.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val mm = (secondsToNextEnergy / 60L).toString().padStart(2, '0')
    val ss = (secondsToNextEnergy % 60L).toString().padStart(2, '0')

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = EnergyAmberColor, modifier = Modifier.size(26.dp))
                        Text(
                            text = "Energía de Ronnie",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = palette.textSecondary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$effectiveEnergy / ${user.maxEnergy} ⚡",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.primary
                            )
                            Text(
                                text = if (effectiveEnergy >= user.maxEnergy) "100% Lista" else "Próxima en $mm:$ss",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textSecondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)),
                            color = EnergyAmberColor,
                            trackColor = palette.surface
                        )
                    }
                }

                Text(
                    text = "• Recarga automática: +1 ⚡ cada 2 minutos mientras esté debajo del 100%.\n" +
                        "• Límite actual (Nv.${user.playerLevel}/${RonniepadViewModel.MAX_PLAYER_LEVEL}): ${user.maxEnergy} ⚡ (+10% por cada nivel subido).",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                Button(
                    onClick = {
                        onDismiss()
                        onWatchAd()
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("energy_modal_watch_ad"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Recargar +30 ⚡ (Ver Ad opcional)")
                }
            }
        }
    }
}
