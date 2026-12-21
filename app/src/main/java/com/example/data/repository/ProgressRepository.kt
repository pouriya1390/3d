package com.example.data.repository

import com.example.data.local.CompletedMissionEntity
import com.example.data.local.ExploredLayerEntity
import com.example.data.local.ProgressDao
import com.example.data.local.UserProgressEntity
import com.example.data.model.EarthLayerId
import com.example.data.model.MissionId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class LearningProgressState(
    val totalScore: Int = 0,
    val correctAnswers: Int = 0,
    val completedChallenges: Int = 0,
    val exploredLayers: Set<EarthLayerId> = emptySet(),
    val completedMissions: Set<MissionId> = emptySet(),
    val pWaveObserved: Boolean = false,
    val sWaveObserved: Boolean = false,
    val surfaceWaveObserved: Boolean = false,
    val depthAdjusted: Boolean = false,
    val inspectedPhases: Set<String> = emptySet(),
    val arrivalQuizSolved: Boolean = false,
    val reducedMotion: Boolean = false,
    val autoRotateHome: Boolean = true,
    val persianDigits: Boolean = true,
) {
    val earnedBadgeIds: Set<String>
        get() = buildSet {
            if (exploredLayers.isNotEmpty() || completedMissions.isNotEmpty()) {
                add("beginner_geologist")
            }
            if (exploredLayers.size >= EarthLayerId.entries.size) {
                add("layer_explorer")
            }
            if (MissionId.TRACK_P_WAVE in completedMissions) {
                add("p_wave_hunter")
            }
            if (arrivalQuizSolved || MissionId.READ_SEISMOGRAPH in completedMissions) {
                add("seismograph_analyst")
            }
            if (completedMissions.size >= MissionId.entries.size) {
                add("earth_researcher")
            }
        }

    val overallCompletionFraction: Float
        get() {
            val totalSteps = EarthLayerId.entries.size + MissionId.entries.size
            val done = exploredLayers.size + completedMissions.size
            return (done.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
        }
}

class ProgressRepository(private val dao: ProgressDao) {

    val progressState: Flow<LearningProgressState> = combine(
        dao.observeUserProgress().map { it ?: UserProgressEntity() },
        dao.observeExploredLayers(),
        dao.observeCompletedMissions(),
    ) { progress, layers, missions ->
        LearningProgressState(
            totalScore = progress.totalScore,
            correctAnswers = progress.correctAnswers,
            completedChallenges = progress.completedChallenges,
            exploredLayers = layers.mapNotNull { EarthLayerId.fromId(it.layerId) }.toSet(),
            completedMissions = missions.mapNotNull { entity ->
                MissionId.entries.firstOrNull { it.id == entity.missionId }
            }.toSet(),
            pWaveObserved = progress.pWaveObserved,
            sWaveObserved = progress.sWaveObserved,
            surfaceWaveObserved = progress.surfaceWaveObserved,
            depthAdjusted = progress.depthAdjusted,
            inspectedPhases = progress.inspectedPhasesCsv
                .split(',')
                .filter { it.isNotBlank() }
                .toSet(),
            arrivalQuizSolved = progress.arrivalQuizSolved,
            reducedMotion = progress.reducedMotion,
            autoRotateHome = progress.autoRotateHome,
            persianDigits = progress.persianDigits,
        )
    }

    private suspend fun currentEntity(): UserProgressEntity =
        dao.getUserProgressOnce() ?: UserProgressEntity()

    suspend fun markLayerExplored(layerId: EarthLayerId): Boolean {
        val current = currentEntity()
        dao.insertExploredLayer(ExploredLayerEntity(layerId = layerId.id))
        // Award small score only if newly inserted (safe approximation via checking isn't atomic without transaction, but keeps simple & clean)
        dao.upsertUserProgress(current)
        return true
    }

    suspend fun addScore(points: Int, correctAnswer: Boolean = false, challengeCompleted: Boolean = false) {
        val current = currentEntity()
        dao.upsertUserProgress(
            current.copy(
                totalScore = current.totalScore + points,
                correctAnswers = current.correctAnswers + if (correctAnswer) 1 else 0,
                completedChallenges = current.completedChallenges + if (challengeCompleted) 1 else 0,
            ),
        )
    }

    suspend fun completeMission(missionId: MissionId) {
        dao.insertCompletedMission(
            CompletedMissionEntity(
                missionId = missionId.id,
                earnedPoints = missionId.rewardPoints,
            ),
        )
    }

    suspend fun markWaveObserved(p: Boolean = false, s: Boolean = false, surface: Boolean = false) {
        val current = currentEntity()
        val updated = current.copy(
            pWaveObserved = current.pWaveObserved || p,
            sWaveObserved = current.sWaveObserved || s,
            surfaceWaveObserved = current.surfaceWaveObserved || surface,
        )
        if (updated != current) {
            dao.upsertUserProgress(updated)
        }
    }

    suspend fun markDepthAdjusted() {
        val current = currentEntity()
        if (!current.depthAdjusted) {
            dao.upsertUserProgress(current.copy(depthAdjusted = true))
        }
    }

    suspend fun markPhaseInspected(phaseId: String) {
        val current = currentEntity()
        val phases = current.inspectedPhasesCsv.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (phases.add(phaseId)) {
            dao.upsertUserProgress(current.copy(inspectedPhasesCsv = phases.joinToString(",")))
        }
    }

    suspend fun markArrivalQuizSolved() {
        val current = currentEntity()
        if (!current.arrivalQuizSolved) {
            dao.upsertUserProgress(
                current.copy(
                    arrivalQuizSolved = true,
                    totalScore = current.totalScore + 60,
                    correctAnswers = current.correctAnswers + 1,
                    completedChallenges = current.completedChallenges + 1,
                ),
            )
        }
    }

    suspend fun updateSettings(
        reducedMotion: Boolean? = null,
        autoRotateHome: Boolean? = null,
        persianDigits: Boolean? = null,
    ) {
        val current = currentEntity()
        dao.upsertUserProgress(
            current.copy(
                reducedMotion = reducedMotion ?: current.reducedMotion,
                autoRotateHome = autoRotateHome ?: current.autoRotateHome,
                persianDigits = persianDigits ?: current.persianDigits,
            ),
        )
    }

    suspend fun resetAllProgress() {
        val current = currentEntity()
        dao.clearExploredLayers()
        dao.clearCompletedMissions()
        dao.clearUserProgress()
        dao.upsertUserProgress(
            UserProgressEntity(
                reducedMotion = current.reducedMotion,
                autoRotateHome = current.autoRotateHome,
                persianDigits = current.persianDigits,
            ),
        )
    }
}
