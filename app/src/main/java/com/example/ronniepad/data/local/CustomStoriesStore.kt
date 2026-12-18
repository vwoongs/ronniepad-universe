package com.example.ronniepad.data.local

import android.content.Context
import android.util.Log
import com.example.ronniepad.model.StoryChoiceDef
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.model.StoryNodeDef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object AdminConfig {
    private val adminEmails: Set<String> = setOf("semprunveronica77@gmail.com")

    fun isAdminEmail(email: String?): Boolean =
        email?.trim()?.lowercase() in adminEmails
}

data class CreatorEpisodeRecord(
    val companionId: String,
    val branchSlot: String, // "main", "branch_a", "branch_b", "finale"
    val episode: StoryEpisodeDef
)

/**
 * Almacén de Estudio Creadora (estilo Wattpad) exclusivo de Admin para crear, editar y borrar
 * episodios principales y ramificaciones sin modificar el código Kotlin base.
 */
class CustomStoriesStore(appContext: Context) {
    private val file = File(appContext.filesDir, "ronniepad_creator_episodes.json")
    private val hiddenFile = File(appContext.filesDir, "ronniepad_creator_hidden.json")

    private val _records = MutableStateFlow(load())
    val records: StateFlow<List<CreatorEpisodeRecord>> = _records.asStateFlow()

    private val _hiddenEpisodeIds = MutableStateFlow(loadHiddenIds())
    val hiddenEpisodeIds: StateFlow<Set<String>> = _hiddenEpisodeIds.asStateFlow()

    fun episodesFor(companionId: String): List<CreatorEpisodeRecord> =
        _records.value.filter { it.companionId == companionId }

    fun saveOrUpdateEpisode(
        editingEpisodeId: String?,
        companionId: String,
        branchSlot: String,
        title: String,
        subtitle: String,
        unlockSpecialCoins: Int,
        requiredAffinityLevel: Int,
        nodes: List<StoryNodeDef>
    ): CreatorEpisodeRecord {
        val id = editingEpisodeId?.takeIf { it.isNotBlank() }
            ?: "custom_${companionId}_${System.currentTimeMillis()}"
        val isBranchB = branchSlot == "branch_b"
        val isFinale = branchSlot == "finale"
        val ep = StoryEpisodeDef(
            id = id,
            title = title.trim().ifEmpty { "Capítulo Extra ♡" },
            subtitle = subtitle.trim().ifEmpty { "Publicado desde Studio Creadora" },
            isBranchB = isBranchB,
            unlockSpecialCoins = unlockSpecialCoins.coerceAtLeast(0),
            requiredAffinityLevel = requiredAffinityLevel.coerceIn(1, 100),
            isTrueRouteFinale = isFinale,
            nodes = nodes.ifEmpty {
                listOf(
                    StoryNodeDef(
                        id = "n1",
                        speaker = "Ronnie",
                        text = "Un momento especial escrito desde tu Estudio Creadora.",
                        nextNodeId = null
                    )
                )
            }
        )
        val record = CreatorEpisodeRecord(companionId = companionId, branchSlot = branchSlot, episode = ep)
        val existingIdx = _records.value.indexOfFirst { it.episode.id == id }
        val next = if (existingIdx >= 0) {
            _records.value.toMutableList().apply { set(existingIdx, record) }
        } else {
            _records.value + record
        }
        save(next)
        if (id in _hiddenEpisodeIds.value) {
            saveHiddenIds(_hiddenEpisodeIds.value - id)
        }
        return record
    }

    fun publishEpisode(
        companionId: String,
        branchSlot: String,
        title: String,
        subtitle: String,
        unlockSpecialCoins: Int,
        requiredAffinityLevel: Int,
        nodes: List<StoryNodeDef>
    ): CreatorEpisodeRecord = saveOrUpdateEpisode(
        editingEpisodeId = null,
        companionId = companionId,
        branchSlot = branchSlot,
        title = title,
        subtitle = subtitle,
        unlockSpecialCoins = unlockSpecialCoins,
        requiredAffinityLevel = requiredAffinityLevel,
        nodes = nodes
    )

    fun deleteEpisode(episodeId: String) {
        val next = _records.value.filterNot { it.episode.id == episodeId }
        if (next.size != _records.value.size) {
            save(next)
        }
        if (!episodeId.startsWith("custom_")) {
            saveHiddenIds(_hiddenEpisodeIds.value + episodeId)
        }
    }

    fun restoreHiddenEpisode(episodeId: String) {
        saveHiddenIds(_hiddenEpisodeIds.value - episodeId)
    }

    fun exportAsJson(): String = serialize(_records.value).toString(2)

    fun reloadFromDisk() {
        _records.value = load()
        _hiddenEpisodeIds.value = loadHiddenIds()
    }

    private fun save(list: List<CreatorEpisodeRecord>) {
        _records.value = list
        try {
            file.writeText(serialize(list).toString())
            com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.notifyCreatorStoriesChanged()
        } catch (e: Exception) {
            Log.e("CustomStoriesStore", "Failed writing custom episodes", e)
        }
    }

    private fun saveHiddenIds(ids: Set<String>) {
        _hiddenEpisodeIds.value = ids
        try {
            val arr = JSONArray().apply { ids.forEach { put(it) } }
            hiddenFile.writeText(arr.toString())
            com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.notifyCreatorStoriesChanged()
        } catch (e: Exception) {
            Log.e("CustomStoriesStore", "Failed writing hidden episode ids", e)
        }
    }

    private fun loadHiddenIds(): Set<String> {
        if (!hiddenFile.exists()) return emptySet()
        return try {
            val arr = JSONArray(hiddenFile.readText())
            (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }.toSet()
        } catch (e: Exception) {
            Log.w("CustomStoriesStore", "Failed reading hidden episode ids", e)
            emptySet()
        }
    }

    private fun serialize(list: List<CreatorEpisodeRecord>): JSONArray = JSONArray().apply {
        list.forEach { rec ->
            val ep = rec.episode
            put(JSONObject().apply {
                put("companionId", rec.companionId)
                put("branchSlot", rec.branchSlot)
                put("id", ep.id)
                put("title", ep.title)
                put("subtitle", ep.subtitle)
                put("isBranchB", ep.isBranchB)
                put("unlockSpecialCoins", ep.unlockSpecialCoins)
                put("requiredAffinityLevel", ep.requiredAffinityLevel)
                put("isTrueRouteFinale", ep.isTrueRouteFinale)
                put("nodes", JSONArray().apply {
                    ep.nodes.forEach { n ->
                        put(JSONObject().apply {
                            put("id", n.id)
                            put("speaker", n.speaker)
                            put("text", n.text)
                            put("useHappyPortrait", n.useHappyPortrait)
                            put("frameType", n.frameType)
                            put("speakerAvatarType", n.speakerAvatarType)
                            put("characterId", n.characterId)
                            put("outfitId", n.outfitId)
                            put("expressionId", n.expressionId)
                            put("nextNodeId", n.nextNodeId ?: "")
                            put("choices", JSONArray().apply {
                                n.choices.forEach { c ->
                                    put(JSONObject().apply {
                                        put("id", c.id)
                                        put("label", c.label)
                                        put("nextNodeId", c.nextNodeId)
                                        put("affinityDelta", c.affinityDelta)
                                    })
                                }
                            })
                        })
                    }
                })
            })
        }
    }

    private fun load(): List<CreatorEpisodeRecord> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                val nodesArr = o.optJSONArray("nodes") ?: JSONArray()
                val nodes = (0 until nodesArr.length()).map { nIdx ->
                    val no = nodesArr.getJSONObject(nIdx)
                    val chArr = no.optJSONArray("choices") ?: JSONArray()
                    val choices = (0 until chArr.length()).map { cIdx ->
                        val co = chArr.getJSONObject(cIdx)
                        StoryChoiceDef(
                            id = co.optString("id"),
                            label = co.optString("label"),
                            nextNodeId = co.optString("nextNodeId"),
                            affinityDelta = co.optInt("affinityDelta", 10)
                        )
                    }
                    val rawNext = no.optString("nextNodeId", "")
                    val happy = no.optBoolean("useHappyPortrait", false)
                    StoryNodeDef(
                        id = no.optString("id"),
                        speaker = no.optString("speaker"),
                        text = no.optString("text"),
                        useHappyPortrait = happy,
                        choices = choices,
                        nextNodeId = rawNext.ifBlank { null },
                        frameType = no.optString("frameType", "dialogue").ifBlank { "dialogue" },
                        speakerAvatarType = no.optString("speakerAvatarType", "auto").ifBlank { "auto" },
                        characterId = no.optString("characterId", ""),
                        outfitId = no.optString("outfitId", ""),
                        expressionId = no.optString("expressionId", if (happy) "happy" else "neutral").ifBlank { "neutral" }
                    )
                }
                CreatorEpisodeRecord(
                    companionId = o.optString("companionId", "jasper"),
                    branchSlot = o.optString("branchSlot", "main"),
                    episode = StoryEpisodeDef(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        subtitle = o.optString("subtitle"),
                        isBranchB = o.optBoolean("isBranchB", false),
                        unlockSpecialCoins = o.optInt("unlockSpecialCoins", 0),
                        requiredAffinityLevel = o.optInt("requiredAffinityLevel", 1),
                        isTrueRouteFinale = o.optBoolean("isTrueRouteFinale", false),
                        nodes = nodes
                    )
                )
            }
        } catch (e: Exception) {
            Log.w("CustomStoriesStore", "Failed reading custom episodes", e)
            emptyList()
        }
    }
}
