package com.example.ronniepad.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.local.MyworldTweet
import com.example.ronniepad.data.local.ProfileMediaStorage
import com.example.ronniepad.data.local.ScriptedReplyRule
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.UserStateDoc
import com.example.ronniepad.ui.theme.LocalRonniepadBoyColors
import com.example.ronniepad.ui.theme.LocalRonniepadPalette
import com.example.ronniepad.ui.theme.MintSuccess
import com.example.ronniepad.ui.theme.effectiveColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class MyworldThreadData(
    val root: MyworldTweet,
    val replies: List<MyworldTweet>
)

fun computeMyworldThread(tweets: List<MyworldTweet>, anchorTweetId: String): MyworldThreadData? {
    val byId = tweets.associateBy { it.id }
    val start = byId[anchorTweetId] ?: return null

    // Walk up replyToTweetId safely to find root tweet
    var root = start
    val visitedUp = mutableSetOf(root.id)
    while (root.replyToTweetId != null) {
        val parent = byId[root.replyToTweetId] ?: break
        if (!visitedUp.add(parent.id)) break
        root = parent
    }

    // BFS downward to gather every descendant reply
    val childrenMap = tweets
        .filter { !it.replyToTweetId.isNullOrBlank() }
        .groupBy { it.replyToTweetId!! }

    val replies = mutableListOf<MyworldTweet>()
    val queue = ArrayDeque<String>()
    val visitedDown = mutableSetOf(root.id)
    queue.add(root.id)
    while (queue.isNotEmpty()) {
        val currentId = queue.removeFirst()
        val children = childrenMap[currentId].orEmpty()
        for (child in children) {
            if (visitedDown.add(child.id)) {
                replies += child
                queue.add(child.id)
            }
        }
    }

    return MyworldThreadData(
        root = root,
        replies = replies.sortedBy { it.createdAtEpochMs }
    )
}

fun countThreadDescendants(tweets: List<MyworldTweet>, rootId: String): Int {
    val childrenMap = tweets
        .filter { !it.replyToTweetId.isNullOrBlank() }
        .groupBy { it.replyToTweetId!! }

    var count = 0
    val queue = ArrayDeque<String>()
    val visited = mutableSetOf(rootId)
    queue.add(rootId)
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        for (child in childrenMap[current].orEmpty()) {
            if (visited.add(child.id)) {
                count++
                queue.add(child.id)
            }
        }
    }
    return count
}

@Composable
fun MyworldThreadDialog(
    thread: MyworldThreadData,
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    customAvatars: Map<String, String>,
    onAuthorClick: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onReply: (tweetId: String, replyText: String, boyName: String, boyId: String, affinityGain: Long, optionIndex: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val itemsList = remember(thread) { listOf(thread.root) + thread.replies }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
                .testTag("myworld_thread_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forum,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Hilo en Myworld",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (thread.replies.isEmpty()) "Sin respuestas aún" else "${thread.replies.size} respuesta(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_thread_dialog")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar hilo", tint = palette.textSecondary)
                    }
                }
                HorizontalDivider(color = palette.border)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp)
                ) {
                    itemsIndexed(itemsList, key = { _, t -> t.id }) { index, itemTweet ->
                        val isRoot = index == 0
                        val hasNext = index < itemsList.lastIndex
                        val scheduledPending = if (isRoot) {
                            itemTweet.scriptedReplies.count { !it.triggered && it.triggerType == "after_delay" }
                        } else 0

                        ThreadNodeItem(
                            tweet = itemTweet,
                            isRoot = isRoot,
                            showConnectorBelow = hasNext,
                            scheduledPendingCount = scheduledPending,
                            user = user,
                            companionsProgress = companionsProgress,
                            customAvatars = customAvatars,
                            onAuthorClick = onAuthorClick,
                            onToggleLike = { onToggleLike(itemTweet.id) },
                            onToggleBookmark = { onToggleBookmark(itemTweet.id) },
                            onSelectReplyOption = { opt, gain, optIdx ->
                                val boyName = CompanionsCatalog.byId(itemTweet.authorId).name
                                onReply(itemTweet.id, opt, boyName, itemTweet.authorId, gain, optIdx)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadNodeItem(
    tweet: MyworldTweet,
    isRoot: Boolean,
    showConnectorBelow: Boolean,
    scheduledPendingCount: Int,
    user: UserStateDoc,
    companionsProgress: Map<String, CompanionProgressDoc>,
    customAvatars: Map<String, String>,
    onAuthorClick: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSelectReplyOption: (String, Long, Int) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    val context = LocalContext.current
    val boyColors = LocalRonniepadBoyColors.current

    val comp = remember(tweet.authorId) { CompanionsCatalog.companions.firstOrNull { it.id == tweet.authorId } }
    val compColor = comp?.effectiveColor()
    val npcColor = remember(tweet.authorId, tweet.authorType) {
        if (tweet.authorType == "npc") CompanionsCatalog.npcById(tweet.authorId)?.effectiveColor() else null
    }
    val authorName = remember(tweet.authorId, tweet.authorType, user.displayName) {
        when (tweet.authorType) {
            "boy" -> (comp ?: CompanionsCatalog.byId(tweet.authorId)).name
            "npc" -> CompanionsCatalog.npcById(tweet.authorId)?.name ?: "Vecino"
            "news" -> "CozyNews"
            else -> user.displayName
        }
    }
    val accentColor = remember(tweet.authorType, compColor, npcColor, palette.primary, palette.secondary) {
        when (tweet.authorType) {
            "boy" -> compColor ?: comp?.signatureColor ?: palette.primary
            "npc" -> npcColor ?: palette.primary
            "news" -> palette.secondary
            else -> palette.primary
        }
    }
    val fallbackRes = remember(tweet.authorType, comp, tweet.authorId) {
        when (tweet.authorType) {
            "boy" -> (comp ?: CompanionsCatalog.byId(tweet.authorId)).portraitRes
            "npc" -> CompanionsCatalog.npcById(tweet.authorId)?.avatarRes ?: R.drawable.img_npc_mika
            "news" -> R.drawable.img_gift_box
            else -> 0
        }
    }
    val customAvatar = customAvatars[tweet.authorId]
    val (resolvedBmp, resolvedRes) = remember(customAvatar, comp, fallbackRes) {
        if (comp != null) {
            resolveBoyAvatar(context, comp, customAvatar)
        } else {
            val bmp = if (!customAvatar.isNullOrBlank()) ProfileMediaStorage.loadLocalBitmap(context, customAvatar) else null
            bmp to (if (bmp == null) fallbackRes else 0)
        }
    }

    val authorHandle = if (tweet.authorType == "ronnie") "@${user.username}" else "@${tweet.authorId}"
    val timeLabel = remember(tweet.createdAtEpochMs) {
        val diffMs = (System.currentTimeMillis() - tweet.createdAtEpochMs).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        val hours = mins / 60L
        val days = hours / 24L
        when {
            mins < 1L -> "Ahora"
            mins < 60L -> "${mins}m"
            hours < 24L -> "${hours}h"
            days < 7L -> "${days}d"
            else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(tweet.createdAtEpochMs))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left avatar + vertical thread connector rail
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(42.dp).fillMaxHeight()
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.2f),
                modifier = Modifier
                    .size(if (isRoot) 42.dp else 36.dp)
                    .clip(CircleShape)
                    .clickable { onAuthorClick(tweet.authorId) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (tweet.authorType == "ronnie") {
                        ProfileAvatarImage(user = user, size = if (isRoot) 42.dp else 36.dp, borderColor = palette.primary)
                    } else if (resolvedBmp != null) {
                        Image(bitmap = resolvedBmp, contentDescription = authorName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else if (resolvedRes > 0) {
                        Image(painter = painterResource(id = resolvedRes), contentDescription = authorName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = accentColor)
                    }
                }
            }
            if (showConnectorBelow) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .width(2.dp)
                        .weight(1f)
                        .background(palette.border, RoundedCornerShape(999.dp))
                )
            }
        }

        // Right post content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showConnectorBelow) 14.dp else 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = authorName,
                    style = if (isRoot) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onAuthorClick(tweet.authorId) }
                )
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "$authorHandle · $timeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (tweet.tag.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "#${tweet.tag}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (tweet.body.isNotBlank()) {
                Text(
                    text = tweet.body
                        .replace("{{@player}}", "@${user.username}")
                        .replace(Regex("(?i)@ronnie(?![A-Za-z0-9_.])"), "@${user.username}"),
                    style = if (isRoot) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary
                )
            }

            if (tweet.authorType == "boy" && !tweet.hasReplied && tweet.replyOptions.isNotEmpty() && isRoot) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Responder en el hilo:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    tweet.replyOptions.forEachIndexed { idx, opt ->
                        val gain = tweet.replyAffinities.getOrNull(idx) ?: 15L
                        OutlinedButton(
                            onClick = { onSelectReplyOption(opt, gain, idx) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (scheduledPendingCount > 0 && isRoot) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(13.dp))
                    Text(
                        text = "Podría haber más respuestas en camino...",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleLike)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (tweet.likedByRonnie) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Me gusta",
                        tint = if (tweet.likedByRonnie) palette.primary else palette.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${tweet.likesCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tweet.likedByRonnie) palette.primary else palette.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onToggleBookmark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tweet.bookmarkedByRonnie) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Guardar favorito",
                        tint = if (tweet.bookmarkedByRonnie) palette.primary else palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScriptedRepliesAdminEditor(
    availableAuthors: List<Triple<String, String, String>>,
    hasReplyOptions: List<String>,
    rules: List<ScriptedReplyRule>,
    onRulesChange: (List<ScriptedReplyRule>) -> Unit
) {
    val palette = LocalRonniepadPalette.current
    var draftAuthorId by remember { mutableStateOf(availableAuthors.firstOrNull()?.first ?: "dante") }
    var draftAuthorType by remember { mutableStateOf(availableAuthors.firstOrNull()?.second ?: "boy") }
    var draftTriggerType by remember { mutableStateOf("on_any_reply") }
    var draftOptionIdx by remember { mutableIntStateOf(0) }
    var draftDelayMins by remember { mutableStateOf("5") }
    var draftDelayFrom by remember { mutableStateOf("post") }
    var draftBody by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                Text(
                    text = "Respuestas programadas de personajes / NPCs (${rules.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary
                )
            }

            if (rules.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rules.forEach { rule ->
                        val triggerBadge = when (rule.triggerType) {
                            "on_option" -> "Si elige Opción ${rule.triggerOptionIndex + 1}"
                            "after_delay" -> "Tras ${rule.delayMinutes}m (${if (rule.delayFrom == "reply") "tras respuesta" else "tras post"})"
                            else -> "Al responder"
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "@${rule.authorId} · $triggerBadge",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.primary
                                    )
                                    Text(
                                        text = rule.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onRulesChange(rules.filterNot { it.id == rule.id }) }
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar regla", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            Text("Personaje / NPC que responderá:", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                availableAuthors.forEach { (id, type, label) ->
                    FilterChip(
                        selected = draftAuthorId == id,
                        onClick = {
                            draftAuthorId = id
                            draftAuthorType = type
                        },
                        label = { Text(label.substringBefore(" (")) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text("Condición para disparar la respuesta:", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = draftTriggerType == "on_any_reply",
                    onClick = { draftTriggerType = "on_any_reply" },
                    label = { Text("Al responder") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                if (hasReplyOptions.isNotEmpty()) {
                    FilterChip(
                        selected = draftTriggerType == "on_option",
                        onClick = { draftTriggerType = "on_option" },
                        label = { Text("Opción específica") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                FilterChip(
                    selected = draftTriggerType == "after_delay",
                    onClick = { draftTriggerType = "after_delay" },
                    label = { Text("Tras tiempo") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            if (draftTriggerType == "on_option" && hasReplyOptions.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    hasReplyOptions.indices.forEach { idx ->
                        FilterChip(
                            selected = draftOptionIdx == idx,
                            onClick = { draftOptionIdx = idx },
                            label = { Text("Opción ${idx + 1}") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (draftTriggerType == "after_delay") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = draftDelayMins,
                        onValueChange = { draftDelayMins = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Minutos") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )
                    FilterChip(
                        selected = draftDelayFrom == "post",
                        onClick = { draftDelayFrom = "post" },
                        label = { Text("Desde post") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = draftDelayFrom == "reply",
                        onClick = { draftDelayFrom = "reply" },
                        label = { Text("Tras responder") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = draftBody,
                onValueChange = { draftBody = it.take(400) },
                placeholder = { Text("Escribe la respuesta del personaje/NPC...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            OutlinedButton(
                onClick = {
                    val clean = draftBody.trim()
                    if (clean.isNotBlank()) {
                        val rule = ScriptedReplyRule(
                            id = "sr_${UUID.randomUUID().toString().take(8)}",
                            authorId = draftAuthorId,
                            authorType = draftAuthorType,
                            body = clean,
                            triggerType = draftTriggerType,
                            triggerOptionIndex = if (draftTriggerType == "on_option") draftOptionIdx else -1,
                            delayMinutes = if (draftTriggerType == "after_delay") (draftDelayMins.toLongOrNull() ?: 5L).coerceAtLeast(1L) else 0L,
                            delayFrom = if (draftTriggerType == "after_delay") draftDelayFrom else "post"
                        )
                        onRulesChange(rules + rule)
                        draftBody = ""
                    }
                },
                enabled = draftBody.isNotBlank() && rules.size < 12,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Añadir respuesta al hilo")
            }
        }
    }
}
