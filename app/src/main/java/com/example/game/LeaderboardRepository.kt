package com.example.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.util.UUID

private val Context.leaderboardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "crease_crowd_highscores"
)

data class SaveScoreResult(
    val entries: List<HighScoreEntry>,
    val savedEntry: HighScoreEntry,
    val rank: Int,
    val isNewRecord: Boolean
)

class LeaderboardRepository(private val context: Context) {

    private val keyScores = stringPreferencesKey("high_scores_json_v1")
    private val maxEntries = 12

    val scoresFlow: Flow<List<HighScoreEntry>> = context.leaderboardDataStore.data.map { prefs ->
        parseEntries(prefs[keyScores])
    }

    suspend fun saveHighScore(
        playerLabel: String,
        squadId: SquadId,
        squadName: String,
        opponentName: String,
        oversFormat: Int,
        runs: Int,
        wickets: Int,
        ballsFaced: Int,
        fours: Int,
        sixes: Int,
        perfectShots: Int,
        strikeRate: Double,
        resultText: String,
        won: Boolean
    ): SaveScoreResult {
        val existing = parseEntries(context.leaderboardDataStore.data.first()[keyScores])
        val previousBest = existing.firstOrNull()?.runs ?: -1

        val savedEntry = HighScoreEntry(
            id = "${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(5)}",
            playerLabel = playerLabel,
            squadId = squadId,
            squadName = squadName,
            opponentName = opponentName,
            oversFormat = oversFormat,
            runs = runs,
            wickets = wickets,
            ballsFaced = ballsFaced,
            fours = fours,
            sixes = sixes,
            perfectShots = perfectShots,
            strikeRate = strikeRate,
            resultText = resultText,
            won = won,
            achievedAt = Instant.now().toString()
        )

        val combined = (existing + savedEntry)
            .sortedWith(scoreComparator)
            .take(maxEntries)

        context.leaderboardDataStore.edit { prefs ->
            prefs[keyScores] = serializeEntries(combined)
        }

        val rankIndex = combined.indexOfFirst { it.id == savedEntry.id }
        return SaveScoreResult(
            entries = combined,
            savedEntry = savedEntry,
            rank = if (rankIndex >= 0) rankIndex + 1 else combined.size + 1,
            isNewRecord = savedEntry.runs > previousBest && savedEntry.runs > 0
        )
    }

    suspend fun clearHighScores() {
        context.leaderboardDataStore.edit { prefs ->
            prefs.remove(keyScores)
        }
    }

    private val scoreComparator = Comparator<HighScoreEntry> { a, b ->
        when {
            b.runs != a.runs -> b.runs.compareTo(a.runs)
            b.strikeRate != a.strikeRate -> b.strikeRate.compareTo(a.strikeRate)
            else -> a.wickets.compareTo(b.wickets)
        }
    }

    private fun parseEntries(raw: String?): List<HighScoreEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<HighScoreEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val squadIdStr = o.optString("squadId", "MI")
                val squadId = SquadId.entries.firstOrNull { it.name == squadIdStr } ?: SquadId.MI
                list.add(
                    HighScoreEntry(
                        id = o.optString("id"),
                        playerLabel = o.optString("playerLabel", "Skipper"),
                        squadId = squadId,
                        squadName = o.optString("squadName", "Mumbai Indians"),
                        opponentName = o.optString("opponentName", "Chennai Super Kings"),
                        oversFormat = o.optInt("oversFormat", 2),
                        runs = o.optInt("runs", 0),
                        wickets = o.optInt("wickets", 0),
                        ballsFaced = o.optInt("ballsFaced", 0),
                        fours = o.optInt("fours", 0),
                        sixes = o.optInt("sixes", 0),
                        perfectShots = o.optInt("perfectShots", 0),
                        strikeRate = o.optDouble("strikeRate", 0.0),
                        resultText = o.optString("resultText", "Short"),
                        won = o.optBoolean("won", false),
                        achievedAt = o.optString("achievedAt", "")
                    )
                )
            }
            list.sortedWith(scoreComparator).take(maxEntries)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeEntries(entries: List<HighScoreEntry>): String {
        val arr = JSONArray()
        for (e in entries) {
            val o = JSONObject().apply {
                put("id", e.id)
                put("playerLabel", e.playerLabel)
                put("squadId", e.squadId.name)
                put("squadName", e.squadName)
                put("opponentName", e.opponentName)
                put("oversFormat", e.oversFormat)
                put("runs", e.runs)
                put("wickets", e.wickets)
                put("ballsFaced", e.ballsFaced)
                put("fours", e.fours)
                put("sixes", e.sixes)
                put("perfectShots", e.perfectShots)
                put("strikeRate", e.strikeRate)
                put("resultText", e.resultText)
                put("won", e.won)
                put("achievedAt", e.achievedAt)
            }
            arr.put(o)
        }
        return arr.toString()
    }
}
