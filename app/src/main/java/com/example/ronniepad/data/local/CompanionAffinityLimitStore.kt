package com.example.ronniepad.data.local

import android.content.Context
import kotlin.random.Random

/**
 * Tracks probabilistic affinity gains from companion dialogues on the Home Room screen.
 * Each companion is capped at [MAX_GAINS_PER_WINDOW] affinity-raising dialogues per rolling
 * [WINDOW_MS] (5 hours), persisted locally across restarts.
 */
class CompanionAffinityLimitStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    @Synchronized
    fun tryConsumeDialogueAffinityChance(
        companionId: String,
        nowMs: Long = System.currentTimeMillis(),
        rollProvider: () -> Float = { Random.nextFloat() }
    ): Boolean {
        val validTimestamps = readValidTimestamps(companionId, nowMs)
        if (validTimestamps.size >= MAX_GAINS_PER_WINDOW) {
            writeTimestamps(companionId, validTimestamps)
            return false
        }
        val triggered = rollProvider() < GAIN_PROBABILITY
        if (triggered) {
            writeTimestamps(companionId, validTimestamps + nowMs)
        } else {
            writeTimestamps(companionId, validTimestamps)
        }
        return triggered
    }

    @Synchronized
    fun remainingGainsInWindow(
        companionId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        val valid = readValidTimestamps(companionId, nowMs)
        return (MAX_GAINS_PER_WINDOW - valid.size).coerceAtLeast(0)
    }

    private fun readValidTimestamps(companionId: String, nowMs: Long): List<Long> {
        val raw = prefs.getString(keyFor(companionId), "").orEmpty()
        if (raw.isBlank()) return emptyList()
        val cutoff = nowMs - WINDOW_MS
        return raw.split(',')
            .mapNotNull { it.trim().toLongOrNull() }
            .filter { ts -> ts > cutoff && ts <= nowMs }
            .sorted()
            .takeLast(MAX_GAINS_PER_WINDOW)
    }

    private fun writeTimestamps(companionId: String, timestamps: List<Long>) {
        val encoded = timestamps.joinToString(",")
        prefs.edit().putString(keyFor(companionId), encoded).apply()
    }

    private fun keyFor(companionId: String): String = "affinity_window_$companionId"

    companion object {
        const val PREFS_NAME = "ronniepad_companion_affinity_window"
        const val MAX_GAINS_PER_WINDOW = 3
        const val WINDOW_MS = 5L * 60L * 60L * 1000L // 5 hours
        const val GAIN_PROBABILITY = 0.45f
    }
}
