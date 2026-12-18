package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ronniepad.data.catalog.PomodoroVnChoice
import com.example.ronniepad.data.catalog.PomodoroVnEncounter
import com.example.ronniepad.model.AffinityDialogueRank
import com.example.ronniepad.ui.theme.LocalRonniepadPalette

enum class PomodoroBubbleKind {
    SPEECH, THOUGHT
}

@Composable
fun PomodoroSpeechBubble(
    speakerName: String,
    rank: AffinityDialogueRank?,
    text: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val fill = palette.surface.copy(alpha = 0.95f)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tail pointing up toward the character
        Canvas(modifier = Modifier.size(width = 24.dp, height = 11.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = path, color = fill)
            drawLine(accentColor.copy(alpha = 0.7f), Offset(0f, size.height), Offset(size.width / 2f, 0f), strokeWidth = 2.5f)
            drawLine(accentColor.copy(alpha = 0.7f), Offset(size.width / 2f, 0f), Offset(size.width, size.height), strokeWidth = 2.5f)
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onClick)
                .testTag("pomodoro_speech_bubble"),
            shape = RoundedCornerShape(22.dp),
            color = fill,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
            shadowElevation = 5.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = speakerName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                        if (rank != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accentColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = rank.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "\"$text\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun PomodoroThoughtCloud(
    speakerName: String,
    text: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    val cloudFill = palette.surface.copy(alpha = 0.94f)
    val cloudBorder = accentColor.copy(alpha = 0.52f)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ascending small thought dots leading up to character
        Canvas(modifier = Modifier.size(width = 48.dp, height = 22.dp)) {
            drawCircle(
                color = cloudFill,
                radius = 4.dp.toPx(),
                center = Offset(size.width * 0.58f, 5.dp.toPx())
            )
            drawCircle(
                color = cloudBorder,
                radius = 4.dp.toPx(),
                center = Offset(size.width * 0.58f, 5.dp.toPx()),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = cloudFill,
                radius = 6.5.dp.toPx(),
                center = Offset(size.width * 0.45f, 15.dp.toPx())
            )
            drawCircle(
                color = cloudBorder,
                radius = 6.5.dp.toPx(),
                center = Offset(size.width * 0.45f, 15.dp.toPx()),
                style = Stroke(width = 2f)
            )
        }

        // Scalloped cloud container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .clickable(onClick = onClick)
                .testTag("pomodoro_thought_cloud")
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val r = size.height * 0.42f
                // Soft fluffy cloud bumps across top & sides
                drawCircle(color = cloudBorder, radius = r * 0.58f, center = Offset(size.width * 0.16f, r * 0.48f))
                drawCircle(color = cloudBorder, radius = r * 0.72f, center = Offset(size.width * 0.38f, r * 0.40f))
                drawCircle(color = cloudBorder, radius = r * 0.70f, center = Offset(size.width * 0.64f, r * 0.42f))
                drawCircle(color = cloudBorder, radius = r * 0.56f, center = Offset(size.width * 0.85f, r * 0.50f))
                drawRoundRect(
                    color = cloudBorder,
                    topLeft = Offset(0f, r * 0.25f),
                    size = Size(size.width, size.height - r * 0.25f),
                    cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx())
                )

                val inset = 2.dp.toPx()
                drawCircle(color = cloudFill, radius = r * 0.58f - inset, center = Offset(size.width * 0.16f, r * 0.48f))
                drawCircle(color = cloudFill, radius = r * 0.72f - inset, center = Offset(size.width * 0.38f, r * 0.40f))
                drawCircle(color = cloudFill, radius = r * 0.70f - inset, center = Offset(size.width * 0.64f, r * 0.42f))
                drawCircle(color = cloudFill, radius = r * 0.56f - inset, center = Offset(size.width * 0.85f, r * 0.50f))
                drawRoundRect(
                    color = cloudFill,
                    topLeft = Offset(inset, r * 0.25f + inset),
                    size = Size(size.width - inset * 2, size.height - r * 0.25f - inset * 2),
                    cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx())
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Cloud,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "$speakerName está pensando...",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun PomodoroVnChoiceCard(
    speakerName: String,
    encounter: PomodoroVnEncounter,
    accentColor: Color,
    onSelectChoice: (PomodoroVnChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRonniepadPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pomodoro_vn_encounter"),
        shape = RoundedCornerShape(22.dp),
        color = palette.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, accentColor),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor
            ) {
                Text(
                    text = "$speakerName ♡",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Text(
                text = encounter.prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            encounter.choices.forEachIndexed { idx, ch ->
                Button(
                    onClick = { onSelectChoice(ch) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pomodoro_vn_choice_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.surfaceVariant.copy(alpha = 0.85f),
                        contentColor = palette.textPrimary
                    ),
                    border = BorderStroke(1.2.dp, accentColor)
                ) {
                    Text(
                        text = ch.label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
