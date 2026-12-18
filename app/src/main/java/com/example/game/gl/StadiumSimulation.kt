package com.example.game.gl

import com.example.game.BallOutcome
import com.example.game.BattingHand
import com.example.game.BowlerProfile
import com.example.game.CameraPreset
import com.example.game.CrowdReactionType
import com.example.game.DeliveryKind
import com.example.game.DeliverySpec
import com.example.game.DismissalKind
import com.example.game.GamePhase
import com.example.game.LiveMeterSnapshot
import com.example.game.PlayMode
import com.example.game.PlayerProfile
import com.example.game.ShotDirection
import com.example.game.ShotElevation
import com.example.game.SquadConfig
import com.example.game.SquadId
import com.example.game.Squads
import com.example.game.StadiumAudioEngine
import com.example.game.TimingGrade
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class SimStage {
    IDLE, APPROACH, IN_FLIGHT, BALL_HIT, BALL_PASSED
}

data class Vec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f) {
    fun set(nx: Float, ny: Float, nz: Float): Vec3 {
        x = nx; y = ny; z = nz
        return this
    }

    fun copy(o: Vec3): Vec3 {
        x = o.x; y = o.y; z = o.z
        return this
    }

    fun addScaled(v: Vec3, s: Float): Vec3 {
        x += v.x * s; y += v.y * s; z += v.z * s
        return this
    }

    fun lengthSq(): Float = x * x + y * y + z * z
    fun length(): Float = kotlin.math.sqrt(lengthSq())
}

data class ParticleState(
    val pos: Vec3 = Vec3(),
    val vel: Vec3 = Vec3(),
    var life: Float = 0f,
    var scale: Float = 1f,
    var visible: Boolean = false,
    var colorHex: Int = 0xFEF08A
)

data class FielderSimState(
    val baseX: Float,
    val baseZ: Float,
    val pos: Vec3 = Vec3(baseX, 0f, baseZ),
    var rotY: Float = 0f,
    var legSwing: Float = 0f,
    var throwArmRotX: Float = 0f
)

interface SimulationCallbacks {
    fun onMeterTick(snapshot: LiveMeterSnapshot)
    fun onBallReleased(spec: DeliverySpec)
    fun onBallResolved(outcome: BallOutcome)
    fun onDeliveryCycleComplete()
}

class StadiumSimulation(
    private val audioEngine: StadiumAudioEngine,
    private val callbacks: SimulationCallbacks
) {
    companion object {
        const val SWEET_CENTER = 0.84f
        const val BAT_CREASE_Z = 9.05f
        const val STRIKER_STUMPS_Z = 10.06f
        const val BOWLER_RELEASE_Z = -9.9f

        val FIELDER_COORDS = listOf(
            -16f to -4f,
            -24f to 10f,
            -15f to 25f,
            16f to 25f,
            25f to 8f,
            18f to -14f,
            -38f to -22f,
            38f to -18f,
            0f to -42f
        )
    }

    // Visual/Match state mirrored for thread-safe reading on GL thread
    @Volatile var phase: GamePhase = GamePhase.TITLE
    @Volatile var battingSquad: SquadConfig = Squads.get(SquadId.MI)
    @Volatile var bowlingSquad: SquadConfig = Squads.get(SquadId.CSK)
    @Volatile var activeBatter: PlayerProfile = battingSquad.batters[0]
    @Volatile var activeBowler: BowlerProfile = bowlingSquad.bowlers[0]
    @Volatile var autoBat: Boolean = false
    @Volatile var playMode: PlayMode = PlayMode.MANUAL_BAT
    @Volatile var cameraPreset: CameraPreset = CameraPreset.BROADCAST
    @Volatile var userPitchX: Float = 0.04f
    @Volatile var userPitchZ: Float = 4.2f
    @Volatile var userSwingX: Float = -0.18f
    @Volatile var liveRuns: Int = 0
    @Volatile var liveWickets: Int = 0
    @Volatile var liveBalls: Int = 0
    @Volatile var liveTarget: Int = 36
    @Volatile var liveTotalBalls: Int = 12

    var simStage: SimStage = SimStage.IDLE
        private set
    var stageTimer = 0f
    var elapsed = 0f
    var deliverySpec: DeliverySpec? = null
    var bounceTriggered = false
    var hitstopTimer = 0f
    var shakeIntensity = 0f
    var crowdExcitement = 0f

    // User Bowling Run-up & Pace Release State
    private var isUserBowlingApproach = false
    private var userReleaseLocked = false
    private var userReleaseProgress: Float? = null
    private var userPaceGrade: TimingGrade? = null
    private var userLockedSpeedKmh: Int? = null
    private var lastUserSpotSignature: String = ""

    // Swing State
    var swingRequested = false
    var swingElapsed = 0f
    var activeSwingDir = ShotDirection.STRAIGHT
    var activeSwingElev = ShotElevation.GROUNDED
    var lockedGrade: TimingGrade? = null
    var lockedProgress: Float? = null

    // Batsman & Bowler Animation State
    var batsmanPosX = -0.34f
    var batsmanTorsoRotY = 0.45f
    var batRotX = 0.38f
    var batRotZ = -0.15f

    var bowlerPosZ = -17.5f
    var bowlerLeftLegRotX = 0f
    var bowlerRightLegRotX = 0f
    var bowlerRightArmRotX = 0f
    var bowlerLeftArmRotX = 0f

    // Pitch marker
    var pitchMarkerX = 0f
    var pitchMarkerZ = 3f
    var pitchMarkerColorHex = 0xF59E0B
    var pitchMarkerOpacity = 0f

    // Ball Physics
    var ballVisible = false
    val ballPos = Vec3(0.32f, 1.9f, BOWLER_RELEASE_Z)
    val ballVel = Vec3()
    var ballRotX = 0f
    var ballSpinRate = 0f
    var activeOutcome: BallOutcome? = null
    var chasingFielderIdx = -1
    var ballReturnedByFielder = false

    val trailCount = 14
    val trailPositions = Array(trailCount) { Vec3() }
    var trailActiveCount = 0

    val sparks = Array(20) { ParticleState(colorHex = 0xFEF08A) }
    val fireworks = Array(30) { ParticleState(colorHex = 0xFBBF24) }

    // Keeper (idx 0) + 9 fielders
    val fielders = ArrayList<FielderSimState>(10).apply {
        add(FielderSimState(0.18f, 13.0f))
        for ((fx, fz) in FIELDER_COORDS) {
            add(FielderSimState(fx, fz))
        }
    }

    // Stump / Bail Scatter Physics
    val stumpOffsets = floatArrayOf(-0.11f, 0f, 0.11f)
    val bailOffsets = floatArrayOf(-0.055f, 0.055f)
    val stumpPos = Array(3) { i -> Vec3(stumpOffsets[i], 0f, 0f) }
    val stumpVel = Array(3) { Vec3() }
    val stumpRot = Array(3) { Vec3() }
    val stumpRotVel = Array(3) { Vec3() }
    val bailPos = Array(2) { i -> Vec3(bailOffsets[i], 0.725f, 0f) }
    val bailVel = Array(2) { Vec3() }
    val bailRot = Array(2) { Vec3() }
    var stumpsBroken = false

    // Camera state
    val camPos = Vec3(0.35f, 2.75f, 15.2f)
    val camLook = Vec3(0f, 1.0f, -3.5f)
    private val camTargetPos = Vec3()
    private val camTargetLook = Vec3()

    // Auto-Bat AI
    private var aiTargetProgress = SWEET_CENTER
    private var aiShotDir = ShotDirection.STRAIGHT
    private var aiShotElev = ShotElevation.LOFTED

    private val lock = Any()

    fun triggerDelivery(bowler: BowlerProfile, batter: PlayerProfile) = synchronized(lock) {
        activeBowler = bowler
        activeBatter = batter
        if (simStage != SimStage.IDLE) return@synchronized
        resetActorsForBall()

        val kind = bowler.deliveries[Random.nextInt(bowler.deliveries.size)]
        val spec = buildDeliverySpec(kind, bowler.baseSpeedKmh)
        deliverySpec = spec

        pitchMarkerX = spec.pitchX
        pitchMarkerZ = spec.pitchZ
        pitchMarkerColorHex = when (kind) {
            DeliveryKind.FAST_YORKER -> 0xEF4444
            DeliveryKind.BOUNCER -> 0x38BDF8
            DeliveryKind.OFF_SPIN -> 0xA855F7
            else -> 0xF59E0B
        }

        val dirs = ShotDirection.entries
        aiShotDir = when (kind) {
            DeliveryKind.BOUNCER -> ShotDirection.LEFT
            DeliveryKind.OFF_SPIN -> if (Random.nextFloat() > 0.45f) ShotDirection.STRAIGHT else ShotDirection.LEFT
            else -> dirs[Random.nextInt(dirs.size)]
        }
        aiShotElev = when (kind) {
            DeliveryKind.FAST_YORKER -> if (Random.nextFloat() > 0.55f) ShotElevation.LOFTED else ShotElevation.GROUNDED
            else -> if (Random.nextFloat() > 0.35f) ShotElevation.LOFTED else ShotElevation.GROUNDED
        }
        val skillFactor = 0.065f - (batter.timingWindowBonus + battingSquad.sweetSpotBonus)
        val spread = max(0.032f, skillFactor)
        aiTargetProgress = SWEET_CENTER + (Random.nextFloat() * 2f - 1f) * spread

        isUserBowlingApproach = false
        simStage = SimStage.APPROACH
        stageTimer = 0f
        bounceTriggered = false
    }

    fun startUserBowlRunUp(bowler: BowlerProfile, batter: PlayerProfile) = synchronized(lock) {
        activeBowler = bowler
        activeBatter = batter
        if (simStage != SimStage.IDLE) return@synchronized
        resetActorsForBall()

        deliverySpec = null
        isUserBowlingApproach = true
        userReleaseLocked = false
        userReleaseProgress = null
        userPaceGrade = null
        userLockedSpeedKmh = null

        pitchMarkerX = userPitchX
        pitchMarkerZ = userPitchZ
        pitchMarkerColorHex = bowlingMarkerColor(userPitchZ, userSwingX)

        simStage = SimStage.APPROACH
        stageTimer = 0f
        bounceTriggered = false
    }

    fun releaseUserBowl() = synchronized(lock) {
        if (!isUserBowlingApproach || simStage != SimStage.APPROACH || userReleaseLocked) return@synchronized
        val runDuration = 1.25f
        val progress = (stageTimer / runDuration).coerceIn(0.08f, 1f)
        lockUserPaceRelease(progress)
    }

    private fun lockUserPaceRelease(progress: Float) {
        val diff = progress - SWEET_CENTER
        val absDiff = abs(diff)
        val grade = when {
            absDiff <= 0.068f -> TimingGrade.PERFECT
            absDiff <= 0.17f -> TimingGrade.GOOD
            diff < 0f -> TimingGrade.EARLY
            else -> TimingGrade.LATE
        }
        val base = activeBowler.baseSpeedKmh
        val speed = when (grade) {
            TimingGrade.PERFECT -> base + 7
            TimingGrade.GOOD -> base + 1
            TimingGrade.EARLY -> max(82, base - 18)
            TimingGrade.LATE, TimingGrade.MISS -> base + 4
        }
        userReleaseLocked = true
        userReleaseProgress = progress
        userPaceGrade = grade
        userLockedSpeedKmh = speed

        audioEngine.playBowlReleaseLock(grade)
        callbacks.onMeterTick(
            LiveMeterSnapshot(
                active = true,
                progress = progress,
                sweetCenter = SWEET_CENTER,
                sweetHalfWidth = 0.068f,
                goodHalfWidth = 0.17f,
                lockedValue = progress,
                lockedGrade = grade,
                deliveryLabel = classifyUserDeliveryLabel(userPitchZ, userSwingX, grade),
                speedKmh = speed,
                isBowlingMeter = true
            )
        )
    }

    fun triggerSwing(direction: ShotDirection, elevation: ShotElevation) = synchronized(lock) {
        val spec = deliverySpec ?: return@synchronized
        if (simStage != SimStage.IN_FLIGHT || swingRequested) return@synchronized

        val flightDuration = spec.travelTime / SWEET_CENTER
        val progress = stageTimer / flightDuration
        if (progress < 0.08f) return@synchronized

        swingRequested = true
        swingElapsed = 0f
        activeSwingDir = direction
        activeSwingElev = elevation
        lockedProgress = progress

        audioEngine.playSwingWhoosh()

        val outcome = evaluateShot(progress, direction, elevation, spec)
        lockedGrade = outcome.timingGrade

        if (outcome.timingGrade != TimingGrade.MISS) {
            activeOutcome = outcome
            simStage = SimStage.BALL_HIT
            stageTimer = 0f

            audioEngine.playBatImpact(outcome.timingGrade)
            spawnSparks(ballPos, if (outcome.isSix) 20 else if (outcome.isBoundaryFour) 14 else 7)

            when {
                outcome.isSix -> {
                    hitstopTimer = 0.055f
                    shakeIntensity = 0.24f
                    crowdExcitement = 1.0f
                    spawnBoundaryFireworks(isSix = true)
                    audioEngine.playCrowdReaction(CrowdReactionType.SIX)
                }
                outcome.isBoundaryFour -> {
                    hitstopTimer = 0.032f
                    shakeIntensity = 0.12f
                    crowdExcitement = 0.72f
                    spawnBoundaryFireworks(isSix = false)
                    audioEngine.playCrowdReaction(CrowdReactionType.FOUR)
                }
                outcome.isWicket -> {
                    crowdExcitement = 0.55f
                    audioEngine.playWicket(outcome.dismissal)
                }
                outcome.runs > 0 -> {
                    crowdExcitement = 0.28f
                    audioEngine.playCrowdReaction(CrowdReactionType.RUN)
                }
            }

            callbacks.onBallResolved(outcome)
        } else {
            val bonus = battingSquad.sweetSpotBonus + activeBatter.timingWindowBonus
            callbacks.onMeterTick(
                LiveMeterSnapshot(
                    active = true,
                    progress = progress,
                    sweetCenter = SWEET_CENTER,
                    sweetHalfWidth = 0.064f + bonus,
                    goodHalfWidth = 0.16f + bonus,
                    lockedValue = progress,
                    lockedGrade = TimingGrade.MISS,
                    deliveryLabel = spec.label,
                    speedKmh = spec.speedKmh
                )
            )
        }
    }

    fun resetForNewMatch() = synchronized(lock) {
        simStage = SimStage.IDLE
        stageTimer = 0f
        deliverySpec = null
        isUserBowlingApproach = false
        userReleaseLocked = false
        userReleaseProgress = null
        userPaceGrade = null
        userLockedSpeedKmh = null
        lastUserSpotSignature = ""
        crowdExcitement = 0f
        pitchMarkerOpacity = 0f
        resetActorsForBall()
        callbacks.onMeterTick(LiveMeterSnapshot(active = false, isBowlingMeter = playMode == PlayMode.BOWLING))
    }

    fun step(rawDt: Float) = synchronized(lock) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        elapsed += dt

        if (phase == GamePhase.PAUSED) {
            return@synchronized
        }

        if (hitstopTimer > 0f) {
            hitstopTimer -= dt
            return@synchronized
        }

        crowdExcitement = max(0f, crowdExcitement - dt * 0.28f)
        updateParticles(dt)
        updateStumpsPhysics(dt)

        batsmanPosX = if (activeBatter.hand == BattingHand.LHB) 0.34f else -0.34f

        if (swingRequested) {
            swingElapsed += dt
            val t = min(swingElapsed / 0.34f, 1f)
            val dirOffset = when (activeSwingDir) {
                ShotDirection.LEFT -> 0.65f
                ShotDirection.RIGHT -> -0.65f
                ShotDirection.STRAIGHT -> 0f
            }
            val loftLift = if (activeSwingElev == ShotElevation.LOFTED) 0.45f else 0f
            if (t < 0.45f) {
                val sp = t / 0.45f
                batRotX = lerp(0.65f, -1.55f - loftLift, sp)
                batRotZ = lerp(-0.2f, dirOffset, sp)
                batsmanTorsoRotY = lerp(0.45f, -0.35f + dirOffset * 0.6f, sp)
            } else {
                val rec = (t - 0.45f) / 0.55f
                batRotX = lerp(-1.55f - loftLift, -0.8f, rec)
            }
        } else {
            batsmanTorsoRotY = 0.45f
            batRotX = if (simStage == SimStage.IN_FLIGHT) {
                0.72f + sin(elapsed * 5f) * 0.03f
            } else {
                0.38f + sin(elapsed * 2.5f) * 0.04f
            }
            batRotZ = -0.15f
        }

        if (phase == GamePhase.HOME || phase == GamePhase.TITLE ||
            phase == GamePhase.TOURNAMENT_HUB || phase == GamePhase.TOURNAMENT_CEREMONY
        ) {
            val orbitAngle = elapsed * 0.12f
            camTargetPos.set(
                sin(orbitAngle) * 26f,
                10.5f + sin(elapsed * 0.25f) * 1.4f,
                cos(orbitAngle) * 26f
            )
            camTargetLook.set(0f, 1.4f, 0f)
            lerpVec(camPos, camTargetPos, 1f - exp(-3.5f * dt))
            lerpVec(camLook, camTargetLook, 1f - exp(-4f * dt))
            return@synchronized
        }

        val spec = deliverySpec
        when {
            simStage == SimStage.APPROACH && isUserBowlingApproach -> {
                val timeScale = if (userReleaseLocked) 1.65f else 1f
                stageTimer += dt * timeScale
                val runDuration = 1.25f
                val p = min(stageTimer / runDuration, 1f)

                bowlerPosZ = lerp(-17.5f, BOWLER_RELEASE_Z, p)
                val stride = sin(elapsed * 18f) * 0.72f
                bowlerLeftLegRotX = stride
                bowlerRightLegRotX = -stride

                if (p > 0.55f) {
                    val armP = (p - 0.55f) / 0.45f
                    bowlerRightArmRotX = -armP * PI.toFloat() * 1.85f
                    bowlerLeftArmRotX = lerp(0.6f, -0.4f, armP)
                } else {
                    bowlerRightArmRotX = -stride * 0.65f
                    bowlerLeftArmRotX = stride * 0.65f
                }

                pitchMarkerX = userPitchX
                pitchMarkerZ = userPitchZ
                pitchMarkerColorHex = bowlingMarkerColor(userPitchZ, userSwingX)
                pitchMarkerOpacity = 0.45f + 0.35f * sin(p * PI.toFloat())

                applyRestingCameraTarget()
                lerpVec(camPos, camTargetPos, 1f - exp(-6f * dt))
                lerpVec(camLook, camTargetLook, 1f - exp(-7f * dt))

                if (!userReleaseLocked) {
                    callbacks.onMeterTick(
                        LiveMeterSnapshot(
                            active = true,
                            progress = p,
                            sweetCenter = SWEET_CENTER,
                            sweetHalfWidth = 0.068f,
                            goodHalfWidth = 0.17f,
                            lockedValue = null,
                            lockedGrade = null,
                            deliveryLabel = classifyUserDeliveryLabel(userPitchZ, userSwingX, null),
                            speedKmh = activeBowler.baseSpeedKmh,
                            isBowlingMeter = true
                        )
                    )
                }

                if (p >= 1f) {
                    if (!userReleaseLocked) {
                        lockUserPaceRelease(1.0f)
                    }
                    val finalGrade = userPaceGrade ?: TimingGrade.LATE
                    val builtSpec = buildUserDeliverySpec(activeBowler, finalGrade)
                    deliverySpec = builtSpec
                    isUserBowlingApproach = false
                    pitchMarkerX = builtSpec.pitchX
                    pitchMarkerZ = builtSpec.pitchZ
                    pitchMarkerColorHex = bowlingMarkerColor(builtSpec.pitchZ, builtSpec.swingX)
                    planAiBatterVsUserDelivery(builtSpec, activeBatter, finalGrade)

                    simStage = SimStage.IN_FLIGHT
                    stageTimer = 0f
                    ballVisible = true
                    ballPos.set(0.32f, 2.02f, BOWLER_RELEASE_Z)
                    ballSpinRate = if (builtSpec.kind == DeliveryKind.OFF_SPIN || abs(builtSpec.swingX) > 0.28f) 28f else 17f
                    trailActiveCount = 0
                    audioEngine.playBowlingDelivery(builtSpec)
                    callbacks.onBallReleased(builtSpec)
                }
            }

            simStage == SimStage.APPROACH && spec != null -> {
                stageTimer += dt
                val runDuration = 1.15f
                val p = min(stageTimer / runDuration, 1f)

                bowlerPosZ = lerp(-17.5f, BOWLER_RELEASE_Z, p)
                val stride = sin(elapsed * 18f) * 0.72f
                bowlerLeftLegRotX = stride
                bowlerRightLegRotX = -stride

                if (p > 0.55f) {
                    val armP = (p - 0.55f) / 0.45f
                    bowlerRightArmRotX = -armP * PI.toFloat() * 1.85f
                    bowlerLeftArmRotX = lerp(0.6f, -0.4f, armP)
                } else {
                    bowlerRightArmRotX = -stride * 0.65f
                    bowlerLeftArmRotX = stride * 0.65f
                }

                pitchMarkerOpacity = 0.22f + 0.35f * sin(p * PI.toFloat())
                applyRestingCameraTarget()
                lerpVec(camPos, camTargetPos, 1f - exp(-6f * dt))
                lerpVec(camLook, camTargetLook, 1f - exp(-7f * dt))

                if (p >= 1f) {
                    simStage = SimStage.IN_FLIGHT
                    stageTimer = 0f
                    ballVisible = true
                    ballPos.set(0.32f, 2.02f, BOWLER_RELEASE_Z)
                    ballSpinRate = if (spec.kind == DeliveryKind.OFF_SPIN) 28f else 16f
                    trailActiveCount = 0
                    audioEngine.playBowlingDelivery(spec)
                    callbacks.onBallReleased(spec)
                }
            }

            simStage == SimStage.IN_FLIGHT && spec != null -> {
                stageTimer += dt
                val flightToCrease = spec.travelTime
                val totalSweepDuration = flightToCrease / SWEET_CENTER
                val progress = stageTimer / totalSweepDuration
                val u = min(stageTimer / flightToCrease, 1.25f)

                val bounceU = (spec.pitchZ - BOWLER_RELEASE_Z) / (BAT_CREASE_Z - BOWLER_RELEASE_Z)
                if (u <= bounceU) {
                    val sub = u / max(bounceU, 0.05f)
                    ballPos.x = lerp(0.32f, spec.pitchX, sub)
                    ballPos.z = lerp(BOWLER_RELEASE_Z, spec.pitchZ, sub)
                    ballPos.y = lerp(2.02f, 0.075f, sub * sub)
                } else {
                    if (!bounceTriggered) {
                        bounceTriggered = true
                        audioEngine.playPitchBounce(spec.kind)
                    }
                    val sub = (u - bounceU) / max(1f - bounceU, 0.05f)
                    ballPos.x = lerp(spec.pitchX, spec.pitchX + spec.swingX, sub)
                    ballPos.z = lerp(spec.pitchZ, BAT_CREASE_Z, sub)
                    val rise = sin(min(sub, 1.15f) * (PI.toFloat() * 0.55f))
                    ballPos.y = 0.075f + rise * (spec.bounceY - 0.075f)
                }

                ballRotX += ballSpinRate * dt
                pushTrail(ballPos, 10)

                if (playMode == PlayMode.BOWLING) {
                    callbacks.onMeterTick(
                        LiveMeterSnapshot(
                            active = true,
                            progress = userReleaseProgress ?: 1f,
                            sweetCenter = SWEET_CENTER,
                            sweetHalfWidth = 0.068f,
                            goodHalfWidth = 0.17f,
                            lockedValue = userReleaseProgress,
                            lockedGrade = userPaceGrade,
                            deliveryLabel = spec.label,
                            speedKmh = spec.speedKmh,
                            isBowlingMeter = true
                        )
                    )
                } else {
                    val bonus = battingSquad.sweetSpotBonus + activeBatter.timingWindowBonus
                    callbacks.onMeterTick(
                        LiveMeterSnapshot(
                            active = true,
                            progress = min(progress, 1.05f),
                            sweetCenter = SWEET_CENTER,
                            sweetHalfWidth = 0.064f + bonus,
                            goodHalfWidth = 0.16f + bonus,
                            lockedValue = lockedProgress,
                            lockedGrade = lockedGrade,
                            deliveryLabel = spec.label,
                            speedKmh = spec.speedKmh,
                            isBowlingMeter = false
                        )
                    )
                }

                bowlerLeftLegRotX *= 0.9f
                bowlerRightLegRotX *= 0.9f

                val aiSwingsNow = (autoBat || playMode == PlayMode.BOWLING) &&
                    !swingRequested && progress >= aiTargetProgress
                if (aiSwingsNow) {
                    triggerSwingInternal(aiShotDir, aiShotElev, spec)
                }

                if (simStage == SimStage.IN_FLIGHT && ballPos.z >= STRIKER_STUMPS_Z - 0.05f) {
                    pitchMarkerOpacity = 0f
                    val hitStumps = abs(ballPos.x) < 0.25f && ballPos.y < 0.78f
                    if (hitStumps) {
                        triggerStumpsBreak()
                        shakeIntensity = 0.22f
                        crowdExcitement = 0.6f
                        audioEngine.playWicket(DismissalKind.BOWLED)
                    }

                    val outcome = BallOutcome(
                        runs = 0,
                        isBoundaryFour = false,
                        isSix = false,
                        isWicket = hitStumps,
                        dismissal = if (hitStumps) DismissalKind.BOWLED else null,
                        timingGrade = lockedGrade ?: TimingGrade.MISS,
                        timingError = 0.35f,
                        direction = ShotDirection.STRAIGHT,
                        elevation = ShotElevation.GROUNDED,
                        commentary = if (hitStumps) {
                            "CLEAN BOWLED! ${spec.label} shatters the timber!"
                        } else {
                            "Through to the keeper · Left alone / beat the bat."
                        },
                        shotDistanceMeters = 0,
                        batSpeedKmh = 0,
                        deliveryKind = spec.kind
                    )
                    activeOutcome = outcome
                    simStage = SimStage.BALL_PASSED
                    stageTimer = 0f
                    ballVel.set((Random.nextFloat() - 0.5f) * 2f, 1.5f, 6.5f)
                    callbacks.onBallResolved(outcome)
                }
            }

            simStage == SimStage.BALL_HIT && activeOutcome != null -> {
                val outcome = activeOutcome!!
                stageTimer += dt
                pitchMarkerOpacity = max(0f, pitchMarkerOpacity - dt * 3f)

                ballVel.y -= 13.8f * dt
                ballPos.addScaled(ballVel, dt)

                if (ballPos.y <= 0.07f) {
                    ballPos.y = 0.07f
                    ballVel.y = if (abs(ballVel.y) > 1.8f) -ballVel.y * 0.42f else 0f
                    val drag = if (outcome.isBoundaryFour) 0.992f else 0.962f
                    val factor = drag.pow(dt * 60f)
                    ballVel.x *= factor
                    ballVel.z *= factor
                }

                ballRotX -= 14f * dt
                pushTrail(ballPos, trailCount)

                if (chasingFielderIdx in fielders.indices) {
                    val f = fielders[chasingFielderIdx]
                    val dx = ballPos.x - f.pos.x
                    val dz = ballPos.z - f.pos.z
                    val dist = hypot(dx, dz)
                    if (dist > 0.9f && !outcome.isSix && !ballReturnedByFielder) {
                        val chaseSpeed = if (outcome.isBoundaryFour) 6.8f else 9.4f
                        f.pos.x += (dx / dist) * chaseSpeed * dt
                        f.pos.z += (dz / dist) * chaseSpeed * dt
                        f.rotY = kotlin.math.atan2(dx, dz)
                        f.legSwing = sin(elapsed * 20f) * 0.65f
                    } else if (!outcome.isSix && !outcome.isBoundaryFour && !ballReturnedByFielder) {
                        ballReturnedByFielder = true
                        f.legSwing = 0f
                        f.rotY = kotlin.math.atan2(-f.pos.x, STRIKER_STUMPS_Z - f.pos.z)
                        f.throwArmRotX = -2.2f
                        val tx = -ballPos.x
                        val ty = 0.9f - ballPos.y
                        val tz = STRIKER_STUMPS_Z - ballPos.z
                        val tLen = max(0.01f, kotlin.math.sqrt(tx * tx + ty * ty + tz * tz))
                        ballVel.set((tx / tLen) * 17f, 3.8f, (tz / tLen) * 17f)
                    } else if (ballReturnedByFielder) {
                        f.throwArmRotX *= 0.88f
                    }
                }

                val trackAlpha = min(stageTimer * 1.4f, 1f)
                val isAerial = cameraPreset == CameraPreset.AERIAL_3D
                if (outcome.isSix) {
                    camTargetPos.set(
                        lerp(0.35f, ballPos.x * 0.35f, trackAlpha),
                        if (isAerial) lerp(22f, 16f, trackAlpha) else lerp(2.7f, 6.2f, trackAlpha),
                        if (isAerial) lerp(39f, 32f, trackAlpha) else lerp(15.1f, 18.5f, trackAlpha)
                    )
                    camTargetLook.copy(ballPos)
                } else if (isAerial) {
                    camTargetPos.set(ballPos.x * 0.2f, 22f, 39f)
                    camTargetLook.set(ballPos.x * 0.5f, 1f, ballPos.z * 0.6f)
                } else {
                    camTargetPos.set(
                        ballPos.x * 0.18f,
                        lerp(2.7f, 7.5f, trackAlpha),
                        lerp(15.1f, 17f, trackAlpha)
                    )
                    camTargetLook.set(ballPos.x * 0.6f, 0.6f, ballPos.z * 0.75f)
                }
                lerpVec(camPos, camTargetPos, 1f - exp(-4.5f * dt))
                lerpVec(camLook, camTargetLook, 1f - exp(-5.5f * dt))

                val postDuration = if (outcome.isSix) 2.4f else if (outcome.isBoundaryFour) 2.0f else 1.7f
                if (stageTimer >= postDuration) {
                    simStage = SimStage.IDLE
                    callbacks.onMeterTick(LiveMeterSnapshot(active = false))
                    callbacks.onDeliveryCycleComplete()
                }
            }

            simStage == SimStage.BALL_PASSED -> {
                stageTimer += dt
                ballPos.addScaled(ballVel, dt)
                ballVel.x *= 0.94f; ballVel.y *= 0.94f; ballVel.z *= 0.94f
                if (stageTimer >= 1.45f) {
                    simStage = SimStage.IDLE
                    callbacks.onMeterTick(LiveMeterSnapshot(active = false))
                    callbacks.onDeliveryCycleComplete()
                }
            }

            else -> {
                if (playMode == PlayMode.BOWLING && phase == GamePhase.PLAYING) {
                    pitchMarkerX = userPitchX
                    pitchMarkerZ = userPitchZ
                    pitchMarkerColorHex = bowlingMarkerColor(userPitchZ, userSwingX)
                    pitchMarkerOpacity = 0.58f + 0.16f * sin(elapsed * 4.5f)
                } else {
                    pitchMarkerOpacity = 0f
                }
                applyRestingCameraTarget()
                lerpVec(camPos, camTargetPos, 1f - exp(-4f * dt))
                lerpVec(camLook, camTargetLook, 1f - exp(-4.5f * dt))
            }
        }

        if (shakeIntensity > 0.002f) {
            camPos.x += (Random.nextFloat() - 0.5f) * shakeIntensity
            camPos.y += (Random.nextFloat() - 0.5f) * shakeIntensity
            shakeIntensity *= exp(-9f * dt)
        }
    }

    private fun triggerSwingInternal(dir: ShotDirection, elev: ShotElevation, spec: DeliverySpec) {
        val flightDuration = spec.travelTime / SWEET_CENTER
        val progress = stageTimer / flightDuration
        if (progress < 0.08f) return

        swingRequested = true
        swingElapsed = 0f
        activeSwingDir = dir
        activeSwingElev = elev
        lockedProgress = progress
        audioEngine.playSwingWhoosh()

        val outcome = evaluateShot(progress, dir, elev, spec)
        lockedGrade = outcome.timingGrade
        if (outcome.timingGrade != TimingGrade.MISS) {
            activeOutcome = outcome
            simStage = SimStage.BALL_HIT
            stageTimer = 0f
            audioEngine.playBatImpact(outcome.timingGrade)
            spawnSparks(ballPos, if (outcome.isSix) 20 else if (outcome.isBoundaryFour) 14 else 7)
            when {
                outcome.isSix -> {
                    hitstopTimer = 0.055f
                    shakeIntensity = 0.24f
                    crowdExcitement = 1.0f
                    spawnBoundaryFireworks(true)
                    audioEngine.playCrowdReaction(CrowdReactionType.SIX)
                }
                outcome.isBoundaryFour -> {
                    hitstopTimer = 0.032f
                    shakeIntensity = 0.12f
                    crowdExcitement = 0.72f
                    spawnBoundaryFireworks(false)
                    audioEngine.playCrowdReaction(CrowdReactionType.FOUR)
                }
                outcome.isWicket -> {
                    crowdExcitement = 0.55f
                    audioEngine.playWicket(outcome.dismissal)
                }
                outcome.runs > 0 -> {
                    crowdExcitement = 0.28f
                    audioEngine.playCrowdReaction(CrowdReactionType.RUN)
                }
            }
            callbacks.onBallResolved(outcome)
        }
    }

    private fun applyRestingCameraTarget() {
        when (cameraPreset) {
            CameraPreset.AERIAL_3D -> {
                camTargetPos.set(0.6f, 22.0f, 39.0f)
                camTargetLook.set(0f, 1.5f, -6.0f)
            }
            CameraPreset.BOWLER_END -> {
                camTargetPos.set(0.55f, 3.3f, -15.4f)
                camTargetLook.set(0f, 0.85f, 9.8f)
            }
            CameraPreset.STUMP_CAM -> {
                camTargetPos.set(-0.22f, 1.38f, 12.15f)
                camTargetLook.set(0.05f, 1.05f, -9.0f)
            }
            CameraPreset.BROADCAST -> {
                camTargetPos.set(0.35f, 2.75f, 15.2f)
                camTargetLook.set(0f, 0.95f, -3.5f)
            }
        }
    }

    private fun resetActorsForBall() {
        stumpsBroken = false
        for (i in 0 until 3) {
            stumpPos[i].set(stumpOffsets[i], 0f, 0f)
            stumpRot[i].set(0f, 0f, 0f)
            stumpVel[i].set(0f, 0f, 0f)
            stumpRotVel[i].set(0f, 0f, 0f)
        }
        for (i in 0 until 2) {
            bailPos[i].set(bailOffsets[i], 0.725f, 0f)
            bailRot[i].set(0f, 0f, 0f)
            bailVel[i].set(0f, 0f, 0f)
        }

        bowlerPosZ = -17.5f
        bowlerLeftLegRotX = 0f
        bowlerRightLegRotX = 0f
        bowlerRightArmRotX = 0f
        bowlerLeftArmRotX = 0f

        batsmanTorsoRotY = 0.45f
        batRotX = 0.45f
        batRotZ = -0.15f

        for (f in fielders) {
            f.pos.set(f.baseX, if (f.baseZ > 11f) 0.025f else 0f, f.baseZ)
            f.rotY = kotlin.math.atan2(-f.baseX, BAT_CREASE_Z - f.baseZ)
            f.legSwing = 0f
            f.throwArmRotX = 0f
        }

        ballVisible = false
        trailActiveCount = 0
        chasingFielderIdx = -1
        ballReturnedByFielder = false
        swingRequested = false
        swingElapsed = 0f
        lockedGrade = null
        lockedProgress = null
        activeOutcome = null
    }

    private fun triggerStumpsBreak() {
        stumpsBroken = true
        stumpVel[1].set((Random.nextFloat() - 0.5f) * 3.5f, 4.8f, 6.2f)
        stumpRotVel[1].set(8f, 0f, (Random.nextFloat() - 0.5f) * 10f)
        stumpVel[2].set(2.2f, 3.4f, 5.0f)
        stumpRotVel[2].set(6f, 0f, -7f)
        bailVel[0].set(-3.5f, 6.2f, 4.5f)
        bailVel[1].set(3.8f, 7.0f, 5.2f)
    }

    private fun updateStumpsPhysics(dt: Float) {
        if (!stumpsBroken) return
        for (i in 0 until 3) {
            if (stumpPos[i].y > 0f || stumpVel[i].lengthSq() > 0.01f) {
                stumpVel[i].y -= 18f * dt
                stumpPos[i].addScaled(stumpVel[i], dt)
                stumpRot[i].addScaled(stumpRotVel[i], dt)
                if (stumpPos[i].y <= 0.04f) {
                    stumpPos[i].y = 0.04f
                    stumpVel[i].x *= 0.35f; stumpVel[i].z *= 0.35f; stumpVel[i].y = 0f
                    stumpRotVel[i].x *= 0.2f; stumpRotVel[i].z *= 0.2f
                }
            }
        }
        for (i in 0 until 2) {
            if (bailPos[i].y > 0.02f || bailVel[i].lengthSq() > 0.01f) {
                bailVel[i].y -= 18f * dt
                bailPos[i].addScaled(bailVel[i], dt)
                bailRot[i].x += 12f * dt
                bailRot[i].y += 9f * dt
                if (bailPos[i].y <= 0.02f) {
                    bailPos[i].y = 0.02f
                    bailVel[i].set(0f, 0f, 0f)
                }
            }
        }
    }

    private fun spawnSparks(origin: Vec3, count: Int) {
        val n = min(count, sparks.size)
        for (i in 0 until n) {
            val sp = sparks[i]
            sp.pos.copy(origin)
            sp.vel.set(
                (Random.nextFloat() - 0.5f) * 11f,
                2f + Random.nextFloat() * 7f,
                (Random.nextFloat() - 0.5f) * 11f
            )
            sp.life = 0.48f + Random.nextFloat() * 0.25f
            sp.visible = true
        }
    }

    private fun spawnBoundaryFireworks(isSix: Boolean) {
        val origins = if (isSix) {
            arrayOf(Vec3(-36f, 12f, -52f), Vec3(0f, 14f, -56f), Vec3(36f, 12f, -52f))
        } else {
            arrayOf(Vec3(-28f, 7f, -50f), Vec3(28f, 7f, -50f))
        }
        val count = if (isSix) fireworks.size else 18
        for (i in 0 until count) {
            val fw = fireworks[i]
            val o = origins[i % origins.size]
            fw.colorHex = if (isSix) 0xFBBF24 else 0x34D399
            fw.pos.copy(o)
            fw.vel.set(
                (Random.nextFloat() - 0.5f) * 18f,
                6f + Random.nextFloat() * 14f,
                (Random.nextFloat() - 0.5f) * 16f
            )
            fw.life = if (isSix) 1.55f + Random.nextFloat() * 0.5f else 1.05f + Random.nextFloat() * 0.35f
            fw.visible = true
        }
    }

    private fun updateParticles(dt: Float) {
        for (sp in sparks) {
            if (sp.life > 0f) {
                sp.life -= dt
                sp.vel.y -= 18f * dt
                sp.pos.addScaled(sp.vel, dt)
                sp.scale = max(0.1f, sp.life * 2f)
                if (sp.life <= 0f) sp.visible = false
            }
        }
        for (fw in fireworks) {
            if (fw.life > 0f) {
                fw.life -= dt
                fw.vel.y -= 9.5f * dt
                fw.pos.addScaled(fw.vel, dt)
                fw.scale = max(0.15f, fw.life * 1.1f)
                if (fw.life <= 0f) fw.visible = false
            }
        }
    }

    private fun pushTrail(pos: Vec3, maxActive: Int) {
        for (i in trailCount - 1 downTo 1) {
            trailPositions[i].copy(trailPositions[i - 1])
        }
        trailPositions[0].copy(pos)
        trailActiveCount = min(trailActiveCount + 1, maxActive)
    }

    private fun buildDeliverySpec(kind: DeliveryKind, baseSpeed: Int): DeliverySpec {
        val speedJitter = (Random.nextFloat() - 0.5f) * 8f
        var speedKmh = baseSpeed + speedJitter
        var pitchX = (Random.nextFloat() - 0.5f) * 0.24f
        var pitchZ = 3.0f
        var swingX = (Random.nextFloat() - 0.5f) * 0.18f
        var bounceY = 0.85f
        var label = "Good Length"

        when (kind) {
            DeliveryKind.FAST_YORKER -> {
                speedKmh = max(138f, baseSpeed + 4f + speedJitter * 0.5f)
                pitchZ = 7.4f
                pitchX = (Random.nextFloat() - 0.5f) * 0.16f
                swingX = (Random.nextFloat() - 0.5f) * 0.12f
                bounceY = 0.28f
                label = "Yorker"
            }
            DeliveryKind.SEAM_GOOD -> {
                pitchZ = 3.2f + (Random.nextFloat() - 0.5f) * 1.1f
                pitchX = (Random.nextFloat() - 0.5f) * 0.26f
                swingX = (if (Random.nextBoolean()) 1f else -1f) * 0.16f
                bounceY = 0.88f
                label = "Seam Good Length"
            }
            DeliveryKind.BOUNCER -> {
                speedKmh = baseSpeed - 3f
                pitchZ = -0.6f + (Random.nextFloat() - 0.5f) * 0.9f
                pitchX = (Random.nextFloat() - 0.5f) * 0.22f
                swingX = 0.04f
                bounceY = 1.48f
                label = "Sharp Bouncer"
            }
            DeliveryKind.OFF_SPIN -> {
                speedKmh = min(96f, max(82f, baseSpeed.toFloat()))
                pitchZ = 4.6f + (Random.nextFloat() - 0.5f) * 0.9f
                pitchX = 0.34f
                swingX = -0.46f
                bounceY = 0.82f
                label = "Turning Spin"
            }
            DeliveryKind.SLOW_CUTTER -> {
                speedKmh = max(106f, baseSpeed - 22f)
                pitchZ = 4.0f + (Random.nextFloat() - 0.5f) * 1.0f
                pitchX = -0.18f
                swingX = 0.22f
                bounceY = 0.78f
                label = "Slower Cutter"
            }
        }

        val normalized = ((speedKmh - 80f) / 72f).coerceIn(0f, 1f)
        val travelTime = lerp(0.9f, 0.58f, normalized)

        return DeliverySpec(
            kind = kind,
            label = label,
            speedKmh = kotlin.math.round(speedKmh).toInt(),
            pitchX = pitchX,
            pitchZ = pitchZ,
            swingX = swingX,
            bounceY = bounceY,
            travelTime = travelTime
        )
    }

    private fun buildUserDeliverySpec(bowler: BowlerProfile, paceGrade: TimingGrade): DeliverySpec {
        val base = bowler.baseSpeedKmh.toFloat()
        val speedKmh = when (paceGrade) {
            TimingGrade.PERFECT -> base + 7f
            TimingGrade.GOOD -> base + 1f
            TimingGrade.EARLY -> max(82f, base - 18f)
            TimingGrade.LATE, TimingGrade.MISS -> base + 4f
        }
        val scatterX = when (paceGrade) {
            TimingGrade.PERFECT -> (Random.nextFloat() - 0.5f) * 0.04f
            TimingGrade.GOOD -> (Random.nextFloat() - 0.5f) * 0.10f
            TimingGrade.EARLY -> (Random.nextFloat() - 0.5f) * 0.12f
            TimingGrade.LATE, TimingGrade.MISS -> (Random.nextFloat() - 0.5f) * 0.34f
        }
        val scatterZ = when (paceGrade) {
            TimingGrade.PERFECT -> (Random.nextFloat() - 0.5f) * 0.18f
            TimingGrade.GOOD -> (Random.nextFloat() - 0.5f) * 0.45f
            TimingGrade.EARLY -> -0.35f + (Random.nextFloat() - 0.5f) * 0.40f
            TimingGrade.LATE, TimingGrade.MISS -> -1.1f + (Random.nextFloat() - 0.5f) * 1.0f
        }
        val pitchX = (userPitchX + scatterX).coerceIn(-0.62f, 0.62f)
        val pitchZ = (userPitchZ + scatterZ).coerceIn(-1.4f, 8.2f)
        val swingFactor = when (paceGrade) {
            TimingGrade.PERFECT -> 1.12f
            TimingGrade.GOOD -> 1.0f
            TimingGrade.EARLY -> 1.06f
            TimingGrade.LATE, TimingGrade.MISS -> 0.72f
        }
        val swingX = (userSwingX * swingFactor).coerceIn(-0.52f, 0.52f)

        val bounceY = when {
            pitchZ >= 6.4f -> lerp(0.45f, 0.24f, ((pitchZ - 6.4f) / 1.8f).coerceIn(0f, 1f))
            pitchZ >= 3.8f -> lerp(0.86f, 0.45f, ((pitchZ - 3.8f) / 2.6f).coerceIn(0f, 1f))
            pitchZ >= 0.8f -> lerp(1.16f, 0.86f, ((pitchZ - 0.8f) / 3.0f).coerceIn(0f, 1f))
            else -> lerp(1.56f, 1.16f, ((pitchZ + 1.4f) / 2.2f).coerceIn(0f, 1f))
        }

        val kind = when {
            paceGrade == TimingGrade.EARLY -> DeliveryKind.SLOW_CUTTER
            pitchZ >= 6.4f -> DeliveryKind.FAST_YORKER
            pitchZ <= 0.8f -> DeliveryKind.BOUNCER
            abs(swingX) >= 0.30f && base < 115f -> DeliveryKind.OFF_SPIN
            else -> DeliveryKind.SEAM_GOOD
        }

        val normalized = ((speedKmh - 80f) / 72f).coerceIn(0f, 1f)
        val travelTime = lerp(0.92f, 0.56f, normalized)
        val label = classifyUserDeliveryLabel(pitchZ, swingX, paceGrade)

        return DeliverySpec(
            kind = kind,
            label = label,
            speedKmh = kotlin.math.round(speedKmh).toInt(),
            pitchX = pitchX,
            pitchZ = pitchZ,
            swingX = swingX,
            bounceY = bounceY,
            travelTime = travelTime
        )
    }

    private fun planAiBatterVsUserDelivery(
        spec: DeliverySpec,
        batter: PlayerProfile,
        paceGrade: TimingGrade
    ) {
        val endX = spec.pitchX + spec.swingX
        val stumpThreat = (1f - (abs(endX) / 0.28f).coerceIn(0f, 1f)) * 0.28f
        val offSign = if (batter.hand == BattingHand.LHB) -1f else 1f
        val inCorridor = (endX * offSign) in 0.14f..0.40f
        val corridorBonus = if (inCorridor) 0.22f else 0f
        val yorkerBonus = if (spec.pitchZ >= 6.4f) 0.26f else 0f
        val bouncerBonus = if (spec.pitchZ <= 0.7f && spec.speedKmh >= 130) 0.18f else 0f
        val swingBonus = (abs(spec.swingX) / 0.45f).coerceIn(0f, 1f) * 0.20f
        val paceBonus = when (paceGrade) {
            TimingGrade.PERFECT -> 0.24f
            TimingGrade.GOOD -> 0.10f
            TimingGrade.EARLY -> 0.16f
            TimingGrade.LATE, TimingGrade.MISS -> -0.26f
        }

        val lenBucket = when {
            spec.pitchZ >= 6.4f -> "Y"
            spec.pitchZ >= 4.2f -> "F"
            spec.pitchZ >= 0.8f -> "G"
            else -> "S"
        }
        val swingBucket = when {
            spec.swingX > 0.10f -> "R"
            spec.swingX < -0.10f -> "L"
            else -> "S"
        }
        val sig = "$lenBucket:$swingBucket:${paceGrade.name}"
        val variationMod = if (sig == lastUserSpotSignature) -0.20f else 0.12f
        lastUserSpotSignature = sig

        val batterResist = 0.28f + batter.timingWindowBonus * 2.8f + (batter.powerRating - 1.0f) * 0.25f
        val danger = (stumpThreat + corridorBonus + yorkerBonus + bouncerBonus + swingBonus + paceBonus + variationMod - batterResist * 0.45f)
            .coerceIn(0.05f, 0.95f)

        val dirs = ShotDirection.entries
        aiShotDir = when {
            spec.pitchZ <= 0.7f -> ShotDirection.LEFT
            endX * offSign > 0.15f -> ShotDirection.RIGHT
            endX * offSign < -0.12f -> ShotDirection.LEFT
            else -> dirs[Random.nextInt(dirs.size)]
        }
        aiShotElev = if (Random.nextFloat() < (0.42f + (1f - danger) * 0.35f)) {
            ShotElevation.LOFTED
        } else {
            ShotElevation.GROUNDED
        }

        val roll = Random.nextFloat()
        val bonus = battingSquad.sweetSpotBonus + batter.timingWindowBonus
        val edgeHalf = 0.245f
        val goodHalf = 0.16f + bonus

        aiTargetProgress = when {
            // High danger can completely beat the bat -> BOWLED if on stumps!
            roll < danger * 0.46f -> {
                val sign = if (Random.nextBoolean()) 1f else -1f
                SWEET_CENTER + sign * (edgeHalf + 0.03f + Random.nextFloat() * 0.06f)
            }
            // Mistimed edge -> CAUGHT or dot/single
            roll < danger * 0.86f -> {
                val sign = if (Random.nextBoolean()) 1f else -1f
                SWEET_CENTER + sign * (goodHalf + 0.02f + Random.nextFloat() * 0.055f)
            }
            // Clean hit by batter
            else -> {
                SWEET_CENTER + (Random.nextFloat() * 2f - 1f) * (0.04f + (1f - danger) * 0.06f)
            }
        }
    }

    private fun bowlingMarkerColor(pitchZ: Float, swingX: Float): Int = when {
        pitchZ >= 6.4f -> 0xEF4444
        pitchZ <= 0.8f -> 0x38BDF8
        abs(swingX) >= 0.28f -> 0xA855F7
        else -> 0xF59E0B
    }

    private fun classifyUserDeliveryLabel(pitchZ: Float, swingX: Float, paceGrade: TimingGrade?): String {
        if (paceGrade == TimingGrade.EARLY) return "Slower Surprise"
        val lengthPart = when {
            pitchZ >= 6.4f -> "Yorker"
            pitchZ >= 4.2f -> "Full"
            pitchZ >= 0.8f -> "Good Length"
            else -> "Bouncer"
        }
        val movePart = when {
            swingX <= -0.22f -> "Sharp Swing"
            swingX >= 0.22f -> "Big Movement"
            else -> "Seam"
        }
        return "$lengthPart · $movePart"
    }

    private fun evaluateShot(
        progress: Float,
        dir: ShotDirection,
        elev: ShotElevation,
        spec: DeliverySpec
    ): BallOutcome {
        val batSq = battingSquad
        val batter = activeBatter

        val diff = progress - SWEET_CENTER
        val absDiff = abs(diff)
        val bonus = batSq.sweetSpotBonus + batter.timingWindowBonus
        val sweetHalf = 0.064f + bonus
        val goodHalf = 0.16f + bonus
        val edgeHalf = 0.245f

        val grade = when {
            absDiff <= sweetHalf -> TimingGrade.PERFECT
            absDiff <= goodHalf -> TimingGrade.GOOD
            absDiff <= edgeHalf -> if (diff < 0f) TimingGrade.EARLY else TimingGrade.LATE
            else -> TimingGrade.MISS
        }

        val power = batSq.powerMultiplier * batter.powerRating

        if (grade == TimingGrade.MISS) {
            val hitStumps = abs(spec.pitchX + spec.swingX) < 0.26f && spec.bounceY < 0.92f
            return BallOutcome(
                runs = 0,
                isBoundaryFour = false,
                isSix = false,
                isWicket = hitStumps,
                dismissal = if (hitStumps) DismissalKind.BOWLED else null,
                timingGrade = TimingGrade.MISS,
                timingError = diff,
                direction = dir,
                elevation = elev,
                commentary = if (hitStumps) {
                    "TIMBER! ${spec.label} crashes into the stumps!"
                } else {
                    "Clean beat! Swung completely past the ${spec.label.lowercase()}."
                },
                shotDistanceMeters = 0,
                batSpeedKmh = 0,
                deliveryKind = spec.kind
            )
        }

        val dirAngleBase = when (dir) {
            ShotDirection.LEFT -> 0.62f
            ShotDirection.RIGHT -> -0.62f
            ShotDirection.STRAIGHT -> 0f
        }
        val angle = dirAngleBase + (Random.nextFloat() - 0.5f) * 0.16f

        var speed = 22f
        var loftVy = 3.5f
        var runs = 1
        var isFour = false
        var isSix = false
        var isCaught = false

        when (grade) {
            TimingGrade.PERFECT -> {
                if (elev == ShotElevation.LOFTED) {
                    speed = (31f + Random.nextFloat() * 4f) * power
                    loftVy = 15.8f * power
                    runs = 6
                    isSix = true
                } else {
                    speed = (33f + Random.nextFloat() * 3f) * power
                    loftVy = 2.6f
                    runs = 4
                    isFour = true
                }
            }
            TimingGrade.GOOD -> {
                if (elev == ShotElevation.LOFTED) {
                    val clearChance = if (power > 1.1f) 0.68f else 0.52f
                    if (Random.nextFloat() < clearChance) {
                        speed = 29.5f * power
                        loftVy = 14.8f
                        runs = 6
                        isSix = true
                    } else {
                        speed = 23f * power
                        loftVy = 10.5f
                        runs = if (Random.nextFloat() > 0.45f) 2 else 3
                    }
                } else {
                    speed = 24f * power
                    loftVy = 1.9f
                    if (Random.nextFloat() < 0.58f) {
                        speed = 31.2f
                        runs = 4
                        isFour = true
                    } else {
                        runs = if (Random.nextFloat() > 0.45f) 2 else 1
                    }
                }
            }
            else -> {
                if (elev == ShotElevation.LOFTED) {
                    isCaught = Random.nextFloat() > 0.32f
                    speed = 16.5f
                    loftVy = 12.2f
                    runs = if (isCaught) 0 else 1
                } else {
                    speed = 13f + Random.nextFloat() * 5f
                    loftVy = 2.2f
                    runs = if (Random.nextFloat() > 0.55f) 1 else 0
                }
            }
        }

        ballVel.set(sin(angle) * speed, loftVy, -cos(angle) * speed)
        val distanceMeters = when {
            isSix -> (74 + Random.nextFloat() * 24).toInt()
            isFour -> (58 + Random.nextFloat() * 8).toInt()
            else -> 14 + runs * 11
        }

        val shotVerb = when (dir) {
            ShotDirection.LEFT -> if (elev == ShotElevation.LOFTED) "monstrous pull" else "wristy whip"
            ShotDirection.RIGHT -> if (elev == ShotElevation.LOFTED) "inside-out loft" else "crisp cover drive"
            ShotDirection.STRAIGHT -> if (elev == ShotElevation.LOFTED) "clean straight loft" else "punched straight drive"
        }

        val commentary = when {
            isSix -> "MAXIMUM SIX! ${batter.name} unleashes a $shotVerb (${distanceMeters}m)!"
            isFour -> "CRACKING FOUR! Pierces the infield with a $shotVerb!"
            isCaught -> "OUT! Mistimed ${grade.name.lowercase()} loft, taken cleanly in the deep!"
            runs > 0 -> "$runs ${if (runs == 1) "run" else "runs"} · ${if (grade == TimingGrade.GOOD) "Solid" else "Mistimed"} $shotVerb."
            else -> "Dot ball · Straight to the infielder."
        }

        var bestIdx = 1
        var bestDot = Float.NEGATIVE_INFINITY
        val dirX = sin(angle)
        val dirZ = -cos(angle)
        for (i in 1 until fielders.size) {
            val f = fielders[i]
            val len = hypot(f.baseX, f.baseZ - BAT_CREASE_Z).coerceAtLeast(1f)
            val dot = (f.baseX * dirX + (f.baseZ - BAT_CREASE_Z) * dirZ) / len
            if (dot > bestDot) {
                bestDot = dot
                bestIdx = i
            }
        }
        chasingFielderIdx = bestIdx

        return BallOutcome(
            runs = runs,
            isBoundaryFour = isFour,
            isSix = isSix,
            isWicket = isCaught,
            dismissal = if (isCaught) DismissalKind.CAUGHT else null,
            timingGrade = grade,
            timingError = diff,
            direction = dir,
            elevation = elev,
            commentary = commentary,
            shotDistanceMeters = distanceMeters,
            batSpeedKmh = (speed * 3.2f).toInt(),
            deliveryKind = spec.kind
        )
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun lerpVec(cur: Vec3, tgt: Vec3, alpha: Float) {
        cur.x += (tgt.x - cur.x) * alpha
        cur.y += (tgt.y - cur.y) * alpha
        cur.z += (tgt.z - cur.z) * alpha
    }
}
