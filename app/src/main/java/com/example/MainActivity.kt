package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SeismoDatabase
import com.example.data.repository.ProgressRepository
import com.example.engine.EarthSceneState
import com.example.engine.SceneMode
import com.example.ui.components.InlineNotificationBanner
import com.example.ui.components.SeismoBottomNavBar
import com.example.ui.navigation.SeismoDestination
import com.example.ui.screens.EarthExplorerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowledgeCenterScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SeismographScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WaveLabScreen
import com.example.ui.state.SeismoViewModel
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.Seismo3DTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = SeismoDatabase.getInstance(applicationContext)
        val repository = ProgressRepository(database.progressDao())

        setContent {
            Seismo3DTheme(forceRtl = true) {
                val vm: SeismoViewModel = viewModel(factory = SeismoViewModel.Factory(repository))
                SeismoAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
fun SeismoAppRoot(viewModel: SeismoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    // Handle system back navigation across secondary destinations
    BackHandler(enabled = uiState.backStack.size > 1) {
        viewModel.navigateBack()
    }

    // Auto-dismiss inline scientific notifications
    LaunchedEffect(uiState.snackMessage) {
        if (uiState.snackMessage != null) {
            delay(3600L)
            viewModel.clearSnackMessage()
        }
    }

    val sceneState = EarthSceneState(
        mode = when (uiState.currentDestination) {
            SeismoDestination.EARTH_EXPLORER -> SceneMode.EARTH_EXPLORER
            SeismoDestination.WAVE_LAB -> SceneMode.WAVE_LAB
            else -> SceneMode.HOME_GLOBE
        },
        cutawayEnabled = uiState.cutawayEnabled,
        explodeEnabled = uiState.explodeEnabled,
        selectedLayer = uiState.selectedLayer,
        visibleLayers = uiState.visibleLayers,
        autoRotate = progress.autoRotateHome,
        reducedMotion = progress.reducedMotion,
        waveType = uiState.waveType,
        wavePlaying = uiState.wavePlaying,
        waveTimeNormalized = uiState.waveTimeNormalized,
        sourceDepthKm = uiState.sourceDepthKm,
        illustrativeMagnitude = uiState.illustrativeMagnitude,
        waveSpeed = uiState.waveSpeed,
        cameraResetToken = uiState.cameraResetToken,
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepSpaceNavy,
        bottomBar = {
            SeismoBottomNavBar(
                current = uiState.currentDestination,
                onSelect = viewModel::navigateTo,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AnimatedContent(
                targetState = uiState.currentDestination,
                transitionSpec = {
                    val dur = if (progress.reducedMotion) 80 else 220
                    fadeIn(animationSpec = tween(dur)) togetherWith fadeOut(animationSpec = tween(dur))
                },
                label = "screen_transition",
            ) { destination ->
                when (destination) {
                    SeismoDestination.HOME -> HomeScreen(
                        sceneState = sceneState,
                        progress = progress,
                        onNavigate = viewModel::navigateTo,
                    )
                    SeismoDestination.EARTH_EXPLORER -> EarthExplorerScreen(
                        sceneState = sceneState,
                        progress = progress,
                        onToggleCutaway = viewModel::toggleCutaway,
                        onToggleExplode = viewModel::toggleExplode,
                        onRestoreIntact = viewModel::restoreIntactEarth,
                        onResetCamera = viewModel::resetCamera,
                        onSelectLayer = viewModel::selectEarthLayer,
                        onToggleLayerVisibility = viewModel::toggleLayerVisibility,
                        onBack = { viewModel.navigateBack() },
                    )
                    SeismoDestination.WAVE_LAB -> WaveLabScreen(
                        sceneState = sceneState,
                        progress = progress,
                        onSelectWaveType = viewModel::setWaveType,
                        onTogglePlay = viewModel::toggleWavePlaying,
                        onRestart = viewModel::restartWaveSimulation,
                        onSeekTime = viewModel::seekWaveTime,
                        onSetDepth = viewModel::setSourceDepth,
                        onSetMagnitude = viewModel::setIllustrativeMagnitude,
                        onSetSpeed = viewModel::setWaveSpeed,
                        onResetCamera = viewModel::resetCamera,
                        onBack = { viewModel.navigateBack() },
                    )
                    SeismoDestination.SEISMOGRAPH -> SeismographScreen(
                        uiState = uiState,
                        progress = progress,
                        onSelectScenario = viewModel::selectScenario,
                        onTogglePlay = viewModel::toggleSeismoPlaying,
                        onRestart = viewModel::restartSeismograph,
                        onSetSpeed = viewModel::setSeismoSpeed,
                        onInspectPhase = viewModel::inspectPhase,
                        onAnswerQuiz = viewModel::answerArrivalQuiz,
                        onBack = { viewModel.navigateBack() },
                    )
                    SeismoDestination.MISSIONS -> MissionsScreen(
                        progress = progress,
                        missionFeedback = uiState.missionFeedback,
                        onNavigate = viewModel::navigateTo,
                        onVerifyAnswer = viewModel::verifyMissionAnswer,
                        onBack = { viewModel.navigateBack() },
                    )
                    SeismoDestination.KNOWLEDGE -> KnowledgeCenterScreen(
                        expandedTopicId = uiState.expandedTopicId,
                        progress = progress,
                        onToggleTopic = viewModel::toggleTopicExpanded,
                        onNavigate = viewModel::navigateTo,
                        onBack = { viewModel.navigateBack() },
                    )
                    SeismoDestination.PROGRESS -> ProgressScreen(
                        progress = progress,
                        onBack = { viewModel.navigateBack() },
                    )
                    SeismoDestination.SETTINGS -> SettingsScreen(
                        progress = progress,
                        onSetReducedMotion = viewModel::setReducedMotion,
                        onSetAutoRotateHome = viewModel::setAutoRotateHome,
                        onSetPersianDigits = viewModel::setPersianDigits,
                        onResetAllProgress = viewModel::resetAllProgress,
                        onBack = { viewModel.navigateBack() },
                    )
                }
            }

            InlineNotificationBanner(
                message = uiState.snackMessage,
                onDismiss = viewModel::clearSnackMessage,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
            )
        }
    }
}
