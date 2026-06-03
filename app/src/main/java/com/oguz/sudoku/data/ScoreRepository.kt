package com.oguz.sudoku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.oguz.sudoku.engine.Difficulty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sudoku_scores")

data class DifficultyStats(
    val bestSeconds: Long? = null,
    val gamesWon: Int = 0,
)

/** Persists best completion time and win count for each difficulty. */
class ScoreRepository(private val context: Context) {

    private fun bestKey(d: Difficulty) = longPreferencesKey("best_${d.name}")
    private fun wonKey(d: Difficulty) = intPreferencesKey("won_${d.name}")

    val stats: Flow<Map<Difficulty, DifficultyStats>> = context.dataStore.data.map { prefs ->
        Difficulty.entries.associateWith { d ->
            DifficultyStats(
                bestSeconds = prefs[bestKey(d)],
                gamesWon = prefs[wonKey(d)] ?: 0,
            )
        }
    }

    /** Records a win; updates the best time only when faster than the stored one. */
    suspend fun recordWin(difficulty: Difficulty, seconds: Long) {
        context.dataStore.edit { prefs ->
            val wonKey = wonKey(difficulty)
            prefs[wonKey] = (prefs[wonKey] ?: 0) + 1

            val bestKey = bestKey(difficulty)
            val current = prefs[bestKey]
            if (current == null || seconds < current) {
                prefs[bestKey] = seconds
            }
        }
    }
}
