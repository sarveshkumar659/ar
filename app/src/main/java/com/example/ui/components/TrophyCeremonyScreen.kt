package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.example.game.Squads
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val spinOffset: Float
)

@Composable
fun TrophyCeremonyScreen(
    state: CricketUiState,
    onBackToHub: () -> Unit,
    onStartNewSeason: () -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler(onBack = onBackToHub)

    val tournament = state.tournament ?: return
    val awards = tournament.awards ?: return
    val champion = Squads.get(awards.championId)
    val runnerUp = Squads.get(awards.runnerUpId)
    val userWonTrophy = tournament.userSquadId == awards.championId

    val confetti = remember {
        val palette = listOf(
            StadiumColors.AmberGold,
            StadiumColors.Emerald,
            StadiumColors.SkyAccent,
            champion.primaryColor,
            Color.White
        )
        List(36) { idx ->
            ConfettiPiece(
                xFrac = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.45f + Random.nextFloat() * 0.65f,
                sizeDp = 6f + Random.nextFloat() * 6f,
                color = palette[idx % palette.size],
                spinOffset = Random.nextFloat() * 360f
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "ceremonyConfetti")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiFall"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumColors.DeepNight)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        // Confetti Celebration Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            confetti.forEach { piece ->
                val yNorm = (piece.yOffset + animProgress * piece.speed) % 1.0f
                val cx = (piece.xFrac * size.width) + sin((yNorm * 10f + piece.spinOffset).toDouble()).toFloat() * 14f
                val cy = yNorm * size.height
                val rot = piece.spinOffset + animProgress * 360f
                rotate(degrees = rot, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = piece.color.copy(alpha = 0.72f),
                        topLeft = Offset(cx - piece.sizeDp, cy - piece.sizeDp * 0.5f),
                        size = Size(piece.sizeDp * 2f, piece.sizeDp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Top Utility Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumColors.PanelDark.copy(alpha = 0.9f))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToHub,
                    modifier = Modifier.testTag("ceremony_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Tournament Hub",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trophy Presentation Ceremony",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = StadiumColors.AmberGold
                    )
                    Text(
                        text = "IPL Season ${tournament.seasonNumber} · Narendra Modi Stadium, Ahmedabad",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = StadiumColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onGoHome,
                    modifier = Modifier.testTag("ceremony_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = stringResource(R.string.cd_home),
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Trophy Presentation Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.5.dp, StadiumColors.AmberGold.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ipl_trophy_ceremony_1797603992758),
                            contentDescription = "IPL Championship Trophy on Presentation Podium",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.45f to StadiumColors.DeepNight.copy(alpha = 0.35f),
                                            1.0f to StadiumColors.DeepNight.copy(alpha = 0.95f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PlayerPortrait(
                                resId = champion.portraitResId,
                                contentDescription = champion.name,
                                accentColor = StadiumColors.AmberGold,
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (userWonTrophy) "VICTORY! YOU LIFT THE IPL TROPHY!" else "IPL SEASON ${tournament.seasonNumber} CHAMPIONS",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StadiumColors.AmberGold
                                )
                                Text(
                                    text = champion.name,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${awards.finalResultText} · Runner-up: ${runnerUp.shortName}",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = StadiumColors.Emerald
                                )
                            }
                        }
                    }
                }

                // Player of the Tournament Spotlight
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.AmberGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StadiumColors.AmberGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = StadiumColors.AmberGold, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PLAYER OF THE TOURNAMENT",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StadiumColors.AmberGold
                            )
                            Text(
                                text = awards.playerOfTournament,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${Squads.get(awards.playerTeamId).name} · Championship MVP",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = StadiumColors.TextSecondary
                            )
                        }
                    }
                }

                // Orange Cap & Purple Cap Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, Color(0xFFFF6B00).copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = Color(0xFFFF6B00), modifier = Modifier.size(16.dp))
                                Text("ORANGE CAP", fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B00))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = awards.orangeCapPlayer,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${awards.orangeCapRuns} Runs (${Squads.get(awards.orangeCapTeamId).shortName})",
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = StadiumColors.TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(16.dp))
                                Text("PURPLE CAP", fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA855F7))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = awards.purpleCapPlayer,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${awards.purpleCapWickets} Wkts (${Squads.get(awards.purpleCapTeamId).shortName})",
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = StadiumColors.TextSecondary
                            )
                        }
                    }
                }

                // Your Franchise Season Summary
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "YOUR CAMPAIGN · ${Squads.get(tournament.userSquadId).name.uppercase()}",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = StadiumColors.TextMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CampaignStat("League Rank", "#${tournament.userRank}", StadiumColors.AmberGold)
                            CampaignStat("Runs Scored", "${tournament.userSeasonRuns}", Color.White)
                            CampaignStat("Wickets", "${tournament.userSeasonWickets}", StadiumColors.Emerald)
                            CampaignStat("Sixes Hit", "${tournament.userSeasonSixes}", StadiumColors.SkyAccent)
                        }
                    }
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumColors.FooterDark)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackToHub,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardElevated,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("ceremony_standings_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Standings", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }

                Surface(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("ceremony_footer_home_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = StadiumColors.AmberGold, modifier = Modifier.size(16.dp))
                        Text("Home", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onStartNewSeason,
                    colors = ButtonDefaults.buttonColors(containerColor = StadiumColors.AmberGold, contentColor = Color(0xFF090D16)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp).testTag("ceremony_new_season_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Season", fontFamily = BodyFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CampaignStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = color)
        Text(label, fontFamily = BodyFontFamily, fontSize = 10.sp, color = StadiumColors.TextMuted)
    }
}
