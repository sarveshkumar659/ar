package com.example

import android.graphics.Color
import android.opengl.GLSurfaceView
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.CricketViewModel
import com.example.game.GamePhase
import com.example.game.gl.StadiumGLRenderer
import com.example.ui.components.BroadcastHud
import com.example.ui.components.HighScoreModal
import com.example.ui.components.HomeScreen
import com.example.ui.components.MatchOverModal
import com.example.ui.components.MatchStatsScreen
import com.example.ui.components.PauseModal
import com.example.ui.components.ScorecardBottomSheet
import com.example.ui.components.TitleOverlay
import com.example.ui.components.TournamentHubScreen
import com.example.ui.components.TrophyCeremonyScreen
import com.example.ui.theme.CreaseAndCrowdTheme
import com.example.ui.theme.StadiumColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            CreaseAndCrowdTheme {
                CreaseAndCrowdApp()
            }
        }
    }
}

@Composable
fun CreaseAndCrowdApp(viewModel: CricketViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val viewportCd = androidx.compose.ui.res.stringResource(R.string.cd_stadium_viewport)

    // Handle system back during live gameplay to pause cleanly
    BackHandler(enabled = state.phase == GamePhase.PLAYING && !state.showLeaderboard && !state.showScorecard) {
        viewModel.pauseMatch()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumColors.DeepNight)
    ) {
        // Real-time 3D OpenGL Cricket Stadium Viewport
        StadiumGLViewport(
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = viewportCd }
        )

        if (state.phase == GamePhase.HOME) {
            HomeScreen(
                state = state,
                onQuickStart = viewModel::quickStartMode,
                onOpenSetup = viewModel::openMatchSetup,
                onOpenTournament = viewModel::openTournamentHub,
                onOpenLeaderboard = viewModel::openLeaderboard,
                onOpenScorecard = viewModel::openScorecard,
                onToggleMute = viewModel::toggleMute
            )
        }

        if (state.phase == GamePhase.TITLE) {
            TitleOverlay(
                state = state,
                onSelectSquad = viewModel::selectSquad,
                onSelectOpponent = viewModel::selectOpponent,
                onSelectOvers = viewModel::selectOvers,
                onSelectPlayMode = viewModel::setPlayMode,
                onPlayerNameChange = viewModel::setPlayerName,
                onToggleMute = viewModel::toggleMute,
                onStartMatch = viewModel::startNewMatch,
                onOpenLeaderboard = viewModel::openLeaderboard,
                onGoHome = viewModel::goHome
            )
        }

        if (state.phase == GamePhase.PLAYING || state.phase == GamePhase.PAUSED) {
            BroadcastHud(
                state = state,
                meterFlow = viewModel.meterSnapshot,
                onChangeDirection = viewModel::changeDirection,
                onChangeElevation = viewModel::changeElevation,
                onSwingOrBowl = viewModel::swingOrBowl,
                onTriggerShot = viewModel::triggerShot,
                onUpdatePitchSpot = viewModel::updatePitchSpot,
                onUpdateSwing = viewModel::updateSwing,
                onCycleBowler = viewModel::cycleUserBowler,
                onToggleMute = viewModel::toggleMute,
                onCycleCameraPreset = viewModel::cycleCameraPreset,
                onPause = viewModel::pauseMatch,
                onGoHome = viewModel::goHome,
                onOpenScorecard = viewModel::openScorecard,
                onUseImpactSub = viewModel::useImpactSub,
                onToggleAutoBat = viewModel::toggleAutoBat
            )
        }

        if (state.phase == GamePhase.PAUSED) {
            PauseModal(
                onResume = viewModel::resumeMatch,
                onRestart = viewModel::startNewMatch,
                onQuitToTitle = viewModel::quitToTitle,
                onGoHome = viewModel::goHome
            )
        }

        if (state.phase == GamePhase.MATCH_OVER && !state.showLeaderboard && !state.showScorecard) {
            MatchOverModal(
                state = state,
                onPlayAgain = viewModel::startNewMatch,
                onChangeSquad = viewModel::quitToTitle,
                onGoHome = viewModel::goHome,
                onOpenLeaderboard = viewModel::openLeaderboard,
                onOpenStats = viewModel::openMatchStats,
                onContinueTournament = viewModel::continueFromTournamentMatch
            )
        }

        if (state.phase == GamePhase.MATCH_STATS && !state.showLeaderboard && !state.showScorecard) {
            MatchStatsScreen(
                state = state,
                onBackToSummary = viewModel::closeMatchStats,
                onPlayAgain = viewModel::startNewMatch,
                onGoHome = viewModel::goHome
            )
        }

        if (state.phase == GamePhase.TOURNAMENT_HUB && !state.showLeaderboard && !state.showScorecard) {
            TournamentHubScreen(
                state = state,
                onStartNewSeason = viewModel::startNewTournamentSeason,
                onResetSeason = viewModel::resetTournamentSetup,
                onPlayFixture = viewModel::playTournamentFixture,
                onSimNextMatchday = viewModel::simulateNextTournamentMatchday,
                onSimToCeremony = viewModel::simulatePlayoffsToCeremony,
                onOpenCeremony = viewModel::openTrophyCeremony,
                onGoHome = viewModel::goHome
            )
        }

        if (state.phase == GamePhase.TOURNAMENT_CEREMONY && !state.showLeaderboard && !state.showScorecard) {
            TrophyCeremonyScreen(
                state = state,
                onBackToHub = viewModel::closeTrophyCeremony,
                onStartNewSeason = viewModel::resetTournamentSetup,
                onGoHome = viewModel::goHome
            )
        }

        if (state.showScorecard) {
            ScorecardBottomSheet(
                state = state,
                onClose = viewModel::closeScorecard,
                onOpenLeaderboard = viewModel::openLeaderboard
            )
        }

        if (state.showLeaderboard) {
            HighScoreModal(
                entries = state.highScores,
                onClose = viewModel::closeLeaderboard,
                onClearScores = viewModel::clearHighScores
            )
        }
    }
}

@Composable
private fun StadiumGLViewport(
    viewModel: CricketViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val glSurfaceView = remember {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(2)
            preserveEGLContextOnPause = true
            setRenderer(StadiumGLRenderer(viewModel.simulation))
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView.onResume()
                Lifecycle.Event.ON_PAUSE -> glSurfaceView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        factory = { glSurfaceView },
        modifier = modifier
    )
}
