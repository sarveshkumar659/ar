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
    val phase: GamePhase = GamePhase.TITLE,
    val selectedSquadId: SquadId = SquadId.MI,
    val opponentSquadId: SquadId = SquadId.CSK,
    val oversFormat: MatchOvers = MatchOvers.TWO,
    val autoBat: Boolean = false,
    val cameraPreset: CameraPreset = CameraPreset.BROADCAST,
    val playerName: String = "Skipper",
    val highScores: List<HighScoreEntry> = emptyList(),
    val showLeaderboard: Boolean = false,
    val muted: Boolean = false,

    val runs: Int = 0,
    val wickets: Int = 0,
    val ballsBowled: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val perfectShots: Int = 0,
    val scorecard: List<BatterInningsStat> = emptyList(),
    val activeBatterIndex: Int = 0,
    val impactUsed: Boolean = false,
    val thisOverLog: List<String> = emptyList(),
    val lastOutcome: BallOutcome? = null,
    val currentDelivery: DeliverySpec? = null,
    val ballLive: Boolean = false,
    val waitingNextBall: Boolean = false,

    val shotDirection: ShotDirection = ShotDirection.STRAIGHT,
    val shotElevation: ShotElevation = ShotElevation.LOFTED,

    val isNewRecord: Boolean = false,
    val savedRank: Int = 1
) {
    val battingSquad: SquadConfig get() = Squads.get(selectedSquadId)
    val bowlingSquad: SquadConfig get() = Squads.get(opponentSquadId)
    val totalBalls: Int get() = oversFormat.overs * 6
    val targetRuns: Int get() = oversFormat.targetRuns

    val activeBatter: PlayerProfile
        get() = scorecard.getOrNull(activeBatterIndex)?.player
            ?: battingSquad.batters[activeBatterIndex.coerceAtMost(battingSquad.batters.lastIndex)]

    val activeBatterStat: BatterInningsStat
        get() = scorecard.getOrNull(activeBatterIndex) ?: BatterInningsStat(activeBatter)

    val activeBowler: BowlerProfile
        get() {
            val overIdx = ballsBowled / 6
            val bowlers = bowlingSquad.bowlers
            return bowlers[overIdx % bowlers.size]
        }
}

class CricketViewModel(application: Application) : AndroidViewModel(application) {

    private val leaderboardRepo = LeaderboardRepository(application.applicationContext)
    val audioEngine = StadiumAudioEngine()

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
                    _uiState.update { it.copy(currentDelivery = spec) }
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
        syncSimulationConfig(_uiState.value)
    }

    private fun syncSimulationConfig(state: CricketUiState) {
        simulation.phase = state.phase
        simulation.battingSquad = state.battingSquad
        simulation.bowlingSquad = state.bowlingSquad
        simulation.activeBatter = state.activeBatter
        simulation.activeBowler = state.activeBowler
        simulation.autoBat = state.autoBat
        simulation.cameraPreset = state.cameraPreset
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

    fun setAutoBat(enabled: Boolean) {
        audioEngine.playUiClick()
        _uiState.update { cur ->
            cur.copy(autoBat = enabled).also { syncSimulationConfig(it) }
        }
    }

    fun toggleAutoBat() {
        setAutoBat(!_uiState.value.autoBat)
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
        _uiState.update { it.copy(showLeaderboard = true) }
    }

    fun closeLeaderboard() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showLeaderboard = false) }
    }

    fun clearHighScores() {
        audioEngine.playUiClick()
        viewModelScope.launch {
            leaderboardRepo.clearHighScores()
        }
    }

    fun startNewMatch() {
        audioEngine.startAmbientCrowd()
        audioEngine.setAmbientLevel(AmbientLevel.LIVE)
        audioEngine.playUiClick()

        nextBallJob?.cancel()
        simulation.resetForNewMatch()

        _uiState.update { cur ->
            val initialCard = cur.battingSquad.batters.map { BatterInningsStat(player = it) }
            cur.copy(
                phase = GamePhase.PLAYING,
                runs = 0,
                wickets = 0,
                ballsBowled = 0,
                fours = 0,
                sixes = 0,
                perfectShots = 0,
                scorecard = initialCard,
                activeBatterIndex = 0,
                impactUsed = false,
                thisOverLog = emptyList(),
                lastOutcome = null,
                currentDelivery = null,
                ballLive = false,
                waitingNextBall = false,
                showLeaderboard = false
            ).also { syncSimulationConfig(it) }
        }

        scheduleNextDelivery(550L)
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

    fun quitToTitle() {
        audioEngine.playUiClick()
        audioEngine.setAmbientLevel(AmbientLevel.IDLE)
        nextBallJob?.cancel()
        simulation.resetForNewMatch()
        _uiState.update { cur ->
            cur.copy(
                phase = GamePhase.TITLE,
                ballLive = false,
                waitingNextBall = false,
                lastOutcome = null,
                currentDelivery = null
            ).also { syncSimulationConfig(it) }
        }
    }

    fun useImpactSub() {
        val cur = _uiState.value
        if (cur.impactUsed || cur.ballLive) return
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
        if (cur.ballLive) {
            simulation.triggerSwing(cur.shotDirection, cur.shotElevation)
        } else if (!cur.waitingNextBall) {
            scheduleNextDelivery(40L)
        }
    }

    fun triggerShot(elevation: ShotElevation) {
        val cur = _uiState.value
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
            if (st.phase != GamePhase.PLAYING) return@launch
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
            val nextWickets = if (outcome.isWicket) st.wickets + 1 else st.wickets
            val nextBatterIdx = if (outcome.isWicket) {
                (st.activeBatterIndex + 1).coerceAtMost(st.battingSquad.batters.lastIndex)
            } else st.activeBatterIndex

            st.copy(
                ballLive = false,
                waitingNextBall = true,
                lastOutcome = outcome,
                runs = st.runs + outcome.runs,
                fours = st.fours + if (outcome.isBoundaryFour) 1 else 0,
                sixes = st.sixes + if (outcome.isSix) 1 else 0,
                perfectShots = st.perfectShots + if (outcome.timingGrade == TimingGrade.PERFECT) 1 else 0,
                ballsBowled = st.ballsBowled + 1,
                thisOverLog = nextOverLog,
                scorecard = nextCard,
                wickets = nextWickets,
                activeBatterIndex = nextBatterIdx
            ).also { syncSimulationConfig(it) }
        }
    }

    private suspend fun handleDeliveryCycleComplete() {
        val st = _uiState.value
        if (st.phase != GamePhase.PLAYING) return

        val inningsEnded = st.ballsBowled >= st.totalBalls || st.wickets >= 5
        if (!inningsEnded) {
            scheduleNextDelivery(650L)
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
