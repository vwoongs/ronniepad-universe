package com.example.ronniepad.data.local

import android.content.Context
import android.util.Log
import com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CommunitySocialLink(
    val id: String,
    val label: String,
    val handle: String,
    val url: String,
    val platform: String = "link" // "instagram", "tiktok", "x", "youtube", "discord", "web", "link"
)

data class CommunityConfigState(
    val title: String = "Ronniepad ♡ — \"A little space for all the things you love.\"",
    val subtitle: String = "Un refugio visual pastel donde coleccionas momentos con Jasper, Johannes, June, Jiwan, Dante y J.T. ♡",
    val links: List<CommunitySocialLink> = CommunityLinksDefaults.defaultLinks
)

object CommunityLinksDefaults {
    val defaultLinks: List<CommunitySocialLink> = listOf(
        CommunitySocialLink(
            id = "social_instagram",
            label = "Instagram",
            handle = "@ronniepad.app",
            url = "",
            platform = "instagram"
        ),
        CommunitySocialLink(
            id = "social_tiktok",
            label = "TikTok",
            handle = "@ronniepad",
            url = "",
            platform = "tiktok"
        ),
        CommunitySocialLink(
            id = "social_x",
            label = "X / Twitter",
            handle = "@ronniepad",
            url = "",
            platform = "x"
        ),
        CommunitySocialLink(
            id = "social_youtube",
            label = "YouTube",
            handle = "Ronniepad",
            url = "",
            platform = "youtube"
        )
    )

    fun sanitizeHttpsUrl(raw: String): String {
        val trimmed = raw.trim().take(300)
        if (trimmed.isEmpty()) return ""
        val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) trimmed else "https://$trimmed"
        val normalized = if (withScheme.startsWith("http://", ignoreCase = true)) {
            "https://" + withScheme.removePrefix("http://").removePrefix("HTTP://")
        } else {
            withScheme
        }
        return if (normalized.matches(Regex("^https://[^\\s]+$"))) normalized else ""
    }
}

/**
 * Local mirror of the global "Comunidad Ronniepad ♡" social buttons and intro text.
 * Any authenticated user receives updates from `/globalConfig/community`; only Admin can push edits.
 */
class CommunityLinksStore(appContext: Context) {
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<CommunityConfigState> = _state.asStateFlow()

    fun reloadFromDisk() {
        _state.value = load()
    }

    fun updateHeader(title: String, subtitle: String) {
        val next = _state.value.copy(
            title = title.trim().take(80).ifBlank { CommunityConfigState().title },
            subtitle = subtitle.trim().take(260)
        )
        save(next)
    }

    fun saveOrUpdateLink(
        editingId: String?,
        label: String,
        handle: String,
        url: String,
        platform: String
    ) {
        val cleanLabel = label.trim().take(40)
        if (cleanLabel.isEmpty()) return
        val safeUrl = CommunityLinksDefaults.sanitizeHttpsUrl(url)
        val safePlatform = platform.trim().lowercase().take(20).ifBlank { "link" }
        val id = editingId?.takeIf { it.isNotBlank() }
            ?: "social_${UUID.randomUUID().toString().take(10)}"
        val item = CommunitySocialLink(
            id = id,
            label = cleanLabel,
            handle = handle.trim().take(60),
            url = safeUrl,
            platform = safePlatform
        )
        val current = _state.value.links
        val idx = current.indexOfFirst { it.id == id }
        val nextLinks = if (idx >= 0) {
            current.toMutableList().apply { set(idx, item) }
        } else {
            current + item
        }.take(20)
        save(_state.value.copy(links = nextLinks))
    }

    fun deleteLink(linkId: String) {
        val nextLinks = _state.value.links.filterNot { it.id == linkId }
        save(_state.value.copy(links = nextLinks))
    }

    fun serializeLinksJson(links: List<CommunitySocialLink> = _state.value.links): String {
        val arr = JSONArray()
        links.forEach { l ->
            arr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("label", l.label)
                    put("handle", l.handle)
                    put("url", l.url)
                    put("platform", l.platform)
                }
            )
        }
        return arr.toString()
    }

    fun exportAsJson(): String = JSONObject().apply {
        put("title", _state.value.title)
        put("subtitle", _state.value.subtitle)
        put("links", JSONArray(serializeLinksJson(_state.value.links)))
    }.toString(2)

    private fun save(next: CommunityConfigState) {
        _state.value = next
        prefs.edit()
            .putString(KEY_TITLE, next.title)
            .putString(KEY_SUBTITLE, next.subtitle)
            .putString(KEY_LINKS_JSON, serializeLinksJson(next.links))
            .apply()
        RonniepadCloudSyncSignals.notifyCommunityConfigChanged()
    }

    private fun load(): CommunityConfigState {
        val default = CommunityConfigState()
        val title = prefs.getString(KEY_TITLE, null)?.takeIf { it.isNotBlank() } ?: default.title
        val subtitle = prefs.getString(KEY_SUBTITLE, null) ?: default.subtitle
        val rawLinks = prefs.getString(KEY_LINKS_JSON, null)
        val links = if (rawLinks.isNullOrBlank()) {
            CommunityLinksDefaults.defaultLinks
        } else {
            parseLinksJson(rawLinks)
        }
        return CommunityConfigState(title = title, subtitle = subtitle, links = links)
    }

    companion object {
        const val PREFS_NAME = "ronniepad_community_links"
        const val KEY_TITLE = "community_title"
        const val KEY_SUBTITLE = "community_subtitle"
        const val KEY_LINKS_JSON = "community_links_json"

        fun parseLinksJson(raw: String): List<CommunitySocialLink> {
            return try {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length().coerceAtMost(20)) {
                        val o = arr.optJSONObject(i) ?: continue
                        val id = o.optString("id", "").ifBlank { "social_$i" }
                        val label = o.optString("label", "").trim().take(40)
                        if (label.isEmpty()) continue
                        add(
                            CommunitySocialLink(
                                id = id,
                                label = label,
                                handle = o.optString("handle", "").trim().take(60),
                                url = CommunityLinksDefaults.sanitizeHttpsUrl(o.optString("url", "")),
                                platform = o.optString("platform", "link").trim().lowercase().take(20).ifBlank { "link" }
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w("CommunityLinksStore", "Failed parsing links json", e)
                CommunityLinksDefaults.defaultLinks
            }
        }
    }
}
