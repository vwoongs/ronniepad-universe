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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ronniepad.data.local.JournalEntryExtras
import com.example.ronniepad.data.local.JournalStickerCatalog
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.ui.components.AdvancedColorPickerDialog
import com.example.ronniepad.ui.components.colorToHexString
import com.example.ronniepad.ui.theme.LocalRonniepadPalette

data class JournalThemeDef(
    val id: String,
    val label: String,
    val emoji: String,
    val description: String
)

data class JournalColorSwatch(
    val label: String,
    val argb: Long
)

object JournalThemeCatalog {
    val themes: List<JournalThemeDef> = listOf(
        JournalThemeDef("default", "Clásico Cozy", "✨", "Tarjeta pastel limpia"),
        JournalThemeDef("blog_post", "Tipo Post de Blog", "🌐", "Cabecera web estilo artículo"),
        JournalThemeDef("old_notebook", "Tipo Libreta Vieja", "📜", "Papel vintage con líneas y margen"),
        JournalThemeDef("modern_notebook", "Tipo Libreta Moderna", "📓", "Punteado estilo bullet journal"),
        JournalThemeDef("napkin_note", "Nota en Servilleta", "🧻", "Borde punteado y esquina doblada")
    )

    val bgColorSwatches: List<JournalColorSwatch> = listOf(
        JournalColorSwatch("Blanco", 0xFFFFFFFFL),
        JournalColorSwatch("Negro", 0xFF141418L),
        JournalColorSwatch("Gris", 0xFF6E6E78L),
        JournalColorSwatch("Sepia", 0xFFEAD7B7L)
    )

    val textColorSwatches: List<JournalColorSwatch> = listOf(
        JournalColorSwatch("Auto", 0L),
        JournalColorSwatch("Blanco", 0xFFFFFFFFL),
        JournalColorSwatch("Negro", 0xFF141418L),
        JournalColorSwatch("Gris", 0xFF6E6E78L),
        JournalColorSwatch("Sepia", 0xFF5C3D28L)
    )

    val bbCodeColors: List<Pair<String, String>> = listOf(
        "Blanco" to "#FFFFFF",
        "Negro" to "#141418",
        "Gris" to "#6E6E78",
        "Sepia" to "#5C3D28"
    )

    fun byId(id: String): JournalThemeDef = themes.firstOrNull { it.id == id } ?: themes.first()
}

private val BBCODE_TAG_REGEX = Regex(
    """\[(\/?)(b|i|u|s|quote|code|center|right|hr|color|bg|highlight|size)(?:=([^\]]+))?\]""",
    RegexOption.IGNORE_CASE
)

private fun resolveBbColor(raw: String?): Color? {
    val clean = raw?.trim().orEmpty()
    if (clean.isEmpty()) return null
    if (clean.startsWith("#")) {
        val hex = clean.removePrefix("#")
        return try {
            when (hex.length) {
                6 -> Color(("FF$hex").toLong(16))
                8 -> Color(hex.toLong(16))
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
    return when (clean.lowercase()) {
        "pink", "rosa" -> Color(0xFFD84B84)
        "purple", "morado" -> Color(0xFF7E57C2)
        "blue", "azul" -> Color(0xFF2E6FBE)
        "green", "verde" -> Color(0xFF2B8A5E)
        "red", "rojo" -> Color(0xFFD64550)
        "gold", "dorado", "amber" -> Color(0xFFC88218)
        "brown", "sepia" -> Color(0xFF6D4C3D)
        "white", "blanco" -> Color.White
        "black", "negro" -> Color(0xFF1F1D24)
        "gray", "gris" -> Color(0xFF6E6A75)
        else -> null
    }
}

private fun resolveBbSizeSp(raw: String?): Float? {
    val clean = raw?.trim()?.lowercase().orEmpty()
    if (clean.isEmpty()) return null
    return when (clean) {
        "small", "pequeño", "xs" -> 11.5f
        "normal", "md" -> 14f
        "large", "grande", "lg" -> 18f
        "huge", "enorme", "xl" -> 22f
        else -> clean.removeSuffix("sp").removeSuffix("px").toFloatOrNull()?.coerceIn(10f, 30f)
    }
}

fun parseBbCodeToAnnotatedString(
    rawInput: String,
    defaultColor: Color,
    accentColor: Color
): AnnotatedString {
    if (rawInput.isEmpty()) return AnnotatedString("")

    data class OpenStyle(val tag: String, val spanIndex: Int, val isParagraph: Boolean = false)

    return buildAnnotatedString {
        val stack = mutableListOf<OpenStyle>()
        var cursor = 0

        for (match in BBCODE_TAG_REGEX.findAll(rawInput)) {
            if (match.range.first > cursor) {
                append(rawInput.substring(cursor, match.range.first))
            }
            val isClosing = match.groupValues[1] == "/"
            val tag = match.groupValues[2].lowercase()
            val arg = match.groupValues[3]

            if (!isClosing) {
                when (tag) {
                    "hr" -> {
                        val idx = pushStyle(SpanStyle(color = accentColor.copy(alpha = 0.55f)))
                        append("\n──────────────\n")
                        pop(idx)
                    }
                    "center" -> {
                        val idx = pushStyle(ParagraphStyle(textAlign = TextAlign.Center))
                        stack.add(OpenStyle(tag, idx, isParagraph = true))
                    }
                    "right" -> {
                        val idx = pushStyle(ParagraphStyle(textAlign = TextAlign.End))
                        stack.add(OpenStyle(tag, idx, isParagraph = true))
                    }
                    "b" -> stack.add(OpenStyle(tag, pushStyle(SpanStyle(fontWeight = FontWeight.Bold))))
                    "i" -> stack.add(OpenStyle(tag, pushStyle(SpanStyle(fontStyle = FontStyle.Italic))))
                    "u" -> stack.add(OpenStyle(tag, pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))))
                    "s" -> stack.add(OpenStyle(tag, pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))))
                    "code" -> stack.add(
                        OpenStyle(
                            tag,
                            pushStyle(
                                SpanStyle(
                                    fontFamily = FontFamily.Monospace,
                                    background = defaultColor.copy(alpha = 0.12f)
                                )
                            )
                        )
                    )
                    "quote" -> {
                        val idx = pushStyle(
                            SpanStyle(
                                fontStyle = FontStyle.Italic,
                                color = accentColor,
                                background = accentColor.copy(alpha = 0.10f)
                            )
                        )
                        append("❝ ")
                        stack.add(OpenStyle(tag, idx))
                    }
                    "color" -> {
                        val c = resolveBbColor(arg) ?: accentColor
                        stack.add(OpenStyle(tag, pushStyle(SpanStyle(color = c))))
                    }
                    "bg", "highlight" -> {
                        val c = resolveBbColor(arg) ?: accentColor.copy(alpha = 0.25f)
                        stack.add(OpenStyle(tag, pushStyle(SpanStyle(background = c))))
                    }
                    "size" -> {
                        val spVal = resolveBbSizeSp(arg) ?: 17f
                        stack.add(OpenStyle(tag, pushStyle(SpanStyle(fontSize = spVal.sp))))
                    }
                }
            } else {
                val matchIdx = stack.indexOfLast { it.tag == tag }
                if (matchIdx >= 0) {
                    if (tag == "quote") {
                        append(" ❞")
                    }
                    val target = stack[matchIdx]
                    while (stack.size > matchIdx) {
                        val popped = stack.removeAt(stack.lastIndex)
                        try {
                            pop(popped.spanIndex)
                        } catch (_: Exception) {
                        }
                    }
                    if (target.isParagraph && match.range.last + 1 < rawInput.length && rawInput[match.range.last + 1] != '\n') {
                        append("\n")
                    }
                }
            }
            cursor = match.range.last + 1
        }

        if (cursor < rawInput.length) {
            append(rawInput.substring(cursor))
        }
        while (stack.isNotEmpty()) {
            val popped = stack.removeAt(stack.lastIndex)
            try {
                pop(popped.spanIndex)
            } catch (_: Exception) {
            }
        }
    }
}

fun applyBbCodeTagToSelection(
    value: TextFieldValue,
    openTag: String,
    closeTag: String
): TextFieldValue {
    val text = value.text
    val start = value.selection.min.coerceIn(0, text.length)
    val end = value.selection.max.coerceIn(0, text.length)
    return if (start < end) {
        val selected = text.substring(start, end)
        val replaced = text.substring(0, start) + openTag + selected + closeTag + text.substring(end)
        val cursorPos = start + openTag.length + selected.length + closeTag.length
        TextFieldValue(replaced, TextRange(cursorPos))
    } else {
        val replaced = text.substring(0, start) + openTag + closeTag + text.substring(end)
        val cursorPos = start + openTag.length
        TextFieldValue(replaced, TextRange(cursorPos))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BbCodeFormattingToolbar(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    var showColors by remember { mutableStateOf(false) }
    var showAdvancedBbPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tools = listOf(
                Triple("B", "[b]", "[/b]"),
                Triple("I", "[i]", "[/i]"),
                Triple("U", "[u]", "[/u]"),
                Triple("S", "[s]", "[/s]"),
                Triple("Grande", "[size=19]", "[/size]"),
                Triple("Cita", "[quote]", "[/quote]"),
                Triple("Centrar", "[center]", "[/center]"),
                Triple("Código", "[code]", "[/code]")
            )
            items(tools) { (label, open, close) ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onValueChange(applyBbCodeTagToSelection(value, open, close)) }
                        .testTag("bbcode_btn_$label"),
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surfaceVariant,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (label == "B") FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontStyle = if (label == "I") FontStyle.Italic else FontStyle.Normal,
                            textDecoration = when (label) {
                                "U" -> TextDecoration.Underline
                                "S" -> TextDecoration.LineThrough
                                else -> TextDecoration.None
                            }
                        ),
                        color = palette.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
            item {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showColors = !showColors }
                        .testTag("bbcode_btn_color"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (showColors) palette.primary.copy(alpha = 0.16f) else palette.surfaceVariant,
                    border = BorderStroke(1.dp, if (showColors) palette.primary else palette.border)
                ) {
                    Text(
                        text = "🎨 Color",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (showColors) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                JournalThemeCatalog.bbCodeColors.forEach { (label, hex) ->
                    val chipColor = resolveBbColor(hex) ?: palette.primary
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onValueChange(applyBbCodeTagToSelection(value, "[color=$hex]", "[/color]"))
                                showColors = false
                            },
                        shape = RoundedCornerShape(50),
                        color = palette.surface,
                        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(chipColor)
                                    .border(0.8.dp, palette.border, CircleShape)
                            )
                            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { showAdvancedBbPicker = true }
                        .testTag("bbcode_btn_color_advanced"),
                    shape = RoundedCornerShape(50),
                    color = palette.surfaceVariant,
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Avanzado",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.primary
                        )
                    }
                }
            }
        }
    }

    if (showAdvancedBbPicker) {
        AdvancedColorPickerDialog(
            title = "Color avanzado de texto BBCode",
            initialColor = palette.primary,
            onDismiss = { showAdvancedBbPicker = false },
            onColorSelected = { selectedColor ->
                val hex = colorToHexString(selectedColor)
                onValueChange(applyBbCodeTagToSelection(value, "[color=$hex]", "[/color]"))
                showAdvancedBbPicker = false
                showColors = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemedJournalEntryCard(
    note: PlayerNoteDoc,
    extras: JournalEntryExtras?,
    onTogglePin: (() -> Unit)? = null,
    onEditStyle: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val themeId = extras?.themeId ?: "default"
    val customBgType = extras?.customBgType ?: "theme"
    val customBgArgb = extras?.customBgColorArgb ?: 0L
    val customBgFile = extras?.customBgImageFileName.orEmpty()
    val customTextArgb = extras?.customTextColorArgb ?: 0L
    val customTitleArgb = extras?.customTitleColorArgb ?: 0L

    val bgBitmap = remember(customBgType, customBgFile) {
        if (customBgType == "image" && customBgFile.isNotBlank()) {
            ProfileMediaStorage.loadLocalBitmap(context, customBgFile)
        } else null
    }
    val entryBitmap = remember(extras?.imageFileName) {
        val f = extras?.imageFileName.orEmpty()
        if (f.isNotBlank()) ProfileMediaStorage.loadLocalBitmap(context, f) else null
    }

    val themeDefaultBg = when (themeId) {
        "old_notebook" -> if (palette.isDark) Color(0xFF2D2419) else Color(0xFFF6E9CE)
        "modern_notebook" -> if (palette.isDark) Color(0xFF1D202C) else Color(0xFFFCFDFF)
        "napkin_note" -> if (palette.isDark) Color(0xFF272521) else Color(0xFFFFFDF4)
        "blog_post" -> palette.surface
        else -> palette.surface
    }

    val paperBg = if (customBgType == "color" && customBgArgb != 0L) {
        Color(customBgArgb)
    } else {
        themeDefaultBg
    }

    val bgLuma = 0.299f * paperBg.red + 0.587f * paperBg.green + 0.114f * paperBg.blue
    val isDarkPaper = if (bgBitmap != null) palette.isDark else bgLuma < 0.50f

    val effectiveTextColor = when {
        customTextArgb != 0L -> Color(customTextArgb)
        themeId == "old_notebook" -> if (isDarkPaper) Color(0xFFF3E4CA) else Color(0xFF422E1E)
        themeId == "napkin_note" -> if (isDarkPaper) Color(0xFFF5EFE6) else Color(0xFF3A342E)
        isDarkPaper -> Color(0xFFF5EFF7)
        else -> Color(0xFF2E2230)
    }

    val effectiveTitleColor = when {
        customTitleArgb != 0L -> Color(customTitleArgb)
        customTextArgb != 0L -> Color(customTextArgb)
        themeId == "old_notebook" -> if (isDarkPaper) Color(0xFFFFDFB0) else Color(0xFF5A371C)
        themeId == "modern_notebook" -> palette.primary
        themeId == "blog_post" -> palette.primary
        themeId == "napkin_note" -> if (isDarkPaper) Color(0xFFFFE7C8) else Color(0xFF6B4E37)
        else -> palette.textPrimary
    }

    val borderColor = when (themeId) {
        "old_notebook" -> if (isDarkPaper) Color(0xFF8C6A46) else Color(0xFFB79468)
        "modern_notebook" -> palette.primary.copy(alpha = 0.45f)
        "napkin_note" -> if (isDarkPaper) Color(0xFF7B7266) else Color(0xFFD5C9B6)
        "blog_post" -> palette.primary.copy(alpha = 0.55f)
        else -> (if (note.pinned) palette.primary else palette.secondary).copy(alpha = if (note.pinned) 0.7f else 0.3f)
    }

    val cardShape = when (themeId) {
        "old_notebook" -> RoundedCornerShape(10.dp)
        "modern_notebook" -> RoundedCornerShape(16.dp)
        "napkin_note" -> RoundedCornerShape(6.dp)
        "blog_post" -> RoundedCornerShape(20.dp)
        else -> RoundedCornerShape(20.dp)
    }

    val annotatedBody = remember(note.content, effectiveTextColor, palette.primary) {
        parseBbCodeToAnnotatedString(note.content, effectiveTextColor, palette.primary)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 700.dp)
            .testTag("journal_entry_${note.id}"),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = paperBg),
        border = if (themeId == "napkin_note") null else BorderStroke(if (note.pinned) 1.6.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (themeId == "blog_post") 3.dp else 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (bgBitmap != null) {
                Image(
                    bitmap = bgBitmap,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(paperBg.copy(alpha = 0.56f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        when (themeId) {
                            "old_notebook" -> {
                                val lineGap = 24.dp.toPx()
                                val lineColor = borderColor.copy(alpha = 0.25f)
                                var y = 58.dp.toPx()
                                while (y < size.height - 10.dp.toPx()) {
                                    drawLine(lineColor, Offset(14.dp.toPx(), y), Offset(size.width - 14.dp.toPx(), y), 1.dp.toPx())
                                    y += lineGap
                                }
                                val marginX = 28.dp.toPx()
                                drawLine(Color(0xFFC85A5A).copy(alpha = 0.42f), Offset(marginX, 0f), Offset(marginX, size.height), 1.4.dp.toPx())
                                val holeSpacing = 46.dp.toPx()
                                var hy = 28.dp.toPx()
                                while (hy < size.height - 20.dp.toPx()) {
                                    drawCircle(
                                        color = borderColor.copy(alpha = 0.35f),
                                        radius = 4.dp.toPx(),
                                        center = Offset(12.dp.toPx(), hy)
                                    )
                                    hy += holeSpacing
                                }
                            }
                            "modern_notebook" -> {
                                val dotGap = 18.dp.toPx()
                                val dotColor = palette.primary.copy(alpha = 0.16f)
                                var y = 48.dp.toPx()
                                while (y < size.height - 12.dp.toPx()) {
                                    var x = 18.dp.toPx()
                                    while (x < size.width - 14.dp.toPx()) {
                                        drawCircle(dotColor, radius = 1.2.dp.toPx(), center = Offset(x, y))
                                        x += dotGap
                                    }
                                    y += dotGap
                                }
                                drawRect(
                                    color = palette.primary.copy(alpha = 0.72f),
                                    topLeft = Offset(0f, 0f),
                                    size = Size(5.dp.toPx(), size.height)
                                )
                            }
                            "napkin_note" -> {
                                val inset = 5.dp.toPx()
                                drawRoundRect(
                                    color = borderColor.copy(alpha = 0.85f),
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - inset * 2, size.height - inset * 2),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                                val fold = 18.dp.toPx()
                                val path = Path().apply {
                                    moveTo(size.width - fold, size.height)
                                    lineTo(size.width, size.height - fold)
                                    lineTo(size.width - fold, size.height - fold)
                                    close()
                                }
                                drawPath(path, color = borderColor.copy(alpha = 0.45f))
                            }
                        }
                    }
            ) {
                if (themeId == "blog_post") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.primary.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFE57373)))
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFFB74D)))
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF81C784)))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "ronnie.diary/post",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = palette.primary
                            )
                        }
                        if (note.pinned) {
                            Text(
                                text = "DESTACADO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = palette.primary
                            )
                        }
                    }
                } else if (themeId == "default") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background((if (note.pinned) palette.primary else palette.secondary).copy(alpha = 0.65f))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (themeId == "old_notebook") 36.dp else 14.dp,
                            end = 14.dp,
                            top = 12.dp,
                            bottom = 14.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = if (themeId == "old_notebook") FontFamily.Serif else MaterialTheme.typography.titleSmall.fontFamily
                                ),
                                color = effectiveTitleColor
                            )
                            if (!extras?.subtitle.isNullOrBlank()) {
                                Text(
                                    text = extras?.subtitle.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (customTextArgb != 0L) effectiveTextColor.copy(alpha = 0.8f) else palette.primary
                                )
                            }
                        }
                        if (onEditStyle != null) {
                            IconButton(onClick = onEditStyle) {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = "Estilo de entrada",
                                    tint = palette.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        if (onTogglePin != null) {
                            IconButton(onClick = onTogglePin) {
                                Icon(
                                    imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                    contentDescription = "Fijar entrada",
                                    tint = palette.primary
                                )
                            }
                        }
                        if (onDelete != null) {
                            IconButton(onClick = onDelete) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Eliminar entrada",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    if (entryBitmap != null) {
                        Image(
                            bitmap = entryBitmap,
                            contentDescription = "Imagen del diario",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (note.content.isNotBlank()) {
                        Text(
                            text = annotatedBody,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = if (themeId == "old_notebook") FontFamily.Serif else MaterialTheme.typography.bodySmall.fontFamily,
                                lineHeight = 19.sp
                            ),
                            color = effectiveTextColor
                        )
                    }

                    val stickerIds = extras?.stickerIds.orEmpty()
                    if (stickerIds.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            stickerIds.mapNotNull { JournalStickerCatalog.byId(it) }.forEach { st ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(st.badgeColorHex).copy(alpha = if (isDarkPaper) 0.30f else 0.78f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(st.emoji, fontSize = 13.sp)
                                        Text(
                                            text = st.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isDarkPaper) Color(0xFFF5EFF7) else Color(0xFF4A3147)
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
