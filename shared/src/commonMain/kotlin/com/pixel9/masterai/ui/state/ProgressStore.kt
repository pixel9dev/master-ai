package com.pixel9.masterai.ui.state

import com.pixel9.masterai.domain.model.UserProgressState
import com.pixel9.masterai.platform.PlatformKeyValueStorage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ProgressStore {
    private const val KEY_PROGRESS = "master_ai_progress_v1"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(): UserProgressState {
        val raw = PlatformKeyValueStorage.readString(KEY_PROGRESS) ?: return UserProgressState()
        val parsed = runCatching { json.decodeFromString<UserProgressState>(raw) }
            .getOrDefault(UserProgressState())
        return sanitize(parsed)
    }

    fun save(state: UserProgressState) {
        val safe = sanitize(state)
        runCatching {
            PlatformKeyValueStorage.writeString(KEY_PROGRESS, json.encodeToString(safe))
        }
    }

    internal fun sanitize(state: UserProgressState): UserProgressState = state.copy(
        xp = state.xp.coerceIn(0, 1_000_000),
        streakDays = state.streakDays.coerceIn(1, 3_650),
        quizBestScores = state.quizBestScores.mapValues { (_, v) -> v.coerceIn(0, 100) }
    )
}
