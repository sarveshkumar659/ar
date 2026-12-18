package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.game.DeliveryKind
import com.example.game.DeliveryTypeStat
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StadiumColors
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MatchStatsScreen(
    state: CricketUiState,
    onBackToSummary: () -> Unit,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler(onBack = onBackToSummary)

    val balls = state.ballsBowled
    val runRate = if (balls > 0) (state.runs.toDouble() / balls) * 6.0 else 0.0
    val reqRunRate = state.targetRuns.toDouble() / state.oversFormat.overs.coerceAtLeast(1)
    val dotPct = if (balls > 0) (state.dotBalls.toDouble() / balls) * 100.0 else 0.0
    val oversStr = "${balls / 6}.${balls % 6}"
    val fastest = if (state.fastestBallKmh > 0) state.fastestBallKmh else state.activeBowler.baseSpeedKmh

    val deliveryRows = state.deliveryStats.ifEmpty {
        DeliveryKind.entries.map { DeliveryTypeStat(it) }
    }
    val maxWicketsInType = deliveryRows.maxOfOrNull { it.wickets }?.coerceAtLeast(1) ?: 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumColors.DeepNight.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumColors.PanelDark)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToSummary,
                    modifier = Modifier.testTag("stats_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_summary),
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Text(
                        text = "Post-Match Statistics",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.battingSquad.shortName} vs ${state.bowlingSquad.shortName} · ${state.oversFormat.overs} Ov · ${state.runs}/${state.wickets} ($oversStr)",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = StadiumColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onGoHome,
                    modifier = Modifier.testTag("stats_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = stringResource(R.string.cd_home),
                        tint = StadiumColors.AmberGold
                    )
                }
            }

            HorizontalDivider(color = StadiumColors.BorderSubtle)

            // Scrollable Analytics Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 2x2 Core Match Analytics Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        title = "Run Rate",
                        value = String.format(Locale.US, "%.2f", runRate),
                        subtitle = "Req RR: ${String.format(Locale.US, "%.2f", reqRunRate)}",
                        detail = "${state.runs}/${state.wickets} in $oversStr ov",
                        accent = StadiumColors.AmberGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "Economy",
                        value = String.format(Locale.US, "%.2f", runRate),
                        subtitle = "${state.bowlingSquad.shortName} Bowling Econ",
                        detail = "${state.fours}×4 · ${state.sixes}×6 conceded",
                        accent = StadiumColors.SkyAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Dot Ball % Card with mini progress bar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "DOT BALL %",
                                fontFamily = BodyFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = StadiumColors.TextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f%%", dotPct),
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                color = StadiumColors.Emerald
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((dotPct / 100.0).toFloat().coerceIn(0f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(StadiumColors.Emerald)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${state.dotBalls} of $balls balls",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = StadiumColors.TextSecondary
                            )
                        }
                    }

                    StatTile(
                        title = if (state.isBowlingMode) "Wickets Taken" else "Wickets Lost",
                        value = "${state.wickets}",
                        subtitle = "5-Wicket Match Cap",
                        detail = "Fastest: $fastest km/h",
                        accent = if (state.wickets > 0) StadiumColors.RoseAlert else StadiumColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Wicket Breakdown by Delivery Type Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Assessment,
                                    contentDescription = null,
                                    tint = StadiumColors.AmberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Wickets by Delivery Type",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "${state.wickets} Total W",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StadiumColors.AmberGold
                            )
                        }

                        if (state.wickets == 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StadiumColors.CardElevated,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No wickets fell during this innings. Showing delivery & dot-ball distribution below.",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = StadiumColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        deliveryRows.forEachIndexed { idx, stat ->
                            DeliveryBreakdownRow(
                                stat = stat,
                                totalWickets = state.wickets,
                                maxWicketsInType = maxWicketsInType
                            )
                            if (idx < deliveryRows.lastIndex) {
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.06f),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Over-by-Over Runs Card
                if (state.overRuns.isNotEmpty()) {
                    val maxOverRuns = (state.overRuns.maxOrNull() ?: 6).coerceAtLeast(6)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumColors.CardDark,
                        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Speed,
                                        contentDescription = null,
                                        tint = StadiumColors.Emerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Over-by-Over Runs",
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "${state.overRuns.size} Overs",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = StadiumColors.TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                state.overRuns.forEachIndexed { idx, overRun ->
                                    val barRatio = (overRun.toFloat() / maxOverRuns.toFloat()).coerceIn(0.08f, 1f)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(38.dp)
                                    ) {
                                        Text(
                                            text = "$overRun",
                                            fontFamily = MonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(22.dp)
                                                .height(72.dp),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(barRatio)
                                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                                    .background(
                                                        if (overRun >= 12) StadiumColors.AmberGold
                                                        else StadiumColors.Emerald
                                                    )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Ov ${idx + 1}",
                                            fontFamily = BodyFontFamily,
                                            fontSize = 10.sp,
                                            color = StadiumColors.TextMuted,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Footer Bar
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
                    onClick = onBackToSummary,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardElevated,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stats_summary_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Summary",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Surface(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumColors.CardDark,
                    border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stats_footer_home_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            tint = StadiumColors.AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Home",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (!state.isTournamentMatch) {
                    Button(
                        onClick = onPlayAgain,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StadiumColors.AmberGold,
                            contentColor = Color(0xFF090D16)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("stats_play_again_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Play Again",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    subtitle: String,
    detail: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StadiumColors.CardDark,
        border = BorderStroke(1.dp, StadiumColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title.uppercase(Locale.US),
                fontFamily = BodyFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = StadiumColors.TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = StadiumColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = detail,
                fontFamily = BodyFontFamily,
                fontSize = 10.sp,
                color = StadiumColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DeliveryBreakdownRow(
    stat: DeliveryTypeStat,
    totalWickets: Int,
    maxWicketsInType: Int
) {
    val accentColor = when (stat.kind) {
        DeliveryKind.FAST_YORKER -> Color(0xFFEF4444)
        DeliveryKind.SEAM_GOOD -> Color(0xFFF59E0B)
        DeliveryKind.BOUNCER -> Color(0xFF38BDF8)
        DeliveryKind.OFF_SPIN -> Color(0xFFA855F7)
        DeliveryKind.SLOW_CUTTER -> Color(0xFF34D399)
    }
    val barFraction = if (stat.wickets > 0) {
        (stat.wickets.toFloat() / maxWicketsInType.toFloat()).coerceIn(0.12f, 1f)
    } else 0f
    val sharePct = if (totalWickets > 0) ((stat.wickets.toDouble() / totalWickets) * 100.0).roundToInt() else 0

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stat.kind.label,
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                val econ = if (stat.balls > 0) {
                    String.format(Locale.US, "%.1f econ", (stat.runs.toDouble() / stat.balls) * 6.0)
                } else "No deliveries"
                Text(
                    text = "${stat.balls}b · ${stat.runs}r · ${stat.dots} dots · $econ",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = StadiumColors.TextMuted
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (stat.wickets > 0) accentColor.copy(alpha = 0.2f) else StadiumColors.CardElevated,
                border = BorderStroke(
                    1.dp,
                    if (stat.wickets > 0) accentColor.copy(alpha = 0.6f) else StadiumColors.BorderSubtle
                )
            ) {
                Text(
                    text = if (totalWickets > 0 && stat.wickets > 0) {
                        "${stat.wickets} W ($sharePct%)"
                    } else {
                        "${stat.wickets} W"
                    },
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (stat.wickets > 0) accentColor else StadiumColors.TextMuted,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            if (barFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(accentColor)
                )
            }
        }
    }
}
