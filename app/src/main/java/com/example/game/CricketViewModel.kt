package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.gl.SimulationCallbacks
import com.example.game.gl.StadiumSimulation
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CricketUiState(
    val phase: GamePhase = GamePhase.HOME,
    val selectedSquadId: SquadId = SquadId.MI,
    val opponentSquadId: SquadId = SquadId.CSK,
    val oversFormat: MatchOvers = MatchOvers.TWO,
    val playMode: PlayMode = PlayMode.MANUAL_BAT,
    val cameraPreset: CameraPreset = CameraPreset.BROADCAST,
    val playerName: String = "Skipper",
    val highScores: List<HighScoreEntry> = emptyList(),
    val showLeaderboard: Boolean = false,
    val showScorecard: Boolean = false,
    val muted: Boolean = false,

    val runs: Int = 0,
    val wickets: Int = 0,
    val ballsBowled: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val perfectShots: Int = 0,
    val dotBalls: Int = 0,
    val fastestBallKmh: Int = 0,
    val scorecard: List<BatterInningsStat> = emptyList(),
    val bowlerStats: List<BowlerMatchStat> = emptyList(),
    val deliveryStats: List<DeliveryTypeStat> = DeliveryKind.entries.map { DeliveryTypeStat(it) },
    val overRuns: List<Int> = emptyList(),
    val activeBatterIndex: Int = 0,
    val selectedBowlerIndex: Int = 0,
    val impactUsed: Boolean = false,
    val thisOverLog: List<String> = emptyList(),
    val lastOutcome: BallOutcome? = null,
    val currentDelivery: DeliverySpec? = null,
    val ballLive: Boolean = false,
    val bowlerRunningUp: Boolean = false,
    val waitingNextBall: Boolean = false,

    val shotDirection: ShotDirection = ShotDirection.STRAIGHT,
    val shotElevation: ShotElevation = ShotElevation.LOFTED,

    // User Bowling Controls
    val userPitchX: Float = 0.04f,
    val userPitchZ: Float = 4.2f,
    val userSwingX: Float = -0.18f,

    val tournament: TournamentState? = null,
    val isTournamentMatch: Boolean = false,
    val activeTournamentFixtureId: String? = null,
    val activeTournamentStageLabel: String = "",

    val isNewRecord: Boolean = false,
    val savedRank: Int = 1
) {
    val autoBat: Boolean get() = playMode == PlayMode.AUTO_BAT
    val isBowlingMode: Boolean get() = playMode == PlayMode.BOWLING

    val userSquad: SquadConfig get() = Squads.get(selectedSquadId)
    val oppSquad: SquadConfig get() = Squads.get(opponentSquadId)

    val battingSquad: SquadConfig
        get() = if (isBowlingMode) oppSquad else userSquad

    val bowlingSquad: SquadConfig
        get() = if (isBowlingMode) userSquad else oppSquad

    val totalBalls: Int get() = oversFormat.overs * 6
    val targetRuns: Int get() = oversFormat.targetRuns

    val activeBatter: PlayerProfile
        get() = scorecard.getOrNull(activeBatterIndex)?.player
            ?: battingSquad.batters[activeBatterIndex.coerceAtMost(battingSquad.batters.lastIndex)]

    val activeBatterStat: BatterInningsStat
        get() = scorecard.getOrNull(activeBatterIndex) ?: BatterInningsStat(activeBatter)

    val activeBowler: BowlerProfile
        get() {
            val bowlers = bowlingSquad.bowlers
            return if (isBowlingMode) {
                bowlers[selectedBowlerIndex.coerceIn(0, bowlers.lastIndex)]
            } else {
                val overIdx = ballsBowled / 6
                bowlers[overIdx % bowlers.size]
            }
        }

    val activeBowlerStat: BowlerMatchStat
        get() = bowlerStats.firstOrNull { it.bowler.id == activeBowler.id }
            ?: BowlerMatchStat(activeBowler)
}

class CricketViewModel(application: Application) : AndroidViewModel(application) {

    private val leaderboardRepo = LeaderboardRepository(application.applicationContext)
    private val tournamentRepo = TournamentRepository(application.applicationContext)
    val audioEngine = StadiumAudioEngine(application.applicationContext)

    private val _uiState = MutableStateFlow(CricketUiState())
    val uiState: StateFlow<CricketUiState> = _uiState.asStateFlow()

    private val _meterSnapshot = MutableStateFlow(LiveMeterSnapshot())
    val meterSnapshot: StateFlow<LiveMeterSnapshot> = _meterSnapshot.asStateFlow()

    private var nextBallJob: Job? = null

    val simulation = StadiumSimulation(
        audioEngine = audioEngine,
        callbacks = object : SimulationCallbacks {
            override fun onMeterTick(snapshot: LiveMeterSnapshot) {
                _meterSnapshot.value = snapshot
            }

            override fun onBallReleased(spec: DeliverySpec) {
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            currentDelivery = spec,
                            bowlerRunningUp = false,
                            fastestBallKmh = maxOf(it.fastestBallKmh, spec.speedKmh)
                        )
                    }
                }
            }

            override fun onBallResolved(outcome: BallOutcome) {
                viewModelScope.launch {
                    handleBallResolved(outcome)
                }
            }

            override fun onDeliveryCycleComplete() {
                viewModelScope.launch {
                    handleDeliveryCycleComplete()
                }
            }
        }
    )

    init {
        viewModelScope.launch {
            leaderboardRepo.scoresFlow.collect { scores ->
                _uiState.update { it.copy(highScores = scores) }
            }
        }
        viewModelScope.launch {
            tournamentRepo.tournamentFlow.collect { tState ->
                _uiState.update { it.copy(tournament = tState) }
            }
        }
        syncSimulationConfig(_uiState.value)
    }

    private fun syncSimulationConfig(state: CricketUiState) {
        simulation.phase = state.phase
        simulation.playMode = state.playMode
        simulation.battingSquad = state.battingSquad
        simulation.bowlingSquad = state.bowlingSquad
        simulation.activeBatter = state.activeBatter
        simulation.activeBowler = state.activeBowler
        simulation.autoBat = state.autoBat
        simulation.cameraPreset = state.cameraPreset
        simulation.userPitchX = state.userPitchX
        simulation.userPitchZ = state.userPitchZ
        simulation.userSwingX = state.userSwingX
        simulation.liveRuns = state.runs
        simulation.liveWickets = state.wickets
        simulation.liveBalls = state.ballsBowled
        simulation.liveTarget = state.targetRuns
        simulation.liveTotalBalls = state.totalBalls
    }

    fun selectSquad(id: SquadId) {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            val nextOpponent = if (id == cur.opponentSquadId) {
                Squads.getOpponentSquad(id).id
            } else {
                cur.opponentSquadId
            }
            cur.copy(selectedSquadId = id, opponentSquadId = nextOpponent).also {
                syncSimulationConfig(it)
            }
        }
    }

    fun selectOpponent(id: SquadId) {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            cur.copy(opponentSquadId = id).also { syncSimulationConfig(it) }
        }
    }

    fun selectOvers(overs: MatchOvers) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(oversFormat = overs) }
    }

    fun setPlayMode(mode: PlayMode) {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            val nextCam = if (mode == PlayMode.BOWLING && cur.cameraPreset == CameraPreset.BROADCAST) {
                CameraPreset.BOWLER_END
            } else if (mode != PlayMode.BOWLING && cur.cameraPreset == CameraPreset.BOWLER_END) {
                CameraPreset.BROADCAST
            } else {
                cur.cameraPreset
            }
            cur.copy(playMode = mode, cameraPreset = nextCam).also {
                syncSimulationConfig(it)
            }
        }
    }

    fun toggleAutoBat() {
        val next = if (_uiState.value.autoBat) PlayMode.MANUAL_BAT else PlayMode.AUTO_BAT
        setPlayMode(next)
    }

    fun setPlayerName(name: String) {
        _uiState.update { it.copy(playerName = name.take(18)) }
    }

    fun toggleMute() {
        val next = !_uiState.value.muted
        audioEngine.setMuted(next)
        _uiState.update { it.copy(muted = next) }
    }

    fun cycleCameraPreset() {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            cur.copy(cameraPreset = cur.cameraPreset.next()).also { syncSimulationConfig(it) }
        }
    }

    fun openLeaderboard() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showLeaderboard = true, showScorecard = false) }
    }

    fun closeLeaderboard() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showLeaderboard = false) }
    }

    fun openScorecard() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showScorecard = true, showLeaderboard = false) }
    }

    fun closeScorecard() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showScorecard = false) }
    }

    fun openMatchStats() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(phase = GamePhase.MATCH_STATS, showScorecard = false, showLeaderboard = false) }
    }

    fun closeMatchStats() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(phase = GamePhase.MATCH_OVER) }
    }

    fun clearHighScores() {
        audioEngine.playUiClick()
        viewModelScope.launch {
            leaderboardRepo.clearHighScores()
        }
    }

    fun updatePitchSpot(pitchX: Float, pitchZ: Float) {
        val clampedX = pitchX.coerceIn(-0.56f, 0.56f)
        val clampedZ = pitchZ.coerceIn(-1.2f, 8.0f)
        _uiState.update { cur ->
            cur.copy(userPitchX = clampedX, userPitchZ = clampedZ).also {
                simulation.userPitchX = clampedX
                simulation.userPitchZ = clampedZ
            }
        }
    }

    fun updateSwing(swingX: Float) {
        val clamped = swingX.coerceIn(-0.46f, 0.46f)
        _uiState.update { cur ->
            cur.copy(userSwingX = clamped).also {
                simulation.userSwingX = clamped
            }
        }
    }

    fun cycleUserBowler() {
        val cur = _uiState.value
        if (cur.ballLive || cur.bowlerRunningUp) return
        audioEngine.playUiClick()
        _uiState.update { state ->
            val size = state.bowlingSquad.bowlers.size
            val nextIdx = (state.selectedBowlerIndex + 1) % size
            state.copy(selectedBowlerIndex = nextIdx).also { syncSimulationConfig(it) }
        }
    }

    fun startNewMatch(keepTournamentContext: Boolean = false) {
        audioEngine.startAmbientCrowd()
        audioEngine.setAmbientLevel(AmbientLevel.LIVE)
        audioEngine.playUiClick()

        nextBallJob?.cancel()
        simulation.resetForNewMatch()

        _uiState.update { cur ->
            val initialCard = cur.battingSquad.batters.map { BatterInningsStat(player = it) }
            val initialBowlers = cur.bowlingSquad.bowlers.map { BowlerMatchStat(bowler = it) }
            cur.copy(
                phase = GamePhase.PLAYING,
                runs = 0,
                wickets = 0,
                ballsBowled = 0,
                fours = 0,
                sixes = 0,
                perfectShots = 0,
                dotBalls = 0,
                fastestBallKmh = 0,
                scorecard = initialCard,
                bowlerStats = initialBowlers,
                deliveryStats = DeliveryKind.entries.map { DeliveryTypeStat(it) },
                overRuns = emptyList(),
                activeBatterIndex = 0,
                selectedBowlerIndex = 0,
                impactUsed = false,
                thisOverLog = emptyList(),
                lastOutcome = null,
                currentDelivery = null,
                ballLive = false,
                bowlerRunningUp = false,
                waitingNextBall = false,
                showLeaderboard = false,
                isTournamentMatch = if (keepTournamentContext) cur.isTournamentMatch else false,
                activeTournamentFixtureId = if (keepTournamentContext) cur.activeTournamentFixtureId else null,
                activeTournamentStageLabel = if (keepTournamentContext) cur.activeTournamentStageLabel else ""
            ).also { syncSimulationConfig(it) }
        }

        if (_uiState.value.playMode != PlayMode.BOWLING) {
            scheduleNextDelivery(550L)
        }
    }

    fun openTournamentHub() {
        audioEngine.playUiClick()
        audioEngine.setAmbientLevel(AmbientLevel.IDLE)
        nextBallJob?.cancel()
        simulation.resetForNewMatch()
        _uiState.update { cur ->
            cur.copy(
                phase = GamePhase.TOURNAMENT_HUB,
                showLeaderboard = false,
                showScorecard = false,
                isTournamentMatch = false,
                activeTournamentFixtureId = null,
                activeTournamentStageLabel = ""
            ).also { syncSimulationConfig(it) }
        }
    }

    fun startNewTournamentSeason(squadId: SquadId, overs: MatchOvers) {
        audioEngine.playUiClick()
        val nextSeason = (_uiState.value.tournament?.seasonNumber ?: 0) + 1
        val fresh = TournamentEngine.createNewTournament(
            userSquadId = squadId,
            oversFormat = overs,
            seasonNumber = nextSeason
        )
        _uiState.update { cur ->
            cur.copy(
                selectedSquadId = squadId,
                opponentSquadId = Squads.getOpponentSquad(squadId).id,
                oversFormat = overs,
                tournament = fresh,
                phase = GamePhase.TOURNAMENT_HUB
            ).also { syncSimulationConfig(it) }
        }
        viewModelScope.launch {
            tournamentRepo.saveTournament(fresh)
        }
    }

    fun resetTournamentSetup() {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            cur.copy(tournament = null, phase = GamePhase.TOURNAMENT_HUB)
        }
        viewModelScope.launch {
            tournamentRepo.clearTournament()
        }
    }

    fun playTournamentFixture(fixture: TournamentFixture, mode: PlayMode) {
        val tState = _uiState.value.tournament ?: return
        if (fixture.played || !fixture.involves(tState.userSquadId)) return
        val oppId = fixture.opponentOf(tState.userSquadId)

        _uiState.update { cur ->
            val nextCam = if (mode == PlayMode.BOWLING && cur.cameraPreset == CameraPreset.BROADCAST) {
                CameraPreset.BOWLER_END
            } else if (mode != PlayMode.BOWLING && cur.cameraPreset == CameraPreset.BOWLER_END) {
                CameraPreset.BROADCAST
            } else {
                cur.cameraPreset
            }
            cur.copy(
                selectedSquadId = tState.userSquadId,
                opponentSquadId = oppId,
                oversFormat = tState.oversFormat,
                playMode = mode,
                cameraPreset = nextCam,
                isTournamentMatch = true,
                activeTournamentFixtureId = fixture.id,
                activeTournamentStageLabel = "${fixture.stage.shortLabel} · M${fixture.matchNumber}"
            ).also { syncSimulationConfig(it) }
        }
        startNewMatch(keepTournamentContext = true)
    }

    fun simulateNextTournamentMatchday() {
        val curT = _uiState.value.tournament ?: return
        audioEngine.playUiClick()
        val updated = TournamentEngine.simulateNextMatchdayOrPlayoff(curT)
        val completedNow = curT.stage != TournamentStage.COMPLETED && updated.stage == TournamentStage.COMPLETED
        if (completedNow) {
            audioEngine.playCrowdReaction(CrowdReactionType.VICTORY)
        }
        _uiState.update { cur ->
            cur.copy(
                tournament = updated,
                phase = if (completedNow) GamePhase.TOURNAMENT_CEREMONY else GamePhase.TOURNAMENT_HUB
            )
        }
        viewModelScope.launch {
            tournamentRepo.saveTournament(updated)
        }
    }

    fun simulatePlayoffsToCeremony() {
        val curT = _uiState.value.tournament ?: return
        audioEngine.playUiClick()
        val updated = TournamentEngine.simulateRemainingPlayoffsToEnd(curT)
        audioEngine.playCrowdReaction(CrowdReactionType.VICTORY)
        _uiState.update { cur ->
            cur.copy(
                tournament = updated,
                phase = GamePhase.TOURNAMENT_CEREMONY
            )
        }
        viewModelScope.launch {
            tournamentRepo.saveTournament(updated)
        }
    }

    fun continueFromTournamentMatch() {
        audioEngine.playUiClick()
        val tState = _uiState.value.tournament
        val completed = tState?.stage == TournamentStage.COMPLETED
        if (completed) {
            audioEngine.playCrowdReaction(CrowdReactionType.VICTORY)
        }
        _uiState.update { cur ->
            cur.copy(
                isTournamentMatch = false,
                activeTournamentFixtureId = null,
                activeTournamentStageLabel = "",
                phase = if (completed) GamePhase.TOURNAMENT_CEREMONY else GamePhase.TOURNAMENT_HUB
            ).also { syncSimulationConfig(it) }
        }
    }

    fun openTrophyCeremony() {
        audioEngine.playUiClick()
        audioEngine.playCrowdReaction(CrowdReactionType.VICTORY)
        _uiState.update { it.copy(phase = GamePhase.TOURNAMENT_CEREMONY) }
    }

    fun closeTrophyCeremony() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(phase = GamePhase.TOURNAMENT_HUB) }
    }

    fun pauseMatch() {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            cur.copy(phase = GamePhase.PAUSED).also { syncSimulationConfig(it) }
        }
    }

    fun resumeMatch() {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            cur.copy(phase = GamePhase.PLAYING).also { syncSimulationConfig(it) }
        }
    }

    fun openMatchSetup(mode: PlayMode? = null) {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            val targetMode = mode ?: cur.playMode
            val nextCam = if (targetMode == PlayMode.BOWLING && cur.cameraPreset == CameraPreset.BROADCAST) {
                CameraPreset.BOWLER_END
            } else if (targetMode != PlayMode.BOWLING && cur.cameraPreset == CameraPreset.BOWLER_END) {
                CameraPreset.BROADCAST
            } else {
                cur.cameraPreset
            }
            cur.copy(
                phase = GamePhase.TITLE,
                playMode = targetMode,
                cameraPreset = nextCam
            ).also { syncSimulationConfig(it) }
        }
    }

    fun quickStartMode(mode: PlayMode) {
        setPlayMode(mode)
        startNewMatch()
    }

    fun goHome() {
        audioEngine.playUiClick()
        audioEngine.setAmbientLevel(AmbientLevel.IDLE)
        nextBallJob?.cancel()
        simulation.resetForNewMatch()
        _uiState.update { cur ->
            cur.copy(
                phase = GamePhase.HOME,
                ballLive = false,
                bowlerRunningUp = false,
                waitingNextBall = false,
                lastOutcome = null,
                currentDelivery = null,
                isTournamentMatch = false,
                activeTournamentFixtureId = null,
                activeTournamentStageLabel = ""
            ).also { syncSimulationConfig(it) }
        }
    }

    fun quitToTitle() {
        audioEngine.playUiClick()
        audioEngine.setAmbientLevel(AmbientLevel.IDLE)
        nextBallJob?.cancel()
        simulation.resetForNewMatch()
        _uiState.update { cur ->
            cur.copy(
                phase = GamePhase.TITLE,
                ballLive = false,
                bowlerRunningUp = false,
                waitingNextBall = false,
                lastOutcome = null,
                currentDelivery = null,
                isTournamentMatch = false,
                activeTournamentFixtureId = null,
                activeTournamentStageLabel = ""
            ).also { syncSimulationConfig(it) }
        }
    }

    fun useImpactSub() {
        val cur = _uiState.value
        if (cur.impactUsed || cur.ballLive || cur.isBowlingMode) return
        audioEngine.playUiClick()
        audioEngine.playCrowdReaction(CrowdReactionType.FOUR)
        val impact = cur.battingSquad.impactPlayer
        _uiState.update { state ->
            val updatedCard = state.scorecard.mapIndexed { idx, row ->
                if (idx == state.activeBatterIndex) BatterInningsStat(player = impact) else row
            }
            state.copy(impactUsed = true, scorecard = updatedCard).also {
                syncSimulationConfig(it)
            }
        }
    }

    fun changeDirection(dir: ShotDirection) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(shotDirection = dir) }
    }

    fun changeElevation(elev: ShotElevation) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(shotElevation = elev) }
    }

    fun swingOrBowl() {
        val cur = _uiState.value
        if (cur.phase != GamePhase.PLAYING) return
        if (cur.isBowlingMode) {
            if (cur.bowlerRunningUp) {
                simulation.releaseUserBowl()
            } else if (!cur.ballLive && !cur.waitingNextBall) {
                startUserBowl()
            }
            return
        }
        if (cur.ballLive) {
            simulation.triggerSwing(cur.shotDirection, cur.shotElevation)
        } else if (!cur.waitingNextBall) {
            scheduleNextDelivery(40L)
        }
    }

    fun startUserBowl() {
        val st = _uiState.value
        if (st.phase != GamePhase.PLAYING || !st.isBowlingMode) return
        if (st.ballLive || st.bowlerRunningUp || st.waitingNextBall) return
        if (st.ballsBowled >= st.totalBalls || st.wickets >= 5 || st.runs >= st.targetRuns) return

        audioEngine.playUiClick()
        _uiState.update {
            it.copy(
                lastOutcome = null,
                waitingNextBall = false,
                ballLive = true,
                bowlerRunningUp = true
            )
        }
        simulation.startUserBowlRunUp(st.activeBowler, st.activeBatter)
    }

    fun triggerShot(elevation: ShotElevation) {
        val cur = _uiState.value
        if (cur.isBowlingMode) {
            swingOrBowl()
            return
        }
        _uiState.update { it.copy(shotElevation = elevation) }
        if (cur.phase != GamePhase.PLAYING) return
        if (cur.ballLive) {
            simulation.triggerSwing(cur.shotDirection, elevation)
        } else if (!cur.waitingNextBall) {
            scheduleNextDelivery(40L)
        }
    }

    private fun scheduleNextDelivery(delayMs: Long) {
        nextBallJob?.cancel()
        nextBallJob = viewModelScope.launch {
            delay(delayMs)
            val st = _uiState.value
            if (st.phase != GamePhase.PLAYING || st.isBowlingMode) return@launch
            if (st.ballsBowled >= st.totalBalls || st.wickets >= 5) return@launch

            _uiState.update {
                it.copy(
                    lastOutcome = null,
                    waitingNextBall = false,
                    ballLive = true
                )
            }
            simulation.triggerDelivery(st.activeBowler, st.activeBatter)
        }
    }

    private fun handleBallResolved(outcome: BallOutcome) {
        _uiState.update { st ->
            val token = if (outcome.isWicket) "W" else outcome.runs.toString()
            val nextOverLog = if (st.ballsBowled % 6 == 0) listOf(token) else st.thisOverLog + token
            val bowlerName = st.activeBowler.name
            val nextCard = st.scorecard.mapIndexed { idx, row ->
                if (idx != st.activeBatterIndex) row
                else row.copy(
                    runs = row.runs + outcome.runs,
                    balls = row.balls + 1,
                    fours = row.fours + if (outcome.isBoundaryFour) 1 else 0,
                    sixes = row.sixes + if (outcome.isSix) 1 else 0,
                    out = outcome.isWicket,
                    dismissalText = if (outcome.isWicket) {
                        if (outcome.dismissal == DismissalKind.BOWLED) "b $bowlerName"
                        else "c Fielder b $bowlerName"
                    } else ""
                )
            }
            val nextBowlerStats = st.bowlerStats.map { stat ->
                if (stat.bowler.id != st.activeBowler.id) stat
                else stat.copy(
                    balls = stat.balls + 1,
                    runsConceded = stat.runsConceded + outcome.runs,
                    wickets = stat.wickets + if (outcome.isWicket) 1 else 0,
                    dots = stat.dots + if (outcome.runs == 0) 1 else 0
                )
            }
            val nextDeliveryStats = st.deliveryStats.map { dStat ->
                if (dStat.kind != outcome.deliveryKind) dStat
                else dStat.copy(
                    balls = dStat.balls + 1,
                    runs = dStat.runs + outcome.runs,
                    wickets = dStat.wickets + if (outcome.isWicket) 1 else 0,
                    dots = dStat.dots + if (outcome.runs == 0) 1 else 0
                )
            }
            val overIdx = st.ballsBowled / 6
            val nextOverRuns = st.overRuns.toMutableList()
            while (nextOverRuns.size <= overIdx) nextOverRuns.add(0)
            nextOverRuns[overIdx] = nextOverRuns[overIdx] + outcome.runs

            val nextWickets = if (outcome.isWicket) st.wickets + 1 else st.wickets
            val nextBatterIdx = if (outcome.isWicket) {
                (st.activeBatterIndex + 1).coerceAtMost(st.battingSquad.batters.lastIndex)
            } else st.activeBatterIndex

            st.copy(
                ballLive = false,
                bowlerRunningUp = false,
                waitingNextBall = true,
                lastOutcome = outcome,
                runs = st.runs + outcome.runs,
                fours = st.fours + if (outcome.isBoundaryFour) 1 else 0,
                sixes = st.sixes + if (outcome.isSix) 1 else 0,
                perfectShots = st.perfectShots + if (outcome.timingGrade == TimingGrade.PERFECT) 1 else 0,
                dotBalls = st.dotBalls + if (outcome.runs == 0) 1 else 0,
                ballsBowled = st.ballsBowled + 1,
                thisOverLog = nextOverLog,
                scorecard = nextCard,
                bowlerStats = nextBowlerStats,
                deliveryStats = nextDeliveryStats,
                overRuns = nextOverRuns,
                wickets = nextWickets,
                activeBatterIndex = nextBatterIdx
            ).also { syncSimulationConfig(it) }
        }
    }

    private suspend fun handleDeliveryCycleComplete() {
        val st = _uiState.value
        if (st.phase != GamePhase.PLAYING) return

        val inningsEnded = if (st.isBowlingMode) {
            st.ballsBowled >= st.totalBalls || st.wickets >= 5 || st.runs >= st.targetRuns
        } else {
            st.ballsBowled >= st.totalBalls || st.wickets >= 5
        }

        if (!inningsEnded) {
            if (st.isBowlingMode) {
                val endOfOver = st.ballsBowled > 0 && st.ballsBowled % 6 == 0
                _uiState.update { cur ->
                    val nextBowlerIdx = if (endOfOver && cur.bowlingSquad.bowlers.size > 1) {
                        (cur.selectedBowlerIndex + 1) % cur.bowlingSquad.bowlers.size
                    } else cur.selectedBowlerIndex
                    cur.copy(
                        waitingNextBall = false,
                        bowlerRunningUp = false,
                        currentDelivery = null,
                        selectedBowlerIndex = nextBowlerIdx
                    ).also { syncSimulationConfig(it) }
                }
            } else {
                scheduleNextDelivery(650L)
            }
            return
        }

        val updatedTournament = if (st.isTournamentMatch && st.activeTournamentFixtureId != null && st.tournament != null) {
            TournamentEngine.recordUserMatchResult(
                state = st.tournament,
                fixtureId = st.activeTournamentFixtureId,
                runsScored = st.runs,
                wicketsLost = st.wickets,
                ballsBowled = st.ballsBowled,
                targetRuns = st.targetRuns,
                isBowlingMode = st.isBowlingMode,
                sixesHit = st.sixes
            ).also { tournamentRepo.saveTournament(it) }
        } else st.tournament

        if (st.isBowlingMode) {
            val won = st.wickets >= 5 || st.runs < st.targetRuns
            audioEngine.setAmbientLevel(AmbientLevel.IDLE)
            if (won) {
                audioEngine.playCrowdReaction(CrowdReactionType.VICTORY)
            }
            _uiState.update { cur ->
                cur.copy(
                    waitingNextBall = false,
                    bowlerRunningUp = false,
                    currentDelivery = null,
                    isNewRecord = false,
                    tournament = updatedTournament,
                    phase = GamePhase.MATCH_OVER
                ).also { syncSimulationConfig(it) }
            }
            return
        }

        val won = st.runs >= st.targetRuns
        val sr = if (st.ballsBowled > 0) (st.runs.toDouble() / st.ballsBowled) * 100.0 else 0.0
        val cleanName = st.playerName.trim().ifEmpty { "Skipper" }

        val saved = leaderboardRepo.saveHighScore(
            playerLabel = cleanName,
            squadId = st.battingSquad.id,
            squadName = st.battingSquad.name,
            opponentName = st.bowlingSquad.name,
            oversFormat = st.oversFormat.overs,
            runs = st.runs,
            wickets = st.wickets,
            ballsFaced = st.ballsBowled,
            fours = st.fours,
            sixes = st.sixes,
            perfectShots = st.perfectShots,
            strikeRate = sr,
            resultText = if (won) "Won" else "Short",
            won = won
        )

        audioEngine.setAmbientLevel(AmbientLevel.IDLE)
        if (won) {
            audioEngine.playCrowdReaction(CrowdReactionType.VICTORY)
        }

        _uiState.update { cur ->
            cur.copy(
                waitingNextBall = false,
                currentDelivery = null,
                highScores = saved.entries,
                isNewRecord = saved.isNewRecord,
                savedRank = saved.rank,
                tournament = updatedTournament,
                phase = GamePhase.MATCH_OVER
            ).also { syncSimulationConfig(it) }
        }
    }

    override fun onCleared() {
        nextBallJob?.cancel()
        audioEngine.release()
        super.onCleared()
    }
}
