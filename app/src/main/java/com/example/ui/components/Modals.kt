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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
    onQuitToTitle: () -> Unit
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
                        Icon(Icons.Filled.Home, contentDescription = null, tint = StadiumColors.TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Return to Lobby", fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = StadiumColors.TextSecondary)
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
    onOpenLeaderboard: () -> Unit
) {
    BackHandler(onBack = onChangeSquad)

    val won = state.runs >= state.targetRuns
    val strikeRate = if (state.ballsBowled > 0) {
        String.format(Locale.US, "%.1f", (state.runs.toDouble() / state.ballsBowled) * 100.0)
    } else "0.0"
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerPortrait(
                                resId = state.battingSquad.portraitResId,
                                contentDescription = state.battingSquad.name,
                                accentColor = state.battingSquad.primaryColor,
                                size = 48.dp
                            )
                            Column {
                                Text(
                                    text = "${state.battingSquad.name} vs ${state.bowlingSquad.name} · ${state.oversFormat.overs} Ov",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = StadiumColors.TextMuted
                                )
                                Text(
                                    text = if (won) {
                                        "Victory by ${(6 - state.wickets).coerceAtLeast(1)} Wickets"
                                    } else {
                                        "Fell ${state.targetRuns - state.runs} Runs Short"
                                    },
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    color = Color.White
                                )
                            }
                        }

                        if (state.isNewRecord) {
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

                HorizontalDivider(color = StadiumColors.BorderSubtle)

                // Scorecard Table
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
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

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StadiumColors.FooterDark)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            Text("High Scores", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }

                    Surface(
                        onClick = onChangeSquad,
                        shape = RoundedCornerShape(8.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = StadiumColors.TextSecondary, modifier = Modifier.size(16.dp))
                            Text("Squads", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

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
