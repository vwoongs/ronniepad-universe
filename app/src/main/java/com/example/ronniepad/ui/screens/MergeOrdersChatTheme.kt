package com.example.ronniepad.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.text.format.DateFormat
import kotlin.math.roundToInt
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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.ui.theme.LocalRonniepadPalette

data class OrdersChatThemeDef(
    val id: String,
    val label: String,
    val emoji: String,
    val subtitle: String
)

object OrdersChatThemeCatalog {
    val themes = listOf(
        OrdersChatThemeDef("android", "Celular Android", "🤖", "Material You moderno"),
        OrdersChatThemeDef("ios", "Celular iOS", "🍏", "Estilo iMessage e Isla Dinámica"),
        OrdersChatThemeDef("retro", "Celular Retro", "📟", "SMS pixel y tipografía clásica"),
        OrdersChatThemeDef("whatsapp", "Modo WhatsApp", "💬", "Bandeja clásica y fondo doodle"),
        OrdersChatThemeDef("cozy", "Modo Moderno", "✨", "Diseño pastel suave original")
    )

    val chatBgSwatches: List<Pair<String, Long>> = listOf(
        "Tema actual" to 0L,
        "Arena Chat" to 0xFFEFEAE2L,
        "Rosa Nube" to 0xFFFFEEF5L,
        "Lavanda" to 0xFFF1E9FFL,
        "Menta Suave" to 0xFFE5F6EDL,
        "Cielo Claro" to 0xFFE8F2FFL,
        "Pizarra" to 0xFF1A222AL,
        "Noche Malva" to 0xFF1B1525L
    )

    fun byId(id: String): OrdersChatThemeDef = themes.firstOrNull { it.id == id } ?: themes.first()
}

@Composable
private fun DeviceBatteryCapsule(
    percent: Int,
    isCharging: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        if (isCharging) {
            Text(
                text = "⚡",
                fontSize = 9.sp,
                color = tint,
                modifier = Modifier.padding(end = 1.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(3.dp),
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, tint),
            modifier = Modifier
                .width(20.dp)
                .height(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(1.5.dp)
                    .fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = (percent / 100f).coerceIn(0.12f, 1f))
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(if (isCharging) Color(0xFF34D399) else tint)
                )
            }
        }
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(topEnd = 1.dp, bottomEnd = 1.dp))
                .background(tint)
        )
    }
}

@Composable
fun PhoneDeviceStatusStrip(
    chatThemeId: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    var timeStr by remember {
        val now = LocalTime.now()
        val pattern = if (is24Hour) "HH:mm" else "h:mm"
        mutableStateOf(now.format(DateTimeFormatter.ofPattern(pattern)))
    }

    LaunchedEffect(is24Hour) {
        while (true) {
            delay(10_000L)
            val now = LocalTime.now()
            val pattern = if (is24Hour) "HH:mm" else "h:mm"
            timeStr = now.format(DateTimeFormatter.ofPattern(pattern))
        }
    }

    var batteryPercent by remember { mutableIntStateOf(85) }
    var isCharging by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent != null) {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                                 status == BatteryManager.BATTERY_STATUS_FULL
                    if (level >= 0 && scale > 0) {
                        batteryPercent = ((level.toFloat() / scale.toFloat()) * 100f).roundToInt().coerceIn(1, 100)
                    }
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = context.registerReceiver(receiver, filter)
        if (sticky != null) {
            val level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val status = sticky.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                         status == BatteryManager.BATTERY_STATUS_FULL
            if (level >= 0 && scale > 0) {
                batteryPercent = ((level.toFloat() / scale.toFloat()) * 100f).roundToInt().coerceIn(1, 100)
            }
        }
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {}
        }
    }

    val isWifi = remember(context) {
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val active = cm?.activeNetwork
            val caps = cm?.getNetworkCapabilities(active)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        } catch (_: Exception) {
            true
        }
    }

    when (chatThemeId) {
        "android" -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary
                    )
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.35f),
                        modifier = Modifier.size(8.dp)
                    ) {}
                }
                // Center punch-hole camera lens
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF121118))
                        .border(1.dp, Color(0xFF2E2C38), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4C5270))
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isWifi) {
                        Icon(Icons.Filled.Wifi, contentDescription = "Wi-Fi", tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                    } else {
                        Text(
                            text = "5G",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = palette.primary
                        )
                    }
                    Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                    Text(
                        text = "$batteryPercent%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                    DeviceBatteryCapsule(
                        percent = batteryPercent,
                        isCharging = isCharging,
                        tint = palette.primary
                    )
                }
            }
        }
        "ios" -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                // Dynamic Island
                Box(
                    modifier = Modifier
                        .width(82.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (palette.isDark) Color(0xFF0A0A0D) else Color(0xFF1F1C24)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Camera lens
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF141A29))
                                .border(0.6.dp, Color(0xFF2C324B), CircleShape)
                        )
                        // Sensor indicator / dynamic glow
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.85f))
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                    if (isWifi) {
                        Icon(Icons.Filled.Wifi, contentDescription = "Wi-Fi", tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                    } else {
                        Text(
                            text = "5G",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = "$batteryPercent%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary
                    )
                    DeviceBatteryCapsule(
                        percent = batteryPercent,
                        isCharging = isCharging,
                        tint = palette.textPrimary
                    )
                }
            }
        }
        "retro" -> {
            val retroSig = if (isWifi) "WIFI ▐▐▐" else "5G ▐▐▐"
            val retroBatBars = when {
                batteryPercent >= 75 -> "████"
                batteryPercent >= 50 -> "███░"
                batteryPercent >= 25 -> "██░░"
                else -> "█░░░"
            }
            val retroBatText = "BAT $batteryPercent% $retroBatBars${if (isCharging) "⚡" else ""}"
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                color = palette.primary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = retroSig,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = retroBatText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                }
            }
        }
        "whatsapp" -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = palette.surfaceVariant.copy(alpha = 0.50f),
                border = BorderStroke(0.8.dp, palette.border.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF25D366)
                        )
                    }
                    // Speaker slit cutout
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(palette.textSecondary.copy(alpha = 0.35f))
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                        if (isWifi) {
                            Icon(Icons.Filled.Wifi, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = "$batteryPercent%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                            color = palette.textPrimary
                        )
                        DeviceBatteryCapsule(
                            percent = batteryPercent,
                            isCharging = isCharging,
                            tint = palette.textPrimary
                        )
                    }
                }
            }
        }
        else -> { // "cozy" (Modo Moderno)
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.primary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "♡ $timeStr",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary
                        )
                    }
                    // Pastel speaker slit with sparkle
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.primary.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(palette.primary.copy(alpha = 0.65f))
                            )
                            Text("✨", fontSize = 8.sp)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = palette.primary, modifier = Modifier.size(12.dp))
                        if (isWifi) {
                            Icon(Icons.Filled.Wifi, contentDescription = null, tint = palette.primary, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = "$batteryPercent%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = palette.primary
                        )
                        DeviceBatteryCapsule(
                            percent = batteryPercent,
                            isCharging = isCharging,
                            tint = palette.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersChatWallpaperSurface(
    appearance: ThemeAppearancePrefs,
    chatThemeId: String,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    borderColor: Color = LocalRonniepadPalette.current.border,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current

    val customBgBitmap = remember(appearance.ordersChatBgType, appearance.ordersChatBgImageFileName) {
        if (appearance.ordersChatBgType == "image" && appearance.ordersChatBgImageFileName.isNotBlank()) {
            ProfileMediaStorage.loadLocalBitmap(context, appearance.ordersChatBgImageFileName)
        } else null
    }

    val containerColor = when {
        appearance.ordersChatBgType == "color" && appearance.ordersChatBgColorArgb != 0L ->
            Color(appearance.ordersChatBgColorArgb)
        chatThemeId == "whatsapp" ->
            if (palette.isDark) palette.background else palette.surfaceVariant.copy(alpha = 0.72f)
        chatThemeId == "retro" ->
            if (palette.isDark) palette.background else palette.surfaceVariant.copy(alpha = 0.85f)
        else -> palette.background.copy(alpha = 0.86f)
    }

    val showDoodle = (appearance.ordersChatBgType == "doodle") ||
        (appearance.ordersChatBgType == "color" && appearance.ordersChatBgDoodle) ||
        (chatThemeId == "whatsapp" && appearance.ordersChatBgType == "default")

    val showRetroGrid = chatThemeId == "retro" && customBgBitmap == null

    val doodleColor = palette.primary.copy(alpha = if (palette.isDark) 0.13f else 0.11f)
    val retroLineColor = palette.primary.copy(alpha = 0.08f)

    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(if (chatThemeId == "retro") 1.8.dp else 1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (showRetroGrid) {
                        val step = 12.dp.toPx()
                        var y = 0f
                        while (y < size.height) {
                            drawLine(retroLineColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            y += step
                        }
                    } else if (showDoodle && customBgBitmap == null) {
                        val cell = 48.dp.toPx()
                        var row = 0
                        var y = cell * 0.45f
                        while (y < size.height + cell) {
                            var col = 0
                            var x = (if (row % 2 == 0) 0f else cell * 0.5f) + cell * 0.35f
                            while (x < size.width + cell) {
                                when ((row + col) % 3) {
                                    0 -> {
                                        // Mini chat bubble doodle
                                        drawRoundRect(
                                            color = doodleColor,
                                            topLeft = Offset(x - 7.dp.toPx(), y - 5.dp.toPx()),
                                            size = Size(14.dp.toPx(), 10.dp.toPx()),
                                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                            style = Stroke(width = 1.4.dp.toPx())
                                        )
                                    }
                                    1 -> {
                                        // Mini heart doodle
                                        val hs = 4.2.dp.toPx()
                                        val p = Path().apply {
                                            moveTo(x, y + hs * 0.7f)
                                            cubicTo(x - hs * 1.4f, y - hs * 0.3f, x - hs * 0.6f, y - hs * 1.3f, x, y - hs * 0.4f)
                                            cubicTo(x + hs * 0.6f, y - hs * 1.3f, x + hs * 1.4f, y - hs * 0.3f, x, y + hs * 0.7f)
                                            close()
                                        }
                                        drawPath(p, color = doodleColor)
                                    }
                                    else -> {
                                        // Sparkle cross doodle
                                        val arm = 4.5.dp.toPx()
                                        drawLine(doodleColor, Offset(x - arm, y), Offset(x + arm, y), 1.3.dp.toPx())
                                        drawLine(doodleColor, Offset(x, y - arm), Offset(x, y + arm), 1.3.dp.toPx())
                                    }
                                }
                                x += cell
                                col++
                            }
                            y += cell
                            row++
                        }
                    }
                }
        ) {
            if (customBgBitmap != null) {
                Image(
                    bitmap = customBgBitmap,
                    contentDescription = "Fondo de chat personalizado",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(palette.background.copy(alpha = if (palette.isDark) 0.45f else 0.30f))
                )
            }
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrdersChatThemePickerDialog(
    appearance: ThemeAppearancePrefs,
    onUpdateAppearance: ((ThemeAppearancePrefs) -> ThemeAppearancePrefs) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current

    val chatBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = ProfileMediaStorage.copyPickerUriToInternal(context, uri, "orders_chat_bg")
            if (saved != null) {
                onUpdateAppearance {
                    it.copy(
                        ordersChatBgType = "image",
                        ordersChatBgImageFileName = saved
                    )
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = palette.primary)
                    Text(
                        text = "Tema de Pedidos con Amor",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary
                    )
                }
                Text(
                    text = "Elige el estilo del teléfono y el fondo de chat. Las burbujas usan los colores de tu tema activo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                Text("Estilo de mensajería:", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OrdersChatThemeCatalog.themes.forEach { t ->
                        FilterChip(
                            selected = appearance.ordersChatThemeId == t.id,
                            onClick = { onUpdateAppearance { it.copy(ordersChatThemeId = t.id) } },
                            label = { Text("${t.emoji} ${t.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                                selectedLabelColor = palette.primary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("orders_chat_theme_${t.id}")
                        )
                    }
                }

                Text("Fondo del chat (estilo WhatsApp):", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "doodle" to "Doodle Cute",
                        "default" to "Liso del tema",
                        "color" to "Color sólido",
                        "image" to "Foto galería"
                    ).forEach { (bgId, lbl) ->
                        FilterChip(
                            selected = appearance.ordersChatBgType == bgId,
                            onClick = { onUpdateAppearance { it.copy(ordersChatBgType = bgId) } },
                            label = { Text(lbl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary.copy(alpha = 0.16f),
                                selectedLabelColor = palette.primary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("orders_chat_bg_$bgId")
                        )
                    }
                }

                if (appearance.ordersChatBgType == "color") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OrdersChatThemeCatalog.chatBgSwatches.forEach { (label, argb) ->
                            val selected = appearance.ordersChatBgColorArgb == argb
                            val swatchColor = if (argb == 0L) palette.background else Color(argb)
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateAppearance { it.copy(ordersChatBgColorArgb = argb) }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) palette.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) palette.primary else palette.border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(1.dp, palette.border, CircleShape)
                                    )
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mostrar doodles sobre el color",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                        Switch(
                            checked = appearance.ordersChatBgDoodle,
                            onCheckedChange = { checked ->
                                onUpdateAppearance { it.copy(ordersChatBgDoodle = checked) }
                            }
                        )
                    }
                } else if (appearance.ordersChatBgType == "image") {
                    val bmp = remember(appearance.ordersChatBgImageFileName) {
                        if (appearance.ordersChatBgImageFileName.isNotBlank()) {
                            ProfileMediaStorage.loadLocalBitmap(context, appearance.ordersChatBgImageFileName)
                        } else null
                    }
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Fondo de chat",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                chatBgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (bmp == null) "Elegir de galería" else "Cambiar foto")
                        }
                        if (bmp != null) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateAppearance {
                                        it.copy(ordersChatBgType = "doodle", ordersChatBgImageFileName = "")
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Quitar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Listo ♡", textAlign = TextAlign.Center)
                }
            }
        }
    }
}
