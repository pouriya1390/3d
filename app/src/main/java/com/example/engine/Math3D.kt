package com.example.engine

import android.opengl.Matrix
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(other: Vec3) = x * other.x + y * other.y + z * other.z
    fun length() = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-6f) Vec3(x / len, y / len, z / len) else Vec3(0f, 1f, 0f)
    }
}

object Math3D {
    /**
     * Unprojects screen coordinates (touchX, touchY) into a world-space ray (origin, direction).
     */
    fun screenPointToRay(
        touchX: Float,
        touchY: Float,
        viewportWidth: Int,
        viewportHeight: Int,
        viewProjMatrix: FloatArray,
    ): Pair<Vec3, Vec3>? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        val invVP = FloatArray(16)
        if (!Matrix.invertM(invVP, 0, viewProjMatrix, 0)) return null

        val nx = (2f * touchX / viewportWidth) - 1f
        val ny = 1f - (2f * touchY / viewportHeight)

        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)
        Matrix.multiplyMV(nearWorld, 0, invVP, 0, floatArrayOf(nx, ny, -1f, 1f), 0)
        Matrix.multiplyMV(farWorld, 0, invVP, 0, floatArrayOf(nx, ny, 1f, 1f), 0)

        if (kotlin.math.abs(nearWorld[3]) < 1e-6f || kotlin.math.abs(farWorld[3]) < 1e-6f) return null

        val origin = Vec3(
            nearWorld[0] / nearWorld[3],
            nearWorld[1] / nearWorld[3],
            nearWorld[2] / nearWorld[3],
        )
        val far = Vec3(
            farWorld[0] / farWorld[3],
            farWorld[1] / farWorld[3],
            farWorld[2] / farWorld[3],
        )
        return origin to (far - origin).normalized()
    }

    /**
     * Intersects a ray with a sphere centered at [center] with [radius].
     * Returns the nearest positive hit distance t, or null if no hit.
     */
    fun intersectRaySphere(origin: Vec3, dir: Vec3, center: Vec3, radius: Float): Float? {
        val oc = origin - center
        val b = oc.dot(dir)
        val c = oc.dot(oc) - radius * radius
        val disc = b * b - c
        if (disc < 0f) return null
        val sqrtDisc = sqrt(disc)
        val t1 = -b - sqrtDisc
        if (t1 > 0f) return t1
        val t2 = -b + sqrtDisc
        return if (t2 > 0f) t2 else null
    }
}
