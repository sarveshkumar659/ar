package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class GamePhase {
    HOME, TITLE, PLAYING, PAUSED, MATCH_OVER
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

enum class DeliveryKind {
    FAST_YORKER, SEAM_GOOD, BOUNCER, OFF_SPIN, SLOW_CUTTER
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
    val batSpeedKmh: Int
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
