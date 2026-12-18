package com.example.ronniepad.data.local

import android.content.Context
import com.example.ronniepad.data.catalog.CustomizationCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class JournalStickerDef(
    val id: String,
    val emoji: String,
    val label: String,
    val badgeColorHex: Long
)

data class JournalEntryExtras(
    val subtitle: String = "",
    val stickerIds: List<String> = emptyList(),
    val imageFileName: String = "",
    val themeId: String = "default",        // "default", "blog_post", "old_notebook", "modern_notebook", "napkin_note"
    val customBgType: String = "theme",     // "theme", "color", "image"
    val customBgColorArgb: Long = 0L,
    val customBgImageFileName: String = "",
    val customTextColorArgb: Long = 0L,
    val customTitleColorArgb: Long = 0L
) {
    fun hasAnyExtras(): Boolean =
        subtitle.isNotBlank() ||
            stickerIds.isNotEmpty() ||
            imageFileName.isNotBlank() ||
            themeId != "default" ||
            customBgType != "theme" ||
            customBgColorArgb != 0L ||
            customBgImageFileName.isNotBlank() ||
            customTextColorArgb != 0L ||
            customTitleColorArgb != 0L
}

object JournalStickerCatalog {
    val stickers: List<JournalStickerDef> = CustomizationCatalog.stickers.map {
        JournalStickerDef(it.id, it.emoji, it.name, it.bgHex)
    } + listOf(
        JournalStickerDef("j_heart", "💖", "Corazón", 0xFFFCE7F3),
        JournalStickerDef("j_coffee", "☕", "Café", 0xFFEDE0D4),
        JournalStickerDef("j_music", "🎧", "Música", 0xFFE0E7FF),
        JournalStickerDef("j_moon", "🌙", "Noche", 0xFFF3E8FF),
        JournalStickerDef("j_study", "📚", "Estudio", 0xFFDCFCE7),
        JournalStickerDef("j_sakura", "🌸", "Sakura", 0xFFFFE4E6)
    )

    fun byId(id: String): JournalStickerDef? = stickers.firstOrNull { it.id == id }
}

class JournalExtrasStore(context: Context) {
    private val prefs = context.getSharedPreferences("ronniepad_journal_extras", Context.MODE_PRIVATE)
    private val _extrasByNoteId = MutableStateFlow(readAll())
    val extrasByNoteId: StateFlow<Map<String, JournalEntryExtras>> = _extrasByNoteId.asStateFlow()

    private fun readAll(): Map<String, JournalEntryExtras> {
        val raw = prefs.getString(KEY_EXTRAS, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, JournalEntryExtras>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val noteId = keys.next()
                val obj = root.optJSONObject(noteId) ?: continue
                val stickerArr = obj.optJSONArray("stickers") ?: JSONArray()
                val stickers = buildList {
                    for (i in 0 until stickerArr.length()) {
                        val s = stickerArr.optString(i, "")
                        if (s.isNotBlank()) add(s)
                    }
                }
                result[noteId] = JournalEntryExtras(
                    subtitle = obj.optString("subtitle", ""),
                    stickerIds = stickers,
                    imageFileName = obj.optString("imageFileName", ""),
                    themeId = obj.optString("themeId", "default").ifBlank { "default" },
                    customBgType = obj.optString("customBgType", "theme").ifBlank { "theme" },
                    customBgColorArgb = obj.optLong("customBgColorArgb", 0L),
                    customBgImageFileName = obj.optString("customBgImageFileName", ""),
                    customTextColorArgb = obj.optLong("customTextColorArgb", 0L),
                    customTitleColorArgb = obj.optLong("customTitleColorArgb", 0L)
                )
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun reloadFromDisk() {
        _extrasByNoteId.value = readAll()
    }

    fun saveExtras(noteId: String, extras: JournalEntryExtras) {
        if (noteId.isBlank()) return
        val next = _extrasByNoteId.value.toMutableMap()
        next[noteId] = extras.copy(
            subtitle = extras.subtitle.trim().take(120),
            stickerIds = extras.stickerIds.distinct().take(6),
            themeId = extras.themeId.ifBlank { "default" },
            customBgType = extras.customBgType.ifBlank { "theme" }
        )
        persist(next)
    }

    fun removeExtras(noteId: String) {
        if (!_extrasByNoteId.value.containsKey(noteId)) return
        val next = _extrasByNoteId.value.toMutableMap()
        next.remove(noteId)
        persist(next)
    }

    private fun persist(map: Map<String, JournalEntryExtras>) {
        _extrasByNoteId.value = map
        val root = JSONObject()
        map.forEach { (noteId, ex) ->
            val obj = JSONObject().apply {
                put("subtitle", ex.subtitle)
                put("stickers", JSONArray(ex.stickerIds))
                put("imageFileName", ex.imageFileName)
                put("themeId", ex.themeId)
                put("customBgType", ex.customBgType)
                put("customBgColorArgb", ex.customBgColorArgb)
                put("customBgImageFileName", ex.customBgImageFileName)
                put("customTextColorArgb", ex.customTextColorArgb)
                put("customTitleColorArgb", ex.customTitleColorArgb)
            }
            root.put(noteId, obj)
        }
        prefs.edit().putString(KEY_EXTRAS, root.toString()).apply()
    }

    companion object {
        private const val KEY_EXTRAS = "journal_extras_json"
    }
}
