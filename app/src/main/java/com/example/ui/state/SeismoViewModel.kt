package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ScientificContent
import com.example.data.model.EarthLayerId
import com.example.data.model.MissionId
import com.example.data.model.QuizOption
import com.example.data.model.SeismicScenario
import com.example.data.model.SeismographPhase
import com.example.data.model.WaveType
import com.example.data.repository.LearningProgressState
import com.example.data.repository.ProgressRepository
import com.example.engine.EarthSceneState
import com.example.engine.SceneMode
import com.example.simulation.SeismogramSample
import com.example.simulation.SeismographGenerator
import com.example.ui.navigation.SeismoDestination
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MissionFeedback(
    val missionId: MissionId,
    val message: String,
    val isSuccess: Boolean,
)

data class SeismoUiState(
    val currentDestination: SeismoDestination = SeismoDestination.HOME,
    val backStack: List<SeismoDestination> = listOf(SeismoDestination.HOME),
    // 3D Earth Explorer controls
    val cutawayEnabled: Boolean = true,
    val explodeEnabled: Boolean = false,
    val selectedLayer: EarthLayerId? = EarthLayerId.OUTER_CORE,
    val visibleLayers: Set<EarthLayerId> = EarthLayerId.entries.toSet(),
    val cameraResetToken: Int = 0,
    // Wave Lab controls
    val waveType: WaveType = WaveType.P_WAVE,
    val wavePlaying: Boolean = true,
    val waveTimeNormalized: Float = 0.08f,
    val sourceDepthKm: Float = 45f,
    val illustrativeMagnitude: Float = 6.2f,
    val waveSpeed: Float = 1.0f,
    // Seismograph Lab state
    val selectedScenario: SeismicScenario = ScientificContent.seismographScenarios.first(),
    val seismogramSamples: List<SeismogramSample> = SeismographGenerator.generateTrace(
        ScientificContent.seismographScenarios.first(),
    ),
    val seismoPlaying: Boolean = true,
    val seismoPlayheadFraction: Float = 0.32f,
    val seismoSpeed: Float = 1.0f,
    val inspectedPhase: SeismographPhase? = null,
    val selectedQuizOptionId: String? = null,
    val quizFeedback: String? = null,
    val quizCorrect: Boolean? = null,
    // Mission verification UI
    val missionFeedback: MissionFeedback? = null,
    // Knowledge Center expanded topic
    val expandedTopicId: String? = "internal_structure",
    // Toast-like inline scientific banner
    val snackMessage: String? = null,
)

class SeismoViewModel(
    private val repository: ProgressRepository,
) : ViewModel() {

    val progress: StateFlow<LearningProgressState> = repository.progressState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LearningProgressState(),
        )

    private val _uiState = MutableStateFlow(SeismoUiState())
    val uiState: StateFlow<SeismoUiState> = _uiState.asStateFlow()

    private var waveTickerJob: Job? = null
    private var seismoTickerJob: Job? = null
    private var missionCompletionGuard = mutableSetOf<MissionId>()
    private var awardedLayerGuard = mutableSetOf<EarthLayerId>()

    init {
        startWaveTicker()
        startSeismoTicker()
        // Seed initial explored layers guard once progress arrives
        viewModelScope.launch {
            repository.progressState.collect { st ->
                awardedLayerGuard.addAll(st.exploredLayers)
                missionCompletionGuard.addAll(st.completedMissions)
                if (st.exploredLayers.size >= EarthLayerId.entries.size && MissionId.JOURNEY_TO_CENTER !in st.completedMissions) {
                    finalizeMission(MissionId.JOURNEY_TO_CENTER)
                }
                if (st.inspectedPhases.size >= 2 && st.arrivalQuizSolved && MissionId.READ_SEISMOGRAPH !in st.completedMissions) {
                    finalizeMission(MissionId.READ_SEISMOGRAPH)
                }
            }
        }
    }

    private fun startWaveTicker() {
        waveTickerJob?.cancel()
        waveTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(33L)
                val st = _uiState.value
                val reduced = progress.value.reducedMotion
                if (st.currentDestination == SeismoDestination.WAVE_LAB && st.wavePlaying) {
                    val speedFactor = if (reduced) st.waveSpeed * 0.45f else st.waveSpeed
                    val next = st.waveTimeNormalized + 0.0062f * speedFactor
                    val wrapped = if (next > 1.0f) 0.0f else next
                    _uiState.update { it.copy(waveTimeNormalized = wrapped) }
                    if (next > 0.35f) {
                        when (st.waveType) {
                            WaveType.P_WAVE -> repository.markWaveObserved(p = true)
                            WaveType.S_WAVE -> repository.markWaveObserved(s = true)
                            WaveType.SURFACE_WAVE -> repository.markWaveObserved(surface = true)
                            WaveType.ALL -> repository.markWaveObserved(p = true, s = true, surface = true)
                        }
                    }
                }
            }
        }
    }

    private fun startSeismoTicker() {
        seismoTickerJob?.cancel()
        seismoTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(40L)
                val st = _uiState.value
                val reduced = progress.value.reducedMotion
                if (st.currentDestination == SeismoDestination.SEISMOGRAPH && st.seismoPlaying) {
                    val speedFactor = if (reduced) st.seismoSpeed * 0.5f else st.seismoSpeed
                    val next = st.seismoPlayheadFraction + 0.0042f * speedFactor
                    val wrapped = if (next > 1.0f) 0.05f else next
                    _uiState.update { it.copy(seismoPlayheadFraction = wrapped) }
                }
            }
        }
    }

    fun navigateTo(destination: SeismoDestination) {
        _uiState.update { state ->
            if (state.currentDestination == destination) return@update state
            val newStack = if (destination.showInBottomBar && destination == SeismoDestination.HOME) {
                listOf(SeismoDestination.HOME)
            } else {
                state.backStack.filterNot { it == destination } + destination
            }
            state.copy(
                currentDestination = destination,
                backStack = newStack,
            )
        }
    }

    fun navigateBack(): Boolean {
        val stack = _uiState.value.backStack
        if (stack.size <= 1) return false
        val newStack = stack.dropLast(1)
        _uiState.update {
            it.copy(
                currentDestination = newStack.last(),
                backStack = newStack,
            )
        }
        return true
    }

    fun clearSnackMessage() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    fun clearMissionFeedback() {
        _uiState.update { it.copy(missionFeedback = null) }
    }

    // ---- 3D Earth Explorer ----
    fun toggleCutaway() {
        _uiState.update { it.copy(cutawayEnabled = !it.cutawayEnabled) }
    }

    fun toggleExplode() {
        _uiState.update {
            val next = !it.explodeEnabled
            it.copy(
                explodeEnabled = next,
                cutawayEnabled = if (next) true else it.cutawayEnabled,
            )
        }
    }

    fun restoreIntactEarth() {
        _uiState.update {
            it.copy(
                cutawayEnabled = false,
                explodeEnabled = false,
                visibleLayers = EarthLayerId.entries.toSet(),
                selectedLayer = null,
                cameraResetToken = it.cameraResetToken + 1,
            )
        }
    }

    fun selectEarthLayer(layer: EarthLayerId?) {
        _uiState.update { it.copy(selectedLayer = layer) }
        if (layer != null) {
            viewModelScope.launch {
                val isNew = awardedLayerGuard.add(layer)
                repository.markLayerExplored(layer)
                if (isNew) {
                    repository.addScore(points = 20)
                    _uiState.update { it.copy(snackMessage = "لایه «${layer.persianName}» ثبت شد (+۲۰ امتیاز)") }
                }
            }
        }
    }

    fun toggleLayerVisibility(layer: EarthLayerId) {
        _uiState.update { state ->
            val updated = state.visibleLayers.toMutableSet()
            if (layer in updated && updated.size > 1) {
                updated.remove(layer)
            } else {
                updated.add(layer)
            }
            state.copy(visibleLayers = updated)
        }
    }

    fun resetCamera() {
        _uiState.update { it.copy(cameraResetToken = it.cameraResetToken + 1) }
    }

    // ---- Seismic Wave Lab ----
    fun setWaveType(type: WaveType) {
        _uiState.update {
            it.copy(
                waveType = type,
                waveTimeNormalized = 0.06f,
                wavePlaying = true,
            )
        }
    }

    fun toggleWavePlaying() {
        _uiState.update { it.copy(wavePlaying = !it.wavePlaying) }
    }

    fun restartWaveSimulation() {
        _uiState.update { it.copy(waveTimeNormalized = 0.0f, wavePlaying = true) }
    }

    fun setWaveSpeed(speed: Float) {
        _uiState.update { it.copy(waveSpeed = speed.coerceIn(0.4f, 2.2f)) }
    }

    fun setSourceDepth(depthKm: Float) {
        _uiState.update { it.copy(sourceDepthKm = depthKm.coerceIn(5f, 600f)) }
        viewModelScope.launch { repository.markDepthAdjusted() }
    }

    fun setIllustrativeMagnitude(mag: Float) {
        _uiState.update { it.copy(illustrativeMagnitude = mag.coerceIn(4.0f, 8.0f)) }
    }

    fun seekWaveTime(fraction: Float) {
        _uiState.update { it.copy(waveTimeNormalized = fraction.coerceIn(0f, 1f)) }
    }

    // ---- Seismograph Lab ----
    fun selectScenario(scenario: SeismicScenario) {
        _uiState.update {
            it.copy(
                selectedScenario = scenario,
                seismogramSamples = SeismographGenerator.generateTrace(scenario),
                seismoPlayheadFraction = 0.2f,
                seismoPlaying = true,
                inspectedPhase = null,
            )
        }
    }

    fun toggleSeismoPlaying() {
        _uiState.update { it.copy(seismoPlaying = !it.seismoPlaying) }
    }

    fun restartSeismograph() {
        _uiState.update { it.copy(seismoPlayheadFraction = 0.0f, seismoPlaying = true) }
    }

    fun setSeismoSpeed(speed: Float) {
        _uiState.update { it.copy(seismoSpeed = speed.coerceIn(0.5f, 2.2f)) }
    }

    fun inspectPhase(phase: SeismographPhase) {
        _uiState.update { it.copy(inspectedPhase = phase) }
        viewModelScope.launch { repository.markPhaseInspected(phase.id) }
    }

    fun answerArrivalQuiz(option: QuizOption) {
        _uiState.update {
            it.copy(
                selectedQuizOptionId = option.id,
                quizFeedback = option.feedback,
                quizCorrect = option.isCorrect,
            )
        }
        if (option.isCorrect) {
            viewModelScope.launch {
                val alreadySolved = progress.value.arrivalQuizSolved
                repository.markArrivalQuizSolved()
                if (!alreadySolved) {
                    _uiState.update { it.copy(snackMessage = "پاسخ صحیح! تحلیل لرزه‌نگار ثبت شد (+۶۰ امتیاز)") }
                }
            }
        }
    }

    // ---- Missions ----
    fun canAttemptMissionVerification(missionId: MissionId): Boolean {
        val st = progress.value
        return when (missionId) {
            MissionId.JOURNEY_TO_CENTER -> st.exploredLayers.size >= EarthLayerId.entries.size
            MissionId.TRACK_P_WAVE -> st.pWaveObserved
            MissionId.IMPASSABLE_BOUNDARY -> st.sWaveObserved
            MissionId.READ_SEISMOGRAPH -> st.inspectedPhases.size >= 2 && st.arrivalQuizSolved
            MissionId.DISCOVER_EPICENTER -> st.depthAdjusted
        }
    }

    fun verifyMissionAnswer(missionId: MissionId, option: QuizOption) {
        if (!canAttemptMissionVerification(missionId)) {
            _uiState.update {
                it.copy(
                    missionFeedback = MissionFeedback(
                        missionId = missionId,
                        message = "ابتدا آزمایش عملی این مأموریت را در آزمایشگاه انجام دهید.",
                        isSuccess = false,
                    ),
                )
            }
            return
        }
        if (option.isCorrect) {
            _uiState.update {
                it.copy(
                    missionFeedback = MissionFeedback(
                        missionId = missionId,
                        message = option.feedback,
                        isSuccess = true,
                    ),
                )
            }
            viewModelScope.launch { finalizeMission(missionId) }
        } else {
            _uiState.update {
                it.copy(
                    missionFeedback = MissionFeedback(
                        missionId = missionId,
                        message = option.feedback,
                        isSuccess = false,
                    ),
                )
            }
        }
    }

    private suspend fun finalizeMission(missionId: MissionId) {
        if (!missionCompletionGuard.add(missionId)) return
        repository.completeMission(missionId)
        repository.addScore(points = missionId.rewardPoints, correctAnswer = true, challengeCompleted = true)
        val title = ScientificContent.missions.firstOrNull { it.id == missionId }?.title ?: ""
        _uiState.update {
            it.copy(snackMessage = "مأموریت «$title» تکمیل شد! (+${missionId.rewardPoints} امتیاز)")
        }
    }

    // ---- Knowledge Center ----
    fun toggleTopicExpanded(topicId: String) {
        _uiState.update {
            it.copy(expandedTopicId = if (it.expandedTopicId == topicId) null else topicId)
        }
    }

    // ---- Settings ----
    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(reducedMotion = enabled) }
    }

    fun setAutoRotateHome(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(autoRotateHome = enabled) }
    }

    fun setPersianDigits(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(persianDigits = enabled) }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            missionCompletionGuard.clear()
            awardedLayerGuard.clear()
            repository.resetAllProgress()
            _uiState.update {
                it.copy(
                    selectedQuizOptionId = null,
                    quizFeedback = null,
                    quizCorrect = null,
                    inspectedPhase = null,
                    missionFeedback = null,
                    snackMessage = "پیشرفت آموزشی با موفقیت بازنشانی شد.",
                )
            }
        }
    }

    fun currentSceneState(mode: SceneMode): EarthSceneState {
        val st = _uiState.value
        val pr = progress.value
        return EarthSceneState(
            mode = mode,
            cutawayEnabled = st.cutawayEnabled,
            explodeEnabled = st.explodeEnabled,
            selectedLayer = st.selectedLayer,
            visibleLayers = st.visibleLayers,
            autoRotate = pr.autoRotateHome,
            reducedMotion = pr.reducedMotion,
            waveType = st.waveType,
            wavePlaying = st.wavePlaying,
            waveTimeNormalized = st.waveTimeNormalized,
            sourceDepthKm = st.sourceDepthKm,
            illustrativeMagnitude = st.illustrativeMagnitude,
            waveSpeed = st.waveSpeed,
            cameraResetToken = st.cameraResetToken,
        )
    }

    class Factory(private val repository: ProgressRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SeismoViewModel(repository) as T
        }
    }
}
