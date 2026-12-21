package com.example.engine

import com.example.data.model.EarthLayerId
import com.example.data.model.WaveType

enum class SceneMode {
    HOME_GLOBE,
    EARTH_EXPLORER,
    WAVE_LAB,
}

data class EarthSceneState(
    val mode: SceneMode = SceneMode.HOME_GLOBE,
    val cutawayEnabled: Boolean = false,
    val explodeEnabled: Boolean = false,
    val selectedLayer: EarthLayerId? = null,
    val visibleLayers: Set<EarthLayerId> = EarthLayerId.entries.toSet(),
    val autoRotate: Boolean = true,
    val reducedMotion: Boolean = false,
    // Wave Lab parameters
    val waveType: WaveType = WaveType.P_WAVE,
    val wavePlaying: Boolean = false,
    val waveTimeNormalized: Float = 0.0f, // 0f..1f
    val sourceDepthKm: Float = 35f,       // 5f..600f
    val illustrativeMagnitude: Float = 6.0f, // 4.0f..8.0f
    val waveSpeed: Float = 1.0f,
    // Triggered by incrementing counter
    val cameraResetToken: Int = 0,
)
