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

data class CreatorEpisodeRecord(
    val companionId: String,
    val branchSlot: String, // "main", "branch_a", "branch_b", "finale"
    val episode: StoryEpisodeDef
)

/**
 * Almacén de Estudio Creadora (estilo Wattpad) para publicar capítulos nuevos
 * sin modificar el código Kotlin base. Se puede exportar también como JSON.
 */
class CustomStoriesStore(appContext: Context) {
    private val file = File(appContext.filesDir, "ronniepad_creator_episodes.json")
    private val _records = MutableStateFlow(load())
    val records: StateFlow<List<CreatorEpisodeRecord>> = _records.asStateFlow()

    fun episodesFor(companionId: String): List<CreatorEpisodeRecord> =
        _records.value.filter { it.companionId == companionId }

    fun publishEpisode(
        companionId: String,
        branchSlot: String,
        title: String,
        subtitle: String,
        unlockSpecialCoins: Int,
        requiredAffinityLevel: Int,
        nodes: List<StoryNodeDef>
    ): CreatorEpisodeRecord {
        val id = "custom_${companionId}_${System.currentTimeMillis()}"
        val isBranchB = branchSlot == "branch_b"
        val isFinale = branchSlot == "finale"
        val ep = StoryEpisodeDef(
            id = id,
            title = title.trim().ifEmpty { "Capítulo Extra ♡" },
            subtitle = subtitle.trim().ifEmpty { "Publicado desde Studio Creadora" },
            isBranchB = isBranchB,
            unlockSpecialCoins = if (isBranchB) unlockSpecialCoins.coerceAtLeast(10) else 0,
            requiredAffinityLevel = requiredAffinityLevel.coerceIn(1, 20),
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
        val next = _records.value + record
        save(next)
        return record
    }

    fun deleteEpisode(episodeId: String) {
        val next = _records.value.filterNot { it.episode.id == episodeId }
        save(next)
    }

    fun exportAsJson(): String = serialize(_records.value).toString(2)

    private fun save(list: List<CreatorEpisodeRecord>) {
        _records.value = list
        try {
            file.writeText(serialize(list).toString())
        } catch (e: Exception) {
            Log.e("CustomStoriesStore", "Failed writing custom episodes", e)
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
                    StoryNodeDef(
                        id = no.optString("id"),
                        speaker = no.optString("speaker"),
                        text = no.optString("text"),
                        useHappyPortrait = no.optBoolean("useHappyPortrait", false),
                        choices = choices,
                        nextNodeId = rawNext.ifBlank { null }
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
