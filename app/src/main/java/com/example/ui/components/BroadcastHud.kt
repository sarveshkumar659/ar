package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.BattingHand
import com.example.game.CricketUiState
import com.example.game.DismissalKind
import com.example.game.LiveMeterSnapshot
import com.example.game.ShotDirection
import com.example.game.ShotElevation
import com.example.game.TimingGrade
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import kotlin.math.abs

@Composable
fun BroadcastHud(
    state: CricketUiState,
    meterFlow: StateFlow<LiveMeterSnapshot>,
    onChangeDirection: (ShotDirection) -> Unit,
    onChangeElevation: (ShotElevation) -> Unit,
    onSwingOrBowl: () -> Unit,
    onTriggerShot: (ShotElevation) -> Unit,
    onUpdatePitchSpot: (Float, Float) -> Unit,
    onUpdateSwing: (Float) -> Unit,
    onCycleBowler: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleCameraPreset: () -> Unit,
    onPause: () -> Unit,
    onGoHome: () -> Unit,
    onOpenScorecard: () -> Unit,
    onUseImpactSub: () -> Unit,
    onToggleAutoBat: () -> Unit
) {
    val oversStr = "${state.ballsBowled / 6}.${state.ballsBowled % 6}"
    val maxOversStr = "${state.totalBalls / 6}.0"
    val runRate = if (state.ballsBowled > 0) {
        String.format(Locale.US, "%.2f", (state.runs.toDouble() / state.ballsBowled) * 6.0)
    } else "0.00"
    val runsNeeded = (state.targetRuns - state.runs).coerceAtLeast(0)
    val ballsRemaining = (state.totalBalls - state.ballsBowled).coerceAtLeast(0)
    val powerplayBalls = when {
        state.totalBalls <= 12 -> 6
        state.totalBalls <= 30 -> 12
        else -> 36
    }
    val inPowerplay = state.ballsBowled < powerplayBalls

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(state.ballLive, state.bowlerRunningUp, state.isBowlingMode) {
                detectTapGestures(
                    onTap = {
                        if (state.isBowlingMode) {
                            if (state.bowlerRunningUp) onSwingOrBowl()
                        } else if (state.ballLive) {
                            onSwingOrBowl()
                        }
                    }
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP BROADCAST BAR
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Left: Scoreboard Card (tap to open Scorecard)
                    Surface(
                        onClick = onOpenScorecard,
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (state.isBowlingMode) state.bowlingSquad.primaryColor
                                        else state.battingSquad.primaryColor
                                    )
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val stagePrefix = if (state.isTournamentMatch && state.activeTournamentStageLabel.isNotBlank()) {
                                        state.activeTournamentStageLabel
                                    } else if (state.isBowlingMode) {
                                        "BOWL"
                                    } else {
                                        "IPL"
                                    }
                                    Text(
                                        text = "$stagePrefix · ${state.battingSquad.shortName} vs ${state.bowlingSquad.shortName}",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = StadiumColors.TextMuted
                                    )
                                    if (inPowerplay) {
                                        Text("·", color = StadiumColors.TextDim, fontSize = 10.sp)
                                        Text(
                                            text = "Powerplay",
                                            fontFamily = BodyFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StadiumColors.AmberGold
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "${state.runs}/${state.wickets}",
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 26.sp,
                                        color = Color.White,
                                        lineHeight = 26.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "($oversStr/$maxOversStr)",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StadiumColors.TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(2.dp))
                            Column {
                                if (state.isBowlingMode) {
                                    Text(
                                        text = if (runsNeeded > 0) "Defend $runsNeeded (${ballsRemaining}b)" else "Target Passed",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StadiumColors.Emerald
                                    )
                                    Text(
                                        text = "ECON $runRate · ${5 - state.wickets} Wkt Left",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        color = StadiumColors.TextMuted
                                    )
                                } else {
                                    Text(
                                        text = if (runsNeeded > 0) "Need $runsNeeded off ${ballsRemaining}b" else "Target Chased!",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StadiumColors.AmberGold
                                    )
                                    Text(
                                        text = "CRR $runRate · ${state.fours}×4 · ${state.sixes}×6",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        color = StadiumColors.TextMuted
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Right: Camera, Mute, Home, Pause Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onCycleCameraPreset,
                            shape = RoundedCornerShape(10.dp),
                            color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("camera_preset_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = stringResource(R.string.cd_cycle_camera),
                                    tint = StadiumColors.AmberGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = state.cameraPreset.label,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StadiumColors.TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
                        ) {
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier.testTag("hud_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (state.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = stringResource(
                                        if (state.muted) R.string.cd_unmute_audio else R.string.cd_mute_audio
                                    ),
                                    tint = if (state.muted) StadiumColors.TextMuted else StadiumColors.Emerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
                        ) {
                            IconButton(
                                onClick = onGoHome,
                                modifier = Modifier.testTag("hud_home_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Home,
                                    contentDescription = stringResource(R.string.cd_home),
                                    tint = StadiumColors.AmberGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
                        ) {
                            IconButton(
                                onClick = onPause,
                                modifier = Modifier.testTag("pause_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Pause,
                                    contentDescription = stringResource(R.string.cd_pause_match),
                                    tint = StadiumColors.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Striker, Bowler & This Over Strip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StadiumColors.PanelDark.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerPortrait(
                                resId = state.battingSquad.portraitResId,
                                contentDescription = state.activeBatter.name,
                                accentColor = state.battingSquad.primaryColor,
                                size = 30.dp
                            )
                            Column {
                                Text(
                                    text = state.activeBatter.name,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.activeBatterStat.runs}* (${state.activeBatterStat.balls}) · ${state.activeBatter.hand.name}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StadiumColors.AmberGold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerPortrait(
                                resId = state.bowlingSquad.portraitResId,
                                contentDescription = state.activeBowler.name,
                                accentColor = state.bowlingSquad.primaryColor,
                                size = 30.dp
                            )
                            Column {
                                Text(
                                    text = state.activeBowler.name,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StadiumColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val spd = state.currentDelivery?.speedKmh ?: state.activeBowler.baseSpeedKmh
                                val bowlerLine = if (state.isBowlingMode) {
                                    val bs = state.activeBowlerStat
                                    "${bs.wickets}-${bs.runsConceded} (${bs.balls}b) · ${spd}k"
                                } else {
                                    "$spd km/h"
                                }
                                Text(
                                    text = bowlerLine,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    color = StadiumColors.TextMuted
                                )
                            }
                        }

                        // This Over 6-Ball Log
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (i in 0 until 6) {
                                val token = state.thisOverLog.getOrNull(i)
                                val isWicket = token == "W"
                                val isBound = token == "4" || token == "6"
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when {
                                                token == null -> StadiumColors.CardDark
                                                isWicket -> StadiumColors.WicketRed
                                                isBound -> StadiumColors.AmberCta
                                                else -> StadiumColors.CardActive
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (token == null) StadiumColors.BorderSubtle else Color.White.copy(alpha = 0.25f),
                                            RoundedCornerShape(4.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = token ?: "·",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBound) Color(0xFF090D16) else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // CENTER TRANSIENT OUTCOME CALLOUT BANNER
            state.lastOutcome?.let { outcome ->
                val bgColor = when {
                    outcome.isWicket -> Color(0xEB450A0A)
                    outcome.isSix -> Color(0xEB451A03)
                    outcome.isBoundaryFour -> Color(0xEB064E3B)
                    else -> StadiumColors.PanelDark.copy(alpha = 0.92f)
                }
                val borderColor = when {
                    outcome.isWicket -> Color(0xB3F87171)
                    outcome.isSix -> Color(0xCCFBBF24)
                    outcome.isBoundaryFour -> Color(0xCC34D399)
                    else -> StadiumColors.BorderSubtle
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(1.2.dp, borderColor),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val headline = when {
                            outcome.isWicket -> if (outcome.dismissal == DismissalKind.BOWLED) "TIMBER! BOWLED!" else "CAUGHT OUT!"
                            outcome.isSix -> "SIX! ${outcome.shotDistanceMeters}m"
                            outcome.isBoundaryFour -> "CRACKING FOUR!"
                            outcome.runs > 0 -> "${outcome.runs} ${if (outcome.runs == 1) "RUN" else "RUNS"}"
                            else -> "DOT BALL"
                        }
                        Text(
                            text = headline,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            color = Color.White,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = outcome.commentary,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = StadiumColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // BOTTOM CONTROL DOCK
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StadiumColors.PanelDark.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    LiveTimingMeter(
                        meterFlow = meterFlow,
                        currentDeliveryLabel = state.currentDelivery?.let { "${it.label} (${it.speedKmh} km/h)" },
                        waitingNextBall = state.waitingNextBall,
                        ballLive = state.ballLive,
                        isBowlingMode = state.isBowlingMode
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (state.isBowlingMode) {
                        BowlingControlsDeck(
                            state = state,
                            onUpdatePitchSpot = onUpdatePitchSpot,
                            onUpdateSwing = onUpdateSwing,
                            onCycleBowler = onCycleBowler,
                            onBowlOrRelease = onSwingOrBowl,
                            onOpenScorecard = onOpenScorecard
                        )
                    } else {
                        BattingControlsDeck(
                            state = state,
                            onChangeDirection = onChangeDirection,
                            onChangeElevation = onChangeElevation,
                            onSwingOrBowl = onSwingOrBowl,
                            onTriggerShot = onTriggerShot,
                            onUseImpactSub = onUseImpactSub,
                            onToggleAutoBat = onToggleAutoBat,
                            onOpenScorecard = onOpenScorecard
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Live Score Strip pinned at the bottom inside the play dock
                    Surface(
                        onClick = onOpenScorecard,
                        shape = RoundedCornerShape(10.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("bottom_live_score_strip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(state.battingSquad.primaryColor)
                                )
                                Text(
                                    text = "${state.battingSquad.shortName} ${state.runs}/${state.wickets}",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "($oversStr/$maxOversStr)",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StadiumColors.TextSecondary,
                                    maxLines = 1
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (state.isBowlingMode) {
                                        if (runsNeeded > 0) "Defend $runsNeeded (${ballsRemaining}b)" else "Target Passed"
                                    } else {
                                        if (runsNeeded > 0) "Need $runsNeeded (${ballsRemaining}b)" else "Chased!"
                                    },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isBowlingMode) StadiumColors.Emerald else StadiumColors.AmberGold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${state.activeBatter.name.substringAfterLast(' ')} ${state.activeBatterStat.runs}*(${state.activeBatterStat.balls}) · CRR $runRate",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    color = StadiumColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BowlingControlsDeck(
    state: CricketUiState,
    onUpdatePitchSpot: (Float, Float) -> Unit,
    onUpdateSwing: (Float) -> Unit,
    onCycleBowler: () -> Unit,
    onBowlOrRelease: () -> Unit,
    onOpenScorecard: () -> Unit
) {
    val lengthLabel = when {
        state.userPitchZ >= 6.4f -> "Yorker"
        state.userPitchZ >= 4.2f -> "Full"
        state.userPitchZ >= 0.8f -> "Good Length"
        else -> "Bouncer"
    }
    val offSign = if (state.activeBatter.hand == BattingHand.LHB) -1f else 1f
    val relX = state.userPitchX * offSign
    val lineLabel = when {
        relX > 0.16f -> "Off Stump"
        relX < -0.16f -> "Leg Stump"
        else -> "Middle Stump"
    }
    val swingText = when {
        state.userSwingX <= -0.25f -> "Hard In/Leg (${String.format(Locale.US, "%.0f", abs(state.userSwingX) * 100)}%)"
        state.userSwingX < -0.06f -> "Slight Left (${String.format(Locale.US, "%.0f", abs(state.userSwingX) * 100)}%)"
        state.userSwingX >= 0.25f -> "Hard Out/Off (${String.format(Locale.US, "%.0f", abs(state.userSwingX) * 100)}%)"
        state.userSwingX > 0.06f -> "Slight Right (${String.format(Locale.US, "%.0f", abs(state.userSwingX) * 100)}%)"
        else -> "Straight Seam"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Interactive 2D Pitch Spot Pad
            PitchSpotPad(
                pitchX = state.userPitchX,
                pitchZ = state.userPitchZ,
                swingX = state.userSwingX,
                batterHand = state.activeBatter.hand,
                enabled = !state.ballLive,
                onSpotChanged = onUpdatePitchSpot,
                modifier = Modifier
                    .width(128.dp)
                    .height(106.dp)
                    .testTag("pitch_spot_pad")
            )

            // Right: Length/Line Info + Swing Slider
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$lengthLabel · $lineLabel",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = StadiumColors.AmberGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.activeBatter.hand.name}",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = StadiumColors.TextMuted
                    )
                }

                Text(
                    text = "Swing / Turn: $swingText",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = StadiumColors.TextSecondary,
                    maxLines = 1
                )

                Slider(
                    value = state.userSwingX,
                    onValueChange = onUpdateSwing,
                    valueRange = -0.46f..0.46f,
                    enabled = !state.ballLive,
                    colors = SliderDefaults.colors(
                        thumbColor = StadiumColors.AmberGold,
                        activeTrackColor = StadiumColors.Emerald,
                        inactiveTrackColor = StadiumColors.CardDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .testTag("swing_slider")
                )
            }
        }

        // Action Row: Scorecard + Switch Bowler + Bowl / Release CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenScorecard,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardElevated,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hud_scorecard_bottom_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Assessment,
                            contentDescription = stringResource(R.string.cd_scorecard),
                            tint = StadiumColors.AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scorecard",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onCycleBowler,
                    enabled = !state.ballLive && !state.bowlerRunningUp,
                    shape = RoundedCornerShape(8.dp),
                    color = if (state.ballLive) StadiumColors.CardDark else StadiumColors.CardElevated,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("switch_bowler_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = null,
                            tint = if (state.ballLive) StadiumColors.TextDim else StadiumColors.AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${state.activeBowler.name.substringAfterLast(' ')} · ${state.activeBowler.baseSpeedKmh}k",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.ballLive) StadiumColors.TextDim else Color.White,
                            maxLines = 1
                        )
                    }
                }
            }

            val buttonLabel = when {
                state.bowlerRunningUp -> "RELEASE BALL!"
                state.ballLive -> "Ball In Flight..."
                else -> "Bowl Delivery"
            }
            val buttonBg = when {
                state.bowlerRunningUp -> StadiumColors.AmberGold
                state.ballLive -> StadiumColors.CardDark
                else -> StadiumColors.Emerald
            }
            Button(
                onClick = onBowlOrRelease,
                enabled = state.bowlerRunningUp || (!state.ballLive && !state.waitingNextBall),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonBg,
                    contentColor = Color(0xFF090D16),
                    disabledContainerColor = StadiumColors.CardDark,
                    disabledContentColor = StadiumColors.TextMuted
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 148.dp)
                    .testTag("bowl_action_button")
            ) {
                Text(
                    text = buttonLabel,
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PitchSpotPad(
    pitchX: Float,
    pitchZ: Float,
    swingX: Float,
    batterHand: BattingHand,
    enabled: Boolean,
    onSpotChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    fun updateFromOffset(offset: Offset, size: Size) {
        if (!enabled || size.width <= 1f || size.height <= 1f) return
        val nx = (offset.x / size.width).coerceIn(0.06f, 0.94f)
        val ny = (offset.y / size.height).coerceIn(0.08f, 0.92f)
        val mappedX = ((nx - 0.5f) / 0.44f) * 0.56f
        // Top of pad (ny=0.08) = Yorker (8.0f); bottom (ny=0.92) = Short (-1.2f)
        val t = (ny - 0.08f) / 0.84f
        val mappedZ = 8.0f - t * 9.2f
        onSpotChanged(mappedX, mappedZ)
    }

    val markerColor = when {
        pitchZ >= 6.4f -> Color(0xFFEF4444)
        pitchZ <= 0.8f -> Color(0xFF38BDF8)
        abs(swingX) >= 0.28f -> Color(0xFFA855F7)
        else -> Color(0xFFF59E0B)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1A3A28))
            .border(1.dp, StadiumColors.BorderSubtle, RoundedCornerShape(10.dp))
            .pointerInput(enabled) {
                detectTapGestures { offset ->
                    updateFromOffset(offset, Size(size.width.toFloat(), size.height.toFloat()))
                }
            }
            .pointerInput(enabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    updateFromOffset(change.position, Size(size.width.toFloat(), size.height.toFloat()))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Center clay pitch strip
            val stripW = w * 0.62f
            val stripL = (w - stripW) / 2f
            drawRoundRect(
                color = Color(0xFF9C845D),
                topLeft = Offset(stripL, 4f),
                size = Size(stripW, h - 8f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            // Length bands: Yorker (top 22%), Full (22..45%), Good (45..76%), Short (76..100%)
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(stripL, h * 0.22f),
                end = Offset(stripL + stripW, h * 0.22f),
                strokeWidth = 1.5f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = Offset(stripL, h * 0.45f),
                end = Offset(stripL + stripW, h * 0.45f),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
            )
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = Offset(stripL, h * 0.76f),
                end = Offset(stripL + stripW, h * 0.76f),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
            )

            // Popping crease near top stumps
            drawLine(
                color = Color.White.copy(alpha = 0.75f),
                start = Offset(w * 0.1f, h * 0.12f),
                end = Offset(w * 0.9f, h * 0.12f),
                strokeWidth = 2f
            )

            // 3 Stumps at top center
            listOf(-6f, 0f, 6f).forEach { dx ->
                drawCircle(
                    color = Color(0xFFFDE68A),
                    radius = 2.5f,
                    center = Offset(w / 2f + dx, h * 0.08f)
                )
            }

            // Selected Pitch Spot + Swing Trajectory Line
            val spotNx = 0.5f + (pitchX / 0.56f) * 0.44f
            val spotT = ((8.0f - pitchZ) / 9.2f).coerceIn(0f, 1f)
            val spotNy = 0.08f + spotT * 0.84f
            val spotCenter = Offset(spotNx * w, spotNy * h)

            val endNx = (0.5f + ((pitchX + swingX) / 0.56f) * 0.44f).coerceIn(0.04f, 0.96f)
            val endCenter = Offset(endNx * w, h * 0.08f)

            drawLine(
                color = markerColor.copy(alpha = 0.7f),
                start = spotCenter,
                end = endCenter,
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
            )
            drawCircle(
                color = markerColor.copy(alpha = 0.28f),
                radius = 14f,
                center = spotCenter
            )
            drawCircle(
                color = markerColor,
                radius = 10f,
                center = spotCenter,
                style = Stroke(width = 2.5f)
            )
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = spotCenter
            )
        }

        // Subtle LEG / OFF corner labels
        val leftLabel = if (batterHand == BattingHand.LHB) "OFF" else "LEG"
        val rightLabel = if (batterHand == BattingHand.LHB) "LEG" else "OFF"
        Text(
            text = leftLabel,
            fontFamily = MonoFontFamily,
            fontSize = 8.sp,
            color = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
        )
        Text(
            text = rightLabel,
            fontFamily = MonoFontFamily,
            fontSize = 8.sp,
            color = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
        )
    }
}

@Composable
private fun BattingControlsDeck(
    state: CricketUiState,
    onChangeDirection: (ShotDirection) -> Unit,
    onChangeElevation: (ShotElevation) -> Unit,
    onSwingOrBowl: () -> Unit,
    onTriggerShot: (ShotElevation) -> Unit,
    onUseImpactSub: () -> Unit,
    onToggleAutoBat: () -> Unit,
    onOpenScorecard: () -> Unit
) {
    Column {
        // Aim Direction + Elevation Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Direction Pills
            Row(
                modifier = Modifier
                    .weight(1.25f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StadiumColors.CardDark)
                    .border(1.dp, StadiumColors.BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ShotDirection.entries.forEach { dir ->
                    val active = state.shotDirection == dir
                    val icon = when (dir) {
                        ShotDirection.LEFT -> Icons.AutoMirrored.Filled.ArrowBack
                        ShotDirection.STRAIGHT -> Icons.Filled.ArrowUpward
                        ShotDirection.RIGHT -> Icons.AutoMirrored.Filled.ArrowForward
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) StadiumColors.TextPrimary else Color.Transparent)
                            .clickable { onChangeDirection(dir) }
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = dir.label,
                            tint = if (active) Color(0xFF090D16) else StadiumColors.TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = dir.label,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Color(0xFF090D16) else StadiumColors.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Elevation Pills
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StadiumColors.CardDark)
                    .border(1.dp, StadiumColors.BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val isGround = state.shotElevation == ShotElevation.GROUNDED
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isGround) StadiumColors.EmeraldStrong else Color.Transparent)
                        .clickable { onChangeElevation(ShotElevation.GROUNDED) }
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDownward,
                        contentDescription = "Ground",
                        tint = if (isGround) Color(0xFF090D16) else StadiumColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Ground",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isGround) Color(0xFF090D16) else StadiumColors.TextSecondary,
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (!isGround) StadiumColors.AmberGold else Color.Transparent)
                        .clickable { onChangeElevation(ShotElevation.LOFTED) }
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = "Loft",
                        tint = if (!isGround) Color(0xFF090D16) else StadiumColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Loft",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (!isGround) Color(0xFF090D16) else StadiumColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Action Buttons Row (Scorecard, Auto Bat, Impact Sub, Hit 4 / Hit 6 or Bowl)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenScorecard,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardElevated,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hud_scorecard_bottom_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Assessment,
                            contentDescription = stringResource(R.string.cd_scorecard),
                            tint = StadiumColors.AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scorecard",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onToggleAutoBat,
                    shape = RoundedCornerShape(8.dp),
                    color = if (state.autoBat) StadiumColors.EmeraldStrong else StadiumColors.CardDark,
                    border = BorderStroke(
                        1.dp,
                        if (state.autoBat) StadiumColors.Emerald else StadiumColors.BorderSubtle
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("auto_bat_toggle")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.autoBat) "Auto: On" else "Auto: Off",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.autoBat) Color(0xFF090D16) else StadiumColors.TextPrimary,
                            maxLines = 1
                        )
                    }
                }

                if (!state.impactUsed) {
                    Surface(
                        onClick = onUseImpactSub,
                        enabled = !state.ballLive,
                        shape = RoundedCornerShape(8.dp),
                        color = if (state.ballLive) StadiumColors.CardDark else StadiumColors.CardActive,
                        border = BorderStroke(
                            1.dp,
                            if (state.ballLive) StadiumColors.BorderSubtle else StadiumColors.AmberGold.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("impact_sub_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Impact Sub",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (state.ballLive) StadiumColors.TextDim else StadiumColors.AmberGold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (state.ballLive) {
                Button(
                    onClick = { onTriggerShot(ShotElevation.GROUNDED) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StadiumColors.Emerald,
                        contentColor = Color(0xFF090D16)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hit_four_button")
                ) {
                    Text(
                        text = "Hit 4",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = { onTriggerShot(ShotElevation.LOFTED) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StadiumColors.AmberGold,
                        contentColor = Color(0xFF090D16)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hit_six_button")
                ) {
                    Text(
                        text = "Hit 6",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onSwingOrBowl,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE2E8F0),
                        contentColor = Color(0xFF090D16)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bowl_delivery_button")
                ) {
                    Text(
                        text = if (state.waitingNextBall) "Next Ball Ready..." else "Bowl Delivery",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveTimingMeter(
    meterFlow: StateFlow<LiveMeterSnapshot>,
    currentDeliveryLabel: String?,
    waitingNextBall: Boolean,
    ballLive: Boolean,
    isBowlingMode: Boolean
) {
    val snapshot by meterFlow.collectAsStateWithLifecycle()

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (isBowlingMode) "Pace Release" else "Timing Meter",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text("·", color = StadiumColors.TextDim, fontSize = 11.sp)
                Text(
                    text = when {
                        snapshot.active && isBowlingMode -> "${snapshot.deliveryLabel} (${snapshot.speedKmh} km/h)"
                        currentDeliveryLabel != null -> currentDeliveryLabel
                        isBowlingMode -> "Aim spot & swing, then Bowl"
                        waitingNextBall -> "Bowler resetting to mark"
                        else -> "Watch the pitch marker"
                    },
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = StadiumColors.AmberGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val gradeText = if (isBowlingMode) {
                when (snapshot.lockedGrade) {
                    TimingGrade.PERFECT -> "EXPRESS!"
                    TimingGrade.GOOD -> "ACCURATE"
                    TimingGrade.EARLY -> "SLOWER"
                    TimingGrade.LATE, TimingGrade.MISS -> "WILD!"
                    null -> if (snapshot.active) "TAP RELEASE" else "AIM READY"
                }
            } else {
                when {
                    !snapshot.active -> if (ballLive) "TRACK BALL" else "READY"
                    snapshot.lockedGrade != null -> snapshot.lockedGrade!!.name
                    else -> "SWING NOW"
                }
            }
            val gradeColor = when (snapshot.lockedGrade) {
                TimingGrade.PERFECT -> StadiumColors.AmberGold
                TimingGrade.GOOD -> StadiumColors.Emerald
                TimingGrade.EARLY -> if (isBowlingMode) StadiumColors.SkyAccent else StadiumColors.RoseAlert
                TimingGrade.LATE, TimingGrade.MISS -> StadiumColors.RoseAlert
                null -> if (snapshot.active) StadiumColors.TextPrimary else StadiumColors.TextMuted
            }
            Text(
                text = gradeText,
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = gradeColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF111E33))
                .border(1.dp, StadiumColors.BorderSubtle, RoundedCornerShape(6.dp))
        ) {
            val w = size.width
            val h = size.height

            // Early / Late dim edge gradient
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x66881337),
                        Color.Transparent,
                        Color(0x66881337)
                    )
                )
            )

            // Good window
            val goodLeft = ((snapshot.sweetCenter - snapshot.goodHalfWidth).coerceIn(0f, 1f)) * w
            val goodRight = ((snapshot.sweetCenter + snapshot.goodHalfWidth).coerceIn(0f, 1f)) * w
            drawRect(
                color = Color(0x5910B981),
                topLeft = Offset(goodLeft, 0f),
                size = Size((goodRight - goodLeft).coerceAtLeast(2f), h)
            )

            // Sweet spot window
            val sweetLeft = ((snapshot.sweetCenter - snapshot.sweetHalfWidth).coerceIn(0f, 1f)) * w
            val sweetRight = ((snapshot.sweetCenter + snapshot.sweetHalfWidth).coerceIn(0f, 1f)) * w
            drawRect(
                color = Color(0xCCFBBF24),
                topLeft = Offset(sweetLeft, 0f),
                size = Size((sweetRight - sweetLeft).coerceAtLeast(2f), h)
            )

            // Center hairline
            val centerX = snapshot.sweetCenter * w
            drawLine(
                color = Color.White.copy(alpha = 0.9f),
                start = Offset(centerX, 0f),
                end = Offset(centerX, h),
                strokeWidth = 2f
            )

            // Moving Needle
            val pos = (snapshot.lockedValue ?: snapshot.progress).coerceIn(0f, 1f)
            val needleX = if (snapshot.active) pos * (w - 6f) else 0f
            drawRect(
                color = Color.White.copy(alpha = if (snapshot.active) 1f else 0.25f),
                topLeft = Offset(needleX, 0f),
                size = Size(6f, h)
            )
        }
    }
}
