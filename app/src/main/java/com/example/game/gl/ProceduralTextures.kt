package com.example.game.gl

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.random.Random

object ProceduralTextures {

    fun createOutfieldBitmap(): Bitmap {
        val size = 512
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = size / 2f
        val cy = size / 2f

        c.drawColor(Color.parseColor("#185B33"))

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val ringCount = 14
        val maxR = size * 0.49f
        for (i in ringCount downTo 1) {
            val r = (i.toFloat() / ringCount) * maxR
            ringPaint.color = if (i % 2 == 0) Color.parseColor("#1B6639") else Color.parseColor("#15542F")
            c.drawCircle(cx, cy, r, ringPaint)
        }

        val grainPaint = Paint().apply {
            color = Color.argb(8, 255, 255, 255)
            strokeWidth = 1.5f
        }
        for (x in 0 until size step 10) {
            c.drawLine(x.toFloat(), 0f, x.toFloat(), size.toFloat(), grainPaint)
        }

        // 30-yard fielding oval
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(110, 248, 250, 252)
            strokeWidth = 2.5f
        }
        c.drawOval(
            cx - size * 0.16f,
            cy - size * 0.21f,
            cx + size * 0.16f,
            cy + size * 0.21f,
            circlePaint
        )
        return bmp
    }

    fun createPitchBitmap(): Bitmap {
        val w = 192
        val h = 768
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val basePaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), 0f,
                intArrayOf(
                    Color.parseColor("#B5996F"),
                    Color.parseColor("#C8AD82"),
                    Color.parseColor("#D2B88C"),
                    Color.parseColor("#C8AD82"),
                    Color.parseColor("#B5996F")
                ),
                floatArrayOf(0f, 0.2f, 0.5f, 0.8f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), basePaint)

        val speckPaint = Paint()
        for (i in 0 until 1400) {
            val x = Random.nextFloat() * w
            val y = Random.nextFloat() * h
            speckPaint.color = if (Random.nextFloat() > 0.65f) {
                Color.argb(34, 104, 83, 52)
            } else {
                Color.argb(24, 255, 245, 224)
            }
            c.drawRect(x, y, x + 2f, y + 3f, speckPaint)
        }

        fun drawWear(wx: Float, wy: Float, r: Float) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    wx, wy, r,
                    Color.argb(85, 92, 72, 46),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            c.drawCircle(wx, wy, r, p)
        }
        drawWear(w * 0.42f, h * 0.72f, 24f)
        drawWear(w * 0.58f, h * 0.28f, 24f)
        drawWear(w * 0.5f, h * 0.86f, 28f)
        drawWear(w * 0.5f, h * 0.14f, 28f)

        val creasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            strokeWidth = 3.5f
        }
        fun drawEndCreases(bowlingY: Float, dir: Float) {
            c.drawLine(16f, bowlingY, w - 16f, bowlingY, creasePaint)
            val poppingY = bowlingY + dir * 42f
            c.drawLine(8f, poppingY, w - 8f, poppingY, creasePaint)
            c.drawLine(24f, bowlingY - dir * 18f, 24f, poppingY + dir * 14f, creasePaint)
            c.drawLine(w - 24f, bowlingY - dir * 18f, w - 24f, poppingY + dir * 14f, creasePaint)
        }
        drawEndCreases(58f, 1f)
        drawEndCreases(h - 58f, -1f)
        return bmp
    }

    fun createBallBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#991B1B"))

        val seamBand = Paint().apply { color = Color.parseColor("#7F1D1D") }
        c.drawRect(0f, size * 0.44f, size.toFloat(), size * 0.56f, seamBand)

        val stitchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            strokeWidth = 2f
        }
        for (x in 2 until size step 8) {
            c.drawLine(x.toFloat(), size * 0.45f, x + 3f, size * 0.48f, stitchPaint)
            c.drawLine(x.toFloat(), size * 0.55f, x + 3f, size * 0.52f, stitchPaint)
        }
        return bmp
    }

    fun createLedBoardBitmap(
        homeShort: String,
        awayShort: String,
        primaryColorInt: Int,
        secondaryColorInt: Int
    ): Bitmap {
        val w = 1024
        val h = 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#09111E"))

        val panels = listOf(
            Triple("$homeShort vs $awayShort", primaryColorInt, Color.WHITE),
            Triple("CREASE & CROWD · T20 LIVE", Color.parseColor("#0F172A"), Color.parseColor("#FBBF24")),
            Triple("MAXIMUM 6 · HIT FOR SIX", Color.parseColor("#111827"), Color.parseColor("#34D399")),
            Triple("IPL STADIUM NIGHTS", secondaryColorInt, Color.parseColor("#090D16"))
        )

        val panelW = w / 8f
        val bgPaint = Paint()
        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            color = Color.argb(72, 255, 255, 255)
            strokeWidth = 2.5f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        for (i in 0 until 8) {
            val (label, bg, fg) = panels[i % panels.size]
            val x = i * panelW
            bgPaint.color = bg
            c.drawRect(x + 3f, 6f, x + panelW - 3f, h - 6f, bgPaint)
            c.drawRect(x + 5f, 8f, x + panelW - 5f, h - 8f, borderPaint)
            textPaint.color = fg
            c.drawText(label, x + panelW * 0.5f, h * 0.58f, textPaint)
        }
        return bmp
    }

    fun createJumbotronBitmap(
        homeShort: String,
        awayShort: String,
        venue: String,
        primaryColorInt: Int,
        secondaryColorInt: Int,
        scoreLine: String? = null,
        statusLine: String? = null
    ): Bitmap {
        val w = 512
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                Color.parseColor("#07101D"),
                Color.parseColor("#132238"),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val strip = Paint()
        strip.color = primaryColorInt
        c.drawRect(0f, 0f, w.toFloat(), 46f, strip)
        strip.color = secondaryColorInt
        c.drawRect(0f, 46f, w.toFloat(), 52f, strip)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val headerText = if (scoreLine != null) {
            "$homeShort VS $awayShort · MATCH LIVE"
        } else {
            "IPL MATCH-DAY LIVE"
        }
        c.drawText(headerText, w / 2f, 31f, titlePaint)

        val matchupPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            textSize = if (scoreLine != null) 50f else 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(scoreLine ?: "$homeShort  VS  $awayShort", w / 2f, 138f, matchupPaint)

        val venuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(statusLine ?: venue.uppercase(), w / 2f, 204f, venuePaint)

        val frame = Paint().apply {
            style = Paint.Style.STROKE
            color = Color.argb(60, 255, 255, 255)
            strokeWidth = 6f
        }
        c.drawRect(3f, 3f, w - 3f, h - 3f, frame)
        return bmp
    }
}
