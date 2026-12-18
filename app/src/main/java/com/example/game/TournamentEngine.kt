package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object TournamentEngine {

    fun createNewTournament(
        userSquadId: SquadId,
        oversFormat: MatchOvers,
        seasonNumber: Int = 1
    ): TournamentState {
        val teams = Squads.LIST.map { it.id }.toMutableList()
        // Keep userSquadId first in circle table so schedule is deterministic & balanced,
        // then shuffle the remaining 9 squads so each season has a fresh fixture order.
        val others = teams.filter { it != userSquadId }.shuffled()
        val ordered = listOf(userSquadId) + others

        val fixtures = mutableListOf<TournamentFixture>()
        val n = ordered.size // 10 teams -> 9 rounds x 5 matches = 45 fixtures
        val rotating = ordered.toMutableList()
        var matchNumber = 1

        for (round in 1 until n) {
            for (i in 0 until n / 2) {
                val t1 = rotating[i]
                val t2 = rotating[n - 1 - i]
                val swapHome = (round + i) % 2 == 1
                val home = if (swapHome) t2 else t1
                val away = if (swapHome) t1 else t2
                fixtures.add(
                    TournamentFixture(
                        id = "s${seasonNumber}-lg-$matchNumber",
                        matchNumber = matchNumber,
                        roundNumber = round,
                        stage = FixtureStage.LEAGUE,
                        homeSquadId = home,
                        awaySquadId = away,
                        venue = Squads.get(home).venue
                    )
                )
                matchNumber++
            }
            // Berger circle rotation keeping index 0 fixed
            val last = rotating.removeAt(n - 1)
            rotating.add(1, last)
        }

        val initialTable = Squads.LIST.map { PointsTableRow(squadId = it.id) }
        return TournamentState(
            active = true,
            seasonNumber = seasonNumber,
            userSquadId = userSquadId,
            oversFormat = oversFormat,
            stage = TournamentStage.LEAGUE,
            fixtures = fixtures,
            pointsTable = recalculatePointsTable(fixtures, oversFormat)
        )
    }

    fun recordUserMatchResult(
        state: TournamentState,
        fixtureId: String,
        runsScored: Int,
        wicketsLost: Int,
        ballsBowled: Int,
        targetRuns: Int,
        isBowlingMode: Boolean,
        sixesHit: Int
    ): TournamentState {
        val targetFixture = state.fixtures.firstOrNull { it.id == fixtureId } ?: return state
        val totalBalls = state.oversFormat.overs * 6
        val userId = state.userSquadId
        val oppId = targetFixture.opponentOf(userId)

        val userWon = if (isBowlingMode) {
            wicketsLost >= 5 || runsScored < targetRuns
        } else {
            runsScored >= targetRuns
        }
        val winnerId = if (userWon) userId else oppId
        val firstInningsTotal = (targetRuns - 1).coerceAtLeast(1)

        val (homeRuns, homeWkts, homeBalls, awayRuns, awayWkts, awayBalls) = if (!isBowlingMode) {
            // Opponent batted first (posted targetRuns - 1), user chased
            if (targetFixture.homeSquadId == userId) {
                MatchNumbers(
                    homeRuns = runsScored,
                    homeWkts = wicketsLost,
                    homeBalls = ballsBowled.coerceAtLeast(1),
                    awayRuns = firstInningsTotal,
                    awayWkts = 3,
                    awayBalls = totalBalls
                )
            } else {
                MatchNumbers(
                    homeRuns = firstInningsTotal,
                    homeWkts = 3,
                    homeBalls = totalBalls,
                    awayRuns = runsScored,
                    awayWkts = wicketsLost,
                    awayBalls = ballsBowled.coerceAtLeast(1)
                )
            }
        } else {
            // User's team batted first (posted targetRuns - 1), AI chased
            if (targetFixture.homeSquadId == userId) {
                MatchNumbers(
                    homeRuns = firstInningsTotal,
                    homeWkts = 3,
                    homeBalls = totalBalls,
                    awayRuns = runsScored,
                    awayWkts = wicketsLost,
                    awayBalls = ballsBowled.coerceAtLeast(1)
                )
            } else {
                MatchNumbers(
                    homeRuns = runsScored,
                    homeWkts = wicketsLost,
                    homeBalls = ballsBowled.coerceAtLeast(1),
                    awayRuns = firstInningsTotal,
                    awayWkts = 3,
                    awayBalls = totalBalls
                )
            }
        }

        val winnerShort = Squads.get(winnerId).shortName
        val summary = if (!isBowlingMode) {
            if (userWon) {
                "$winnerShort won by ${(6 - wicketsLost).coerceAtLeast(1)} wkts"
            } else {
                "$winnerShort won by ${(firstInningsTotal - runsScored).coerceAtLeast(1)} runs"
            }
        } else {
            if (userWon) {
                if (wicketsLost >= 5) "$winnerShort bowled AI out · Won"
                else "$winnerShort won by ${(targetRuns - runsScored).coerceAtLeast(1)} runs"
            } else {
                "$winnerShort won by ${(6 - wicketsLost).coerceAtLeast(1)} wkts"
            }
        }

        var updatedFixtures = state.fixtures.map { f ->
            if (f.id != fixtureId) f
            else f.copy(
                played = true,
                homeRuns = homeRuns,
                homeWickets = homeWkts,
                homeBalls = homeBalls,
                awayRuns = awayRuns,
                awayWickets = awayWkts,
                awayBalls = awayBalls,
                winnerId = winnerId,
                resultSummary = summary
            )
        }

        // If this was a League round, auto-simulate the other 4 AI matches of the same round
        if (targetFixture.stage == FixtureStage.LEAGUE) {
            updatedFixtures = updatedFixtures.map { f ->
                if (f.roundNumber == targetFixture.roundNumber && !f.played) {
                    simulateFixtureOutcome(f, state.oversFormat)
                } else f
            }
        }

        val nextRuns = state.userSeasonRuns + if (isBowlingMode) 0 else runsScored
        val nextWkts = state.userSeasonWickets + if (isBowlingMode) wicketsLost else 0
        val nextSixes = state.userSeasonSixes + if (isBowlingMode) 0 else sixesHit

        val nextState = state.copy(
            fixtures = updatedFixtures,
            userSeasonRuns = nextRuns,
            userSeasonWickets = nextWkts,
            userSeasonSixes = nextSixes
        )
        return advanceTournamentState(nextState)
    }

    fun simulateNextMatchdayOrPlayoff(state: TournamentState): TournamentState {
        if (state.stage == TournamentStage.COMPLETED) return state

        val nextLeagueUnplayed = state.leagueFixtures.firstOrNull { !it.played }
        if (nextLeagueUnplayed != null) {
            val targetRound = nextLeagueUnplayed.roundNumber
            val updated = state.fixtures.map { f ->
                if (f.stage == FixtureStage.LEAGUE && f.roundNumber == targetRound && !f.played) {
                    simulateFixtureOutcome(f, state.oversFormat)
                } else f
            }
            return advanceTournamentState(state.copy(fixtures = updated))
        }

        val nextPlayoff = state.playoffFixtures.firstOrNull { !it.played } ?: return advanceTournamentState(state)
        val updated = state.fixtures.map { f ->
            if (f.id == nextPlayoff.id) simulateFixtureOutcome(f, state.oversFormat) else f
        }
        return advanceTournamentState(state.copy(fixtures = updated))
    }

    fun simulateRemainingPlayoffsToEnd(state: TournamentState): TournamentState {
        var cur = advanceTournamentState(state)
        var guard = 0
        while (cur.stage != TournamentStage.COMPLETED && guard < 20) {
            cur = simulateNextMatchdayOrPlayoff(cur)
            guard++
        }
        return cur
    }

    fun advanceTournamentState(state: TournamentState): TournamentState {
        val table = recalculatePointsTable(state.fixtures, state.oversFormat)
        val allLeagueDone = state.leagueFixtures.isNotEmpty() && state.leagueFixtures.all { it.played }
        if (!allLeagueDone) {
            return state.copy(
                stage = TournamentStage.LEAGUE,
                pointsTable = table
            )
        }

        var fixtures = state.fixtures.toMutableList()
        val hasQ1 = fixtures.any { it.stage == FixtureStage.QUALIFIER_1 }
        if (!hasQ1 && table.size >= 4) {
            val s1 = table[0].squadId
            val s2 = table[1].squadId
            val s3 = table[2].squadId
            val s4 = table[3].squadId
            val baseNum = fixtures.size + 1
            fixtures.add(
                TournamentFixture(
                    id = "s${state.seasonNumber}-q1",
                    matchNumber = baseNum,
                    roundNumber = 10,
                    stage = FixtureStage.QUALIFIER_1,
                    homeSquadId = s1,
                    awaySquadId = s2,
                    venue = Squads.get(s1).venue
                )
            )
            fixtures.add(
                TournamentFixture(
                    id = "s${state.seasonNumber}-elim",
                    matchNumber = baseNum + 1,
                    roundNumber = 10,
                    stage = FixtureStage.ELIMINATOR,
                    homeSquadId = s3,
                    awaySquadId = s4,
                    venue = Squads.get(s3).venue
                )
            )
        }

        val q1 = fixtures.firstOrNull { it.stage == FixtureStage.QUALIFIER_1 }
        val elim = fixtures.firstOrNull { it.stage == FixtureStage.ELIMINATOR }
        val hasQ2 = fixtures.any { it.stage == FixtureStage.QUALIFIER_2 }

        if (!hasQ2 && q1?.played == true && elim?.played == true && q1.winnerId != null && elim.winnerId != null) {
            val q1Loser = q1.opponentOf(q1.winnerId)
            val elimWinner = elim.winnerId
            fixtures.add(
                TournamentFixture(
                    id = "s${state.seasonNumber}-q2",
                    matchNumber = fixtures.size + 1,
                    roundNumber = 11,
                    stage = FixtureStage.QUALIFIER_2,
                    homeSquadId = q1Loser,
                    awaySquadId = elimWinner,
                    venue = Squads.get(q1Loser).venue
                )
            )
        }

        val q2 = fixtures.firstOrNull { it.stage == FixtureStage.QUALIFIER_2 }
        val hasFinal = fixtures.any { it.stage == FixtureStage.FINAL }
        if (!hasFinal && q1?.played == true && q2?.played == true && q1.winnerId != null && q2.winnerId != null) {
            fixtures.add(
                TournamentFixture(
                    id = "s${state.seasonNumber}-final",
                    matchNumber = fixtures.size + 1,
                    roundNumber = 12,
                    stage = FixtureStage.FINAL,
                    homeSquadId = q1.winnerId,
                    awaySquadId = q2.winnerId,
                    venue = "Narendra Modi Stadium, Ahmedabad"
                )
            )
        }

        val finalMatch = fixtures.firstOrNull { it.stage == FixtureStage.FINAL }
        if (finalMatch?.played == true && finalMatch.winnerId != null) {
            val champion = finalMatch.winnerId
            val runnerUp = finalMatch.opponentOf(champion)
            val awards = state.awards ?: buildTournamentAwards(
                championId = champion,
                runnerUpId = runnerUp,
                userSquadId = state.userSquadId,
                userSeasonRuns = state.userSeasonRuns,
                userSeasonWickets = state.userSeasonWickets,
                oversFormat = state.oversFormat,
                finalSummary = finalMatch.resultSummary,
                pointsTable = table
            )
            return state.copy(
                stage = TournamentStage.COMPLETED,
                fixtures = fixtures,
                pointsTable = table,
                championId = champion,
                runnerUpId = runnerUp,
                awards = awards
            )
        }

        return state.copy(
            stage = TournamentStage.PLAYOFFS,
            fixtures = fixtures,
            pointsTable = table
        )
    }

    fun recalculatePointsTable(
        fixtures: List<TournamentFixture>,
        oversFormat: MatchOvers
    ): List<PointsTableRow> {
        val totalBalls = oversFormat.overs * 6
        val map = Squads.LIST.associate { it.id to PointsTableRow(squadId = it.id) }.toMutableMap()

        fixtures.filter { it.stage == FixtureStage.LEAGUE && it.played }.forEach { f ->
            val h = map.getValue(f.homeSquadId)
            val a = map.getValue(f.awaySquadId)
            val homeWon = f.winnerId == f.homeSquadId
            val homeEffectiveBalls = if (f.homeWickets >= 5) totalBalls else f.homeBalls.coerceAtLeast(1)
            val awayEffectiveBalls = if (f.awayWickets >= 5) totalBalls else f.awayBalls.coerceAtLeast(1)

            map[f.homeSquadId] = h.copy(
                played = h.played + 1,
                won = h.won + if (homeWon) 1 else 0,
                lost = h.lost + if (homeWon) 0 else 1,
                points = h.points + if (homeWon) 2 else 0,
                runsFor = h.runsFor + f.homeRuns,
                ballsFaced = h.ballsFaced + homeEffectiveBalls,
                runsAgainst = h.runsAgainst + f.awayRuns,
                ballsBowled = h.ballsBowled + awayEffectiveBalls
            )

            map[f.awaySquadId] = a.copy(
                played = a.played + 1,
                won = a.won + if (!homeWon) 1 else 0,
                lost = a.lost + if (!homeWon) 0 else 1,
                points = a.points + if (!homeWon) 2 else 0,
                runsFor = a.runsFor + f.awayRuns,
                ballsFaced = a.ballsFaced + awayEffectiveBalls,
                runsAgainst = a.runsAgainst + f.homeRuns,
                ballsBowled = a.ballsBowled + homeEffectiveBalls
            )
        }

        return map.values.sortedWith(
            compareByDescending<PointsTableRow> { it.points }
                .thenByDescending { it.netRunRate }
                .thenByDescending { it.won }
                .thenByDescending { it.runsFor }
                .thenBy { it.squadId.ordinal }
        )
    }

    private fun simulateFixtureOutcome(
        fixture: TournamentFixture,
        oversFormat: MatchOvers
    ): TournamentFixture {
        val homeSquad = Squads.get(fixture.homeSquadId)
        val awaySquad = Squads.get(fixture.awaySquadId)
        val totalBalls = oversFormat.overs * 6
        val basePar = oversFormat.targetRuns

        val homeStrength = (homeSquad.powerMultiplier + homeSquad.sweetSpotBonus * 6f).toDouble()
        val awayStrength = (awaySquad.powerMultiplier + awaySquad.sweetSpotBonus * 6f).toDouble()

        val homeRoll = Random.nextDouble(-0.22, 0.24)
        var homeRuns = ((basePar - 2) * (homeStrength / 1.12) * (1.0 + homeRoll)).roundToInt()
            .coerceAtLeast(oversFormat.overs * 6)
        val homeWkts = Random.nextInt(1, 5)
        val homeBalls = totalBalls

        val awayRoll = Random.nextDouble(-0.22, 0.24)
        var awayRuns = ((basePar - 2) * (awayStrength / 1.12) * (1.0 + awayRoll)).roundToInt()
            .coerceAtLeast(oversFormat.overs * 6)
        var awayWkts = Random.nextInt(1, 5)
        var awayBalls = totalBalls

        if (awayRuns == homeRuns) {
            if (Random.nextBoolean()) awayRuns += 1 else homeRuns += 1
        }

        val winnerId = if (awayRuns > homeRuns) fixture.awaySquadId else fixture.homeSquadId
        val winnerShort = Squads.get(winnerId).shortName

        val summary = if (awayRuns > homeRuns) {
            // Away chased successfully before final ball
            awayRuns = homeRuns + Random.nextInt(1, 5)
            awayBalls = Random.nextInt(max(totalBalls - 3, 2), totalBalls + 1)
            awayWkts = min(4, awayWkts)
            "$winnerShort won by ${(6 - awayWkts).coerceAtLeast(1)} wkts"
        } else {
            val margin = (homeRuns - awayRuns).coerceAtLeast(1)
            "$winnerShort won by $margin runs"
        }

        return fixture.copy(
            played = true,
            homeRuns = homeRuns,
            homeWickets = homeWkts,
            homeBalls = homeBalls,
            awayRuns = awayRuns,
            awayWickets = awayWkts,
            awayBalls = awayBalls,
            winnerId = winnerId,
            resultSummary = summary
        )
    }

    private fun buildTournamentAwards(
        championId: SquadId,
        runnerUpId: SquadId,
        userSquadId: SquadId,
        userSeasonRuns: Int,
        userSeasonWickets: Int,
        oversFormat: MatchOvers,
        finalSummary: String,
        pointsTable: List<PointsTableRow>
    ): TournamentAwards {
        val champSquad = Squads.get(championId)
        val starBatter = champSquad.batters.first()
        val starBowler = champSquad.bowlers.first()

        val scale = when (oversFormat) {
            MatchOvers.TWO -> 1
            MatchOvers.FIVE -> 2
            MatchOvers.TWENTY -> 5
        }
        val aiTopRuns = 195 * scale + Random.nextInt(12, 48)
        val userBeatOrange = userSeasonRuns > aiTopRuns && userSquadId == championId
        val topRuns = max(userSeasonRuns, aiTopRuns)

        val aiTopWkts = 11 * scale + Random.nextInt(1, 6)
        val userBeatPurple = userSeasonWickets > aiTopWkts && userSquadId == championId
        val topWkts = max(userSeasonWickets, aiTopWkts)

        val runnerBatter = Squads.get(runnerUpId).batters.first()
        val orangePlayer = if (userBeatOrange) Squads.get(userSquadId).batters.first().name
        else if (pointsTable.firstOrNull()?.squadId == championId) starBatter.name else runnerBatter.name
        val orangeTeam = if (userBeatOrange) userSquadId
        else if (pointsTable.firstOrNull()?.squadId == championId) championId else runnerUpId

        val purplePlayer = if (userBeatPurple) Squads.get(userSquadId).bowlers.first().name else starBowler.name
        val purpleTeam = if (userBeatPurple) userSquadId else championId

        val mvpSquad = champSquad
        val mvpPlayer = mvpSquad.batters.getOrElse(2) { mvpSquad.batters.first() }.name

        return TournamentAwards(
            championId = championId,
            runnerUpId = runnerUpId,
            playerOfTournament = mvpPlayer,
            playerTeamId = championId,
            orangeCapPlayer = orangePlayer,
            orangeCapRuns = topRuns,
            orangeCapTeamId = orangeTeam,
            purpleCapPlayer = purplePlayer,
            purpleCapWickets = topWkts,
            purpleCapTeamId = purpleTeam,
            finalResultText = finalSummary
        )
    }

    private data class MatchNumbers(
        val homeRuns: Int,
        val homeWkts: Int,
        val homeBalls: Int,
        val awayRuns: Int,
        val awayWkts: Int,
        val awayBalls: Int
    )
}
