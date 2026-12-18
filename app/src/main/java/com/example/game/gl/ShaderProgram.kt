package com.example.game.gl

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class StadiumShader {
    val programId: Int

    private val uMvpLoc: Int
    private val uModelLoc: Int
    private val uColorLoc: Int
    private val uEmissiveLoc: Int
    private val uUseTextureLoc: Int
    private val uTexLoc: Int
    private val uAlphaLoc: Int
    private val uUnlitLoc: Int

    val aPosLoc: Int
    val aNormLoc: Int
    val aUvLoc: Int

    init {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        programId = GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
        }
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        uMvpLoc = GLES20.glGetUniformLocation(programId, "uMVP")
        uModelLoc = GLES20.glGetUniformLocation(programId, "uModel")
        uColorLoc = GLES20.glGetUniformLocation(programId, "uColor")
        uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
        uUseTextureLoc = GLES20.glGetUniformLocation(programId, "uUseTexture")
        uTexLoc = GLES20.glGetUniformLocation(programId, "uTexture")
        uAlphaLoc = GLES20.glGetUniformLocation(programId, "uAlpha")
        uUnlitLoc = GLES20.glGetUniformLocation(programId, "uUnlit")

        aPosLoc = GLES20.glGetAttribLocation(programId, "aPos")
        aNormLoc = GLES20.glGetAttribLocation(programId, "aNorm")
        aUvLoc = GLES20.glGetAttribLocation(programId, "aUv")
    }

    fun use() {
        GLES20.glUseProgram(programId)
    }

    fun drawMesh(
        mesh: MeshBuffer,
        modelMatrix: FloatArray,
        vpMatrix: FloatArray,
        mvpScratch: FloatArray,
        colorHex: Int,
        emissiveHex: Int = 0x000000,
        emissiveStrength: Float = 0f,
        textureId: Int = 0,
        alpha: Float = 1f,
        unlit: Boolean = false
    ) {
        Matrix.multiplyMM(mvpScratch, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpScratch, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)

        val r = ((colorHex shr 16) and 0xFF) / 255f
        val g = ((colorHex shr 8) and 0xFF) / 255f
        val b = (colorHex and 0xFF) / 255f
        GLES20.glUniform3f(uColorLoc, r, g, b)

        val er = (((emissiveHex shr 16) and 0xFF) / 255f) * emissiveStrength
        val eg = (((emissiveHex shr 8) and 0xFF) / 255f) * emissiveStrength
        val eb = ((emissiveHex and 0xFF) / 255f) * emissiveStrength
        GLES20.glUniform3f(uEmissiveLoc, er, eg, eb)

        GLES20.glUniform1f(uAlphaLoc, alpha)
        GLES20.glUniform1i(uUnlitLoc, if (unlit) 1 else 0)

        if (textureId != 0) {
            GLES20.glUniform1i(uUseTextureLoc, 1)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glUniform1i(uTexLoc, 0)
        } else {
            GLES20.glUniform1i(uUseTextureLoc, 0)
        }

        mesh.bindAndDraw(aPosLoc, aNormLoc, aUvLoc)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMVP;
            uniform mat4 uModel;
            attribute vec3 aPos;
            attribute vec3 aNorm;
            attribute vec2 aUv;
            varying vec3 vWorldNormal;
            varying vec3 vWorldPos;
            varying vec2 vUv;
            void main() {
                vec4 worldPos = uModel * vec4(aPos, 1.0);
                vWorldPos = worldPos.xyz;
                vWorldNormal = normalize((uModel * vec4(aNorm, 0.0)).xyz);
                vUv = aUv;
                gl_Position = uMVP * vec4(aPos, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uColor;
            uniform vec3 uEmissive;
            uniform int uUseTexture;
            uniform sampler2D uTexture;
            uniform float uAlpha;
            uniform int uUnlit;
            varying vec3 vWorldNormal;
            varying vec3 vWorldPos;
            varying vec2 vUv;
            void main() {
                vec3 baseColor = uColor;
                if (uUseTexture == 1) {
                    baseColor *= texture2D(uTexture, vUv).rgb;
                }
                vec3 litColor;
                if (uUnlit == 1) {
                    litColor = baseColor + uEmissive;
                } else {
                    vec3 n = normalize(vWorldNormal);
                    vec3 keyDir = normalize(vec3(28.0, 38.0, 22.0));
                    vec3 rimDir = normalize(vec3(-28.0, 24.0, -30.0));
                    float ndlKey = max(dot(n, keyDir), 0.0);
                    float ndlRim = max(dot(n, rimDir), 0.0);
                    float hemi = n.y * 0.5 + 0.5;
                    vec3 ambient = mix(vec3(0.11, 0.24, 0.16), vec3(0.45, 0.62, 0.85), hemi) * 0.65;
                    vec3 keyLight = vec3(1.0, 0.95, 0.85) * ndlKey * 0.95;
                    vec3 rimLight = vec3(0.65, 0.82, 0.98) * ndlRim * 0.35;
                    litColor = baseColor * (ambient + keyLight + rimLight) + uEmissive;
                }
                float dist = length(vWorldPos);
                float fogFactor = exp(-pow(dist * 0.0048, 2.0));
                vec3 fogColor = vec3(0.039, 0.075, 0.118);
                vec3 finalRgb = mix(fogColor, litColor, clamp(fogFactor, 0.2, 1.0));
                gl_FragColor = vec4(finalRgb, uAlpha);
            }
        """
    }
}

class MeshBuffer(vertices: FloatArray, indices: ShortArray) {
    private val vertexBuffer: FloatBuffer
    private val indexBuffer: ShortBuffer
    private val indexCount = indices.size
    private val strideBytes = 8 * 4 // pos(3) + norm(3) + uv(2)

    init {
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(vertices)
                position(0)
            }
        indexBuffer = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply {
                put(indices)
                position(0)
            }
    }

    fun bindAndDraw(aPosLoc: Int, aNormLoc: Int, aUvLoc: Int) {
        vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPosLoc)
        GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, strideBytes, vertexBuffer)

        vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(aNormLoc)
        GLES20.glVertexAttribPointer(aNormLoc, 3, GLES20.GL_FLOAT, false, strideBytes, vertexBuffer)

        vertexBuffer.position(6)
        GLES20.glEnableVertexAttribArray(aUvLoc)
        GLES20.glVertexAttribPointer(aUvLoc, 2, GLES20.GL_FLOAT, false, strideBytes, vertexBuffer)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer)
    }
}

object MeshFactory {

    fun uploadBitmapTexture(bitmap: Bitmap, repeatS: Boolean = false): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        val texId = ids[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D,
            GLES20.GL_TEXTURE_MIN_FILTER,
            GLES20.GL_LINEAR_MIPMAP_LINEAR
        )
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        val wrap = if (repeatS) GLES20.GL_REPEAT else GLES20.GL_CLAMP_TO_EDGE
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        bitmap.recycle()
        return texId
    }

    fun createBox(w: Float = 1f, h: Float = 1f, d: Float = 1f): MeshBuffer {
        val hw = w * 0.5f
        val hh = h * 0.5f
        val hd = d * 0.5f
        val verts = floatArrayOf(
            // Front (+Z)
            -hw, -hh, hd, 0f, 0f, 1f, 0f, 1f,
            hw, -hh, hd, 0f, 0f, 1f, 1f, 1f,
            hw, hh, hd, 0f, 0f, 1f, 1f, 0f,
            -hw, hh, hd, 0f, 0f, 1f, 0f, 0f,
            // Back (-Z)
            hw, -hh, -hd, 0f, 0f, -1f, 0f, 1f,
            -hw, -hh, -hd, 0f, 0f, -1f, 1f, 1f,
            -hw, hh, -hd, 0f, 0f, -1f, 1f, 0f,
            hw, hh, -hd, 0f, 0f, -1f, 0f, 0f,
            // Top (+Y)
            -hw, hh, hd, 0f, 1f, 0f, 0f, 1f,
            hw, hh, hd, 0f, 1f, 0f, 1f, 1f,
            hw, hh, -hd, 0f, 1f, 0f, 1f, 0f,
            -hw, hh, -hd, 0f, 1f, 0f, 0f, 0f,
            // Bottom (-Y)
            -hw, -hh, -hd, 0f, -1f, 0f, 0f, 1f,
            hw, -hh, -hd, 0f, -1f, 0f, 1f, 1f,
            hw, -hh, hd, 0f, -1f, 0f, 1f, 0f,
            -hw, -hh, hd, 0f, -1f, 0f, 0f, 0f,
            // Right (+X)
            hw, -hh, hd, 1f, 0f, 0f, 0f, 1f,
            hw, -hh, -hd, 1f, 0f, 0f, 1f, 1f,
            hw, hh, -hd, 1f, 0f, 0f, 1f, 0f,
            hw, hh, hd, 1f, 0f, 0f, 0f, 0f,
            // Left (-X)
            -hw, -hh, -hd, -1f, 0f, 0f, 0f, 1f,
            -hw, -hh, hd, -1f, 0f, 0f, 1f, 1f,
            -hw, hh, hd, -1f, 0f, 0f, 1f, 0f,
            -hw, hh, -hd, -1f, 0f, 0f, 0f, 0f
        )
        val idx = ShortArray(36)
        for (f in 0 until 6) {
            val base = (f * 4).toShort()
            val o = f * 6
            idx[o] = base
            idx[o + 1] = (base + 1).toShort()
            idx[o + 2] = (base + 2).toShort()
            idx[o + 3] = base
            idx[o + 4] = (base + 2).toShort()
            idx[o + 5] = (base + 3).toShort()
        }
        return MeshBuffer(verts, idx)
    }

    fun createGroundPlane(width: Float, depth: Float): MeshBuffer {
        val hw = width * 0.5f
        val hd = depth * 0.5f
        val verts = floatArrayOf(
            -hw, 0f, hd, 0f, 1f, 0f, 0f, 1f,
            hw, 0f, hd, 0f, 1f, 0f, 1f, 1f,
            hw, 0f, -hd, 0f, 1f, 0f, 1f, 0f,
            -hw, 0f, -hd, 0f, 1f, 0f, 0f, 0f
        )
        val idx = shortArrayOf(0, 1, 2, 0, 2, 3)
        return MeshBuffer(verts, idx)
    }

    fun createVerticalQuad(width: Float, height: Float): MeshBuffer {
        val hw = width * 0.5f
        val hh = height * 0.5f
        val verts = floatArrayOf(
            -hw, -hh, 0f, 0f, 0f, 1f, 0f, 1f,
            hw, -hh, 0f, 0f, 0f, 1f, 1f, 1f,
            hw, hh, 0f, 0f, 0f, 1f, 1f, 0f,
            -hw, hh, 0f, 0f, 0f, 1f, 0f, 0f
        )
        val idx = shortArrayOf(0, 1, 2, 0, 2, 3)
        return MeshBuffer(verts, idx)
    }

    fun createDisc(radius: Float, segments: Int = 48): MeshBuffer {
        val verts = FloatArray((segments + 1) * 8)
        // Center
        verts[0] = 0f; verts[1] = 0f; verts[2] = 0f
        verts[3] = 0f; verts[4] = 1f; verts[5] = 0f
        verts[6] = 0.5f; verts[7] = 0.5f

        for (i in 0 until segments) {
            val a = (i.toFloat() / segments) * (2f * PI.toFloat())
            val x = cos(a) * radius
            val z = sin(a) * radius
            val o = (i + 1) * 8
            verts[o] = x; verts[o + 1] = 0f; verts[o + 2] = z
            verts[o + 3] = 0f; verts[o + 4] = 1f; verts[o + 5] = 0f
            verts[o + 6] = 0.5f + cos(a) * 0.5f
            verts[o + 7] = 0.5f + sin(a) * 0.5f
        }
        val idx = ShortArray(segments * 3)
        for (i in 0 until segments) {
            val next = if (i == segments - 1) 1 else i + 2
            idx[i * 3] = 0
            idx[i * 3 + 1] = next.toShort()
            idx[i * 3 + 2] = (i + 1).toShort()
        }
        return MeshBuffer(verts, idx)
    }

    fun createFlatRing(innerR: Float, outerR: Float, segments: Int = 48): MeshBuffer {
        val verts = FloatArray((segments + 1) * 2 * 8)
        for (i in 0..segments) {
            val a = (i.toFloat() / segments) * (2f * PI.toFloat())
            val ca = cos(a)
            val sa = sin(a)
            val o0 = (i * 2) * 8
            verts[o0] = ca * innerR; verts[o0 + 1] = 0f; verts[o0 + 2] = sa * innerR
            verts[o0 + 3] = 0f; verts[o0 + 4] = 1f; verts[o0 + 5] = 0f
            verts[o0 + 6] = i.toFloat() / segments; verts[o0 + 7] = 0f

            val o1 = (i * 2 + 1) * 8
            verts[o1] = ca * outerR; verts[o1 + 1] = 0f; verts[o1 + 2] = sa * outerR
            verts[o1 + 3] = 0f; verts[o1 + 4] = 1f; verts[o1 + 5] = 0f
            verts[o1 + 6] = i.toFloat() / segments; verts[o1 + 7] = 1f
        }
        val idx = ShortArray(segments * 6)
        for (i in 0 until segments) {
            val b = (i * 2).toShort()
            val o = i * 6
            idx[o] = b
            idx[o + 1] = (b + 2).toShort()
            idx[o + 2] = (b + 1).toShort()
            idx[o + 3] = (b + 1).toShort()
            idx[o + 4] = (b + 2).toShort()
            idx[o + 5] = (b + 3).toShort()
        }
        return MeshBuffer(verts, idx)
    }

    fun createOpenCylinder(
        radiusTop: Float,
        radiusBottom: Float,
        height: Float,
        segments: Int = 32,
        uvRepeatS: Float = 1f,
        inwardNormals: Boolean = false
    ): MeshBuffer {
        val verts = FloatArray((segments + 1) * 2 * 8)
        val hh = height * 0.5f
        val normSign = if (inwardNormals) -1f else 1f
        for (i in 0..segments) {
            val u = i.toFloat() / segments
            val a = u * (2f * PI.toFloat())
            val ca = cos(a)
            val sa = sin(a)

            val oTop = (i * 2) * 8
            verts[oTop] = ca * radiusTop; verts[oTop + 1] = hh; verts[oTop + 2] = sa * radiusTop
            verts[oTop + 3] = ca * normSign; verts[oTop + 4] = 0.15f; verts[oTop + 5] = sa * normSign
            verts[oTop + 6] = u * uvRepeatS; verts[oTop + 7] = 0f

            val oBot = (i * 2 + 1) * 8
            verts[oBot] = ca * radiusBottom; verts[oBot + 1] = -hh; verts[oBot + 2] = sa * radiusBottom
            verts[oBot + 3] = ca * normSign; verts[oBot + 4] = 0.15f; verts[oBot + 5] = sa * normSign
            verts[oBot + 6] = u * uvRepeatS; verts[oBot + 7] = 1f
        }
        val idx = ShortArray(segments * 6)
        for (i in 0 until segments) {
            val b = (i * 2).toShort()
            val o = i * 6
            idx[o] = b
            idx[o + 1] = (b + 1).toShort()
            idx[o + 2] = (b + 2).toShort()
            idx[o + 3] = (b + 1).toShort()
            idx[o + 4] = (b + 3).toShort()
            idx[o + 5] = (b + 2).toShort()
        }
        return MeshBuffer(verts, idx)
    }

    fun createSphere(radius: Float = 1f, rings: Int = 12, sectors: Int = 16): MeshBuffer {
        val verts = ArrayList<Float>()
        val idx = ArrayList<Short>()
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat()
            val y = cos(phi)
            val sinPhi = sin(phi)
            for (s in 0..sectors) {
                val u = s.toFloat() / sectors
                val theta = u * 2f * PI.toFloat()
                val x = sinPhi * cos(theta)
                val z = sinPhi * sin(theta)
                verts.add(x * radius)
                verts.add(y * radius)
                verts.add(z * radius)
                verts.add(x)
                verts.add(y)
                verts.add(z)
                verts.add(u)
                verts.add(v)
            }
        }
        val stride = sectors + 1
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val a = (r * stride + s).toShort()
                val b = ((r + 1) * stride + s).toShort()
                val c = ((r + 1) * stride + s + 1).toShort()
                val d = (r * stride + s + 1).toShort()
                idx.add(a); idx.add(b); idx.add(d)
                idx.add(b); idx.add(c); idx.add(d)
            }
        }
        return MeshBuffer(verts.toFloatArray(), idx.toShortArray())
    }
}
