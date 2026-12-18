package com.example.ronniepad.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ProfileTwitterPost(
    val id: String,
    val body: String,
    val tag: String = "",
    val imageFileName: String = "",
    val imageFileNames: List<String> = emptyList(),
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val liked: Boolean = false,
    val likesCount: Int = 0,
    val reposted: Boolean = false,
    val repostsCount: Int = 0,
    val bookmarked: Boolean = false,
    val isPinned: Boolean = false
)

object ProfilePostsRules {
    const val BASE_POST_LIMIT = 5
    const val POSTS_PER_LEVEL = 5
    const val MAX_POST_CHARS = 280
    const val MAX_TAG_CHARS = 24

    fun maxPostsForLevel(playerLevel: Long): Int {
        val level = playerLevel.coerceIn(1L, 999L).toInt()
        return BASE_POST_LIMIT + (level - 1) * POSTS_PER_LEVEL
    }

    val suggestedTags: List<String> = listOf(
        "Pensamiento",
        "Mood ♡",
        "Estudio",
        "Diario",
        "Música",
        "Juego"
    )
}

class ProfilePostsStore(
    context: Context,
    userId: String
) {
    private val prefs = context.getSharedPreferences("ronniepad_profile_posts", Context.MODE_PRIVATE)
    private val storageKey = "posts_${userId.ifBlank { "guest" }}"

    private val _posts = MutableStateFlow(readAll())
    val posts: StateFlow<List<ProfileTwitterPost>> = _posts.asStateFlow()

    private fun readAll(): List<ProfileTwitterPost> {
        val raw = prefs.getString(storageKey, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").ifBlank { continue }
                    add(
                        ProfileTwitterPost(
                            id = id,
                            body = obj.optString("body", ""),
                            tag = obj.optString("tag", ""),
                            imageFileName = obj.optString("imageFileName", ""),
                            createdAtEpochMs = obj.optLong("createdAtEpochMs", 0L),
                            liked = obj.optBoolean("liked", false),
                            likesCount = obj.optInt("likesCount", 0),
                            reposted = obj.optBoolean("reposted", false),
                            repostsCount = obj.optInt("repostsCount", 0),
                            bookmarked = obj.optBoolean("bookmarked", false),
                            isPinned = obj.optBoolean("isPinned", false)
                        )
                    )
                }
            }.sortedWith(
                compareByDescending<ProfileTwitterPost> { it.isPinned }
                    .thenByDescending { it.createdAtEpochMs }
            )
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun reloadFromDisk() {
        _posts.value = readAll()
    }

    fun createPost(
        body: String,
        tag: String,
        imageFileName: String,
        maxAllowed: Int
    ): Boolean {
        val cleanBody = body.trim().take(ProfilePostsRules.MAX_POST_CHARS)
        val cleanTag = tag.trim().removePrefix("#").take(ProfilePostsRules.MAX_TAG_CHARS)
        if (cleanBody.isBlank() && imageFileName.isBlank()) return false
        val current = _posts.value
        if (current.size >= maxAllowed) return false

        val created = ProfileTwitterPost(
            id = "post_${UUID.randomUUID().toString().take(12)}",
            body = cleanBody,
            tag = cleanTag,
            imageFileName = imageFileName,
            createdAtEpochMs = System.currentTimeMillis()
        )
        persist(listOf(created) + current)
        return true
    }

    fun updatePost(
        postId: String,
        body: String,
        tag: String,
        imageFileName: String
    ): Boolean {
        val cleanBody = body.trim().take(ProfilePostsRules.MAX_POST_CHARS)
        val cleanTag = tag.trim().removePrefix("#").take(ProfilePostsRules.MAX_TAG_CHARS)
        if (cleanBody.isBlank() && imageFileName.isBlank()) return false

        var updated = false
        val next = _posts.value.map { post ->
            if (post.id == postId) {
                updated = true
                post.copy(
                    body = cleanBody,
                    tag = cleanTag,
                    imageFileName = imageFileName
                )
            } else post
        }
        if (updated) persist(next)
        return updated
    }

    fun deletePost(postId: String) {
        val next = _posts.value.filterNot { it.id == postId }
        if (next.size != _posts.value.size) {
            persist(next)
        }
    }

    fun togglePin(postId: String) {
        val next = _posts.value.map { post ->
            if (post.id == postId) post.copy(isPinned = !post.isPinned) else post
        }
        persist(next)
    }

    fun toggleLike(postId: String) {
        val next = _posts.value.map { post ->
            if (post.id == postId) {
                val nowLiked = !post.liked
                val nextCount = (post.likesCount + if (nowLiked) 1 else -1).coerceAtLeast(0)
                post.copy(liked = nowLiked, likesCount = nextCount)
            } else post
        }
        persist(next)
    }

    fun toggleRepost(postId: String) {
        val next = _posts.value.map { post ->
            if (post.id == postId) {
                val nowReposted = !post.reposted
                val nextCount = (post.repostsCount + if (nowReposted) 1 else -1).coerceAtLeast(0)
                post.copy(reposted = nowReposted, repostsCount = nextCount)
            } else post
        }
        persist(next)
    }

    fun toggleBookmark(postId: String) {
        val next = _posts.value.map { post ->
            if (post.id == postId) post.copy(bookmarked = !post.bookmarked) else post
        }
        persist(next)
    }

    private fun persist(list: List<ProfileTwitterPost>) {
        val sorted = list.sortedWith(
            compareByDescending<ProfileTwitterPost> { it.isPinned }
                .thenByDescending { it.createdAtEpochMs }
        )
        _posts.value = sorted
        val arr = JSONArray()
        sorted.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("body", p.body)
                    put("tag", p.tag)
                    put("imageFileName", p.imageFileName)
                    put("createdAtEpochMs", p.createdAtEpochMs)
                    put("liked", p.liked)
                    put("likesCount", p.likesCount)
                    put("reposted", p.reposted)
                    put("repostsCount", p.repostsCount)
                    put("bookmarked", p.bookmarked)
                    put("isPinned", p.isPinned)
                }
            )
        }
        prefs.edit().putString(storageKey, arr.toString()).apply()
    }
}
