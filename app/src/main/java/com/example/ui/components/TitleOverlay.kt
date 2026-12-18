package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CricketUiState
import com.example.game.MatchOvers
import com.example.game.PlayMode
import com.example.game.SquadConfig
import com.example.game.SquadId
import com.example.game.Squads
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors

@Composable
fun TitleOverlay(
    state: CricketUiState,
    onSelectSquad: (SquadId) -> Unit,
    onSelectOpponent: (SquadId) -> Unit,
    onSelectOvers: (MatchOvers) -> Unit,
    onSelectPlayMode: (PlayMode) -> Unit,
    onPlayerNameChange: (String) -> Unit,
    onToggleMute: () -> Unit,
    onStartMatch: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler(onBack = onGoHome)

    val activeSquad = state.userSquad
    val opponent = state.oppSquad
    val topScore = state.highScores.firstOrNull { it.oversFormat == state.oversFormat.overs }
        ?: state.highScores.firstOrNull()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 800.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
                    ) {
                        IconButton(
                            onClick = onGoHome,
                            modifier = Modifier.testTag("title_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = stringResource(R.string.cd_home),
                                tint = StadiumColors.AmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSquad.venue,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = StadiumColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (state.isBowlingMode) {
                                "Defend ${state.targetRuns} Runs (${state.oversFormat.overs} Overs)"
                            } else {
                                "Target ${state.targetRuns} Runs (${state.oversFormat.overs} Overs)"
                            },
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = StadiumColors.AmberGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenLeaderboard,
                        shape = RoundedCornerShape(10.dp),
                        color = StadiumColors.PanelDark.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_leaderboard_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = stringResource(R.string.cd_trophy),
                                tint = StadiumColors.AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "High Scores (${state.highScores.size})",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StadiumColors.TextPrimary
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
                            modifier = Modifier.testTag("title_mute_button")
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
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    TitleBrandingLockup(
                        topScore = topScore,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 24.dp)
                    )
                    MatchSetupCard(
                        state = state,
                        activeSquad = activeSquad,
                        opponent = opponent,
                        onSelectSquad = onSelectSquad,
                        onSelectOpponent = onSelectOpponent,
                        onSelectOvers = onSelectOvers,
                        onSelectPlayMode = onSelectPlayMode,
                        onPlayerNameChange = onPlayerNameChange,
                        onStartMatch = onStartMatch,
                        modifier = Modifier.widthIn(max = 480.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TitleBrandingLockup(topScore = topScore)
                    MatchSetupCard(
                        state = state,
                        activeSquad = activeSquad,
                        opponent = opponent,
                        onSelectSquad = onSelectSquad,
                        onSelectOpponent = onSelectOpponent,
                        onSelectOvers = onSelectOvers,
                        onSelectPlayMode = onSelectPlayMode,
                        onPlayerNameChange = onPlayerNameChange,
                        onStartMatch = onStartMatch,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (state.isBowlingMode) {
                    "Aim 3D Pitch Spot · Dial Swing/Turn · Time Express Release"
                } else {
                    "Tap Pitch to Swing · Choose Aim & Loft/Ground · Impact Sub Available"
                },
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                color = StadiumColors.TextMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun TitleBrandingLockup(
    topScore: com.example.game.HighScoreEntry?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Crossed Bats & Stumps Emblem
            Canvas(modifier = Modifier.size(64.dp)) {
                val w = size.width
                val h = size.height
                // 3 Stumps
                val stumpW = w * 0.08f
                val stumpH = h * 0.68f
                val topY = h * 0.22f
                listOf(0.35f, 0.50f, 0.65f).forEach { xf ->
                    drawRoundRect(
                        color = Color(0xFFF8FAFC),
                        topLeft = Offset(w * xf - stumpW / 2f, topY),
                        size = Size(stumpW, stumpH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                // 2 Bails
                drawRoundRect(
                    color = StadiumColors.AmberCta,
                    topLeft = Offset(w * 0.30f, topY - h * 0.07f),
                    size = Size(w * 0.18f, h * 0.055f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = StadiumColors.AmberCta,
                    topLeft = Offset(w * 0.52f, topY - h * 0.07f),
                    size = Size(w * 0.18f, h * 0.055f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // Diagonal Bat
                val batPath = Path().apply {
                    moveTo(w * 0.14f, h * 0.78f)
                    lineTo(w * 0.76f, h * 0.16f)
                    lineTo(w * 0.85f, h * 0.25f)
                    lineTo(w * 0.23f, h * 0.87f)
                    close()
                }
                drawPath(batPath, color = Color(0xFFD97706))
                drawPath(batPath, color = Color(0xFFFDE68A), style = Stroke(width = 2.5f))
                // Red Ball
                drawCircle(
                    color = Color(0xFFDC2626),
                    radius = w * 0.12f,
                    center = Offset(w * 0.76f, h * 0.72f)
                )
                drawCircle(
                    color = Color(0xFFFCA5A5),
                    radius = w * 0.12f,
                    center = Offset(w * 0.76f, h * 0.72f),
                    style = Stroke(width = 2f)
                )
            }

            Column {
                Text(
                    text = "CREASE & CROWD",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    letterSpacing = 1.sp,
                    color = StadiumColors.TextPrimary
                )
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(2.5.dp)
                        .background(StadiumColors.AmberCta)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.app_subtitle),
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 2.sp,
                    color = StadiumColors.AmberGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.app_description),
            fontFamily = BodyFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = StadiumColors.TextSecondary,
            modifier = Modifier.widthIn(max = 460.dp)
        )

        if (topScore != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StadiumColors.PanelDark.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "IPL Ground Record",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StadiumColors.AmberGold
                    )
                    Text("·", color = StadiumColors.TextDim)
                    Text(
                        text = "${topScore.runs}/${topScore.wickets} (${topScore.oversFormat} Ov)",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text("·", color = StadiumColors.TextDim)
                    Text(
                        text = topScore.playerLabel,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = StadiumColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchSetupCard(
    state: CricketUiState,
    activeSquad: SquadConfig,
    opponent: SquadConfig,
    onSelectSquad: (SquadId) -> Unit,
    onSelectOpponent: (SquadId) -> Unit,
    onSelectOvers: (MatchOvers) -> Unit,
    onSelectPlayMode: (PlayMode) -> Unit,
    onPlayerNameChange: (String) -> Unit,
    onStartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = StadiumColors.PanelDark.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header & Overs Format
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IPL Match Setup",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StadiumColors.CardElevated)
                        .border(1.dp, StadiumColors.BorderSubtle, RoundedCornerShape(8.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    MatchOvers.entries.forEach { ov ->
                        val active = state.oversFormat == ov
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) StadiumColors.AmberCta else Color.Transparent)
                                .clickable { onSelectOvers(ov) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${ov.overs} Ov",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color(0xFF090D16) else StadiumColors.TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 10 IPL Franchises Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.isBowlingMode) {
                        "Your Bowling XI (${Squads.LIST.size} Teams)"
                    } else {
                        "Your IPL Franchise (${Squads.LIST.size} Teams)"
                    },
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = StadiumColors.TextSecondary
                )
                Text(
                    text = if (state.isBowlingMode) {
                        "Lead: ${activeSquad.bowlers[0].name}"
                    } else {
                        "Sub: ${activeSquad.impactPlayer.name}"
                    },
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = StadiumColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 4.dp)
            ) {
                items(Squads.LIST, key = { it.id.name }) { squad ->
                    val active = squad.id == state.selectedSquadId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) StadiumColors.CardActive else StadiumColors.CardDark)
                            .border(
                                1.2.dp,
                                if (active) StadiumColors.AmberGold else StadiumColors.BorderSubtle,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectSquad(squad.id) }
                            .padding(8.dp)
                            .testTag("squad_card_${squad.shortName}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayerPortrait(
                            resId = squad.portraitResId,
                            contentDescription = "${squad.batters[0].name} (${squad.shortName})",
                            accentColor = squad.primaryColor,
                            size = 42.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${squad.shortName} · ${squad.city}",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(squad.primaryColor)
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
                                )
                            }
                            Text(
                                text = "${squad.batters[0].name} · ${squad.bowlers[0].name}",
                                fontFamily = BodyFontFamily,
                                fontSize = 10.sp,
                                color = StadiumColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${activeSquad.name}: ${activeSquad.specialtyLabel}",
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                color = StadiumColors.AmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Opponent XI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.isBowlingMode) "AI Batting XI" else "Opponent Bowling XI",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = StadiumColors.TextSecondary
                )
                Text(
                    text = opponent.name,
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = StadiumColors.TextMuted
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            val opponents = Squads.LIST.filter { it.id != state.selectedSquadId }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                opponents.chunked(5).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { opp ->
                            val active = opp.id == state.opponentSquadId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) StadiumColors.CardActive else StadiumColors.CardDark)
                                    .border(
                                        1.dp,
                                        if (active) StadiumColors.AmberGold else StadiumColors.BorderSubtle,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onSelectOpponent(opp.id) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "vs ${opp.shortName}",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.White else StadiumColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Play Mode Toggle (3-way)
            Text(
                text = "Play Mode",
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = StadiumColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(StadiumColors.CardDark)
                    .border(1.dp, StadiumColors.BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PlayMode.entries.forEach { mode ->
                    val active = state.playMode == mode
                    val activeBg = when (mode) {
                        PlayMode.MANUAL_BAT -> StadiumColors.TextPrimary
                        PlayMode.BOWLING -> StadiumColors.AmberGold
                        PlayMode.AUTO_BAT -> StadiumColors.Emerald
                    }
                    val tag = when (mode) {
                        PlayMode.MANUAL_BAT -> "play_mode_bat"
                        PlayMode.BOWLING -> "play_mode_bowl"
                        PlayMode.AUTO_BAT -> "play_mode_auto"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) activeBg else Color.Transparent)
                            .clickable { onSelectPlayMode(mode) }
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                            .testTag(tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Color(0xFF090D16) else StadiumColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Captain Name
            Text(
                text = "Captain Name (for High-Score Board)",
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = StadiumColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = state.playerName,
                onValueChange = onPlayerNameChange,
                singleLine = true,
                placeholder = { Text("Skipper", color = StadiumColors.TextDim) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = StadiumColors.CardDark,
                    unfocusedContainerColor = StadiumColors.CardDark,
                    focusedBorderColor = StadiumColors.AmberGold,
                    unfocusedBorderColor = StadiumColors.BorderSubtle
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("captain_name_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Start Match CTA
            Button(
                onClick = onStartMatch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StadiumColors.AmberGold,
                    contentColor = Color(0xFF090D16)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_match_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isBowlingMode) {
                        "Start Bowling Match (${activeSquad.shortName} vs ${opponent.shortName})"
                    } else {
                        "Start IPL Match (${activeSquad.shortName} vs ${opponent.shortName})"
                    },
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
