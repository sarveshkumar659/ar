package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CricketUiState
import com.example.game.PlayMode
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors

@Composable
fun HomeScreen(
    state: CricketUiState,
    onQuickStart: (PlayMode) -> Unit,
    onOpenSetup: (PlayMode?) -> Unit,
    onOpenTournament: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenScorecard: () -> Unit,
    onToggleMute: () -> Unit
) {
    val userSquad = state.userSquad
    val oppSquad = state.oppSquad
    val topScore = state.highScores.firstOrNull { it.oversFormat == state.oversFormat.overs }
        ?: state.highScores.firstOrNull()

    Box(modifier = Modifier.fillMaxSize()) {
        // Golden-hour Stadium Hero Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_home_stadium_1797600508056),
            contentDescription = stringResource(R.string.cd_home_stadium_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic Scrim Preserving Golden Sky & Turf Contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to StadiumColors.DeepNight.copy(alpha = 0.84f),
                            0.32f to StadiumColors.DeepNight.copy(alpha = 0.36f),
                            0.62f to StadiumColors.DeepNight.copy(alpha = 0.72f),
                            1.0f to StadiumColors.DeepNight.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWide = maxWidth >= 760.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StadiumColors.PanelDark.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StadiumColors.Emerald)
                            )
                            Text(
                                text = "${userSquad.city.uppercase()} · MATCHDAY LIVE",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StadiumColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                            color = StadiumColors.PanelDark.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_leaderboard_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                                    text = "Honors (${state.highScores.size})",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StadiumColors.TextPrimary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StadiumColors.PanelDark.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, StadiumColors.BorderSubtle)
                        ) {
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier.testTag("home_mute_button")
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

                Spacer(modifier = Modifier.height(22.dp))

                // Hero Headline & Featured Matchup
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 920.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "GOLDEN HOUR AT THE CREASE",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = StadiumColors.AmberGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "CREASE & CROWD",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isWide) 52.sp else 42.sp,
                        lineHeight = if (isWide) 52.sp else 42.sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp, bottom = 8.dp)
                            .width(180.dp)
                            .height(3.dp)
                            .background(StadiumColors.AmberCta)
                    )
                    Text(
                        text = "Step out under the stadium floodlights. Chase towering targets with live swing timing, or take the new ball to castle batters with pace, swing, and pinpoint pitch spots.",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = StadiumColors.TextPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.widthIn(max = 560.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Current Featured Matchup Banner Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StadiumColors.PanelDark.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, StadiumColors.AmberGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                                    PlayerPortrait(
                                        resId = userSquad.portraitResId,
                                        contentDescription = userSquad.name,
                                        accentColor = userSquad.primaryColor,
                                        size = 42.dp
                                    )
                                    PlayerPortrait(
                                        resId = oppSquad.portraitResId,
                                        contentDescription = oppSquad.name,
                                        accentColor = oppSquad.primaryColor,
                                        size = 42.dp
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${userSquad.shortName} vs ${oppSquad.shortName} · ${state.oversFormat.overs} Overs",
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = topScore?.let {
                                            "Ground Record: ${it.runs}/${it.wickets} by ${it.playerLabel}"
                                        } ?: "${userSquad.venue} · Target ${state.targetRuns}",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        color = StadiumColors.AmberGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = { onOpenSetup(null) },
                                shape = RoundedCornerShape(10.dp),
                                color = StadiumColors.CardElevated,
                                border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_customize_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = null,
                                        tint = StadiumColors.AmberGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Squads",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Flagship IPL Championship Tournament Card
                    val activeT = state.tournament?.takeIf { it.active }
                    HomeModeCard(
                        title = "IPL Championship",
                        badge = if (activeT != null) {
                            "SEASON ${activeT.seasonNumber} · ${activeT.stage.label.uppercase()}"
                        } else {
                            "FULL 10-TEAM TOURNAMENT"
                        },
                        description = if (activeT != null) {
                            val tShort = com.example.game.Squads.get(activeT.userSquadId).shortName
                            "Continue with $tShort (Rank #${activeT.userRank}) · League Points Table, Playoffs & Trophy Ceremony."
                        } else {
                            "Compete across 9 league rounds, climb the NRR points table, battle Top-4 playoffs, & lift the IPL Trophy."
                        },
                        ctaLabel = if (activeT != null) "Continue" else "Enter League",
                        accentColor = StadiumColors.AmberGold,
                        icon = Icons.Filled.EmojiEvents,
                        testTag = "home_mode_tournament",
                        onClick = onOpenTournament,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Play Mode Cards (Bat Chase, Bowling Attack, Auto Match)
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HomeModeCard(
                                title = "Bat & Chase",
                                badge = "TIMING METER",
                                description = "Pick Pull, Straight, or Drive, time the sweet spot, & unleash your Impact Sub.",
                                ctaLabel = "Play Batting",
                                accentColor = StadiumColors.AmberGold,
                                icon = Icons.Filled.SportsCricket,
                                testTag = "home_mode_bat",
                                onClick = { onQuickStart(PlayMode.MANUAL_BAT) },
                                modifier = Modifier.weight(1f)
                            )
                            HomeModeCard(
                                title = "Bowling Attack",
                                badge = "NEW MINI-GAME",
                                description = "Place your 3D pitch spot, bend swing or spin, and hit express pace on release.",
                                ctaLabel = "Bowl Now",
                                accentColor = StadiumColors.Emerald,
                                icon = Icons.Filled.GpsFixed,
                                testTag = "home_mode_bowl",
                                onClick = { onQuickStart(PlayMode.BOWLING) },
                                modifier = Modifier.weight(1f)
                            )
                            HomeModeCard(
                                title = "Auto Match",
                                badge = "BROADCAST SIM",
                                description = "Watch AI stars battle ball-by-ball across Bowler Cam, Stump Cam, & Aerial 3D.",
                                ctaLabel = "Watch Sim",
                                accentColor = StadiumColors.SkyAccent,
                                icon = Icons.Filled.Tv,
                                testTag = "home_mode_auto",
                                onClick = { onQuickStart(PlayMode.AUTO_BAT) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeModeCard(
                                title = "Bat & Chase",
                                badge = "TIMING METER",
                                description = "Time the sweet spot, aim Pull / Straight / Drive, & deploy your Impact Sub.",
                                ctaLabel = "Play Batting",
                                accentColor = StadiumColors.AmberGold,
                                icon = Icons.Filled.SportsCricket,
                                testTag = "home_mode_bat",
                                onClick = { onQuickStart(PlayMode.MANUAL_BAT) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HomeModeCard(
                                title = "Bowling Attack",
                                badge = "NEW MINI-GAME",
                                description = "Aim the 3D pitch spot, bend swing & seam, and nail express pace on release.",
                                ctaLabel = "Bowl Now",
                                accentColor = StadiumColors.Emerald,
                                icon = Icons.Filled.GpsFixed,
                                testTag = "home_mode_bowl",
                                onClick = { onQuickStart(PlayMode.BOWLING) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HomeModeCard(
                                title = "Auto Match",
                                badge = "BROADCAST SIM",
                                description = "Watch AI squads clash under lights across 4 live 3D camera angles.",
                                ctaLabel = "Watch Sim",
                                accentColor = StadiumColors.SkyAccent,
                                icon = Icons.Filled.Tv,
                                testTag = "home_mode_auto",
                                onClick = { onQuickStart(PlayMode.AUTO_BAT) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bottom Action Row: Match Setup + Scorecard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onOpenSetup(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StadiumColors.AmberGold,
                                contentColor = Color(0xFF090D16)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("home_setup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Match Setup · 10 Squads",
                                fontFamily = BodyFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            onClick = onOpenScorecard,
                            shape = RoundedCornerShape(12.dp),
                            color = StadiumColors.PanelDark.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, StadiumColors.AmberGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("home_scorecard_bottom_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Assessment,
                                    contentDescription = stringResource(R.string.cd_scorecard),
                                    tint = StadiumColors.AmberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Scorecard",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Crease & Crowd · 3D Match-Day Cricket",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = StadiumColors.TextMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun HomeModeCard(
    title: String,
    badge: String,
    description: String,
    ctaLabel: String,
    accentColor: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = StadiumColors.PanelDark.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        tonalElevation = 6.dp,
        modifier = modifier
            .heightIn(min = 96.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = badge,
                            fontFamily = MonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = accentColor
                        )
                        Text(
                            text = title,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFF090D16),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = ctaLabel,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF090D16)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = StadiumColors.TextSecondary
            )
        }
    }
}
