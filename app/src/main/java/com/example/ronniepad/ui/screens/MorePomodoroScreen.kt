package com.example.ronniepad.ui.screens

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.drawable.Animatable
import android.os.Build
import android.util.TypedValue
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.PomodoroCatalog
import com.example.ronniepad.data.catalog.PomodoroVnEncounter
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.components.RonniepadActionButton
import com.example.ronniepad.ui.components.RonniepadSoftPillButton
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.effectiveColor
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Renderiza PNG estático con Compose Image y reproduce automáticamente archivos .gif en res/drawable/
 * en Android 9+ (API 28+) para futuras animaciones del personaje en Pomodoro.
 */
@Composable
fun AdaptiveSpriteImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val isGif = remember(resId) {
        val tv = TypedValue()
        context.resources.getValue(resId, tv, true)
        tv.string?.toString()?.endsWith(".gif", ignoreCase = true) == true
    }

    if (isGif && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                ImageView(ctx).apply {
                    scaleType = if (contentScale == ContentScale.Crop) {
                        ImageView.ScaleType.CENTER_CROP
                    } else {
                        ImageView.ScaleType.FIT_CENTER
                    }
                }
            },
            update = { view ->
                try {
                    val source = ImageDecoder.createSource(view.resources, resId)
                    val drawable = ImageDecoder.decodeDrawable(source)
                    view.setImageDrawable(drawable)
                    (drawable as? Animatable)?.start()
                } catch (_: Exception) {
                    view.setImageResource(resId)
                }
            }
        )
    } else {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PomodoroSubScreen(
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc> = emptyMap(),
    nowEpochMs: Long,
    onBack: () -> Unit,
    onSelectMode: (String) -> Unit,
    onStartOrStop: (String) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences("ronniepad_pomodoro_prefs", Context.MODE_PRIVATE)
    }

    var partnerId by remember {
        mutableStateOf(prefs.getString("partner_id", user.activeCompanionId) ?: "ronnie")
    }
    var activityId by remember {
        mutableStateOf(prefs.getString("activity_id", "study") ?: "study")
    }
    var backgroundId by remember {
        mutableStateOf(prefs.getString("background_id", PomodoroCatalog.backgrounds.first().id) ?: "bg_room")
    }

    val isRunning = user.pomodoroEndEpochMs > nowEpochMs
    var isZenMode by remember { mutableStateOf(isRunning) }
    var showCustomizeSheet by remember { mutableStateOf(false) }

    val selectedBg = PomodoroCatalog.backgroundById(backgroundId)
    val partnerName = if (partnerId == "ronnie") {
        user.displayName
    } else {
        CompanionsCatalog.byId(partnerId).name
    }
    val partnerAffinity = if (partnerId == "ronnie") {
        1L
    } else {
        companionsProgress[partnerId]?.affinityLevel ?: 1L
    }
    val partnerRank = if (partnerId == "ronnie") {
        null
    } else {
        CompanionsCatalog.currentDialogueRank(partnerAffinity)
    }
    val partnerAccent = if (partnerId == "ronnie") {
        palette.primary
    } else {
        CompanionsCatalog.byId(partnerId).effectiveColor()
    }
    val partnerRes = PomodoroCatalog.spriteResFor(partnerId, user.ronnieSkinId)
    val dialogueList = remember(partnerId, activityId, partnerAffinity) {
        PomodoroCatalog.dialoguesFor(partnerId, activityId, partnerAffinity)
    }
    val thoughtList = remember(partnerId, activityId) {
        PomodoroCatalog.thoughtsFor(partnerId, activityId)
    }
    val vnEncounters = remember(partnerId, activityId) {
        PomodoroCatalog.vnEncountersFor(partnerId, activityId)
    }
    val activeActivityDef = PomodoroCatalog.activities.firstOrNull { it.id == activityId }
        ?: PomodoroCatalog.activities.first()

    var bubbleKind by remember(partnerId, activityId) { mutableStateOf(PomodoroBubbleKind.SPEECH) }
    var bubbleText by remember(partnerId, activityId) { mutableStateOf(dialogueList.first()) }
    var showBubble by remember(partnerId, activityId) { mutableStateOf(true) }
    var showTalkChoiceButtons by remember { mutableStateOf(false) }
    var activeEncounter by remember(partnerId, activityId) { mutableStateOf<PomodoroVnEncounter?>(null) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun triggerTalkAction(forceThought: Boolean = false) {
        lastInteractionMs = System.currentTimeMillis()
        showTalkChoiceButtons = false
        if (forceThought) {
            activeEncounter = null
            bubbleKind = PomodoroBubbleKind.THOUGHT
            val next = thoughtList.filter { it != bubbleText }.ifEmpty { thoughtList }.random()
            bubbleText = next
            showBubble = true
            return
        }
        // ~30% probabilidad de triggerear un diálogo con opciones estilo novela visual
        if (vnEncounters.isNotEmpty() && Random.nextFloat() < 0.30f) {
            activeEncounter = vnEncounters.random()
            showBubble = false
        } else {
            activeEncounter = null
            bubbleKind = PomodoroBubbleKind.SPEECH
            val next = dialogueList.filter { it != bubbleText }.ifEmpty { dialogueList }.random()
            bubbleText = next
            showBubble = true
        }
    }

    // Emisión automática periódica de pensamientos o diálogos si no se toca nada
    LaunchedEffect(partnerId, activityId, lastInteractionMs, activeEncounter) {
        if (activeEncounter != null) return@LaunchedEffect
        delay(13_500L)
        if (Random.nextFloat() < 0.62f) {
            bubbleKind = PomodoroBubbleKind.THOUGHT
            bubbleText = thoughtList.filter { it != bubbleText }.ifEmpty { thoughtList }.random()
        } else {
            bubbleKind = PomodoroBubbleKind.SPEECH
            bubbleText = dialogueList.filter { it != bubbleText }.ifEmpty { dialogueList }.random()
        }
        showBubble = true
        lastInteractionMs = System.currentTimeMillis()
    }

    val remainingSec = if (isRunning) {
        ((user.pomodoroEndEpochMs - nowEpochMs) / 1000L).coerceAtLeast(0L)
    } else {
        when (user.pomodoroMode) {
            "short_break" -> 5L * 60L
            "long_break" -> 15L * 60L
            else -> 25L * 60L
        }
    }
    val mm = (remainingSec / 60L).toString().padStart(2, '0')
    val ss = (remainingSec % 60L).toString().padStart(2, '0')

    fun savePartner(id: String) {
        partnerId = id
        prefs.edit().putString("partner_id", id).apply()
    }

    fun saveActivity(id: String) {
        activityId = id
        prefs.edit().putString("activity_id", id).apply()
    }

    fun saveBackground(id: String) {
        backgroundId = id
        prefs.edit().putString("background_id", id).apply()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // 1. Escena de fondo en pantalla completa
        AdaptiveSpriteImage(
            resId = selectedBg.bgRes,
            contentDescription = selectedBg.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color.Transparent,
                        0.72f to Color.Black.copy(alpha = 0.14f),
                        1.0f to if (isZenMode) Color.Black.copy(alpha = 0.30f) else palette.background.copy(alpha = 0.92f)
                    )
                )
        )

        // 2. Personaje interactivo centrado (PNG o GIF)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = if (isZenMode) 150.dp else 210.dp),
            contentAlignment = Alignment.Center
        ) {
            AdaptiveSpriteImage(
                resId = partnerRes,
                contentDescription = "$partnerName — toca para interactuar",
                modifier = Modifier
                    .fillMaxSize(0.88f)
                    .widthIn(max = 460.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        lastInteractionMs = System.currentTimeMillis()
                        showTalkChoiceButtons = !showTalkChoiceButtons
                    }
                    .testTag("pomodoro_character_sprite"),
                contentScale = ContentScale.Fit
            )
        }

        // 3. Barra superior: Modo Zen (solo botón en esquina para reactivar interfaz + reloj discreto) vs Modo Normal
        if (isZenMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RonniepadSoftPillButton(
                    text = "Volver",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    accentColor = partnerAccent,
                    modifier = Modifier.testTag("pomodoro_zen_restore_button"),
                    onClick = { isZenMode = false }
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.surface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, partnerAccent.copy(alpha = 0.5f)),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Spa, contentDescription = null, tint = partnerAccent, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Zen · $mm:$ss",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.border),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pomodoro_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Salir de Pomodoro",
                            tint = palette.textPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, partnerAccent.copy(alpha = 0.55f)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when (activityId) {
                                "exercise" -> Icons.Filled.FitnessCenter
                                "work" -> Icons.Filled.WorkOutline
                                else -> Icons.Filled.MenuBook
                            },
                            contentDescription = null,
                            tint = partnerAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${activeActivityDef.label} con $partnerName",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.border),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = { showCustomizeSheet = true },
                        modifier = Modifier.testTag("pomodoro_customize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Cambiar personaje y fondo",
                            tint = palette.primary
                        )
                    }
                }
            }
        }

        // 4. Dock inferior: Menú "Hablar / Pensar" al tocar al personaje + Burbuja / Nubecita / Opciones VN + Panel (oculto en Zen)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = showTalkChoiceButtons && activeEncounter == null,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RonniepadActionButton(
                        text = "Hablar",
                        icon = Icons.Filled.RecordVoiceOver,
                        overridePrimary = partnerAccent,
                        modifier = Modifier.testTag("pomodoro_talk_button"),
                        cornerRadius = 50.dp,
                        onClick = { triggerTalkAction(forceThought = false) }
                    )
                    RonniepadSoftPillButton(
                        text = "Pensamiento",
                        icon = Icons.Filled.Cloud,
                        accentColor = partnerAccent,
                        modifier = Modifier.testTag("pomodoro_thought_button"),
                        onClick = { triggerTalkAction(forceThought = true) }
                    )
                }
            }

            val currentEncounter = activeEncounter
            if (currentEncounter != null) {
                PomodoroVnChoiceCard(
                    speakerName = partnerName,
                    encounter = currentEncounter,
                    accentColor = partnerAccent,
                    onSelectChoice = { choice ->
                        lastInteractionMs = System.currentTimeMillis()
                        activeEncounter = null
                        bubbleKind = PomodoroBubbleKind.SPEECH
                        bubbleText = choice.replyLine
                        showBubble = true
                    }
                )
            } else {
                AnimatedVisibility(
                    visible = showBubble,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut()
                ) {
                    if (bubbleKind == PomodoroBubbleKind.THOUGHT) {
                        PomodoroThoughtCloud(
                            speakerName = partnerName,
                            text = bubbleText,
                            accentColor = partnerAccent,
                            onClick = { triggerTalkAction(forceThought = false) }
                        )
                    } else {
                        PomodoroSpeechBubble(
                            speakerName = partnerName,
                            rank = partnerRank,
                            text = bubbleText,
                            accentColor = partnerAccent,
                            onClick = { triggerTalkAction(forceThought = false) }
                        )
                    }
                }
            }

            if (!isZenMode) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = palette.surface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, palette.border),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PomodoroCatalog.activities.forEach { act ->
                                val selected = activityId == act.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { saveActivity(act.id) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = when (act.id) {
                                                "exercise" -> Icons.Filled.FitnessCenter
                                                "work" -> Icons.Filled.WorkOutline
                                                else -> Icons.Filled.MenuBook
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = act.label,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = partnerAccent.copy(alpha = 0.16f),
                                        selectedLabelColor = partnerAccent,
                                        selectedLeadingIconColor = partnerAccent
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("pomodoro_act_${act.id}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "$mm:$ss",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                    color = partnerAccent
                                )
                                Text(
                                    text = "${user.pomodoroSessions} sesiones • +25 monedas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("study" to "25m", "short_break" to "5m", "long_break" to "15m").forEach { (m, label) ->
                                    FilterChip(
                                        selected = user.pomodoroMode == m,
                                        onClick = { onSelectMode(m) },
                                        label = { Text(label, textAlign = TextAlign.Center) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RonniepadSoftPillButton(
                                text = "Escena",
                                icon = Icons.Filled.Photo,
                                accentColor = palette.primary,
                                modifier = Modifier.testTag("pomodoro_scene_button"),
                                onClick = { showCustomizeSheet = true }
                            )
                            RonniepadActionButton(
                                text = if (isRunning) "Detener" else "Iniciar ${activeActivityDef.label}",
                                icon = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                overridePrimary = partnerAccent,
                                modifier = Modifier.weight(1f).testTag("pomodoro_toggle_button"),
                                cornerRadius = 16.dp,
                                onClick = {
                                    val starting = !isRunning
                                    onStartOrStop(user.pomodoroMode)
                                    if (starting) {
                                        isZenMode = true
                                        showCustomizeSheet = false
                                        showTalkChoiceButtons = false
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomizeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            containerColor = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Personalizar Pomodoro",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Acompañante (Ronnie o chicos):",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = partnerId == "ronnie",
                        onClick = { savePartner("ronnie") },
                        label = { Text(user.displayName, textAlign = TextAlign.Center) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    CompanionsCatalog.companions.forEach { c ->
                        FilterChip(
                            selected = partnerId == c.id,
                            onClick = { savePartner(c.id) },
                            label = { Text(c.name, textAlign = TextAlign.Center) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text(
                    text = "Fondo de pantalla completa:",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(PomodoroCatalog.backgrounds, key = { it.id }) { bg ->
                        val selected = backgroundId == bg.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { saveBackground(bg.id) }
                                .padding(2.dp)
                        ) {
                            Image(
                                painter = painterResource(id = bg.bgRes),
                                contentDescription = bg.title,
                                modifier = Modifier
                                    .width(116.dp)
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.primary else palette.border,
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = bg.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (selected) palette.primary else palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
