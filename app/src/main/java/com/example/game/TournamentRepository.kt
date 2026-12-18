package com.example.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.tournamentDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "crease_crowd_tournament"
)

class TournamentRepository(private val context: Context) {

    private val keyTournament = stringPreferencesKey("ipl_tournament_state_v1")

    val tournamentFlow: Flow<TournamentState?> = context.tournamentDataStore.data.map { prefs ->
        parseTournament(prefs[keyTournament])
    }

    suspend fun saveTournament(state: TournamentState) {
        context.tournamentDataStore.edit { prefs ->
            prefs[keyTournament] = serializeTournament(state)
        }
    }

    suspend fun clearTournament() {
        context.tournamentDataStore.edit { prefs ->
            prefs.remove(keyTournament)
        }
    }

    private fun serializeTournament(state: TournamentState): String {
        val root = JSONObject().apply {
            put("active", state.active)
            put("seasonNumber", state.seasonNumber)
            put("userSquadId", state.userSquadId.name)
            put("oversFormat", state.oversFormat.name)
            put("stage", state.stage.name)
            put("championId", state.championId?.name ?: "")
            put("runnerUpId", state.runnerUpId?.name ?: "")
            put("userSeasonRuns", state.userSeasonRuns)
            put("userSeasonWickets", state.userSeasonWickets)
            put("userSeasonSixes", state.userSeasonSixes)
        }

        val fixturesArr = JSONArray()
        state.fixtures.forEach { f ->
            fixturesArr.put(
                JSONObject().apply {
                    put("id", f.id)
                    put("matchNumber", f.matchNumber)
                    put("roundNumber", f.roundNumber)
                    put("stage", f.stage.name)
                    put("homeSquadId", f.homeSquadId.name)
                    put("awaySquadId", f.awaySquadId.name)
                    put("venue", f.venue)
                    put("played", f.played)
                    put("homeRuns", f.homeRuns)
                    put("homeWickets", f.homeWickets)
                    put("homeBalls", f.homeBalls)
                    put("awayRuns", f.awayRuns)
                    put("awayWickets", f.awayWickets)
                    put("awayBalls", f.awayBalls)
                    put("winnerId", f.winnerId?.name ?: "")
                    put("resultSummary", f.resultSummary)
                }
            )
        }
        root.put("fixtures", fixturesArr)

        state.awards?.let { aw ->
            root.put(
                "awards",
                JSONObject().apply {
                    put("championId", aw.championId.name)
                    put("runnerUpId", aw.runnerUpId.name)
                    put("playerOfTournament", aw.playerOfTournament)
                    put("playerTeamId", aw.playerTeamId.name)
                    put("orangeCapPlayer", aw.orangeCapPlayer)
                    put("orangeCapRuns", aw.orangeCapRuns)
                    put("orangeCapTeamId", aw.orangeCapTeamId.name)
                    put("purpleCapPlayer", aw.purpleCapPlayer)
                    put("purpleCapWickets", aw.purpleCapWickets)
                    put("purpleCapTeamId", aw.purpleCapTeamId.name)
                    put("finalResultText", aw.finalResultText)
                }
            )
        }
        return root.toString()
    }

    private fun parseTournament(raw: String?): TournamentState? {
        if (raw.isNullOrBlank()) return null
        return try {
            val root = JSONObject(raw)
            val active = root.optBoolean("active", false)
            if (!active) return null

            val userSquad = parseSquad(root.optString("userSquadId", "MI")) ?: SquadId.MI
            val overs = MatchOvers.entries.firstOrNull { it.name == root.optString("oversFormat") }
                ?: MatchOvers.TWO
            val stage = TournamentStage.entries.firstOrNull { it.name == root.optString("stage") }
                ?: TournamentStage.LEAGUE

            val fixturesArr = root.optJSONArray("fixtures") ?: JSONArray()
            val fixtures = ArrayList<TournamentFixture>(fixturesArr.length())
            for (i in 0 until fixturesArr.length()) {
                val o = fixturesArr.optJSONObject(i) ?: continue
                val fStage = FixtureStage.entries.firstOrNull { it.name == o.optString("stage") }
                    ?: FixtureStage.LEAGUE
                val home = parseSquad(o.optString("homeSquadId")) ?: continue
                val away = parseSquad(o.optString("awaySquadId")) ?: continue
                fixtures.add(
                    TournamentFixture(
                        id = o.optString("id"),
                        matchNumber = o.optInt("matchNumber", i + 1),
                        roundNumber = o.optInt("roundNumber", 1),
                        stage = fStage,
                        homeSquadId = home,
                        awaySquadId = away,
                        venue = o.optString("venue", Squads.get(home).venue),
                        played = o.optBoolean("played", false),
                        homeRuns = o.optInt("homeRuns", 0),
                        homeWickets = o.optInt("homeWickets", 0),
                        homeBalls = o.optInt("homeBalls", 0),
                        awayRuns = o.optInt("awayRuns", 0),
                        awayWickets = o.optInt("awayWickets", 0),
                        awayBalls = o.optInt("awayBalls", 0),
                        winnerId = parseSquad(o.optString("winnerId")),
                        resultSummary = o.optString("resultSummary", "")
                    )
                )
            }

            val awardsObj = root.optJSONObject("awards")
            val awards = if (awardsObj != null) {
                val cId = parseSquad(awardsObj.optString("championId")) ?: userSquad
                val rId = parseSquad(awardsObj.optString("runnerUpId")) ?: SquadId.CSK
                TournamentAwards(
                    championId = cId,
                    runnerUpId = rId,
                    playerOfTournament = awardsObj.optString("playerOfTournament", "Captain"),
                    playerTeamId = parseSquad(awardsObj.optString("playerTeamId")) ?: cId,
                    orangeCapPlayer = awardsObj.optString("orangeCapPlayer", "Opener"),
                    orangeCapRuns = awardsObj.optInt("orangeCapRuns", 210),
                    orangeCapTeamId = parseSquad(awardsObj.optString("orangeCapTeamId")) ?: cId,
                    purpleCapPlayer = awardsObj.optString("purpleCapPlayer", "Pace Ace"),
                    purpleCapWickets = awardsObj.optInt("purpleCapWickets", 14),
                    purpleCapTeamId = parseSquad(awardsObj.optString("purpleCapTeamId")) ?: cId,
                    finalResultText = awardsObj.optString("finalResultText", "")
                )
            } else null

            TournamentState(
                active = true,
                seasonNumber = root.optInt("seasonNumber", 1),
                userSquadId = userSquad,
                oversFormat = overs,
                stage = stage,
                fixtures = fixtures,
                pointsTable = TournamentEngine.recalculatePointsTable(fixtures, overs),
                championId = parseSquad(root.optString("championId")),
                runnerUpId = parseSquad(root.optString("runnerUpId")),
                userSeasonRuns = root.optInt("userSeasonRuns", 0),
                userSeasonWickets = root.optInt("userSeasonWickets", 0),
                userSeasonSixes = root.optInt("userSeasonSixes", 0),
                awards = awards
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseSquad(name: String?): SquadId? {
        if (name.isNullOrBlank()) return null
        return SquadId.entries.firstOrNull { it.name == name }
    }
}
