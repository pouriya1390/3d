package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val totalScore: Int = 0,
    val correctAnswers: Int = 0,
    val completedChallenges: Int = 0,
    val pWaveObserved: Boolean = false,
    val sWaveObserved: Boolean = false,
    val surfaceWaveObserved: Boolean = false,
    val depthAdjusted: Boolean = false,
    val inspectedPhasesCsv: String = "",
    val arrivalQuizSolved: Boolean = false,
    val reducedMotion: Boolean = false,
    val autoRotateHome: Boolean = true,
    val persianDigits: Boolean = true,
)

@Entity(tableName = "explored_layers")
data class ExploredLayerEntity(
    @PrimaryKey val layerId: String,
    val exploredAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "completed_missions")
data class CompletedMissionEntity(
    @PrimaryKey val missionId: String,
    val completedAt: Long = System.currentTimeMillis(),
    val earnedPoints: Int = 0,
)
