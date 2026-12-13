package com.example.team3_furniture_app

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.IntBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.max
import kotlin.math.sqrt

private data class GlbPrimitive(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val uvBuffer: FloatBuffer,
    val indexBuffer: IntBuffer,
    val indexCount: Int,
    val baseColor: FloatArray,
    val textureBitmap: Bitmap?,
    val isUpholstery: Boolean
)

private object GlbParser {
    private val cache = mutableMapOf<String, List<GlbPrimitive>>()

    fun loadFromAssets(context: Context, assetName: String): List<GlbPrimitive> {
        cache[assetName]?.let { return it }
        val bytes = context.assets.open(assetName).use { it.readBytes() }
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

        val magic = buf.int
        if (magic != 0x46546C67) return emptyList()
        buf.int // version
        buf.int // total length

        var jsonText = ""
        var binBytes = ByteArray(0)

        while (buf.remaining() >= 8) {
            val chunkLen = buf.int
            val chunkType = buf.int
            val chunkData = ByteArray(chunkLen)
            buf.get(chunkData)
            if (chunkType == 0x4E4F534A) {
                jsonText = String(chunkData, Charsets.UTF_8)
            } else if (chunkType == 0x004E4942) {
                binBytes = chunkData
            }
        }

        if (jsonText.isEmpty() || binBytes.isEmpty()) return emptyList()

        val root = JSONObject(jsonText)
        val accessors = root.getJSONArray("accessors")
        val bufferViews = root.getJSONArray("bufferViews")
        val meshes = root.getJSONArray("meshes")
        val materials = root.optJSONArray("materials")
        val textures = root.optJSONArray("textures")
        val images = root.optJSONArray("images")
        val nodes = root.optJSONArray("nodes")
        val scenes = root.optJSONArray("scenes")

        val binBuf = ByteBuffer.wrap(binBytes).order(ByteOrder.LITTLE_ENDIAN)

        // Decode embedded GLB textures if present
        val decodedImages = mutableMapOf<Int, Bitmap>()
        if (images != null) {
            for (i in 0 until images.length()) {
                val imgObj = images.getJSONObject(i)
                val bvIdx = imgObj.optInt("bufferView", -1)
                if (bvIdx >= 0) {
                    val bv = bufferViews.getJSONObject(bvIdx)
                    val offset = bv.optInt("byteOffset", 0)
                    val len = bv.getInt("byteLength")
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeByteArray(binBytes, offset, len, opts)?.let { bmp ->
                        decodedImages[i] = bmp
                    }
                }
            }
        }

        // Traverse scene graph to compute world matrix per mesh
        val meshWorldMatrices = mutableMapOf<Int, FloatArray>()
        if (nodes != null && scenes != null && scenes.length() > 0) {
            val sceneNodes = scenes.getJSONObject(0).optJSONArray("nodes")
            val identity = FloatArray(16).apply { Matrix.setIdentityM(this, 0) }
            fun traverse(nodeIdx: Int, parentMat: FloatArray) {
                val node = nodes.getJSONObject(nodeIdx)
                val localMat = FloatArray(16)
                val matArr = node.optJSONArray("matrix")
                if (matArr != null && matArr.length() == 16) {
                    for (k in 0 until 16) localMat[k] = matArr.getDouble(k).toFloat()
                } else {
                    Matrix.setIdentityM(localMat, 0)
                    val t = node.optJSONArray("translation")
                    if (t != null && t.length() == 3) {
                        Matrix.translateM(localMat, 0, t.getDouble(0).toFloat(), t.getDouble(1).toFloat(), t.getDouble(2).toFloat())
                    }
                    val r = node.optJSONArray("rotation")
                    if (r != null && r.length() == 4) {
                        val qx = r.getDouble(0).toFloat()
                        val qy = r.getDouble(1).toFloat()
                        val qz = r.getDouble(2).toFloat()
                        val qw = r.getDouble(3).toFloat()
                        val rotMat = FloatArray(16)
                        rotMat[0] = 1f - 2f * (qy * qy + qz * qz)
                        rotMat[1] = 2f * (qx * qy + qz * qw)
                        rotMat[2] = 2f * (qx * qz - qy * qw)
                        rotMat[4] = 2f * (qx * qy - qz * qw)
                        rotMat[5] = 1f - 2f * (qx * qx + qz * qz)
                        rotMat[6] = 2f * (qy * qz + qx * qw)
                        rotMat[8] = 2f * (qx * qz + qy * qw)
                        rotMat[9] = 2f * (qy * qz - qx * qw)
                        rotMat[10] = 1f - 2f * (qx * qx + qy * qy)
                        rotMat[15] = 1f
                        val tmp = FloatArray(16)
                        Matrix.multiplyMM(tmp, 0, localMat, 0, rotMat, 0)
                        System.arraycopy(tmp, 0, localMat, 0, 16)
                    }
                    val s = node.optJSONArray("scale")
                    if (s != null && s.length() == 3) {
                        Matrix.scaleM(localMat, 0, s.getDouble(0).toFloat(), s.getDouble(1).toFloat(), s.getDouble(2).toFloat())
                    }
                }
                val worldMat = FloatArray(16)
                Matrix.multiplyMM(worldMat, 0, parentMat, 0, localMat, 0)
                if (node.has("mesh")) {
                    meshWorldMatrices[node.getInt("mesh")] = worldMat
                }
                val children = node.optJSONArray("children")
                if (children != null) {
                    for (c in 0 until children.length()) traverse(children.getInt(c), worldMat)
                }
            }
            if (sceneNodes != null) {
                for (i in 0 until sceneNodes.length()) traverse(sceneNodes.getInt(i), identity)
            }
        }

        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var minZ = Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE

        data class RawPrim(
            val pos: FloatArray,
            val norm: FloatArray,
            val uv: FloatArray,
            val idx: IntArray,
            val color: FloatArray,
            val bitmap: Bitmap?,
            val isUpholstery: Boolean
        )
        val rawList = mutableListOf<RawPrim>()

        for (m in 0 until meshes.length()) {
            val mesh = meshes.getJSONObject(m)
            val prims = mesh.getJSONArray("primitives")
            val worldMat = meshWorldMatrices[m] ?: FloatArray(16).apply { Matrix.setIdentityM(this, 0) }
            val inVec = FloatArray(4)
            val outVec = FloatArray(4)

            for (p in 0 until prims.length()) {
                val prim = prims.getJSONObject(p)
                val attrs = prim.getJSONObject("attributes")
                val posAccIdx = attrs.getInt("POSITION")
                val normAccIdx = attrs.optInt("NORMAL", -1)
                val uvAccIdx = attrs.optInt("TEXCOORD_0", -1)
                val idxAccIdx = prim.getInt("indices")
                val matIdx = prim.optInt("material", -1)

                val posArr = readVec3Float(accessors.getJSONObject(posAccIdx), bufferViews, binBuf)
                val normArr = if (normAccIdx >= 0) {
                    readVec3Float(accessors.getJSONObject(normAccIdx), bufferViews, binBuf)
                } else {
                    FloatArray(posArr.size) { if (it % 3 == 1) 1f else 0f }
                }
                val vertCount = posArr.size / 3
                val uvArr = if (uvAccIdx >= 0) {
                    readVec2Float(accessors.getJSONObject(uvAccIdx), bufferViews, binBuf)
                } else {
                    FloatArray(vertCount * 2)
                }
                val idxArr = readIndices(accessors.getJSONObject(idxAccIdx), bufferViews, binBuf)

                for (i in posArr.indices step 3) {
                    inVec[0] = posArr[i]; inVec[1] = posArr[i + 1]; inVec[2] = posArr[i + 2]; inVec[3] = 1f
                    Matrix.multiplyMV(outVec, 0, worldMat, 0, inVec, 0)
                    posArr[i] = outVec[0]; posArr[i + 1] = outVec[1]; posArr[i + 2] = outVec[2]

                    inVec[0] = normArr[i]; inVec[1] = normArr[i + 1]; inVec[2] = normArr[i + 2]; inVec[3] = 0f
                    Matrix.multiplyMV(outVec, 0, worldMat, 0, inVec, 0)
                    val len = sqrt(outVec[0] * outVec[0] + outVec[1] * outVec[1] + outVec[2] * outVec[2]).coerceAtLeast(0.0001f)
                    normArr[i] = outVec[0] / len; normArr[i + 1] = outVec[1] / len; normArr[i + 2] = outVec[2] / len
                }

                var color = floatArrayOf(0.85f, 0.85f, 0.85f, 1f)
                var matName = ""
                var bmp: Bitmap? = null
                if (materials != null && matIdx in 0 until materials.length()) {
                    val mat = materials.getJSONObject(matIdx)
                    matName = mat.optString("name", "")
                    val pbr = mat.optJSONObject("pbrMetallicRoughness")
                    val factor = pbr?.optJSONArray("baseColorFactor")
                    if (factor != null && factor.length() >= 3) {
                        color = floatArrayOf(
                            factor.getDouble(0).toFloat(),
                            factor.getDouble(1).toFloat(),
                            factor.getDouble(2).toFloat(),
                            if (factor.length() >= 4) factor.getDouble(3).toFloat() else 1f
                        )
                    }
                    val baseTex = pbr?.optJSONObject("baseColorTexture")
                    if (baseTex != null && textures != null) {
                        val texIdx = baseTex.optInt("index", -1)
                        if (texIdx in 0 until textures.length()) {
                            val srcImgIdx = textures.getJSONObject(texIdx).optInt("source", -1)
                            bmp = decodedImages[srcImgIdx]
                            if (factor == null) color = floatArrayOf(1f, 1f, 1f, 1f)
                        }
                    }
                }

                for (i in posArr.indices step 3) {
                    val x = posArr[i]; val y = posArr[i + 1]; val z = posArr[i + 2]
                    if (x < minX) minX = x; if (x > maxX) maxX = x
                    if (y < minY) minY = y; if (y > maxY) maxY = y
                    if (z < minZ) minZ = z; if (z > maxZ) maxZ = z
                }

                val isUpholstery = m in 0..2 && !matName.contains("wood", ignoreCase = true) &&
                    !matName.contains("leg", ignoreCase = true) &&
                    !matName.contains("metal", ignoreCase = true)

                rawList.add(RawPrim(posArr, normArr, uvArr, idxArr, color, bmp, isUpholstery))
            }
        }

        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        val cz = (minZ + maxZ) / 2f
        val span = max(maxX - minX, max(maxY - minY, maxZ - minZ)).coerceAtLeast(0.001f)
        val scale = 2.0f / span

        val primitives = mutableListOf<GlbPrimitive>()
        for (raw in rawList) {
            val scaledPos = FloatArray(raw.pos.size)
            for (i in raw.pos.indices step 3) {
                scaledPos[i] = (raw.pos[i] - cx) * scale
                scaledPos[i + 1] = (raw.pos[i + 1] - cy) * scale
                scaledPos[i + 2] = (raw.pos[i + 2] - cz) * scale
            }
            val vb = ByteBuffer.allocateDirect(scaledPos.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(scaledPos); position(0)
            }
            val nb = ByteBuffer.allocateDirect(raw.norm.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(raw.norm); position(0)
            }
            val uvb = ByteBuffer.allocateDirect(raw.uv.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(raw.uv); position(0)
            }
            val ib = ByteBuffer.allocateDirect(raw.idx.size * 4).order(ByteOrder.nativeOrder()).asIntBuffer().apply {
                put(raw.idx); position(0)
            }
            primitives.add(GlbPrimitive(vb, nb, uvb, ib, raw.idx.size, raw.color, raw.bitmap, raw.isUpholstery))
        }
        cache[assetName] = primitives
        return primitives
    }

    private fun readVec3Float(acc: JSONObject, bufferViews: org.json.JSONArray, binBuf: ByteBuffer): FloatArray {
        val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
        val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
        val stride = bv.optInt("byteStride", 12).let { if (it < 12) 12 else it }
        val count = acc.getInt("count")
        val out = FloatArray(count * 3)
        for (i in 0 until count) {
            val pos = offset + i * stride
            out[i * 3] = binBuf.getFloat(pos)
            out[i * 3 + 1] = binBuf.getFloat(pos + 4)
            out[i * 3 + 2] = binBuf.getFloat(pos + 8)
        }
        return out
    }

    private fun readVec2Float(acc: JSONObject, bufferViews: org.json.JSONArray, binBuf: ByteBuffer): FloatArray {
        val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
        val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
        val stride = bv.optInt("byteStride", 8).let { if (it < 8) 8 else it }
        val count = acc.getInt("count")
        val out = FloatArray(count * 2)
        for (i in 0 until count) {
            val pos = offset + i * stride
            out[i * 2] = binBuf.getFloat(pos)
            out[i * 2 + 1] = binBuf.getFloat(pos + 4)
        }
        return out
    }

    private fun readIndices(acc: JSONObject, bufferViews: org.json.JSONArray, binBuf: ByteBuffer): IntArray {
        val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
        val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
        val compType = acc.getInt("componentType")
        val count = acc.getInt("count")
        val out = IntArray(count)
        when (compType) {
            5125 -> for (i in 0 until count) out[i] = binBuf.getInt(offset + i * 4)
            5123 -> for (i in 0 until count) out[i] = binBuf.getShort(offset + i * 2).toInt() and 0xFFFF
            5121 -> for (i in 0 until count) out[i] = binBuf.get(offset + i).toInt() and 0xFF
        }
        return out
    }
}

private class GlbRenderer(
    private val primitives: List<GlbPrimitive>,
    private val transparentBg: Boolean = false
) : GLSurfaceView.Renderer {
    @Volatile var yawDeg = 35f
    @Volatile var pitchDeg = 18f
    @Volatile var zoom = 4.6f
    @Volatile var autoSpin = true
    @Volatile var tintColor: FloatArray? = null

    private var program = 0
    private val glTextureIds = IntArray(primitives.size)
    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        if (transparentBg) {
            GLES20.glClearColor(0f, 0f, 0f, 0f)
        } else {
            GLES20.glClearColor(0.92f, 0.94f, 0.93f, 1.0f)
        }
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        // Upload embedded textures to GPU
        primitives.forEachIndexed { idx, prim ->
            val bmp = prim.textureBitmap
            if (bmp != null) {
                val tex = IntArray(1)
                GLES20.glGenTextures(1, tex, 0)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0])
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
                glTextureIds[idx] = tex[0]
            }
        }

        val vs = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uMVMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec2 aTexCoord;
            varying vec3 vNormal;
            varying vec3 vPos;
            varying vec2 vTexCoord;
            void main() {
                vNormal = normalize((uMVMatrix * vec4(aNormal, 0.0)).xyz);
                vPos = (uMVMatrix * vec4(aPosition, 1.0)).xyz;
                vTexCoord = aTexCoord;
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        val fs = """
            precision mediump float;
            uniform vec4 uColor;
            uniform sampler2D uTexture;
            uniform int uHasTexture;
            varying vec3 vNormal;
            varying vec3 vPos;
            varying vec2 vTexCoord;
            void main() {
                vec4 base = uColor;
                if (uHasTexture == 1) {
                    base = base * texture2D(uTexture, vTexCoord);
                }
                vec3 n = normalize(vNormal);
                vec3 l1 = normalize(vec3(0.6, 0.9, 0.8));
                vec3 l2 = normalize(vec3(-0.7, 0.4, -0.5));
                float diff1 = max(dot(n, l1), 0.0);
                float diff2 = max(dot(n, l2), 0.0) * 0.35;
                vec3 viewDir = normalize(-vPos);
                vec3 halfDir = normalize(l1 + viewDir);
                float spec = pow(max(dot(n, halfDir), 0.0), 28.0) * 0.16;
                vec3 lit = base.rgb * (0.55 + diff1 * 0.65 + diff2) + vec3(spec);
                gl_FragColor = vec4(clamp(lit, 0.0, 1.0), base.a);
            }
        """.trimIndent()

        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vs)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fs)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vShader)
            GLES20.glAttachShader(it, fShader)
            GLES20.glLinkProgram(it)
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projMatrix, 0, 40f, ratio, 0.1f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        if (autoSpin) yawDeg = (yawDeg + 0.45f) % 360f

        Matrix.setLookAtM(viewMatrix, 0, 0f, 0.35f, zoom, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, pitchDeg, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)

        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)

        GLES20.glUseProgram(program)
        val posHandle = GLES20.glGetAttribLocation(program, "aPosition")
        val normHandle = GLES20.glGetAttribLocation(program, "aNormal")
        val uvHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        val mvpHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        val mvHandle = GLES20.glGetUniformLocation(program, "uMVMatrix")
        val colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        val hasTexHandle = GLES20.glGetUniformLocation(program, "uHasTexture")
        val texHandle = GLES20.glGetUniformLocation(program, "uTexture")

        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(mvHandle, 1, false, mvMatrix, 0)

        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glEnableVertexAttribArray(normHandle)
        GLES20.glEnableVertexAttribArray(uvHandle)

        val customTint = tintColor
        primitives.forEachIndexed { idx, prim ->
            prim.vertexBuffer.position(0)
            prim.normalBuffer.position(0)
            prim.uvBuffer.position(0)
            prim.indexBuffer.position(0)

            GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, prim.vertexBuffer)
            GLES20.glVertexAttribPointer(normHandle, 3, GLES20.GL_FLOAT, false, 0, prim.normalBuffer)
            GLES20.glVertexAttribPointer(uvHandle, 2, GLES20.GL_FLOAT, false, 0, prim.uvBuffer)

            val texId = glTextureIds[idx]
            if (texId != 0) {
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
                GLES20.glUniform1i(texHandle, 0)
                GLES20.glUniform1i(hasTexHandle, 1)
            } else {
                GLES20.glUniform1i(hasTexHandle, 0)
            }

            val col = if (customTint != null && prim.isUpholstery && texId == 0) customTint else prim.baseColor
            GLES20.glUniform4fv(colorHandle, 1, col, 0)
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, prim.indexCount, GLES20.GL_UNSIGNED_INT, prim.indexBuffer)
        }

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(normHandle)
        GLES20.glDisableVertexAttribArray(uvHandle)
    }

    private fun compileShader(type: Int, src: String): Int {
        return GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, src)
            GLES20.glCompileShader(it)
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun GlbModelView(
    modifier: Modifier = Modifier,
    assetName: String = "sofa_chair.glb",
    autoRotate: Boolean = true,
    zoomDistance: Float = 4.6f,
    selectedColor: Color? = null,
    transparentBackground: Boolean = false
) {
    val rendererRef = remember { mutableListOf<GlbRenderer>() }

    LaunchedEffect(autoRotate) {
        rendererRef.firstOrNull()?.autoSpin = autoRotate
    }
    LaunchedEffect(zoomDistance) {
        rendererRef.firstOrNull()?.zoom = zoomDistance
    }
    LaunchedEffect(selectedColor) {
        rendererRef.firstOrNull()?.tintColor = selectedColor?.let {
            floatArrayOf(it.red, it.green, it.blue, 1f)
        }
    }

    AndroidView(
        factory = { ctx ->
            val primitives = GlbParser.loadFromAssets(ctx, assetName)
            val renderer = GlbRenderer(primitives, transparentBackground).apply {
                autoSpin = autoRotate
                zoom = zoomDistance
                tintColor = selectedColor?.let { floatArrayOf(it.red, it.green, it.blue, 1f) }
            }
            rendererRef.clear()
            rendererRef.add(renderer)

            var lastX = 0f
            var lastY = 0f
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                if (transparentBackground) {
                    setZOrderOnTop(true)
                    setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                    holder.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
                }
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                setOnTouchListener { _, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            lastX = event.x
                            lastY = event.y
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = event.x - lastX
                            val dy = event.y - lastY
                            lastX = event.x
                            lastY = event.y
                            renderer.yawDeg = (renderer.yawDeg + dx * 0.45f) % 360f
                            renderer.pitchDeg = (renderer.pitchDeg + dy * 0.3f).coerceIn(-45f, 65f)
                            true
                        }
                        else -> false
                    }
                }
            }
        },
        modifier = modifier
    )
}
