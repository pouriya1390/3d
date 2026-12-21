package com.example.simulation

import com.example.data.model.EarthLayerId
import kotlin.math.sqrt

/**
 * Simplified conceptual seismic wave physics model for educational visualization.
 * NOTE: All speeds and radii are illustrative model parameters — NOT real-world predictions.
 */
object SeismicWaveSimulation {

    // Illustrative average model speeds (km/s) shown transparently to learners
    const val ILLUSTRATIVE_P_SPEED_KMS = 8.2f
    const val ILLUSTRATIVE_S_SPEED_KMS = 4.6f
    const val ILLUSTRATIVE_SURFACE_SPEED_KMS = 3.2f

    // Normalized Earth radius = 1.0 (~6371 km)
    const val EARTH_RADIUS_KM = 6371f
    const val CMB_RADIUS_NORM = 0.545f // ~2900 km depth

    /**
     * Converts earthquake hypocenter depth (5..600 km) into a visually legible Y coordinate
     * along the vertical North-South axis (top of cutaway = 1.0).
     * Exaggerates shallow depths gently so students can clearly distinguish hypocenter vs epicenter.
     */
    fun hypocenterYNormalized(depthKm: Float): Float {
        val clamped = depthKm.coerceIn(5f, 600f)
        val visualOffset = 0.055f + (clamped / 600f) * 0.24f
        return (1.0f - visualOffset).coerceIn(0.68f, 0.945f)
    }

    /**
     * Returns normalized radius of the leading P-wavefront (can travel across the entire Earth diameter ~2.0).
     */
    fun pWaveRadius(timeNormalized: Float): Float {
        val t = timeNormalized.coerceIn(0f, 1f)
        return t * 1.98f
    }

    /**
     * Returns normalized radius of the leading S-wavefront (~56% slower than P-waves).
     * The renderer clips S-wave geometry at the liquid outer core boundary (r <= 0.545).
     */
    fun sWaveRadius(timeNormalized: Float): Float {
        val t = timeNormalized.coerceIn(0f, 1f)
        return t * 1.18f
    }

    /**
     * Checks whether a given point inside Earth lies inside the liquid outer core
     * where shear (S) waves cannot propagate.
     */
    fun isBlockedForSWave(radialNorm: Float): Boolean =
        radialNorm < EarthLayerId.OUTER_CORE.outerRadiusNorm

    /**
     * Computes whether the S-wave wavefront has reached the Core–Mantle Boundary (CMB)
     * straight below the hypocenter.
     */
    fun hasSWaveReachedOuterCore(depthKm: Float, timeNormalized: Float): Boolean {
        val hypoY = hypocenterYNormalized(depthKm)
        val distToCmb = (hypoY - CMB_RADIUS_NORM).coerceAtLeast(0f)
        return sWaveRadius(timeNormalized) >= distToCmb
    }

    /**
     * Computes whether the P-wave wavefront has entered the solid inner core.
     */
    fun hasPWaveReachedInnerCore(depthKm: Float, timeNormalized: Float): Boolean {
        val hypoY = hypocenterYNormalized(depthKm)
        val distToInnerCore = (hypoY - EarthLayerId.INNER_CORE.outerRadiusNorm).coerceAtLeast(0f)
        return pWaveRadius(timeNormalized) >= distToInnerCore
    }

    /**
     * Illustrative shadow-zone angular range in degrees from epicenter.
     */
    fun sWaveShadowZoneLabel(): String = "۱۰۳° تا ۱۸۰°"
    fun pWaveShadowZoneLabel(): String = "۱۰۳° تا ۱۴۲°"

    /**
     * Distance from epicenter (0, 1) to a point (horiz, y) inside the cutaway plane.
     */
    fun distanceFromHypocenter(depthKm: Float, horiz: Float, y: Float): Float {
        val hypoY = hypocenterYNormalized(depthKm)
        val dy = y - hypoY
        return sqrt(horiz * horiz + dy * dy)
    }
}
