package com.nayher.galaga.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nayher.galaga.model.GameRecord
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.gameDataStore by preferencesDataStore(name = "galaga_records")

class ScoreRepository(private val context: Context) {
    private val bestKey = intPreferencesKey("best_score")
    private val recordsKey = stringPreferencesKey("records_json")
    private val totalGamesKey = intPreferencesKey("total_games")
    private val maxLevelKey = intPreferencesKey("max_level")

    suspend fun bestScore(): Int = context.gameDataStore.data.first()[bestKey] ?: 0
    suspend fun save(record: GameRecord) {
        context.gameDataStore.edit { prefs ->
            prefs[bestKey] = maxOf(prefs[bestKey] ?: 0, record.score)
            prefs[totalGamesKey] = (prefs[totalGamesKey] ?: 0) + 1
            prefs[maxLevelKey] = maxOf(prefs[maxLevelKey] ?: 1, record.level)
            val old = JSONArray(prefs[recordsKey] ?: "[]")
            val next = JSONArray()
            val all = (0 until old.length()).map { old.getJSONObject(it) }.toMutableList()
            all.add(JSONObject().put("date",record.date).put("score",record.score).put("level",record.level)
                .put("enemies",record.enemiesDefeated).put("duration",record.durationSeconds))
            all.sortedByDescending { it.optInt("score") }.take(20).forEach { next.put(it) }
            prefs[recordsKey] = next.toString()
        }
    }
    suspend fun totalGames(): Int = context.gameDataStore.data.first()[totalGamesKey] ?: 0
    suspend fun maxLevel(): Int = context.gameDataStore.data.first()[maxLevelKey] ?: 1

    suspend fun records(): List<GameRecord> {
        val json = JSONArray(context.gameDataStore.data.first()[recordsKey] ?: "[]")
        return (0 until json.length()).map { i ->
            val o=json.getJSONObject(i)
            GameRecord(o.optLong("date"),o.optInt("score"),o.optInt("level"),o.optInt("enemies"),o.optInt("duration"))
        }.sortedByDescending { it.score }
    }
}
