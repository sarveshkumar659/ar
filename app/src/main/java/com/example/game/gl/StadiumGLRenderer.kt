package com.example.game.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.ui.graphics.toArgb
import com.example.game.BattingHand
import com.example.game.GamePhase
import com.example.game.PlayMode
import com.example.game.SquadId
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class StadiumGLRenderer(private val sim: StadiumSimulation) : GLSurfaceView.Renderer {

    private lateinit var shader: StadiumShader

    // Shared Geometry Meshes
    private lateinit var outfieldMesh: MeshBuffer
    private lateinit var apronMesh: MeshBuffer
    private lateinit var pitchMesh: MeshBuffer
    private lateinit var ledRibbonMesh: MeshBuffer
    private lateinit var tierMeshes: List<MeshBuffer>
    private lateinit var outerWallMesh: MeshBuffer
    private lateinit var fasciaMesh: MeshBuffer
    private lateinit var roofMesh: MeshBuffer
    private lateinit var boxMesh: MeshBuffer
    private lateinit var sphereMesh: MeshBuffer
    private lateinit var ringMarkerMesh: MeshBuffer
    private lateinit var jumbotronScreenMesh: MeshBuffer
    private lateinit var stumpMesh: MeshBuffer
    private lateinit var bailMesh: MeshBuffer

    // Textures
    private var outfieldTexId = 0
    private var pitchTexId = 0
    private var ballTexId = 0
    private var ledTexId = 0
    private var jumbotronTexId = 0
    private var activeMatchupKey = ""
    private var activeJumbotronKey = ""

    // Matrices (pre-allocated for zero GC per frame)
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpScratch = FloatArray(16)
    private val tmpMatrix1 = FloatArray(16)
    private val tmpMatrix2 = FloatArray(16)

    private var lastFrameNs = 0L

    // Static stadium layout data
    private data class CrowdSpec(
        val x: Float,
        val baseY: Float,
        val z: Float,
        val rotDeg: Float,
        val scale: Float,
        val phase: Float,
        val colorBucket: Int
    )

    private val crowdSpecs = ArrayList<CrowdSpec>(720)
    private val towerCoords = arrayOf(-64f to -56f, 64f to -56f, -64f to 56f, 64f to 56f)
    private val fielderSkins = intArrayOf(0xB97D4B, 0xC68B59, 0xA66E43, 0xE0AC82, 0x9F643A)

    init {
        val count = 720
        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * 2f * PI.toFloat() + (Random.nextFloat() - 0.5f) * 0.04f
            val tierIdx = i % 3
            val radius = when (tierIdx) {
                0 -> 63.5f + Random.nextFloat() * 8.5f
                1 -> 74.5f + Random.nextFloat() * 9.5f
                else -> 86.5f + Random.nextFloat() * 9.5f
            }
            val baseY = when (tierIdx) {
                0 -> 3.2f + (radius - 63.5f) * 0.36f
                1 -> 7.8f + (radius - 74.5f) * 0.46f
                else -> 13.8f + (radius - 86.5f) * 0.46f
            }
            val x = cos(angle) * radius
            val z = sin(angle) * radius
            val rotDeg = Math.toDegrees(kotlin.math.atan2(-x, -z).toDouble()).toFloat()
            crowdSpecs.add(
                CrowdSpec(
                    x = x,
                    baseY = baseY,
                    z = z,
                    rotDeg = rotDeg,
                    scale = 0.85f + Random.nextFloat() * 0.32f,
                    phase = Random.nextFloat() * 2f * PI.toFloat(),
                    colorBucket = i % 10
                )
            )
        }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.039f, 0.075f, 0.118f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        shader = StadiumShader()

        outfieldMesh = MeshFactory.createDisc(62f, 64)
        apronMesh = MeshFactory.createFlatRing(61.5f, 108f, 48)
        pitchMesh = MeshFactory.createGroundPlane(3.2f, 22.8f)
        ledRibbonMesh = MeshFactory.createOpenCylinder(61.6f, 61.6f, 2.4f, 64, uvRepeatS = 3f, inwardNormals = true)
        tierMeshes = listOf(
            MeshFactory.createOpenCylinder(74f, 61.8f, 4.5f, 48, inwardNormals = true),
            MeshFactory.createOpenCylinder(86f, 73f, 6.0f, 48, inwardNormals = true),
            MeshFactory.createOpenCylinder(98f, 85f, 6.5f, 48, inwardNormals = true)
        )
        outerWallMesh = MeshFactory.createOpenCylinder(101f, 98f, 22f, 48, inwardNormals = true)
        fasciaMesh = MeshFactory.createOpenCylinder(78.2f, 78.2f, 0.75f, 48, inwardNormals = true)
        roofMesh = MeshFactory.createFlatRing(78f, 102f, 48)
        boxMesh = MeshFactory.createBox(1f, 1f, 1f)
        sphereMesh = MeshFactory.createSphere(1f, 10, 14)
        ringMarkerMesh = MeshFactory.createFlatRing(0.14f, 0.25f, 24)
        jumbotronScreenMesh = MeshFactory.createVerticalQuad(15.4f, 7.6f)
        stumpMesh = MeshFactory.createOpenCylinder(0.022f, 0.022f, 0.715f, 10)
        bailMesh = MeshFactory.createOpenCylinder(0.012f, 0.012f, 0.105f, 8)

        outfieldTexId = MeshFactory.uploadBitmapTexture(ProceduralTextures.createOutfieldBitmap())
        pitchTexId = MeshFactory.uploadBitmapTexture(ProceduralTextures.createPitchBitmap())
        ballTexId = MeshFactory.uploadBitmapTexture(ProceduralTextures.createBallBitmap())

        activeMatchupKey = ""
        activeJumbotronKey = ""
        syncMatchupTextures()
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projMatrix, 0, 46f, aspect, 0.2f, 320f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs

        sim.step(dt)
        syncMatchupTextures()

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        shader.use()

        Matrix.setLookAtM(
            viewMatrix, 0,
            sim.camPos.x, sim.camPos.y, sim.camPos.z,
            sim.camLook.x, sim.camLook.y, sim.camLook.z,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        drawStadiumEnvironment()
        drawStumps(0f, 0.025f, StadiumSimulation.STRIKER_STUMPS_Z, broken = true)
        drawStumps(0f, 0.025f, -StadiumSimulation.STRIKER_STUMPS_Z, broken = false)
        drawPitchMarker()
        drawCricketers()
        drawBallAndEffects()
    }

    private fun syncMatchupTextures() {
        val bat = sim.battingSquad
        val bowl = sim.bowlingSquad
        val matchupKey = "${bat.id.name}-${bowl.id.name}"
        if (matchupKey != activeMatchupKey) {
            activeMatchupKey = matchupKey
            if (ledTexId != 0) GLES20.glDeleteTextures(1, intArrayOf(ledTexId), 0)
            ledTexId = MeshFactory.uploadBitmapTexture(
                ProceduralTextures.createLedBoardBitmap(
                    homeShort = bat.shortName,
                    awayShort = bowl.shortName,
                    primaryColorInt = bat.primaryColor.toArgb(),
                    secondaryColorInt = bat.secondaryColor.toArgb()
                ),
                repeatS = true
            )
        }

        val isInMatch = sim.phase == GamePhase.PLAYING || sim.phase == GamePhase.PAUSED || sim.phase == GamePhase.MATCH_OVER
        val jumboKey = if (isInMatch) {
            "$matchupKey-${sim.playMode.name}-${sim.liveRuns}-${sim.liveWickets}-${sim.liveBalls}-${sim.liveTarget}"
        } else {
            "$matchupKey-PREVIEW"
        }
        if (jumboKey != activeJumbotronKey) {
            activeJumbotronKey = jumboKey
            if (jumbotronTexId != 0) GLES20.glDeleteTextures(1, intArrayOf(jumbotronTexId), 0)

            val scoreLine = if (isInMatch) {
                val ov = "${sim.liveBalls / 6}.${sim.liveBalls % 6}"
                "${bat.shortName} ${sim.liveRuns}/${sim.liveWickets} ($ov)"
            } else null

            val statusLine = if (isInMatch) {
                val remRuns = (sim.liveTarget - sim.liveRuns).coerceAtLeast(0)
                val remBalls = (sim.liveTotalBalls - sim.liveBalls).coerceAtLeast(0)
                if (sim.playMode == PlayMode.BOWLING) {
                    if (remRuns > 0) "DEFEND $remRuns (${remBalls}B) · ${5 - sim.liveWickets} WKT LEFT"
                    else "TARGET REACHED"
                } else {
                    if (remRuns > 0) "NEED $remRuns OFF $remBalls BALLS" else "TARGET CHASED!"
                }
            } else null

            jumbotronTexId = MeshFactory.uploadBitmapTexture(
                ProceduralTextures.createJumbotronBitmap(
                    homeShort = bat.shortName,
                    awayShort = bowl.shortName,
                    venue = bat.venue,
                    primaryColorInt = bat.primaryColor.toArgb(),
                    secondaryColorInt = bat.secondaryColor.toArgb(),
                    scoreLine = scoreLine,
                    statusLine = statusLine
                )
            )
        }
    }

    private fun drawStadiumEnvironment() {
        val bat = sim.battingSquad
        val bowl = sim.bowlingSquad

        // Outfield & Apron
        Matrix.setIdentityM(modelMatrix, 0)
        shader.drawMesh(outfieldMesh, modelMatrix, vpMatrix, mvpScratch, 0xFFFFFF, textureId = outfieldTexId)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, -0.02f, 0f)
        shader.drawMesh(apronMesh, modelMatrix, vpMatrix, mvpScratch, 0x0F172A)

        // Central 22-yard pitch (raised slightly)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0.025f, 0f)
        shader.drawMesh(pitchMesh, modelMatrix, vpMatrix, mvpScratch, 0xFFFFFF, textureId = pitchTexId)

        // Illuminated LED perimeter ribbon
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 1.2f, 0f)
        shader.drawMesh(
            ledRibbonMesh, modelMatrix, vpMatrix, mvpScratch,
            colorHex = 0xFFFFFF, emissiveHex = 0xFFFFFF, emissiveStrength = 0.48f, textureId = ledTexId
        )

        // 3-tier stadium stands + outer wall + fascia + roof
        val tierHeights = floatArrayOf(2.4f + 2.25f, 7.0f + 3.0f, 13.0f + 3.25f)
        for (i in tierMeshes.indices) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, 0f, tierHeights[i], 0f)
            shader.drawMesh(tierMeshes[i], modelMatrix, vpMatrix, mvpScratch, 0x1E293B)
        }

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 11f, 0f)
        shader.drawMesh(outerWallMesh, modelMatrix, vpMatrix, mvpScratch, 0x0F172A)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 22.8f, 0f)
        shader.drawMesh(
            fasciaMesh, modelMatrix, vpMatrix, mvpScratch,
            colorHex = bat.accentColorHex, emissiveHex = bat.accentColorHex, emissiveStrength = 0.45f
        )

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 23.8f, 0f)
        shader.drawMesh(roofMesh, modelMatrix, vpMatrix, mvpScratch, 0x334155)

        // 24 Cantilever Roof Trusses
        for (i in 0 until 24) {
            val a = (i / 24f) * 2f * PI.toFloat()
            val x = cos(a) * 90f
            val z = sin(a) * 90f
            val deg = Math.toDegrees((-a + PI / 2)).toFloat()
            drawBox(x, 23.1f, z, 1.1f, 1.3f, 24f, 0x475569, rotYDeg = deg)
        }

        // Boundary Cushions (54m radius)
        val cushionCount = 54
        for (i in 0 until cushionCount) {
            val a = (i.toFloat() / cushionCount) * 2f * PI.toFloat()
            val x = cos(a) * 54f
            val z = sin(a) * 54f
            val deg = Math.toDegrees((-a + PI / 2)).toFloat()
            val col = if (i % 2 == 0) bat.jerseyColorHex else bat.accentColorHex
            drawBox(x, 0.21f, z, 3.2f, 0.42f, 0.52f, col, rotYDeg = deg)
        }

        // Sightscreen behind bowler
        drawBox(0f, 2.6f, -56.7f, 14.6f, 5.7f, 0.4f, 0xE2E8F0)
        drawBox(0f, 2.6f, -56.4f, 14.0f, 5.2f, 0.5f, 0x0F172A)

        // 2 North Jumbotrons
        for (jx in floatArrayOf(-24f, 24f)) {
            val yaw = Math.toDegrees(kotlin.math.atan2(-jx, 75f).toDouble()).toFloat()
            drawBox(jx, 20.5f, -75f, 16.5f, 8.6f, 1.0f, 0x0F172A, rotYDeg = yaw)
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, jx, 20.5f, -75f)
            Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.58f)
            shader.drawMesh(
                jumbotronScreenMesh, modelMatrix, vpMatrix, mvpScratch,
                colorHex = 0xFFFFFF, emissiveHex = 0xFFFFFF, emissiveStrength = 0.65f, textureId = jumbotronTexId
            )
        }

        // 4 Floodlight Towers
        for ((tx, tz) in towerCoords) {
            val yaw = Math.toDegrees(kotlin.math.atan2(-tx, -tz).toDouble()).toFloat()
            drawBox(tx, 19.5f, tz, 2.0f, 34f, 2.0f, 0x475569, rotYDeg = yaw)
            Matrix.setIdentityM(tmpMatrix1, 0)
            Matrix.translateM(tmpMatrix1, 0, tx, 36.5f, tz)
            Matrix.rotateM(tmpMatrix1, 0, yaw, 0f, 1f, 0f)
            Matrix.rotateM(tmpMatrix1, 0, 22f, 1f, 0f, 0f)
            // Housing
            Matrix.scaleM(modelMatrix, 0, tmpMatrix1, 0, 8.8f, 5.4f, 1.2f)
            shader.drawMesh(boxMesh, modelMatrix, vpMatrix, mvpScratch, 0x1E293B)
            // Emissive lamp panel
            Matrix.translateM(tmpMatrix2, 0, tmpMatrix1, 0, 0f, 0f, 0.68f)
            Matrix.scaleM(modelMatrix, 0, tmpMatrix2, 0, 7.6f, 4.2f, 0.25f)
            shader.drawMesh(
                boxMesh, modelMatrix, vpMatrix, mvpScratch,
                colorHex = 0xFFFFFF, emissiveHex = 0xFFF3D6, emissiveStrength = 1.0f, unlit = true
            )
        }

        // Animated Stadium Crowd Spectators
        val waveAmp = 0.06f + sim.crowdExcitement * 0.42f
        val waveSpeed = 2.2f + sim.crowdExcitement * 8.5f
        for (spec in crowdSpecs) {
            val hop = abs(sin(sim.elapsed * waveSpeed + spec.phase)) * waveAmp
            val col = when {
                spec.colorBucket < 4 -> bat.jerseyColorHex
                spec.colorBucket < 6 -> bat.accentColorHex
                spec.colorBucket < 8 -> bowl.jerseyColorHex
                spec.colorBucket == 8 -> bowl.accentColorHex
                else -> 0xF8FAFC
            }
            drawBox(
                spec.x, spec.baseY + hop, spec.z,
                0.66f * spec.scale, 1.08f * spec.scale, 0.56f * spec.scale,
                col, rotYDeg = spec.rotDeg
            )
        }
    }

    private fun drawStumps(gx: Float, gy: Float, gz: Float, broken: Boolean) {
        val offsets = sim.stumpOffsets
        for (i in 0 until 3) {
            Matrix.setIdentityM(modelMatrix, 0)
            if (broken) {
                val p = sim.stumpPos[i]
                val r = sim.stumpRot[i]
                Matrix.translateM(modelMatrix, 0, gx + p.x, gy + p.y + 0.357f, gz + p.z)
                Matrix.rotateM(modelMatrix, 0, Math.toDegrees(r.x.toDouble()).toFloat(), 1f, 0f, 0f)
                Matrix.rotateM(modelMatrix, 0, Math.toDegrees(r.z.toDouble()).toFloat(), 0f, 0f, 1f)
            } else {
                Matrix.translateM(modelMatrix, 0, gx + offsets[i], gy + 0.357f, gz)
            }
            shader.drawMesh(stumpMesh, modelMatrix, vpMatrix, mvpScratch, 0xE6C792)
        }
        val bOffsets = sim.bailOffsets
        for (i in 0 until 2) {
            Matrix.setIdentityM(modelMatrix, 0)
            if (broken) {
                val p = sim.bailPos[i]
                val r = sim.bailRot[i]
                Matrix.translateM(modelMatrix, 0, gx + p.x, gy + p.y, gz + p.z)
                Matrix.rotateM(modelMatrix, 0, Math.toDegrees(r.x.toDouble()).toFloat(), 1f, 0f, 0f)
                Matrix.rotateM(modelMatrix, 0, Math.toDegrees(r.y.toDouble()).toFloat(), 0f, 1f, 0f)
            } else {
                Matrix.translateM(modelMatrix, 0, gx + bOffsets[i], gy + 0.725f, gz)
            }
            Matrix.rotateM(modelMatrix, 0, 90f, 0f, 0f, 1f)
            shader.drawMesh(bailMesh, modelMatrix, vpMatrix, mvpScratch, 0xEF4444)
        }
    }

    private fun drawPitchMarker() {
        if (sim.pitchMarkerOpacity <= 0.01f) return
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, sim.pitchMarkerX, 0.045f, sim.pitchMarkerZ)
        shader.drawMesh(
            ringMarkerMesh, modelMatrix, vpMatrix, mvpScratch,
            colorHex = sim.pitchMarkerColorHex,
            emissiveHex = sim.pitchMarkerColorHex,
            emissiveStrength = 0.8f,
            alpha = sim.pitchMarkerOpacity.coerceIn(0f, 1f),
            unlit = true
        )
    }

    private fun drawCricketers() {
        val batSq = sim.battingSquad
        val bowlSq = sim.bowlingSquad
        val batter = sim.activeBatter
        val bowler = sim.activeBowler

        // 1. Batsman
        drawCricketer(
            x = sim.batsmanPosX,
            y = 0.025f,
            z = StadiumSimulation.BAT_CREASE_Z,
            yawDeg = 180f,
            torsoYawRad = sim.batsmanTorsoRotY,
            leftLegRotXRad = 0f,
            rightLegRotXRad = 0f,
            leftArmRotXRad = 0f,
            rightArmRotXRad = 0f,
            withBat = true,
            isLhb = batter.hand == BattingHand.LHB,
            batRotXRad = sim.batRotX,
            batRotZRad = sim.batRotZ,
            withHelmet = true,
            jerseyHex = batSq.jerseyColorHex,
            accentHex = batSq.accentColorHex,
            padsHex = batSq.padsColorHex,
            helmetHex = batSq.helmetColorHex,
            skinHex = batter.skinHex
        )

        // 2. Bowler
        drawCricketer(
            x = 0.32f,
            y = 0.025f,
            z = sim.bowlerPosZ,
            yawDeg = 0f,
            torsoYawRad = 0f,
            leftLegRotXRad = sim.bowlerLeftLegRotX,
            rightLegRotXRad = sim.bowlerRightLegRotX,
            leftArmRotXRad = sim.bowlerLeftArmRotX,
            rightArmRotXRad = sim.bowlerRightArmRotX,
            withBat = false,
            isLhb = false,
            batRotXRad = 0f,
            batRotZRad = 0f,
            withHelmet = false,
            jerseyHex = bowlSq.jerseyColorHex,
            accentHex = bowlSq.accentColorHex,
            padsHex = bowlSq.padsColorHex,
            helmetHex = bowlSq.helmetColorHex,
            skinHex = bowler.skinHex
        )

        // 3. Wicketkeeper + 9 Fielders
        for (i in sim.fielders.indices) {
            val f = sim.fielders[i]
            val skin = if (i == 0) 0xC68B59 else fielderSkins[(i - 1) % fielderSkins.size]
            drawCricketer(
                x = f.pos.x,
                y = f.pos.y,
                z = f.pos.z,
                yawDeg = Math.toDegrees(f.rotY.toDouble()).toFloat(),
                torsoYawRad = 0f,
                leftLegRotXRad = f.legSwing,
                rightLegRotXRad = -f.legSwing,
                leftArmRotXRad = 0f,
                rightArmRotXRad = f.throwArmRotX,
                withBat = false,
                isLhb = false,
                batRotXRad = 0f,
                batRotZRad = 0f,
                withHelmet = (i == 0),
                jerseyHex = bowlSq.jerseyColorHex,
                accentHex = bowlSq.accentColorHex,
                padsHex = bowlSq.padsColorHex,
                helmetHex = bowlSq.helmetColorHex,
                skinHex = skin
            )
        }
    }

    private fun drawCricketer(
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        torsoYawRad: Float,
        leftLegRotXRad: Float,
        rightLegRotXRad: Float,
        leftArmRotXRad: Float,
        rightArmRotXRad: Float,
        withBat: Boolean,
        isLhb: Boolean,
        batRotXRad: Float,
        batRotZRad: Float,
        withHelmet: Boolean,
        jerseyHex: Int,
        accentHex: Int,
        padsHex: Int,
        helmetHex: Int,
        skinHex: Int
    ) {
        val root = FloatArray(16)
        Matrix.setIdentityM(root, 0)
        Matrix.translateM(root, 0, x, y, z)
        Matrix.rotateM(root, 0, yawDeg, 0f, 1f, 0f)

        // Legs (hip at y = 0.86)
        for (side in intArrayOf(-1, 1)) {
            val legRot = Math.toDegrees((if (side < 0) leftLegRotXRad else rightLegRotXRad).toDouble()).toFloat()
            val legPivot = FloatArray(16)
            Matrix.translateM(legPivot, 0, root, 0, side * 0.13f, 0.86f, 0f)
            Matrix.rotateM(legPivot, 0, legRot, 1f, 0f, 0f)
            drawLocalBox(legPivot, 0f, -0.2f, 0f, 0.16f, 0.42f, 0.16f, jerseyHex)
            drawLocalBox(legPivot, 0f, -0.58f, if (withBat) 0.02f else 0f, 0.16f, 0.44f, 0.17f, if (withBat) padsHex else jerseyHex)
            drawLocalBox(legPivot, 0f, -0.81f, 0.05f, 0.14f, 0.1f, 0.26f, 0xF8FAFC)
        }

        // Torso
        val torso = FloatArray(16)
        Matrix.translateM(torso, 0, root, 0, 0f, 0.86f, 0f)
        Matrix.rotateM(torso, 0, Math.toDegrees(torsoYawRad.toDouble()).toFloat(), 0f, 1f, 0f)
        drawLocalBox(torso, 0f, 0.32f, 0f, 0.44f, 0.56f, 0.28f, jerseyHex)
        drawLocalBox(torso, 0f, 0.44f, 0f, 0.46f, 0.09f, 0.30f, accentHex)

        // Head + Helmet/Cap
        drawLocalBox(torso, 0f, 0.70f, 0f, 0.12f, 0.12f, 0.12f, skinHex)
        drawLocalSphere(torso, 0f, 0.83f, 0f, 0.125f, skinHex)
        if (withHelmet) {
            drawLocalSphere(torso, 0f, 0.855f, -0.01f, 0.142f, helmetHex)
            drawLocalBox(torso, 0f, 0.855f, 0.14f, 0.20f, 0.025f, 0.12f, accentHex)
            drawLocalBox(torso, 0f, 0.77f, 0.12f, 0.18f, 0.09f, 0.04f, 0xCBD5E1)
        } else {
            drawLocalSphere(torso, 0f, 0.865f, 0f, 0.132f, helmetHex)
            drawLocalBox(torso, 0f, 0.855f, 0.13f, 0.17f, 0.02f, 0.11f, accentHex)
        }

        // Arms
        for (side in intArrayOf(-1, 1)) {
            val armRot = Math.toDegrees((if (side < 0) leftArmRotXRad else rightArmRotXRad).toDouble()).toFloat()
            val armPivot = FloatArray(16)
            Matrix.translateM(armPivot, 0, torso, 0, side * 0.27f, 0.49f, 0f)
            Matrix.rotateM(armPivot, 0, armRot, 1f, 0f, 0f)
            drawLocalBox(armPivot, 0f, -0.14f, 0f, 0.13f, 0.30f, 0.13f, jerseyHex)
            drawLocalBox(armPivot, 0f, -0.38f, 0.04f, 0.105f, 0.28f, 0.105f, skinHex)
            drawLocalSphere(armPivot, 0f, -0.52f, 0.08f, 0.058f, if (withBat) padsHex else skinHex)
        }

        // Bat
        if (withBat) {
            val batPivot = FloatArray(16)
            Matrix.translateM(batPivot, 0, torso, 0, if (isLhb) -0.16f else 0.16f, 0.06f, 0.25f)
            Matrix.rotateM(batPivot, 0, Math.toDegrees(batRotXRad.toDouble()).toFloat(), 1f, 0f, 0f)
            Matrix.rotateM(batPivot, 0, Math.toDegrees(batRotZRad.toDouble()).toFloat(), 0f, 0f, 1f)
            drawLocalBox(batPivot, 0f, -0.09f, 0f, 0.036f, 0.28f, 0.036f, 0x0F172A)
            drawLocalBox(batPivot, 0f, -0.46f, 0f, 0.112f, 0.54f, 0.042f, 0xE6C896)
            drawLocalBox(batPivot, 0f, -0.45f, 0f, 0.085f, 0.22f, 0.048f, accentHex)
        }
    }

    private fun drawBallAndEffects() {
        if (sim.ballVisible) {
            // Ground shadow
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, sim.ballPos.x, 0.035f, sim.ballPos.z)
            Matrix.scaleM(modelMatrix, 0, 0.18f, 0.02f, 0.18f)
            shader.drawMesh(sphereMesh, modelMatrix, vpMatrix, mvpScratch, 0x050A12, alpha = 0.55f, unlit = true)

            // Cricket ball
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, sim.ballPos.x, sim.ballPos.y, sim.ballPos.z)
            Matrix.rotateM(modelMatrix, 0, Math.toDegrees(sim.ballRotX.toDouble()).toFloat(), 1f, 0f, 0f)
            Matrix.scaleM(modelMatrix, 0, 0.072f, 0.072f, 0.072f)
            shader.drawMesh(sphereMesh, modelMatrix, vpMatrix, mvpScratch, 0xFFFFFF, textureId = ballTexId)

            // Trail
            for (i in 0 until sim.trailActiveCount) {
                val tp = sim.trailPositions[i]
                val s = 0.042f * (1f - i.toFloat() / sim.trailCount)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, tp.x, tp.y, tp.z)
                Matrix.scaleM(modelMatrix, 0, s, s, s)
                shader.drawMesh(
                    sphereMesh, modelMatrix, vpMatrix, mvpScratch,
                    colorHex = 0xFBBF24, emissiveHex = 0xFBBF24, emissiveStrength = 0.8f, alpha = 0.55f, unlit = true
                )
            }
        }

        for (sp in sim.sparks) {
            if (!sp.visible) continue
            val s = 0.06f * sp.scale
            drawBox(sp.pos.x, sp.pos.y, sp.pos.z, s, s, s, sp.colorHex, unlit = true)
        }
        for (fw in sim.fireworks) {
            if (!fw.visible) continue
            val s = 0.26f * fw.scale
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, fw.pos.x, fw.pos.y, fw.pos.z)
            Matrix.scaleM(modelMatrix, 0, s, s, s)
            shader.drawMesh(
                sphereMesh, modelMatrix, vpMatrix, mvpScratch,
                colorHex = fw.colorHex, emissiveHex = fw.colorHex, emissiveStrength = 1.0f, unlit = true
            )
        }
    }

    private fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        colorHex: Int,
        rotYDeg: Float = 0f,
        unlit: Boolean = false
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotYDeg != 0f) Matrix.rotateM(modelMatrix, 0, rotYDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        shader.drawMesh(
            boxMesh, modelMatrix, vpMatrix, mvpScratch,
            colorHex = colorHex,
            emissiveHex = if (unlit) colorHex else 0,
            emissiveStrength = if (unlit) 1f else 0f,
            unlit = unlit
        )
    }

    private fun drawLocalBox(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        colorHex: Int
    ) {
        Matrix.translateM(tmpMatrix1, 0, parent, 0, lx, ly, lz)
        Matrix.scaleM(modelMatrix, 0, tmpMatrix1, 0, sx, sy, sz)
        shader.drawMesh(boxMesh, modelMatrix, vpMatrix, mvpScratch, colorHex)
    }

    private fun drawLocalSphere(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        radius: Float,
        colorHex: Int
    ) {
        Matrix.translateM(tmpMatrix1, 0, parent, 0, lx, ly, lz)
        Matrix.scaleM(modelMatrix, 0, tmpMatrix1, 0, radius, radius, radius)
        shader.drawMesh(sphereMesh, modelMatrix, vpMatrix, mvpScratch, colorHex)
    }
}
