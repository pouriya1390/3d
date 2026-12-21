package com.example.engine

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.EarthLayerId
import com.example.data.model.WaveType
import com.example.simulation.SeismicWaveSimulation
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Native OpenGL ES 2.0 renderer for SEISMO 3D.
 * Renders:
 * - Procedural Earth with continents, oceans, ice caps, scientific grid & Fresnel atmosphere
 * - Pole-to-pole 1/4 cutaway with solid cross-section caps for Crust, Mantle, Outer Core, Inner Core
 * - Smooth animated transitions for exploded concentric layers
 * - Real 3D Seismic Wave Laboratory: Hypocenter, Epicenter, vertical fault line,
 *   P-waves (refract through liquid outer core & inner core), S-waves (physically STOP at CMB!),
 *   and undulating Surface waves traveling across the globe
 * - Ray-sphere object picking so tapping any layer directly selects it in 3D space
 */
class SeismoGLRenderer(
    private val onLayerTapped: (EarthLayerId) -> Unit,
) : GLSurfaceView.Renderer {

    @Volatile
    var sceneState: EarthSceneState = EarthSceneState()

    // Camera spherical orbit coordinates (degrees)
    @Volatile
    private var yawDeg = 38f
    @Volatile
    private var pitchDeg = 18f
    @Volatile
    private var cameraDistance = 3.55f

    private var targetYawDeg = 38f
    private var targetPitchDeg = 18f
    private var targetDistance = 3.55f
    private var lastResetToken = 0
    private var lastMode: SceneMode? = null

    private var viewportWidth = 1
    private var viewportHeight = 1

    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val viewProjMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // Smoothly interpolated animation values
    private var explodeAnim = 0f
    private var timeSec = 0f
    private var lastFrameNanos = 0L

    // GL Programs
    private var surfaceProgram = 0
    private var atmoProgram = 0
    private var simpleProgram = 0
    private var pointProgram = 0

    // Cached meshes
    private lateinit var intactCrustOuter: MeshBuffers
    private lateinit var cutCrustOuter: MeshBuffers
    private lateinit var cutCrustInner: MeshBuffers
    private lateinit var cutCrustCaps: MeshBuffers

    private lateinit var cutMantleOuter: MeshBuffers
    private lateinit var intactMantleOuter: MeshBuffers
    private lateinit var cutMantleCaps: MeshBuffers

    private lateinit var cutOuterCoreOuter: MeshBuffers
    private lateinit var intactOuterCoreOuter: MeshBuffers
    private lateinit var cutOuterCoreCaps: MeshBuffers

    private lateinit var innerCoreSphere: MeshBuffers
    private lateinit var atmosphereSphere: MeshBuffers
    private lateinit var waveShellSphere: MeshBuffers
    private lateinit var markerSphere: MeshBuffers
    private lateinit var starfield: PointBuffers

    // Layer exploded offset direction (pointing opposite to the open cutaway wedge so every layer fans out cleanly)
    private val explodeAxis = Vec3(-0.78f, -0.14f, -0.78f).normalized()

    fun rotateBy(deltaX: Float, deltaY: Float) {
        targetYawDeg += deltaX * 0.36f
        targetPitchDeg = (targetPitchDeg + deltaY * 0.28f).coerceIn(-78f, 78f)
        // Immediately follow user finger with crisp damping
        yawDeg = targetYawDeg
        pitchDeg = targetPitchDeg
    }

    fun zoomBy(scaleFactor: Float) {
        if (scaleFactor <= 0f) return
        val newDist = (targetDistance / scaleFactor).coerceIn(1.85f, 6.2f)
        targetDistance = newDist
        cameraDistance = newDist
    }

    fun handleTap(x: Float, y: Float) {
        val state = sceneState
        if (state.mode == SceneMode.HOME_GLOBE) return

        val ray = Math3D.screenPointToRay(x, y, viewportWidth, viewportHeight, viewProjMatrix) ?: return
        val (origin, dir) = ray

        // Test inner-to-outer when exploded/cutaway so visible inner shells win priority accurately
        val order = listOf(
            EarthLayerId.INNER_CORE,
            EarthLayerId.OUTER_CORE,
            EarthLayerId.MANTLE,
            EarthLayerId.CRUST,
        )

        var bestLayer: EarthLayerId? = null
        var bestDist = Float.MAX_VALUE

        for (layer in order) {
            if (layer !in state.visibleLayers) continue
            val center = layerOffset(layer)
            val t = Math3D.intersectRaySphere(origin, dir, center, layer.outerRadiusNorm) ?: continue
            val hit = origin + dir * t
            val isCut = state.cutawayEnabled || state.mode == SceneMode.WAVE_LAB
            // If hit landed on the cutaway opening octant, let the ray check inner shells
            if (isCut && layer != EarthLayerId.INNER_CORE && hit.x - center.x > 0.04f && hit.z - center.z > 0.04f) {
                continue
            }
            if (t < bestDist) {
                bestDist = t
                bestLayer = layer
            }
        }

        // If user clicked directly into the cutaway face (hitting the planar cross-section), pick by radial distance
        if (bestLayer == null) {
            val hitOuter = Math3D.intersectRaySphere(origin, dir, Vec3(0f, 0f, 0f), 1.02f)
            if (hitOuter != null) {
                // Intersect with x=0 or z=0 cut plane to classify layer accurately
                var bestR: Float? = null
                if (kotlin.math.abs(dir.x) > 1e-4f) {
                    val tx = -origin.x / dir.x
                    if (tx > 0f) {
                        val p = origin + dir * tx
                        if (p.z >= -0.02f && p.length() <= 1.03f) bestR = p.length()
                    }
                }
                if (kotlin.math.abs(dir.z) > 1e-4f) {
                    val tz = -origin.z / dir.z
                    if (tz > 0f) {
                        val p = origin + dir * tz
                        val r = p.length()
                        if (p.x >= -0.02f && r <= 1.03f && (bestR == null || r < bestR)) {
                            bestR = r
                        }
                    }
                }
                if (bestR != null) {
                    bestLayer = when {
                        bestR <= EarthLayerId.INNER_CORE.outerRadiusNorm -> EarthLayerId.INNER_CORE
                        bestR <= EarthLayerId.OUTER_CORE.outerRadiusNorm -> EarthLayerId.OUTER_CORE
                        bestR <= EarthLayerId.MANTLE.outerRadiusNorm -> EarthLayerId.MANTLE
                        else -> EarthLayerId.CRUST
                    }
                }
            }
        }

        bestLayer?.let {
            if (it in state.visibleLayers) onLayerTapped(it)
        }
    }

    private fun layerOffset(layer: EarthLayerId): Vec3 {
        val factor = when (layer) {
            EarthLayerId.INNER_CORE -> 0f
            EarthLayerId.OUTER_CORE -> 0.34f
            EarthLayerId.MANTLE -> 0.72f
            EarthLayerId.CRUST -> 1.12f
        }
        return explodeAxis * (factor * explodeAnim)
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun linkProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSource)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return program
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.027f, 0.067f, 0.122f, 1.0f) // Deep space navy #07111F
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        surfaceProgram = linkProgram(EarthShaders.SURFACE_VERTEX, EarthShaders.SURFACE_FRAGMENT)
        atmoProgram = linkProgram(EarthShaders.ATMOSPHERE_VERTEX, EarthShaders.ATMOSPHERE_FRAGMENT)
        simpleProgram = linkProgram(EarthShaders.SIMPLE_COLOR_VERTEX, EarthShaders.SIMPLE_COLOR_FRAGMENT)
        pointProgram = linkProgram(EarthShaders.POINT_VERTEX, EarthShaders.POINT_FRAGMENT)

        // Pre-build reusable geometry
        intactCrustOuter = EarthGeometry.buildSphere(EarthLayerId.CRUST.outerRadiusNorm, 32, 46, cutaway = false)
        cutCrustOuter = EarthGeometry.buildSphere(EarthLayerId.CRUST.outerRadiusNorm, 32, 36, cutaway = true)
        cutCrustInner = EarthGeometry.buildSphere(EarthLayerId.CRUST.innerRadiusNorm, 26, 28, cutaway = true, inwardNormals = true)
        cutCrustCaps = EarthGeometry.buildCutawayCaps(EarthLayerId.CRUST.innerRadiusNorm, EarthLayerId.CRUST.outerRadiusNorm, 36)

        intactMantleOuter = EarthGeometry.buildSphere(EarthLayerId.MANTLE.outerRadiusNorm, 28, 36, cutaway = false)
        cutMantleOuter = EarthGeometry.buildSphere(EarthLayerId.MANTLE.outerRadiusNorm, 28, 32, cutaway = true)
        cutMantleCaps = EarthGeometry.buildCutawayCaps(EarthLayerId.MANTLE.innerRadiusNorm, EarthLayerId.MANTLE.outerRadiusNorm, 34)

        intactOuterCoreOuter = EarthGeometry.buildSphere(EarthLayerId.OUTER_CORE.outerRadiusNorm, 26, 32, cutaway = false)
        cutOuterCoreOuter = EarthGeometry.buildSphere(EarthLayerId.OUTER_CORE.outerRadiusNorm, 26, 28, cutaway = true)
        cutOuterCoreCaps = EarthGeometry.buildCutawayCaps(EarthLayerId.OUTER_CORE.innerRadiusNorm, EarthLayerId.OUTER_CORE.outerRadiusNorm, 30)

        innerCoreSphere = EarthGeometry.buildSphere(EarthLayerId.INNER_CORE.outerRadiusNorm, 24, 30, cutaway = false)
        atmosphereSphere = EarthGeometry.buildSphere(1.10f, 26, 34, cutaway = false)
        waveShellSphere = EarthGeometry.buildSphere(1.0f, 20, 24, cutaway = false)
        markerSphere = EarthGeometry.buildSphere(0.045f, 12, 16, cutaway = false)
        starfield = EarthGeometry.buildStarfield(420, 15.5f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 40f, aspect, 0.2f, 40f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = if (lastFrameNanos == 0L) 0.016f else ((now - lastFrameNanos) / 1e9f).coerceIn(0.001f, 0.06f)
        lastFrameNanos = now

        val state = sceneState
        timeSec += if (state.reducedMotion) dt * 0.25f else dt

        // Handle mode transitions gracefully
        if (lastMode != state.mode || state.cameraResetToken != lastResetToken) {
            lastMode = state.mode
            lastResetToken = state.cameraResetToken
            when (state.mode) {
                SceneMode.HOME_GLOBE -> {
                    targetYawDeg = 22f
                    targetPitchDeg = 14f
                    targetDistance = 3.25f
                }
                SceneMode.EARTH_EXPLORER -> {
                    targetYawDeg = 42f
                    targetPitchDeg = 18f
                    targetDistance = if (state.explodeEnabled) 4.45f else 3.45f
                }
                SceneMode.WAVE_LAB -> {
                    targetYawDeg = 44f
                    targetPitchDeg = 16f
                    targetDistance = 3.35f
                }
            }
        }

        // Smooth camera & explode interpolation
        val targetExplode = if (state.mode == SceneMode.EARTH_EXPLORER && state.explodeEnabled) 1f else 0f
        val lerpSpeed = if (state.reducedMotion) 12f else 5.5f
        explodeAnim += (targetExplode - explodeAnim) * (dt * lerpSpeed).coerceAtMost(1f)

        if (state.autoRotate && !state.reducedMotion && state.mode == SceneMode.HOME_GLOBE) {
            targetYawDeg += dt * 11f
        }
        yawDeg += (targetYawDeg - yawDeg) * (dt * 6f).coerceAtMost(1f)
        pitchDeg += (targetPitchDeg - pitchDeg) * (dt * 6f).coerceAtMost(1f)
        cameraDistance += (targetDistance - cameraDistance) * (dt * 6f).coerceAtMost(1f)

        // Compute camera position from spherical orbit
        val yawRad = Math.toRadians(yawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(pitchDeg.toDouble()).toFloat()
        val camX = cameraDistance * cos(pitchRad) * sin(yawRad)
        val camY = cameraDistance * sin(pitchRad)
        val camZ = cameraDistance * cos(pitchRad) * cos(yawRad)
        val camPos = floatArrayOf(camX, camY, camZ)

        // Slight target shift when exploded so all separated shells stay centered in frame
        val lookTarget = explodeAxis * (0.42f * explodeAnim)
        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            lookTarget.x, lookTarget.y, lookTarget.z,
            0f, 1f, 0f,
        )
        Matrix.multiplyMM(viewProjMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // 1. Draw distant celestial starfield
        drawStarfield()

        val useCutaway = state.mode == SceneMode.WAVE_LAB || state.cutawayEnabled || explodeAnim > 0.03f
        val lightDir = floatArrayOf(0.55f, 0.72f, 0.65f)
        val anySelected = state.selectedLayer != null && state.mode == SceneMode.EARTH_EXPLORER
        val showShadowBand = if (
            state.mode == SceneMode.WAVE_LAB &&
            (state.waveType == WaveType.S_WAVE || state.waveType == WaveType.ALL) &&
            state.waveTimeNormalized > 0.35f
        ) 1.0f else 0.0f

        // 2. Render Earth geological shells (innermost to outermost)
        if (EarthLayerId.INNER_CORE in state.visibleLayers) {
            val selected = if (state.selectedLayer == EarthLayerId.INNER_CORE) 1f else 0f
            val dimmed = if (anySelected && selected == 0f) 0.55f else 0f
            drawEarthMesh(
                mesh = innerCoreSphere,
                offset = layerOffset(EarthLayerId.INNER_CORE),
                materialType = 4,
                isCutFace = false,
                selected = selected,
                dimmed = dimmed,
                showShadowBand = 0f,
                camPos = camPos,
                lightDir = lightDir,
            )
        }

        if (EarthLayerId.OUTER_CORE in state.visibleLayers) {
            val selected = if (state.selectedLayer == EarthLayerId.OUTER_CORE) 1f else 0f
            val dimmed = if (anySelected && selected == 0f) 0.55f else 0f
            val offset = layerOffset(EarthLayerId.OUTER_CORE)
            drawEarthMesh(
                mesh = if (useCutaway) cutOuterCoreOuter else intactOuterCoreOuter,
                offset = offset,
                materialType = 3,
                isCutFace = false,
                selected = selected,
                dimmed = dimmed,
                showShadowBand = 0f,
                camPos = camPos,
                lightDir = lightDir,
            )
            if (useCutaway) {
                drawEarthMesh(
                    mesh = cutOuterCoreCaps,
                    offset = offset,
                    materialType = 3,
                    isCutFace = true,
                    selected = selected,
                    dimmed = dimmed,
                    showShadowBand = 0f,
                    camPos = camPos,
                    lightDir = lightDir,
                )
            }
        }

        if (EarthLayerId.MANTLE in state.visibleLayers) {
            val selected = if (state.selectedLayer == EarthLayerId.MANTLE) 1f else 0f
            val dimmed = if (anySelected && selected == 0f) 0.55f else 0f
            val offset = layerOffset(EarthLayerId.MANTLE)
            drawEarthMesh(
                mesh = if (useCutaway) cutMantleOuter else intactMantleOuter,
                offset = offset,
                materialType = 2,
                isCutFace = false,
                selected = selected,
                dimmed = dimmed,
                showShadowBand = 0f,
                camPos = camPos,
                lightDir = lightDir,
            )
            if (useCutaway) {
                drawEarthMesh(
                    mesh = cutMantleCaps,
                    offset = offset,
                    materialType = 2,
                    isCutFace = true,
                    selected = selected,
                    dimmed = dimmed,
                    showShadowBand = 0f,
                    camPos = camPos,
                    lightDir = lightDir,
                )
            }
        }

        if (EarthLayerId.CRUST in state.visibleLayers) {
            val selected = if (state.selectedLayer == EarthLayerId.CRUST) 1f else 0f
            val dimmed = if (anySelected && selected == 0f) 0.55f else 0f
            val offset = layerOffset(EarthLayerId.CRUST)
            drawEarthMesh(
                mesh = if (useCutaway) cutCrustOuter else intactCrustOuter,
                offset = offset,
                materialType = 0,
                isCutFace = false,
                selected = selected,
                dimmed = dimmed,
                showShadowBand = showShadowBand,
                camPos = camPos,
                lightDir = lightDir,
            )
            if (useCutaway) {
                drawEarthMesh(
                    mesh = cutCrustCaps,
                    offset = offset,
                    materialType = 1,
                    isCutFace = true,
                    selected = selected,
                    dimmed = dimmed,
                    showShadowBand = 0f,
                    camPos = camPos,
                    lightDir = lightDir,
                )
                if (explodeAnim > 0.1f) {
                    drawEarthMesh(
                        mesh = cutCrustInner,
                        offset = offset,
                        materialType = 1,
                        isCutFace = false,
                        selected = selected,
                        dimmed = dimmed,
                        showShadowBand = 0f,
                        camPos = camPos,
                        lightDir = lightDir,
                    )
                }
            }
        }

        // 3. Render Seismic Wave Lab 3D phenomena
        if (state.mode == SceneMode.WAVE_LAB) {
            drawSeismicLabOverlays(state)
        }

        // 4. Render atmospheric Fresnel glow rim (depth write off, additive blending)
        if (EarthLayerId.CRUST in state.visibleLayers && explodeAnim < 0.3f) {
            drawAtmosphere(camPos, alphaBoost = if (state.mode == SceneMode.HOME_GLOBE) 0.92f else 0.58f)
        }
    }

    private fun drawStarfield() {
        GLES20.glUseProgram(pointProgram)
        GLES20.glDepthMask(false)

        val mvpLoc = GLES20.glGetUniformLocation(pointProgram, "uMVPMatrix")
        val sizeLoc = GLES20.glGetUniformLocation(pointProgram, "uPointSize")
        val colorLoc = GLES20.glGetUniformLocation(pointProgram, "uColor")
        val posLoc = GLES20.glGetAttribLocation(pointProgram, "aPosition")
        val alphaLoc = GLES20.glGetAttribLocation(pointProgram, "aAlpha")

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, timeSec * 0.6f, 0f, 1f, 0f)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(mvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniform1f(sizeLoc, 3.8f)
        GLES20.glUniform3f(colorLoc, 0.72f, 0.89f, 1.0f)

        starfield.positions.position(0)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, starfield.positions)

        starfield.alphas.position(0)
        GLES20.glEnableVertexAttribArray(alphaLoc)
        GLES20.glVertexAttribPointer(alphaLoc, 1, GLES20.GL_FLOAT, false, 0, starfield.alphas)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starfield.count)

        GLES20.glDisableVertexAttribArray(posLoc)
        GLES20.glDisableVertexAttribArray(alphaLoc)
        GLES20.glDepthMask(true)
    }

    private fun drawEarthMesh(
        mesh: MeshBuffers,
        offset: Vec3,
        materialType: Int,
        isCutFace: Boolean,
        selected: Float,
        dimmed: Float,
        showShadowBand: Float,
        camPos: FloatArray,
        lightDir: FloatArray,
    ) {
        GLES20.glUseProgram(surfaceProgram)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, offset.x, offset.y, offset.z)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(surfaceProgram, "uMVPMatrix"), 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(surfaceProgram, "uModelMatrix"), 1, false, modelMatrix, 0)
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(surfaceProgram, "uCameraPos"), 1, camPos, 0)
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(surfaceProgram, "uLightDir"), 1, lightDir, 0)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(surfaceProgram, "uTime"), timeSec)
        GLES20.glUniform1i(GLES20.glGetUniformLocation(surfaceProgram, "uMaterialType"), materialType)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(surfaceProgram, "uSelected"), selected)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(surfaceProgram, "uIsCutFace"), if (isCutFace) 1f else 0f)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(surfaceProgram, "uDimmed"), dimmed)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(surfaceProgram, "uShowShadowBand"), showShadowBand)

        val posLoc = GLES20.glGetAttribLocation(surfaceProgram, "aPosition")
        val normLoc = GLES20.glGetAttribLocation(surfaceProgram, "aNormal")

        mesh.vertices.position(0)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.vertices)

        mesh.normals?.position(0)
        GLES20.glEnableVertexAttribArray(normLoc)
        GLES20.glVertexAttribPointer(normLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.normals)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)

        GLES20.glDisableVertexAttribArray(posLoc)
        GLES20.glDisableVertexAttribArray(normLoc)
    }

    private fun drawAtmosphere(camPos: FloatArray, alphaBoost: Float) {
        GLES20.glUseProgram(atmoProgram)
        GLES20.glDepthMask(false)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(atmoProgram, "uMVPMatrix"), 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(atmoProgram, "uModelMatrix"), 1, false, modelMatrix, 0)
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(atmoProgram, "uCameraPos"), 1, camPos, 0)
        GLES20.glUniform3f(GLES20.glGetUniformLocation(atmoProgram, "uGlowColor"), 0.15f, 0.79f, 0.91f)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(atmoProgram, "uIntensity"), alphaBoost)

        val posLoc = GLES20.glGetAttribLocation(atmoProgram, "aPosition")
        val normLoc = GLES20.glGetAttribLocation(atmoProgram, "aNormal")

        atmosphereSphere.vertices.position(0)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, atmosphereSphere.vertices)

        atmosphereSphere.normals?.position(0)
        GLES20.glEnableVertexAttribArray(normLoc)
        GLES20.glVertexAttribPointer(normLoc, 3, GLES20.GL_FLOAT, false, 0, atmosphereSphere.normals)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, atmosphereSphere.vertexCount)

        GLES20.glDisableVertexAttribArray(posLoc)
        GLES20.glDisableVertexAttribArray(normLoc)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(true)
    }

    private fun drawSeismicLabOverlays(state: EarthSceneState) {
        val hypoY = SeismicWaveSimulation.hypocenterYNormalized(state.sourceDepthKm)
        val epiY = 1.008f
        val tNorm = state.waveTimeNormalized
        val magScale = 0.75f + (state.illustrativeMagnitude - 4.0f) * 0.12f

        GLES20.glDepthMask(false)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)

        // 1. Vertical fault line connecting Hypocenter -> Epicenter
        val faultLine = EarthGeometry.buildLineBuffer(listOf(Vec3(0.01f, hypoY, 0.01f), Vec3(0.01f, epiY + 0.09f, 0.01f)))
        drawSimpleLines(faultLine, 2, floatArrayOf(1f, 0.78f, 0.35f, 0.9f), GLES20.GL_LINES, 3.5f)

        // 2. Hypocenter (focus) glowing sphere
        val hypoPulse = 0.95f + 0.32f * sin(timeSec * 6.0f)
        drawSimpleSphere(Vec3(0.012f, hypoY, 0.012f), hypoPulse * 0.95f * magScale, floatArrayOf(1.0f, 0.32f, 0.18f, 0.98f))
        drawSimpleSphere(Vec3(0.012f, hypoY, 0.012f), hypoPulse * 1.9f * magScale, floatArrayOf(1.0f, 0.56f, 0.25f, 0.26f))

        // 3. Epicenter pulsing concentric target rings on North Pole surface
        val epiRing1R = 0.06f + ((timeSec * 0.16f) % 0.14f)
        drawSimpleLines(
            EarthGeometry.buildCircleLoop(epiRing1R, epiY + 0.01f, 40),
            40,
            floatArrayOf(1.0f, 0.88f, 0.45f, 0.95f),
            GLES20.GL_LINE_LOOP,
            3.0f,
        )
        drawSimpleSphere(Vec3(0f, epiY + 0.008f, 0f), 0.55f, floatArrayOf(1.0f, 0.95f, 0.65f, 1.0f))

        // 4. P-WAVES: Electric Cyan — longitudinal compression waves that traverse Crust, Mantle, Outer Core & Inner Core!
        if (state.waveType == WaveType.P_WAVE || state.waveType == WaveType.ALL) {
            val pColor = floatArrayOf(0.15f, 0.79f, 0.91f)
            val pFronts = listOf(tNorm, (tNorm - 0.16f).coerceAtLeast(0f), (tNorm - 0.32f).coerceAtLeast(0f))
            pFronts.forEachIndexed { idx, pProgress ->
                if (pProgress > 0.02f) {
                    val radius = SeismicWaveSimulation.pWaveRadius(pProgress)
                    val alpha = (1.0f - idx * 0.26f) * (1.0f - pProgress * 0.32f)
                    // Draw glowing cross-section wavefront arcs on BOTH cut planes (x=0 & z=0)
                    val arcPtsZ = buildWavefrontArcOnPlane(hypoY, radius, planeX = false, clipAtCmb = false)
                    val arcPtsX = buildWavefrontArcOnPlane(hypoY, radius, planeX = true, clipAtCmb = false)
                    if (arcPtsZ.size > 1) {
                        drawSimpleLines(
                            EarthGeometry.buildLineBuffer(arcPtsZ),
                            arcPtsZ.size,
                            floatArrayOf(pColor[0], pColor[1], pColor[2], (alpha * 0.95f).coerceIn(0f, 1f)),
                            GLES20.GL_LINE_STRIP,
                            if (idx == 0) 4.2f * magScale else 2.2f,
                        )
                    }
                    if (arcPtsX.size > 1) {
                        drawSimpleLines(
                            EarthGeometry.buildLineBuffer(arcPtsX),
                            arcPtsX.size,
                            floatArrayOf(pColor[0], pColor[1], pColor[2], (alpha * 0.95f).coerceIn(0f, 1f)),
                            GLES20.GL_LINE_STRIP,
                            if (idx == 0) 4.2f * magScale else 2.2f,
                        )
                    }
                    // Subtle translucent spherical pulse around leading wavefront
                    if (idx == 0) {
                        drawSimpleSphere(
                            center = Vec3(0.01f, hypoY, 0.01f),
                            scale = radius,
                            rgba = floatArrayOf(pColor[0], pColor[1], pColor[2], (0.11f * (1f - pProgress * 0.5f)).coerceIn(0f, 0.14f)),
                            useUnitSphere = true,
                        )
                    }
                }
            }

            // P-wave ray paths penetrating straight through the liquid outer core and inner core!
            drawPRayPaths(hypoY, tNorm, magScale)
        }

        // 5. S-WAVES: Magma Orange — transverse shear waves that STOP at the liquid outer core boundary (r = 0.545)!
        if (state.waveType == WaveType.S_WAVE || state.waveType == WaveType.ALL) {
            val sColor = floatArrayOf(1.0f, 0.47f, 0.25f)
            val sFronts = listOf(tNorm, (tNorm - 0.18f).coerceAtLeast(0f))
            sFronts.forEachIndexed { idx, sProgress ->
                if (sProgress > 0.02f) {
                    val radius = SeismicWaveSimulation.sWaveRadius(sProgress)
                    val alpha = (1.0f - idx * 0.30f) * (1.0f - sProgress * 0.26f)
                    val arcPtsZ = buildWavefrontArcOnPlane(hypoY, radius, planeX = false, clipAtCmb = true)
                    val arcPtsX = buildWavefrontArcOnPlane(hypoY, radius, planeX = true, clipAtCmb = true)
                    if (arcPtsZ.size > 1) {
                        drawSimpleLines(
                            EarthGeometry.buildLineBuffer(arcPtsZ),
                            arcPtsZ.size,
                            floatArrayOf(sColor[0], sColor[1], sColor[2], (alpha * 0.96f).coerceIn(0f, 1f)),
                            GLES20.GL_LINE_STRIP,
                            if (idx == 0) 4.4f * magScale else 2.4f,
                        )
                    }
                    if (arcPtsX.size > 1) {
                        drawSimpleLines(
                            EarthGeometry.buildLineBuffer(arcPtsX),
                            arcPtsX.size,
                            floatArrayOf(sColor[0], sColor[1], sColor[2], (alpha * 0.96f).coerceIn(0f, 1f)),
                            GLES20.GL_LINE_STRIP,
                            if (idx == 0) 4.4f * magScale else 2.4f,
                        )
                    }
                }
            }

            // Transverse oscillating S-wave rays terminating accurately at the CMB!
            drawSRayPaths(hypoY, tNorm, magScale)

            // Draw bright crimson-amber CMB block ring emphasizing S-wave stoppage
            drawCmbStopIndicator(tNorm)
        }

        // 6. SURFACE WAVES: Warning Amber — undulating rings expanding along Earth's outer surface
        if (state.waveType == WaveType.SURFACE_WAVE || state.waveType == WaveType.ALL) {
            val surfColor = floatArrayOf(1.0f, 0.76f, 0.36f)
            val rings = 3
            for (k in 0 until rings) {
                val p = (tNorm - k * 0.14f).coerceIn(0f, 1f)
                if (p > 0.02f) {
                    val theta = (p * 0.92f) * PI.toFloat() // 0 at North Pole -> ~165°
                    val ringPts = ArrayList<Vec3>(73)
                    val segs = 72
                    for (i in 0..segs) {
                        val phi = (i.toFloat() / segs) * (2f * PI.toFloat())
                        val waveUndulation = 0.022f * magScale * sin(phi * 10f + timeSec * 7.0f)
                        val r = 1.022f + waveUndulation * (1f - p * 0.45f)
                        val sinT = sin(theta)
                        val cosT = cos(theta)
                        ringPts.add(Vec3(sinT * cos(phi) * r, cosT * r, sinT * sin(phi) * r))
                    }
                    val fade = (1f - k * 0.25f) * (1f - p * 0.38f)
                    drawSimpleLines(
                        EarthGeometry.buildLineBuffer(ringPts),
                        ringPts.size,
                        floatArrayOf(surfColor[0], surfColor[1], surfColor[2], fade.coerceIn(0f, 1f)),
                        GLES20.GL_LINE_STRIP,
                        if (k == 0) 4.6f * magScale else 2.6f,
                    )
                }
            }
        }

        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(true)
    }

    /**
     * Builds wavefront intersection arc along one of the exposed cutaway planes.
     * When [clipAtCmb] is true, points inside the liquid outer core (r < 0.545) are omitted —
     * visually proving that S-waves cannot enter the liquid outer core!
     */
    private fun buildWavefrontArcOnPlane(
        hypoY: Float,
        radius: Float,
        planeX: Boolean,
        clipAtCmb: Boolean,
    ): List<Vec3> {
        val pts = ArrayList<Vec3>(56)
        val steps = 54
        val cmbRadius = EarthLayerId.OUTER_CORE.outerRadiusNorm
        var started = false
        for (i in 0..steps) {
            val angle = -PI.toFloat() * 0.5f + (i.toFloat() / steps) * PI.toFloat()
            val horiz = cos(angle) * radius
            val y = hypoY + sin(angle) * radius
            val rFromCenter = sqrt(horiz * horiz + y * y)
            // Keep strictly on visible half of the cutaway plane inside Earth
            if (horiz >= 0f && rFromCenter <= 1.005f) {
                if (clipAtCmb && rFromCenter < cmbRadius + 0.012f) {
                    if (started) break
                } else {
                    started = true
                    if (planeX) {
                        pts.add(Vec3(0.016f, y, horiz))
                    } else {
                        pts.add(Vec3(horiz, y, 0.016f))
                    }
                }
            }
        }
        return pts
    }

    /**
     * Draws P-wave ray paths penetrating the Mantle, Liquid Outer Core, and Solid Inner Core.
     */
    private fun drawPRayPaths(hypoY: Float, tNorm: Float, magScale: Float) {
        val angles = listOf(12f, 26f, 44f, 68f) // degrees from straight down (-Y)
        val maxLen = SeismicWaveSimulation.pWaveRadius(tNorm).coerceAtLeast(0.05f)
        for (deg in angles) {
            val rad = Math.toRadians(deg.toDouble()).toFloat()
            val dirH = sin(rad)
            val dirY = -cos(rad)
            val pts = ArrayList<Vec3>(28)
            val steps = 26
            for (s in 0..steps) {
                val frac = s.toFloat() / steps
                val dist = frac * maxLen
                // Subtle illustrative compressional longitudinal pulse shift along ray
                val pulse = 0.012f * magScale * sin(dist * 24f - timeSec * 12f)
                val h = dirH * (dist + pulse)
                val y = hypoY + dirY * (dist + pulse)
                val r = sqrt(h * h + y * y)
                if (r > 1.005f) break
                pts.add(Vec3(h * 0.99f, y, 0.018f))
            }
            if (pts.size > 1) {
                drawSimpleLines(
                    EarthGeometry.buildLineBuffer(pts),
                    pts.size,
                    floatArrayOf(0.54f, 0.92f, 0.98f, 0.85f),
                    GLES20.GL_LINE_STRIP,
                    2.6f,
                )
            }
        }
    }

    /**
     * Draws transverse wavy S-wave ray paths that STOP abruptly at the liquid outer core boundary (r = 0.545).
     */
    private fun drawSRayPaths(hypoY: Float, tNorm: Float, magScale: Float) {
        val cmbR = EarthLayerId.OUTER_CORE.outerRadiusNorm
        val angles = listOf(8f, 22f, 38f, 56f, 76f)
        val maxLen = SeismicWaveSimulation.sWaveRadius(tNorm).coerceAtLeast(0.05f)
        for (deg in angles) {
            val rad = Math.toRadians(deg.toDouble()).toFloat()
            val dirH = sin(rad)
            val dirY = -cos(rad)
            // Perpendicular vector for transverse shear oscillation!
            val perpH = -dirY
            val perpY = dirH
            val pts = ArrayList<Vec3>(36)
            val steps = 34
            for (s in 0..steps) {
                val dist = (s.toFloat() / steps) * maxLen
                val baseH = dirH * dist
                val baseY = hypoY + dirY * dist
                val r = sqrt(baseH * baseH + baseY * baseY)
                if (r > 1.005f || r <= cmbR + 0.01f) break
                val wobble = 0.022f * magScale * sin(dist * 34f - timeSec * 10f)
                pts.add(Vec3(baseH + perpH * wobble, baseY + perpY * wobble, 0.020f))
            }
            if (pts.size > 1) {
                drawSimpleLines(
                    EarthGeometry.buildLineBuffer(pts),
                    pts.size,
                    floatArrayOf(1.0f, 0.52f, 0.24f, 0.92f),
                    GLES20.GL_LINE_STRIP,
                    2.8f,
                )
                // If ray reached the CMB, draw a tiny red-amber reflection/stop marker right at the boundary!
                val last = pts.last()
                val lastR = sqrt(last.x * last.x + last.y * last.y)
                if (lastR <= cmbR + 0.06f && lastR >= cmbR - 0.02f) {
                    drawSimpleSphere(last, 0.48f, floatArrayOf(1.0f, 0.28f, 0.28f, 0.95f))
                }
            }
        }
    }

    private fun drawCmbStopIndicator(tNorm: Float) {
        if (tNorm < 0.22f) return
        val cmbR = EarthLayerId.OUTER_CORE.outerRadiusNorm + 0.008f
        val pulse = 0.55f + 0.45f * sin(timeSec * 5f)
        val pts = ArrayList<Vec3>(42)
        for (i in 0..40) {
            val theta = (i.toFloat() / 40f) * PI.toFloat()
            pts.add(Vec3(sin(theta) * cmbR, cos(theta) * cmbR, 0.022f))
        }
        drawSimpleLines(
            EarthGeometry.buildLineBuffer(pts),
            pts.size,
            floatArrayOf(1.0f, 0.34f, 0.26f, 0.65f * pulse),
            GLES20.GL_LINE_STRIP,
            3.2f,
        )
    }

    private fun drawSimpleSphere(
        center: Vec3,
        scale: Float,
        rgba: FloatArray,
        useUnitSphere: Boolean = false,
    ) {
        GLES20.glUseProgram(simpleProgram)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, center.x, center.y, center.z)
        Matrix.scaleM(modelMatrix, 0, scale, scale, scale)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(simpleProgram, "uMVPMatrix"), 1, false, mvpMatrix, 0)
        GLES20.glUniform4fv(GLES20.glGetUniformLocation(simpleProgram, "uColor"), 1, rgba, 0)

        val posLoc = GLES20.glGetAttribLocation(simpleProgram, "aPosition")
        val mesh = if (useUnitSphere) waveShellSphere else markerSphere
        mesh.vertices.position(0)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.vertices)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
        GLES20.glDisableVertexAttribArray(posLoc)
    }

    private fun drawSimpleLines(buffer: FloatBuffer, count: Int, rgba: FloatArray, mode: Int, lineWidth: Float) {
        GLES20.glUseProgram(simpleProgram)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)

        GLES20.glLineWidth(lineWidth)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(simpleProgram, "uMVPMatrix"), 1, false, mvpMatrix, 0)
        GLES20.glUniform4fv(GLES20.glGetUniformLocation(simpleProgram, "uColor"), 1, rgba, 0)

        val posLoc = GLES20.glGetAttribLocation(simpleProgram, "aPosition")
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, buffer)
        GLES20.glDrawArrays(mode, 0, count)
        GLES20.glDisableVertexAttribArray(posLoc)
    }
}
