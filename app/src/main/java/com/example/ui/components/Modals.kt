package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CricketUiState
import com.example.game.HighScoreEntry
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors
import java.util.Locale

@Composable
fun PauseModal(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onQuitToTitle: () -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler(onBack = onResume)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = StadiumColors.PanelDark,
            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = "Match Paused",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Drinks break on the field. Tap Resume to continue.",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = StadiumColors.TextMuted
                )
                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StadiumColors.AmberGold,
                        contentColor = Color(0xFF090D16)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("resume_match_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Resume Match", fontFamily = BodyFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = onRestart,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardElevated,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("restart_innings_button")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restart Innings", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = onQuitToTitle,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("quit_to_lobby_button")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = StadiumColors.TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Match Setup", fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = StadiumColors.TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pause_home_button")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = StadiumColors.AmberGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Return Home", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = StadiumColors.AmberGold)
                    }
                }
            }
        }
    }
}

@Composable
fun MatchOverModal(
    state: CricketUiState,
    onPlayAgain: () -> Unit,
    onChangeSquad: () -> Unit,
    onGoHome: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenStats: () -> Unit,
    onContinueTournament: () -> Unit
) {
    BackHandler(onBack = onGoHome)

    val won = if (state.isBowlingMode) {
        state.wickets >= 5 || state.runs < state.targetRuns
    } else {
        state.runs >= state.targetRuns
    }
    val strikeRate = if (state.ballsBowled > 0) {
        String.format(Locale.US, "%.1f", (state.runs.toDouble() / state.ballsBowled) * 100.0)
    } else "0.0"
    val economyRate = if (state.ballsBowled > 0) {
        String.format(Locale.US, "%.2f", (state.runs.toDouble() / state.ballsBowled) * 6.0)
    } else "0.00"
    val oversStr = "${state.ballsBowled / 6}.${state.ballsBowled % 6}"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = StadiumColors.PanelDark,
            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
            modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth()
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StadiumColors.CardDark)
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val headerSquad = if (state.isBowlingMode) state.bowlingSquad else state.battingSquad
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerPortrait(
                                resId = headerSquad.portraitResId,
                                contentDescription = headerSquad.name,
                                accentColor = headerSquad.primaryColor,
                                size = 48.dp
                            )
                            Column {
                                Text(
                                    text = if (state.isBowlingMode) {
                                        "${state.bowlingSquad.name} vs ${state.battingSquad.name} · ${state.oversFormat.overs} Ov"
                                    } else {
                                        "${state.battingSquad.name} vs ${state.bowlingSquad.name} · ${state.oversFormat.overs} Ov"
                                    },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = StadiumColors.TextMuted
                                )
                                val titleHeadline = if (state.isBowlingMode) {
                                    when {
                                        state.wickets >= 5 -> "All Out! Victory!"
                                        won -> "Defended by ${state.targetRuns - state.runs} Runs!"
                                        else -> "AI Chased Target"
                                    }
                                } else {
                                    if (won) {
                                        "Victory by ${(6 - state.wickets).coerceAtLeast(1)} Wickets"
                                    } else {
                                        "Fell ${state.targetRuns - state.runs} Runs Short"
                                    }
                                }
                                Text(
                                    text = titleHeadline,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp,
                                    color = Color.White
                                )
                            }
                        }

                        if (state.isBowlingMode) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (won) StadiumColors.Emerald else StadiumColors.CardElevated
                            ) {
                                Text(
                                    text = if (won) "${state.wickets} Wickets" else "Bowling",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (won) Color(0xFF090D16) else StadiumColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else if (state.isNewRecord) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StadiumColors.AmberGold
                            ) {
                                Text(
                                    text = "New Record · #${state.savedRank}",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF090D16),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Rank #${state.savedRank}",
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = StadiumColors.TextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = StadiumColors.BorderSubtle)

                // Key Metrics Grid (2x2)
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    if (state.isBowlingMode) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricBox(
                                label = "AI Score",
                                value = "${state.runs}/${state.wickets}",
                                sub = "$oversStr Overs · Target ${state.targetRuns}",
                                valueColor = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Economy Rate",
                                value = economyRate,
                                sub = "${state.ballsBowled} Balls Bowled",
                                valueColor = StadiumColors.AmberGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricBox(
                                label = "Dot Balls",
                                value = "${state.dotBalls}",
                                sub = "${state.fours}×4 / ${state.sixes}×6 Conceded",
                                valueColor = StadiumColors.Emerald,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Fastest Ball",
                                value = "${if (state.fastestBallKmh > 0) state.fastestBallKmh else state.activeBowler.baseSpeedKmh} km/h",
                                sub = "Top Delivery Speed",
                                valueColor = StadiumColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricBox(
                                label = "Final Total",
                                value = "${state.runs}/${state.wickets}",
                                sub = "$oversStr Overs",
                                valueColor = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Strike Rate",
                                value = strikeRate,
                                sub = "${state.ballsBowled} Balls Faced",
                                valueColor = StadiumColors.AmberGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricBox(
                                label = "Boundaries",
                                value = "${state.fours} / ${state.sixes}",
                                sub = "4s / 6s",
                                valueColor = StadiumColors.Emerald,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Sweet-Spot Hits",
                                value = "${state.perfectShots}",
                                sub = "Perfect Timing",
                                valueColor = StadiumColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        onClick = onOpenStats,
                        shape = RoundedCornerShape(10.dp),
                        color = StadiumColors.CardElevated,
                        border = BorderStroke(1.dp, StadiumColors.AmberGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("view_match_stats_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Assessment,
                                contentDescription = stringResource(R.string.cd_view_match_stats),
                                tint = StadiumColors.AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "View Match Statistics (RR · Econ · Dot % · Wickets)",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider(color = StadiumColors.BorderSubtle)

                // Scorecard Table (Bowling Figures in Bowling Mode, Batting Scorecard otherwise)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    if (state.isBowlingMode) {
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            Text("Bowler", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.8f))
                            Text("O", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                            Text("R", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(32.dp))
                            Text("W", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                            Text("Dots", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                            Text("Econ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                        }
                        HorizontalDivider(color = StadiumColors.BorderSubtle)
                        state.bowlerStats.forEach { stat ->
                            val ov = "${stat.balls / 6}.${stat.balls % 6}"
                            val ec = if (stat.balls > 0) String.format(Locale.US, "%.1f", (stat.runsConceded.toDouble() / stat.balls) * 6.0) else "0.0"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stat.bowler.name,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.8f).padding(end = 6.dp)
                                )
                                Text(ov, fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                Text("${stat.runsConceded}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.width(32.dp))
                                Text("${stat.wickets}", fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StadiumColors.AmberGold, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                                Text("${stat.dots}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.Emerald, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                Text(ec, fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            Text("Batter", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.6f))
                            Text("Status", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.4f))
                            Text("R", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                            Text("B", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                            Text("4s", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                            Text("6s", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                        }
                        HorizontalDivider(color = StadiumColors.BorderSubtle)
                        state.scorecard.filter { it.balls > 0 || !it.out }.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = row.player.name,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.6f).padding(end = 6.dp)
                                )
                                Text(
                                    text = when {
                                        row.out -> row.dismissalText
                                        row.balls > 0 -> "Not Out"
                                        else -> "Did not bat"
                                    },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = StadiumColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.4f).padding(end = 6.dp)
                                )
                                Text("${row.runs}", fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                                Text("${row.balls}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                                Text("${row.fours}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                                Text("${row.sixes}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        }
                    }
                }

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StadiumColors.FooterDark)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onGoHome,
                        shape = RoundedCornerShape(8.dp),
                        color = StadiumColors.CardElevated,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("match_over_home_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Home, contentDescription = null, tint = StadiumColors.AmberGold, modifier = Modifier.size(16.dp))
                            Text("Home", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }

                    Surface(
                        onClick = onChangeSquad,
                        shape = RoundedCornerShape(8.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("match_over_squads_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = StadiumColors.TextSecondary, modifier = Modifier.size(16.dp))
                            Text("Squads", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextSecondary)
                        }
                    }

                    if (!state.isBowlingMode) {
                        Surface(
                            onClick = onOpenLeaderboard,
                            shape = RoundedCornerShape(8.dp),
                            color = StadiumColors.CardElevated,
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StadiumColors.AmberGold, modifier = Modifier.size(16.dp))
                                Text("Board", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (state.isTournamentMatch) {
                        val completedTourney = state.tournament?.stage == com.example.game.TournamentStage.COMPLETED
                        Button(
                            onClick = onContinueTournament,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StadiumColors.AmberGold,
                                contentColor = Color(0xFF090D16)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("continue_tournament_button")
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (completedTourney) "Trophy Ceremony" else "Tournament Hub",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = onPlayAgain,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StadiumColors.AmberGold,
                                contentColor = Color(0xFF090D16)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("play_again_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Play Again", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, fontFamily = BodyFontFamily, fontSize = 11.sp, color = StadiumColors.TextMuted)
        Text(value, fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = valueColor)
        Text(sub, fontFamily = BodyFontFamily, fontSize = 11.sp, color = StadiumColors.TextMuted)
    }
}

@Composable
fun HighScoreModal(
    entries: List<HighScoreEntry>,
    onClose: () -> Unit,
    onClearScores: () -> Unit
) {
    BackHandler(onBack = onClose)

    var filterOvers by remember { mutableStateOf<Int?>(null) } // null = All
    var confirmClear by remember { mutableStateOf(false) }

    val visibleEntries = if (filterOvers == null) entries else entries.filter { it.oversFormat == filterOvers }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = StadiumColors.PanelDark,
            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = stringResource(R.string.cd_trophy),
                            tint = StadiumColors.AmberGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Saved High-Score Board",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_leaderboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close_leaderboard),
                            tint = StadiumColors.TextSecondary
                        )
                    }
                }

                // Filter Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(null to "All Formats", 2 to "2 Overs", 5 to "5 Overs", 20 to "20 Overs")
                    tabs.forEach { (ov, label) ->
                        val active = filterOvers == ov
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) StadiumColors.AmberGold else StadiumColors.CardDark)
                                .border(
                                    1.dp,
                                    if (active) StadiumColors.AmberGold else StadiumColors.BorderSubtle,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { filterOvers = ov }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color(0xFF090D16) else StadiumColors.TextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = StadiumColors.BorderSubtle)

                // Body
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    if (visibleEntries.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No saved innings recorded yet.",
                                fontFamily = BodyFontFamily,
                                fontSize = 14.sp,
                                color = StadiumColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Complete a 2-over, 5-over, or 20-over match to post your score to the ground honors board.",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = StadiumColors.TextDim,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                Text("#", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.width(24.dp))
                                Text("Captain", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.1f))
                                Text("Squad", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.1f))
                                Text("Ov", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.width(34.dp))
                                Text("Score", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
                                Text("SR", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(46.dp))
                                Text("Result", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(64.dp))
                            }
                            HorizontalDivider(color = StadiumColors.BorderSubtle)
                            visibleEntries.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}", fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StadiumColors.AmberGold, modifier = Modifier.width(24.dp))
                                    Text(entry.playerLabel, fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.1f).padding(end = 4.dp))
                                    Text(entry.squadId.name, fontFamily = BodyFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, maxLines = 1, modifier = Modifier.weight(1.1f).padding(end = 4.dp))
                                    Text("${entry.oversFormat}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = StadiumColors.TextMuted, modifier = Modifier.width(34.dp))
                                    Text("${entry.runs}/${entry.wickets}", fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
                                    Text(String.format(Locale.US, "%.1f", entry.strikeRate), fontFamily = MonoFontFamily, fontSize = 11.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(46.dp))
                                    Text(
                                        text = if (entry.won) "Won" else "Short",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (entry.won) StadiumColors.Emerald else StadiumColors.TextMuted,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(64.dp)
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                            }
                        }
                    }
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StadiumColors.FooterDark)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entries.isNotEmpty()) {
                        if (confirmClear) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Clear scores?", fontSize = 11.sp, color = StadiumColors.RoseAlert)
                                Button(
                                    onClick = {
                                        onClearScores()
                                        confirmClear = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = StadiumColors.WicketRed),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text("Confirm", fontSize = 11.sp, color = Color.White)
                                }
                                Surface(
                                    onClick = { confirmClear = false },
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier.heightIn(min = 40.dp)
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("Cancel", fontSize = 11.sp, color = StadiumColors.TextSecondary)
                                    }
                                }
                            }
                        } else {
                            Surface(
                                onClick = { confirmClear = true },
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Transparent,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = StadiumColors.TextMuted, modifier = Modifier.size(16.dp))
                                    Text("Reset Board", fontSize = 12.sp, color = StadiumColors.TextMuted)
                                }
                            }
                        }
                    } else {
                        Text("Saved locally on device", fontSize = 11.sp, color = StadiumColors.TextDim)
                    }

                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StadiumColors.TextPrimary,
                            contentColor = Color(0xFF090D16)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Close", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ScorecardBottomSheet(
    state: CricketUiState,
    onClose: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    BackHandler(onBack = onClose)

    var activeTab by remember(state.isBowlingMode) {
        mutableStateOf(if (state.isBowlingMode) 1 else 0)
    }

    val oversStr = "${state.ballsBowled / 6}.${state.ballsBowled % 6}"
    val crr = if (state.ballsBowled > 0) {
        String.format(Locale.US, "%.2f", (state.runs.toDouble() / state.ballsBowled) * 6.0)
    } else "0.00"
    val hasMatchData = state.scorecard.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = StadiumColors.PanelDark,
            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
            tonalElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                    )
                }

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Assessment,
                            contentDescription = null,
                            tint = StadiumColors.AmberGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Match Scorecard",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (hasMatchData) {
                                    "${state.battingSquad.shortName} ${state.runs}/${state.wickets} ($oversStr Ov) · CRR $crr · Target ${state.targetRuns}"
                                } else {
                                    "${state.userSquad.shortName} vs ${state.oppSquad.shortName} · ${state.oversFormat.overs} Ov Format"
                                },
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = StadiumColors.AmberGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_scorecard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close scorecard",
                            tint = StadiumColors.TextSecondary
                        )
                    }
                }

                // Tabs: Batting Card / Bowling Figures
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "Batting Card", 1 to "Bowling Figures").forEach { (idx, label) ->
                        val selected = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) StadiumColors.AmberGold else StadiumColors.CardDark)
                                .border(
                                    1.dp,
                                    if (selected) StadiumColors.AmberGold else StadiumColors.BorderSubtle,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { activeTab = idx }
                                .testTag("scorecard_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF090D16) else StadiumColors.TextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = StadiumColors.BorderSubtle)

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (!hasMatchData) {
                        val previewBatters = state.battingSquad.batters
                        val previewBowlers = state.bowlingSquad.bowlers
                        Text(
                            text = if (activeTab == 0) {
                                "${state.battingSquad.name} Batting Lineup"
                            } else {
                                "${state.bowlingSquad.name} Bowling Attack"
                            },
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StadiumColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (activeTab == 0) {
                            previewBatters.forEachIndexed { idx, p ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}. ${p.name}", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                    Text("${p.role} · ${p.hand.name}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = StadiumColors.TextMuted)
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                            }
                        } else {
                            previewBowlers.forEach { b ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(b.name, fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                    Text("${b.style} · ${b.baseSpeedKmh} km/h", fontFamily = MonoFontFamily, fontSize = 11.sp, color = StadiumColors.AmberGold)
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                            }
                        }
                    } else if (activeTab == 0) {
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            Text("Batter", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.6f))
                            Text("Status", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.3f))
                            Text("R", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                            Text("B", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                            Text("4/6", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                            Text("SR", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                        }
                        HorizontalDivider(color = StadiumColors.BorderSubtle)
                        state.scorecard.forEachIndexed { idx, row ->
                            val isStriker = idx == state.activeBatterIndex && !row.out
                            val sr = if (row.balls > 0) String.format(Locale.US, "%.0f", (row.runs.toDouble() / row.balls) * 100.0) else "0"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isStriker) "${row.player.name} *" else row.player.name,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (isStriker) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isStriker) StadiumColors.AmberGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.6f).padding(end = 6.dp)
                                )
                                Text(
                                    text = when {
                                        row.out -> row.dismissalText
                                        isStriker -> "Batting"
                                        row.balls > 0 -> "Not Out"
                                        else -> "Yet to bat"
                                    },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = if (isStriker) StadiumColors.Emerald else StadiumColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.3f).padding(end = 6.dp)
                                )
                                Text("${row.runs}", fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                                Text("${row.balls}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                                Text("${row.fours}/${row.sixes}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                Text(sr, fontFamily = MonoFontFamily, fontSize = 11.sp, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            Text("Bowler", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1.8f))
                            Text("O", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                            Text("R", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(32.dp))
                            Text("W", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                            Text("Dots", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                            Text("Econ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                        }
                        HorizontalDivider(color = StadiumColors.BorderSubtle)
                        state.bowlerStats.forEach { stat ->
                            val isActive = stat.bowler.id == state.activeBowler.id
                            val ov = "${stat.balls / 6}.${stat.balls % 6}"
                            val ec = if (stat.balls > 0) String.format(Locale.US, "%.1f", (stat.runsConceded.toDouble() / stat.balls) * 6.0) else "0.0"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isActive) "${stat.bowler.name} *" else stat.bowler.name,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isActive) StadiumColors.AmberGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.8f).padding(end = 6.dp)
                                )
                                Text(ov, fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                Text("${stat.runsConceded}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.width(32.dp))
                                Text("${stat.wickets}", fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StadiumColors.AmberGold, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                                Text("${stat.dots}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.Emerald, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                                Text(ec, fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        }
                    }
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StadiumColors.FooterDark)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenLeaderboard,
                        shape = RoundedCornerShape(8.dp),
                        color = StadiumColors.CardElevated,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StadiumColors.AmberGold, modifier = Modifier.size(16.dp))
                            Text("Honors Board", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }

                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StadiumColors.TextPrimary,
                            contentColor = Color(0xFF090D16)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Done", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

