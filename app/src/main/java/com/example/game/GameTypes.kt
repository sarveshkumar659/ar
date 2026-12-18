package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class GamePhase {
    HOME, TITLE, PLAYING, PAUSED, MATCH_OVER, MATCH_STATS, TOURNAMENT_HUB, TOURNAMENT_CEREMONY
}

enum class SquadId {
    MI, CSK, RCB, KKR, SRH, RR, GT, DC, PBKS, LSG
}

enum class MatchOvers(val overs: Int, val targetRuns: Int) {
    TWO(2, 36),
    FIVE(5, 78),
    TWENTY(20, 196)
}

enum class ShotDirection(val label: String) {
    LEFT("Pull"),
    STRAIGHT("Straight"),
    RIGHT("Drive")
}

enum class ShotElevation {
    GROUNDED, LOFTED
}

enum class DeliveryKind(val label: String) {
    FAST_YORKER("Fast Yorker"),
    SEAM_GOOD("Seam Good"),
    BOUNCER("Bouncer"),
    OFF_SPIN("Off Spin"),
    SLOW_CUTTER("Slow Cutter")
}

enum class TimingGrade {
    PERFECT, GOOD, EARLY, LATE, MISS
}

enum class DismissalKind {
    BOWLED, CAUGHT
}

enum class PlayMode(val label: String) {
    MANUAL_BAT("Manual Bat"),
    BOWLING("Bowling"),
    AUTO_BAT("Auto Match")
}

enum class CameraPreset(val label: String) {
    BROADCAST("Broadcast"),
    BOWLER_END("Bowler Cam"),
    AERIAL_3D("Aerial 3D"),
    STUMP_CAM("Stump Cam");

    fun next(): CameraPreset = when (this) {
        BROADCAST -> BOWLER_END
        BOWLER_END -> AERIAL_3D
        AERIAL_3D -> STUMP_CAM
        STUMP_CAM -> BROADCAST
    }
}

enum class BeardStyle {
    FULL, GOATEE, STUBBLE
}

enum class BattingHand {
    RHB, LHB
}

data class PlayerProfile(
    val id: String,
    val name: String,
    val role: String,
    val hand: BattingHand,
    val powerRating: Float,
    val timingWindowBonus: Float,
    val skinHex: Int,
    val beardStyle: BeardStyle = BeardStyle.FULL,
    val saltPepper: Boolean = false
)

data class BowlerProfile(
    val id: String,
    val name: String,
    val style: String,
    val baseSpeedKmh: Int,
    val deliveries: List<DeliveryKind>,
    val skinHex: Int,
    val beardStyle: BeardStyle = BeardStyle.STUBBLE,
    val saltPepper: Boolean = false
)

data class SquadConfig(
    val id: SquadId,
    val name: String,
    val shortName: String,
    val city: String,
    val venue: String,
    val motto: String,
    val specialtyLabel: String,
    @DrawableRes val portraitResId: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val jerseyColorHex: Int,
    val accentColorHex: Int,
    val padsColorHex: Int,
    val helmetColorHex: Int,
    val sweetSpotBonus: Float,
    val powerMultiplier: Float,
    val batters: List<PlayerProfile>,
    val impactPlayer: PlayerProfile,
    val bowlers: List<BowlerProfile>
)

data class DeliverySpec(
    val kind: DeliveryKind,
    val label: String,
    val speedKmh: Int,
    val pitchX: Float,
    val pitchZ: Float,
    val swingX: Float,
    val bounceY: Float,
    val travelTime: Float
)

data class BallOutcome(
    val runs: Int,
    val isBoundaryFour: Boolean,
    val isSix: Boolean,
    val isWicket: Boolean,
    val dismissal: DismissalKind?,
    val timingGrade: TimingGrade,
    val timingError: Float,
    val direction: ShotDirection,
    val elevation: ShotElevation,
    val commentary: String,
    val shotDistanceMeters: Int,
    val batSpeedKmh: Int,
    val deliveryKind: DeliveryKind = DeliveryKind.SEAM_GOOD
)

data class DeliveryTypeStat(
    val kind: DeliveryKind,
    val balls: Int = 0,
    val runs: Int = 0,
    val wickets: Int = 0,
    val dots: Int = 0
)

data class BatterInningsStat(
    val player: PlayerProfile,
    val runs: Int = 0,
    val balls: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val out: Boolean = false,
    val dismissalText: String = ""
)

data class HighScoreEntry(
    val id: String,
    val playerLabel: String,
    val squadId: SquadId,
    val squadName: String,
    val opponentName: String,
    val oversFormat: Int,
    val runs: Int,
    val wickets: Int,
    val ballsFaced: Int,
    val fours: Int,
    val sixes: Int,
    val perfectShots: Int,
    val strikeRate: Double,
    val resultText: String,
    val won: Boolean,
    val achievedAt: String
)

data class BowlerMatchStat(
    val bowler: BowlerProfile,
    val balls: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0,
    val dots: Int = 0
)

data class LiveMeterSnapshot(
    val active: Boolean = false,
    val progress: Float = 0f,
    val sweetCenter: Float = 0.84f,
    val sweetHalfWidth: Float = 0.064f,
    val goodHalfWidth: Float = 0.16f,
    val lockedValue: Float? = null,
    val lockedGrade: TimingGrade? = null,
    val deliveryLabel: String = "",
    val speedKmh: Int = 0,
    val isBowlingMeter: Boolean = false
)

enum class TournamentStage(val label: String) {
    LEAGUE("League Stage"),
    PLAYOFFS("IPL Playoffs"),
    COMPLETED("Champions Crowned")
}

enum class FixtureStage(val label: String, val shortLabel: String) {
    LEAGUE("League Match", "LEAGUE"),
    QUALIFIER_1("Qualifier 1", "Q1"),
    ELIMINATOR("Eliminator", "ELIM"),
    QUALIFIER_2("Qualifier 2", "Q2"),
    FINAL("IPL Grand Final", "FINAL")
}

data class TournamentFixture(
    val id: String,
    val matchNumber: Int,
    val roundNumber: Int,
    val stage: FixtureStage,
    val homeSquadId: SquadId,
    val awaySquadId: SquadId,
    val venue: String,
    val played: Boolean = false,
    val homeRuns: Int = 0,
    val homeWickets: Int = 0,
    val homeBalls: Int = 0,
    val awayRuns: Int = 0,
    val awayWickets: Int = 0,
    val awayBalls: Int = 0,
    val winnerId: SquadId? = null,
    val resultSummary: String = ""
) {
    fun involves(squadId: SquadId): Boolean = homeSquadId == squadId || awaySquadId == squadId
    fun opponentOf(squadId: SquadId): SquadId = if (homeSquadId == squadId) awaySquadId else homeSquadId
}

data class PointsTableRow(
    val squadId: SquadId,
    val played: Int = 0,
    val won: Int = 0,
    val lost: Int = 0,
    val points: Int = 0,
    val runsFor: Int = 0,
    val ballsFaced: Int = 0,
    val runsAgainst: Int = 0,
    val ballsBowled: Int = 0
) {
    val netRunRate: Double
        get() {
            val rf = if (ballsFaced > 0) (runsFor.toDouble() / ballsFaced) * 6.0 else 0.0
            val ra = if (ballsBowled > 0) (runsAgainst.toDouble() / ballsBowled) * 6.0 else 0.0
            return rf - ra
        }
}

data class TournamentAwards(
    val championId: SquadId,
    val runnerUpId: SquadId,
    val playerOfTournament: String,
    val playerTeamId: SquadId,
    val orangeCapPlayer: String,
    val orangeCapRuns: Int,
    val orangeCapTeamId: SquadId,
    val purpleCapPlayer: String,
    val purpleCapWickets: Int,
    val purpleCapTeamId: SquadId,
    val finalResultText: String
)

data class TournamentState(
    val active: Boolean = false,
    val seasonNumber: Int = 1,
    val userSquadId: SquadId = SquadId.MI,
    val oversFormat: MatchOvers = MatchOvers.TWO,
    val stage: TournamentStage = TournamentStage.LEAGUE,
    val fixtures: List<TournamentFixture> = emptyList(),
    val pointsTable: List<PointsTableRow> = emptyList(),
    val championId: SquadId? = null,
    val runnerUpId: SquadId? = null,
    val userSeasonRuns: Int = 0,
    val userSeasonWickets: Int = 0,
    val userSeasonSixes: Int = 0,
    val awards: TournamentAwards? = null
) {
    val leagueFixtures: List<TournamentFixture>
        get() = fixtures.filter { it.stage == FixtureStage.LEAGUE }

    val playoffFixtures: List<TournamentFixture>
        get() = fixtures.filter { it.stage != FixtureStage.LEAGUE }

    val nextUserFixture: TournamentFixture?
        get() = fixtures.firstOrNull { !it.played && it.involves(userSquadId) }

    val nextPlayoffFixture: TournamentFixture?
        get() = playoffFixtures.firstOrNull { !it.played }

    val leagueMatchesCompleted: Int
        get() = leagueFixtures.count { it.played }

    val userRank: Int
        get() = (pointsTable.indexOfFirst { it.squadId == userSquadId } + 1).coerceAtLeast(1)

    val userQualifiedForPlayoffs: Boolean
        get() = stage != TournamentStage.LEAGUE && pointsTable.take(4).any { it.squadId == userSquadId }
}

