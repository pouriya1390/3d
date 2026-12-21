package com.example.simulation

import com.example.data.model.SeismicScenario
import kotlin.math.exp
import kotlin.math.sin

data class SeismogramSample(
    val timeSec: Float,
    val amplitude: Float, // normalized -1f..1f
)

/**
 * Deterministic local seismogram waveform generator.
 * Produces repeatable multi-phase waveforms with microseismic noise, P arrival, S arrival,
 * and long-period high-amplitude Surface waves (Love / Rayleigh).
 */
object SeismographGenerator {

    fun generateTrace(
        scenario: SeismicScenario,
        sampleCount: Int = 360,
    ): List<SeismogramSample> {
        val out = ArrayList<SeismogramSample>(sampleCount)
        val dt = scenario.durationSec / (sampleCount - 1).coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i * dt
            // Subtle deterministic microseismic background tremor
            val noise = 0.032f * sin(t * 2.7f + 0.4f) +
                0.022f * sin(t * 5.9f + 1.3f) +
                0.015f * sin(t * 11.2f + 2.1f)

            // P-wave packet: higher frequency, smaller amplitude, quick arrival
            val pContribution = if (t >= scenario.pArrivalSec) {
                val tau = t - scenario.pArrivalSec
                val env = (1f - exp(-tau * 1.8f)) * exp(-tau * 0.14f)
                scenario.pAmp * env * (sin(tau * 6.8f) * 0.72f + sin(tau * 10.5f + 0.8f) * 0.28f)
            } else 0f

            // S-wave packet: medium frequency, larger shear amplitude
            val sContribution = if (t >= scenario.sArrivalSec) {
                val tau = t - scenario.sArrivalSec
                val env = (1f - exp(-tau * 1.2f)) * exp(-tau * 0.11f)
                scenario.sAmp * env * (sin(tau * 4.1f + 0.5f) * 0.78f + sin(tau * 7.2f + 1.9f) * 0.22f)
            } else 0f

            // Surface wave train: lower frequency, strongest ground motion, longer coda
            val surfContribution = if (t >= scenario.surfaceArrivalSec) {
                val tau = t - scenario.surfaceArrivalSec
                val env = (1f - exp(-tau * 0.65f)) * exp(-tau * 0.055f)
                scenario.surfaceAmp * env * (sin(tau * 2.15f + 0.2f) * 0.82f + sin(tau * 3.4f + 1.1f) * 0.18f)
            } else 0f

            val amp = (noise + pContribution + sContribution + surfContribution).coerceIn(-0.98f, 0.98f)
            out.add(SeismogramSample(timeSec = t, amplitude = amp))
        }
        return out
    }

    fun spDelaySeconds(scenario: SeismicScenario): Float =
        (scenario.sArrivalSec - scenario.pArrivalSec).coerceAtLeast(0f)
}
