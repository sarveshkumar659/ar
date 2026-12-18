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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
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
import com.example.game.FixtureStage
import com.example.game.MatchOvers
import com.example.game.PlayMode
import com.example.game.PointsTableRow
import com.example.game.SquadId
import com.example.game.Squads
import com.example.game.TournamentFixture
import com.example.game.TournamentStage
import com.example.game.TournamentState
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors
import java.util.Locale

private enum class TournamentTab(val label: String) {
    POINTS("Points Table"),
    PLAYOFFS("Playoffs"),
    SCHEDULE("Schedule")
}

@Composable
fun TournamentHubScreen(
    state: CricketUiState,
    onStartNewSeason: (SquadId, MatchOvers) -> Unit,
    onResetSeason: () -> Unit,
    onPlayFixture: (TournamentFixture, PlayMode) -> Unit,
    onSimNextMatchday: () -> Unit,
    onSimToCeremony: () -> Unit,
    onOpenCeremony: () -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler(onBack = onGoHome)

    val tournament = state.tournament
    if (tournament == null || !tournament.active) {
        TournamentSetupContent(
            initialSquadId = state.selectedSquadId,
            initialOvers = state.oversFormat,
            onStartSeason = onStartNewSeason,
            onGoHome = onGoHome
        )
        return
    }

    var activeTab by remember { mutableStateOf(TournamentTab.POINTS) }
    var chosenMode by remember { mutableStateOf(PlayMode.MANUAL_BAT) }
    var confirmReset by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumColors.DeepNight.copy(alpha = 0.95f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumColors.PanelDark)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onGoHome,
                    modifier = Modifier.testTag("tournament_home_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_home),
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Text(
                        text = "IPL Championship · Season ${tournament.seasonNumber}",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${tournament.stage.label} · ${tournament.oversFormat.overs} Overs · Your Team: ${Squads.get(tournament.userSquadId).shortName} (#${tournament.userRank})",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = StadiumColors.AmberGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (confirmReset) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = {
                                confirmReset = false
                                onResetSeason()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StadiumColors.WicketRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Reset", fontSize = 11.sp, color = Color.White)
                        }
                        IconButton(onClick = { confirmReset = false }) {
                            Icon(Icons.Filled.Home, contentDescription = "Cancel reset", tint = StadiumColors.TextMuted)
                        }
                    }
                } else {
                    IconButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.testTag("tournament_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "New Tournament Season",
                            tint = StadiumColors.TextSecondary
                        )
                    }
                }
            }

            HorizontalDivider(color = StadiumColors.BorderSubtle)

            // Active Next Fixture / Stage Banner Card
            TournamentActionCard(
                tournament = tournament,
                chosenMode = chosenMode,
                onSelectMode = { chosenMode = it },
                onPlayFixture = { fixture -> onPlayFixture(fixture, chosenMode) },
                onSimNext = onSimNextMatchday,
                onSimToCeremony = onSimToCeremony,
                onOpenCeremony = onOpenCeremony
            )

            // Tab Strip (Points Table, Playoffs, Schedule)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TournamentTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val tag = when (tab) {
                        TournamentTab.POINTS -> "tab_points_table"
                        TournamentTab.PLAYOFFS -> "tab_playoffs"
                        TournamentTab.SCHEDULE -> "tab_schedule"
                    }
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) StadiumColors.AmberGold else StadiumColors.CardDark,
                        border = BorderStroke(
                            1.dp,
                            if (selected) StadiumColors.AmberGold else StadiumColors.BorderSubtle
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag(tag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (tab) {
                                    TournamentTab.POINTS -> Icons.Filled.Leaderboard
                                    TournamentTab.PLAYOFFS -> Icons.Filled.EmojiEvents
                                    TournamentTab.SCHEDULE -> Icons.Filled.Schedule
                                },
                                contentDescription = null,
                                tint = if (selected) Color(0xFF090D16) else StadiumColors.TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tab.label,
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF090D16) else StadiumColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Tab Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                when (activeTab) {
                    TournamentTab.POINTS -> PointsTableTab(tournament = tournament)
                    TournamentTab.PLAYOFFS -> PlayoffsScheduleTab(
                        tournament = tournament,
                        chosenMode = chosenMode,
                        onPlayFixture = { f -> onPlayFixture(f, chosenMode) },
                        onSimNext = onSimNextMatchday,
                        onOpenCeremony = onOpenCeremony
                    )
                    TournamentTab.SCHEDULE -> FixturesScheduleTab(
                        tournament = tournament,
                        onPlayFixture = { f -> onPlayFixture(f, chosenMode) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TournamentSetupContent(
    initialSquadId: SquadId,
    initialOvers: MatchOvers,
    onStartSeason: (SquadId, MatchOvers) -> Unit,
    onGoHome: () -> Unit
) {
    var pickedSquad by remember { mutableStateOf(initialSquadId) }
    var pickedOvers by remember { mutableStateOf(initialOvers) }
    val selectedSquad = Squads.get(pickedSquad)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumColors.DeepNight.copy(alpha = 0.95f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumColors.PanelDark)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onGoHome,
                    modifier = Modifier.testTag("tournament_setup_home_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_home),
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IPL Championship",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = Color.White
                    )
                    Text(
                        text = "10 Franchises · 9 League Rounds · Top-4 Playoffs · Trophy Ceremony",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = StadiumColors.AmberGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = StadiumColors.BorderSubtle)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Selected Franchise Preview
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, selectedSquad.primaryColor.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerPortrait(
                            resId = selectedSquad.portraitResId,
                            contentDescription = selectedSquad.name,
                            accentColor = selectedSquad.primaryColor,
                            size = 54.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YOUR FRANCHISE",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StadiumColors.AmberGold
                            )
                            Text(
                                text = selectedSquad.name,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${selectedSquad.venue} · ${selectedSquad.specialtyLabel}",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = StadiumColors.TextSecondary,
                                maxLines = 2
                            )
                        }
                    }
                }

                Text(
                    text = "Select Franchise (10 IPL Teams)",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StadiumColors.TextSecondary
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Squads.LIST.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { sq ->
                                val active = sq.id == pickedSquad
                                Surface(
                                    onClick = { pickedSquad = sq.id },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) StadiumColors.CardActive else StadiumColors.CardDark,
                                    border = BorderStroke(
                                        if (active) 1.5.dp else 1.dp,
                                        if (active) sq.primaryColor else StadiumColors.BorderSubtle
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .testTag("tournament_pick_${sq.shortName.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PlayerPortrait(
                                            resId = sq.portraitResId,
                                            contentDescription = sq.name,
                                            accentColor = sq.primaryColor,
                                            size = 34.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sq.shortName,
                                                fontFamily = DisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = Color.White
                                            )
                                            Text(
                                                text = sq.city,
                                                fontFamily = BodyFontFamily,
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

                Text(
                    text = "Match Format Per Fixture",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StadiumColors.TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MatchOvers.entries.forEach { ov ->
                        val active = ov == pickedOvers
                        Surface(
                            onClick = { pickedOvers = ov },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) StadiumColors.AmberGold else StadiumColors.CardDark,
                            border = BorderStroke(1.dp, if (active) StadiumColors.AmberGold else StadiumColors.BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${ov.overs} Overs",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color(0xFF090D16) else Color.White
                                )
                                Text(
                                    text = "Par ${ov.targetRuns}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    color = if (active) Color(0xFF090D16).copy(alpha = 0.78f) else StadiumColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Start Season CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumColors.FooterDark)
                    .navigationBarsPadding()
                    .padding(14.dp)
            ) {
                Button(
                    onClick = { onStartSeason(pickedSquad, pickedOvers) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StadiumColors.AmberGold,
                        contentColor = Color(0xFF090D16)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_tournament_season_button")
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start IPL Season with ${selectedSquad.shortName}",
                        fontFamily = BodyFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TournamentActionCard(
    tournament: TournamentState,
    chosenMode: PlayMode,
    onSelectMode: (PlayMode) -> Unit,
    onPlayFixture: (TournamentFixture) -> Unit,
    onSimNext: () -> Unit,
    onSimToCeremony: () -> Unit,
    onOpenCeremony: () -> Unit
) {
    val nextUser = tournament.nextUserFixture

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StadiumColors.CardDark,
        border = BorderStroke(1.dp, StadiumColors.AmberGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when {
                tournament.stage == TournamentStage.COMPLETED && tournament.championId != null -> {
                    val champ = Squads.get(tournament.championId)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerPortrait(
                                resId = champ.portraitResId,
                                contentDescription = champ.name,
                                accentColor = champ.primaryColor,
                                size = 44.dp
                            )
                            Column {
                                Text(
                                    text = "SEASON ${tournament.seasonNumber} CHAMPIONS",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StadiumColors.AmberGold
                                )
                                Text(
                                    text = champ.name,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    color = Color.White
                                )
                            }
                        }
                        Button(
                            onClick = onOpenCeremony,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StadiumColors.AmberGold,
                                contentColor = Color(0xFF090D16)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_ceremony_button")
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Ceremony", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                nextUser != null -> {
                    val home = Squads.get(nextUser.homeSquadId)
                    val away = Squads.get(nextUser.awaySquadId)
                    val stageTag = if (nextUser.stage == FixtureStage.LEAGUE) {
                        "MATCHDAY ${nextUser.roundNumber} OF 9 · MATCH #${nextUser.matchNumber}"
                    } else {
                        "${nextUser.stage.label.uppercase(Locale.US)} · KNOCKOUT"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stageTag,
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StadiumColors.AmberGold
                            )
                            Text(
                                text = "${home.shortName} vs ${away.shortName}",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = Color.White
                            )
                            Text(
                                text = nextUser.venue,
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = StadiumColors.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                            PlayerPortrait(home.portraitResId, home.name, home.primaryColor, size = 40.dp)
                            PlayerPortrait(away.portraitResId, away.name, away.primaryColor, size = 40.dp)
                        }
                    }

                    // Play Mode Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayMode.entries.forEach { mode ->
                            val selected = chosenMode == mode
                            Surface(
                                onClick = { onSelectMode(mode) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) StadiumColors.Emerald.copy(alpha = 0.22f) else StadiumColors.PanelDark,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) StadiumColors.Emerald else StadiumColors.BorderSubtle
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                                    Text(
                                        text = mode.label,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) StadiumColors.Emerald else StadiumColors.TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onPlayFixture(nextUser) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StadiumColors.AmberGold,
                                contentColor = Color(0xFF090D16)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tournament_play_match_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Play ${nextUser.stage.shortLabel}",
                                fontFamily = BodyFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            onClick = onSimNext,
                            shape = RoundedCornerShape(8.dp),
                            color = StadiumColors.CardElevated,
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tournament_sim_match_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.FastForward, contentDescription = null, tint = StadiumColors.TextSecondary, modifier = Modifier.size(16.dp))
                                Text("Sim Round", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = StadiumColors.TextSecondary)
                            }
                        }
                    }
                }

                else -> {
                    val waitingPlayoff = tournament.nextPlayoffFixture
                    val headline = if (tournament.userQualifiedForPlayoffs && waitingPlayoff != null) {
                        "Awaiting ${waitingPlayoff.stage.label} Result"
                    } else {
                        "Finished #${tournament.userRank} · Eliminated Before Final"
                    }
                    Text(
                        text = headline,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Simulate the remaining playoff matches to crown the IPL Champion and open the Trophy Ceremony.",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = StadiumColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onSimNext,
                            shape = RoundedCornerShape(8.dp),
                            color = StadiumColors.CardElevated,
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text("Sim Next Match", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }
                        }
                        Button(
                            onClick = onSimToCeremony,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StadiumColors.AmberGold,
                                contentColor = Color(0xFF090D16)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Sim to Trophy", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointsTableTab(tournament: TournamentState) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StadiumColors.CardDark,
        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.TextMuted, modifier = Modifier.width(24.dp))
                Text("Team", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.TextMuted, modifier = Modifier.weight(1f))
                Text("P", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                Text("W", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                Text("L", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                Text("NRR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(54.dp))
                Text("PTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StadiumColors.AmberGold, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
            }
            HorizontalDivider(color = StadiumColors.BorderSubtle)

            tournament.pointsTable.forEachIndexed { idx, row ->
                val squad = Squads.get(row.squadId)
                val isUser = row.squadId == tournament.userSquadId
                val inTopFour = idx < 4
                val nrrText = String.format(Locale.US, "%+.3f", row.netRunRate)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isUser) StadiumColors.AmberGold.copy(alpha = 0.14f) else Color.Transparent)
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (inTopFour) StadiumColors.Emerald else StadiumColors.TextMuted,
                        modifier = Modifier.width(24.dp)
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(squad.primaryColor)
                        )
                        Text(
                            text = if (isUser) "${squad.shortName} ★" else squad.shortName,
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            fontWeight = if (isUser) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isUser) StadiumColors.AmberGold else Color.White
                        )
                        if (inTopFour) {
                            Text(
                                text = "Q",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = StadiumColors.Emerald
                            )
                        }
                    }
                    Text("${row.played}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextSecondary, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                    Text("${row.won}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = Color.White, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                    Text("${row.lost}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = StadiumColors.TextMuted, textAlign = TextAlign.End, modifier = Modifier.width(26.dp))
                    Text(
                        text = nrrText,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = if (row.netRunRate >= 0) StadiumColors.Emerald else StadiumColors.RoseAlert,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(54.dp)
                    )
                    Text(
                        text = "${row.points}",
                        fontFamily = MonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = StadiumColors.AmberGold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(34.dp)
                    )
                }

                if (idx == 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(color = StadiumColors.Emerald.copy(alpha = 0.55f), modifier = Modifier.weight(1f))
                        Text(
                            text = "TOP 4 QUALIFY FOR PLAYOFFS",
                            fontFamily = MonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = StadiumColors.Emerald
                        )
                        HorizontalDivider(color = StadiumColors.Emerald.copy(alpha = 0.55f), modifier = Modifier.weight(1f))
                    }
                } else if (idx < tournament.pointsTable.lastIndex) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                }
            }
        }
    }
}

@Composable
private fun PlayoffsScheduleTab(
    tournament: TournamentState,
    chosenMode: PlayMode,
    onPlayFixture: (TournamentFixture) -> Unit,
    onSimNext: () -> Unit,
    onOpenCeremony: () -> Unit
) {
    val q1 = tournament.playoffFixtures.firstOrNull { it.stage == FixtureStage.QUALIFIER_1 }
    val elim = tournament.playoffFixtures.firstOrNull { it.stage == FixtureStage.ELIMINATOR }
    val q2 = tournament.playoffFixtures.firstOrNull { it.stage == FixtureStage.QUALIFIER_2 }
    val finalMatch = tournament.playoffFixtures.firstOrNull { it.stage == FixtureStage.FINAL }

    val proj1 = tournament.pointsTable.getOrNull(0)?.squadId
    val proj2 = tournament.pointsTable.getOrNull(1)?.squadId
    val proj3 = tournament.pointsTable.getOrNull(2)?.squadId
    val proj4 = tournament.pointsTable.getOrNull(3)?.squadId

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PlayoffSlotCard(
            title = "Qualifier 1 · #1 vs #2",
            subtitle = "Winner advances directly to IPL Final · Loser drops to Qualifier 2",
            fixture = q1,
            fallbackHome = proj1?.let { "${Squads.get(it).shortName} (Proj #1)" } ?: "Seed #1",
            fallbackAway = proj2?.let { "${Squads.get(it).shortName} (Proj #2)" } ?: "Seed #2",
            userSquadId = tournament.userSquadId,
            accent = StadiumColors.Emerald,
            onPlay = onPlayFixture,
            onSim = onSimNext
        )

        PlayoffSlotCard(
            title = "Eliminator · #3 vs #4",
            subtitle = "Winner advances to Qualifier 2 · Loser eliminated",
            fixture = elim,
            fallbackHome = proj3?.let { "${Squads.get(it).shortName} (Proj #3)" } ?: "Seed #3",
            fallbackAway = proj4?.let { "${Squads.get(it).shortName} (Proj #4)" } ?: "Seed #4",
            userSquadId = tournament.userSquadId,
            accent = StadiumColors.SkyAccent,
            onPlay = onPlayFixture,
            onSim = onSimNext
        )

        PlayoffSlotCard(
            title = "Qualifier 2 · Virtual Semi-Final",
            subtitle = "Loser of Qualifier 1 vs Winner of Eliminator",
            fixture = q2,
            fallbackHome = "Loser Q1",
            fallbackAway = "Winner Eliminator",
            userSquadId = tournament.userSquadId,
            accent = StadiumColors.AmberCta,
            onPlay = onPlayFixture,
            onSim = onSimNext
        )

        PlayoffSlotCard(
            title = "IPL Grand Final",
            subtitle = "Narendra Modi Stadium, Ahmedabad · Trophy Presentation Ceremony",
            fixture = finalMatch,
            fallbackHome = "Winner Qualifier 1",
            fallbackAway = "Winner Qualifier 2",
            userSquadId = tournament.userSquadId,
            accent = StadiumColors.AmberGold,
            onPlay = onPlayFixture,
            onSim = onSimNext,
            onOpenCeremony = if (tournament.stage == TournamentStage.COMPLETED) onOpenCeremony else null
        )
    }
}

@Composable
private fun PlayoffSlotCard(
    title: String,
    subtitle: String,
    fixture: TournamentFixture?,
    fallbackHome: String,
    fallbackAway: String,
    userSquadId: SquadId,
    accent: Color,
    onPlay: (TournamentFixture) -> Unit,
    onSim: () -> Unit,
    onOpenCeremony: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StadiumColors.CardDark,
        border = BorderStroke(1.dp, accent.copy(alpha = if (fixture != null) 0.55f else 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Color.White
                )
                val statusText = when {
                    fixture == null -> "Projected"
                    fixture.played -> "Completed"
                    else -> "Scheduled"
                }
                Text(
                    text = statusText,
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Text(text = subtitle, fontFamily = BodyFontFamily, fontSize = 11.sp, color = StadiumColors.TextMuted)

            if (fixture != null) {
                val h = Squads.get(fixture.homeSquadId)
                val a = Squads.get(fixture.awaySquadId)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${h.shortName} vs ${a.shortName}",
                        fontFamily = BodyFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (fixture.played) {
                        Text(
                            text = fixture.resultSummary,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StadiumColors.AmberGold
                        )
                    } else if (fixture.involves(userSquadId)) {
                        Button(
                            onClick = { onPlay(fixture) },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF090D16)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Play Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Surface(
                            onClick = onSim,
                            shape = RoundedCornerShape(8.dp),
                            color = StadiumColors.CardElevated,
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text("Sim Match", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }
                        }
                    }
                }
                if (onOpenCeremony != null) {
                    Button(
                        onClick = onOpenCeremony,
                        colors = ButtonDefaults.buttonColors(containerColor = StadiumColors.AmberGold, contentColor = Color(0xFF090D16)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Trophy Presentation Ceremony", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    text = "$fallbackHome  vs  $fallbackAway",
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    color = StadiumColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun FixturesScheduleTab(
    tournament: TournamentState,
    onPlayFixture: (TournamentFixture) -> Unit
) {
    var onlyMine by remember { mutableStateOf(true) }
    val list = if (onlyMine) {
        tournament.fixtures.filter { it.involves(tournament.userSquadId) }
    } else {
        tournament.fixtures
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(true to "My Franchise (${Squads.get(tournament.userSquadId).shortName})", false to "All Fixtures (${tournament.fixtures.size})")
                .forEach { (mine, label) ->
                    val active = onlyMine == mine
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) StadiumColors.AmberGold else StadiumColors.CardDark)
                            .border(1.dp, if (active) StadiumColors.AmberGold else StadiumColors.BorderSubtle, RoundedCornerShape(8.dp))
                            .clickable { onlyMine = mine }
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

        list.forEach { f ->
            val home = Squads.get(f.homeSquadId)
            val away = Squads.get(f.awaySquadId)
            val isNextUser = f.id == tournament.nextUserFixture?.id

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isNextUser) StadiumColors.CardActive else StadiumColors.CardDark,
                border = BorderStroke(
                    1.dp,
                    if (isNextUser) StadiumColors.AmberGold else StadiumColors.BorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (f.stage == FixtureStage.LEAGUE) "MD ${f.roundNumber} · Match ${f.matchNumber}" else f.stage.label,
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = if (isNextUser) StadiumColors.AmberGold else StadiumColors.TextMuted
                        )
                        Text(
                            text = "${home.shortName} vs ${away.shortName}",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (f.played) {
                                "${home.shortName} ${f.homeRuns}/${f.homeWickets} · ${away.shortName} ${f.awayRuns}/${f.awayWickets} · ${f.resultSummary}"
                            } else f.venue,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = if (f.played) StadiumColors.Emerald else StadiumColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!f.played && isNextUser) {
                        Button(
                            onClick = { onPlayFixture(f) },
                            colors = ButtonDefaults.buttonColors(containerColor = StadiumColors.AmberGold, contentColor = Color(0xFF090D16)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Play", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
