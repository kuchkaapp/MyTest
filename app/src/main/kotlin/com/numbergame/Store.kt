package com.numbergame

import android.content.Context
import kotlinx.serialization.json.Json

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("game", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun load(): GameState? {
        val raw = prefs.getString(KEY, null) ?: return null
        return runCatching { json.decodeFromString(GameState.serializer(), raw) }.getOrNull()
    }

    fun save(state: GameState) {
        prefs.edit().putString(KEY, json.encodeToString(GameState.serializer(), state)).apply()
    }

    private companion object {
        const val KEY = "state"
    }
}
