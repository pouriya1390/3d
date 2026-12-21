package com.example.engine

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class MeshBuffers(
    val vertices: FloatBuffer,
    val normals: FloatBuffer?,
    val vertexCount: Int,
)

class PointBuffers(
    val positions: FloatBuffer,
    val alphas: FloatBuffer,
    val count: Int,
)

/**
 * Procedural 3D geometry generator for SEISMO 3D.
 * Produces optimized triangle lists for intact spheres, 1/4 cutaway shells (pole-to-pole wedge removed),
 * flat annular cutaway cross-section cap faces, wave arcs, and celestial starfield.
 */
object EarthGeometry {

    private fun toFloatBuffer(data: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(data)
                position(0)
            }

    /**
     * Generates a sphere or partial-longitude sphere shell with outward normals.
     * When [cutaway] is true, removes the front-right quarter wedge (phi in [0, PI/2], i.e. x>0 && z>0).
     */
    fun buildSphere(
        radius: Float,
        latSteps: Int = 34,
        lonSteps: Int = 48,
        cutaway: Boolean = false,
        inwardNormals: Boolean = false,
    ): MeshBuffers {
        val phiStart = if (cutaway) (PI * 0.5).toFloat() else 0f
        val phiEnd = (PI * 2.0).toFloat()
        val phiRange = phiEnd - phiStart

        val verts = ArrayList<Float>(latSteps * lonSteps * 18)
        val norms = ArrayList<Float>(latSteps * lonSteps * 18)

        fun point(theta: Float, phi: Float): Triple<Float, Float, Float> {
            val sinT = sin(theta)
            val x = sinT * cos(phi)
            val y = cos(theta)
            val z = sinT * sin(phi)
            return Triple(x, y, z)
        }

        fun pushVertex(nx: Float, ny: Float, nz: Float) {
            verts.add(nx * radius)
            verts.add(ny * radius)
            verts.add(nz * radius)
            val sign = if (inwardNormals) -1f else 1f
            norms.add(nx * sign)
            norms.add(ny * sign)
            norms.add(nz * sign)
        }

        for (i in 0 until latSteps) {
            val t0 = (i.toFloat() / latSteps) * PI.toFloat()
            val t1 = ((i + 1).toFloat() / latSteps) * PI.toFloat()
            for (j in 0 until lonSteps) {
                val p0 = phiStart + (j.toFloat() / lonSteps) * phiRange
                val p1 = phiStart + ((j + 1).toFloat() / lonSteps) * phiRange

                val a = point(t0, p0)
                val b = point(t1, p0)
                val c = point(t1, p1)
                val d = point(t0, p1)

                if (!inwardNormals) {
                    pushVertex(a.first, a.second, a.third)
                    pushVertex(b.first, b.second, b.third)
                    pushVertex(c.first, c.second, c.third)

                    pushVertex(a.first, a.second, a.third)
                    pushVertex(c.first, c.second, c.third)
                    pushVertex(d.first, d.second, d.third)
                } else {
                    pushVertex(a.first, a.second, a.third)
                    pushVertex(c.first, c.second, c.third)
                    pushVertex(b.first, b.second, b.third)

                    pushVertex(a.first, a.second, a.third)
                    pushVertex(d.first, d.second, d.third)
                    pushVertex(c.first, c.second, c.third)
                }
            }
        }

        return MeshBuffers(
            vertices = toFloatBuffer(verts.toFloatArray()),
            normals = toFloatBuffer(norms.toFloatArray()),
            vertexCount = verts.size / 3,
        )
    }

    /**
     * Generates the two flat semicircular cross-section planes exposed by the 1/4 wedge cutaway:
     * - Plane A: phi = 0 (x >= 0, z = 0, normal pointing toward +Z)
     * - Plane B: phi = PI/2 (x = 0, z >= 0, normal pointing toward +X)
     */
    fun buildCutawayCaps(
        innerRadius: Float,
        outerRadius: Float,
        thetaSteps: Int = 40,
    ): MeshBuffers {
        val verts = ArrayList<Float>(thetaSteps * 36)
        val norms = ArrayList<Float>(thetaSteps * 36)

        fun pushTri(
            x1: Float, y1: Float, z1: Float,
            x2: Float, y2: Float, z2: Float,
            x3: Float, y3: Float, z3: Float,
            nx: Float, ny: Float, nz: Float,
        ) {
            verts.add(x1); verts.add(y1); verts.add(z1)
            verts.add(x2); verts.add(y2); verts.add(z2)
            verts.add(x3); verts.add(y3); verts.add(z3)
            repeat(3) {
                norms.add(nx); norms.add(ny); norms.add(nz)
            }
        }

        for (i in 0 until thetaSteps) {
            val t0 = (i.toFloat() / thetaSteps) * PI.toFloat()
            val t1 = ((i + 1).toFloat() / thetaSteps) * PI.toFloat()
            val s0 = sin(t0); val c0 = cos(t0)
            val s1 = sin(t1); val c1 = cos(t1)

            // Plane A (z = 0, x >= 0, normal = (0, 0, +1))
            val ax0i = s0 * innerRadius; val ay0i = c0 * innerRadius
            val ax0o = s0 * outerRadius; val ay0o = c0 * outerRadius
            val ax1i = s1 * innerRadius; val ay1i = c1 * innerRadius
            val ax1o = s1 * outerRadius; val ay1o = c1 * outerRadius

            pushTri(ax0i, ay0i, 0f, ax0o, ay0o, 0f, ax1o, ay1o, 0f, 0f, 0f, 1f)
            pushTri(ax0i, ay0i, 0f, ax1o, ay1o, 0f, ax1i, ay1i, 0f, 0f, 0f, 1f)

            // Plane B (x = 0, z >= 0, normal = (+1, 0, 0))
            val bz0i = s0 * innerRadius; val by0i = c0 * innerRadius
            val bz0o = s0 * outerRadius; val by0o = c0 * outerRadius
            val bz1i = s1 * innerRadius; val by1i = c1 * innerRadius
            val bz1o = s1 * outerRadius; val by1o = c1 * outerRadius

            pushTri(0f, by0i, bz0i, 0f, by1o, bz1o, 0f, by0o, bz0o, 1f, 0f, 0f)
            pushTri(0f, by0i, bz0i, 0f, by1i, bz1i, 0f, by1o, bz1o, 1f, 0f, 0f)
        }

        return MeshBuffers(
            vertices = toFloatBuffer(verts.toFloatArray()),
            normals = toFloatBuffer(norms.toFloatArray()),
            vertexCount = verts.size / 3,
        )
    }

    /**
     * Generates a starfield distributed uniformly on a large sphere.
     */
    fun buildStarfield(count: Int = 420, radius: Float = 16f): PointBuffers {
        val rng = Random(42)
        val pos = FloatArray(count * 3)
        val alpha = FloatArray(count)
        for (i in 0 until count) {
            val u = rng.nextFloat() * 2f - 1f
            val phi = rng.nextFloat() * (2f * PI.toFloat())
            val s = kotlin.math.sqrt((1f - u * u).coerceAtLeast(0f))
            pos[i * 3] = s * cos(phi) * radius
            pos[i * 3 + 1] = u * radius
            pos[i * 3 + 2] = s * sin(phi) * radius
            alpha[i] = 0.25f + rng.nextFloat() * 0.72f
        }
        return PointBuffers(toFloatBuffer(pos), toFloatBuffer(alpha), count)
    }

    /**
     * Generates a 3D circular ring in the XZ plane at given [y] and [radius].
     * Used for surface wave rings and epicenter markers.
     */
    fun buildCircleLoop(radius: Float, y: Float, segments: Int = 64): FloatBuffer {
        val pts = FloatArray(segments * 3)
        for (i in 0 until segments) {
            val a = (i.toFloat() / segments) * (2f * PI.toFloat())
            pts[i * 3] = cos(a) * radius
            pts[i * 3 + 1] = y
            pts[i * 3 + 2] = sin(a) * radius
        }
        return toFloatBuffer(pts)
    }

    /**
     * Builds a vertical line strip from (0, yStart, 0) to (0, yEnd, 0) for fault depth indicator.
     */
    fun buildLineBuffer(points: List<Vec3>): FloatBuffer {
        val arr = FloatArray(points.size * 3)
        points.forEachIndexed { idx, p ->
            arr[idx * 3] = p.x
            arr[idx * 3 + 1] = p.y
            arr[idx * 3 + 2] = p.z
        }
        return toFloatBuffer(arr)
    }
}
