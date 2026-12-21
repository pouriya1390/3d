package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ScientificContent
import com.example.data.model.QuizOption
import com.example.data.model.SeismicScenario
import com.example.data.model.SeismographPhase
import com.example.data.repository.LearningProgressState
import com.example.simulation.PersianFormat
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.SeismographChart
import com.example.ui.components.TechnicalPanel
import com.example.ui.state.SeismoUiState
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun SeismographScreen(
    uiState: SeismoUiState,
    progress: LearningProgressState,
    onSelectScenario: (SeismicScenario) -> Unit,
    onTogglePlay: () -> Unit,
    onRestart: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onInspectPhase: (SeismographPhase) -> Unit,
    onAnswerQuiz: (QuizOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val useFa = progress.persianDigits
    val scenario = uiState.selectedScenario

    ScientificGridBackdrop(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "آزمایشگاه تحلیل لرزه‌نگار",
                subtitle = "SEISMOGRAPH WAVEFORM ANALYZER",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live Animated Seismograph Chart
                item {
                    SeismographChart(
                        scenario = scenario,
                        samples = uiState.seismogramSamples,
                        playheadFraction = uiState.seismoPlayheadFraction,
                        inspectedPhase = uiState.inspectedPhase,
                        usePersianDigits = useFa,
                        onPhaseClicked = onInspectPhase,
                    )
                }

                // Inspected Phase Scientific Details
                item {
                    AnimatedVisibility(visible = uiState.inspectedPhase != null, enter = fadeIn()) {
                        val phase = uiState.inspectedPhase
                        if (phase != null) {
                            TechnicalPanel(
                                borderColor = phase.accentColor.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth().testTag("phase_detail_card"),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = phase.persianLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(color = phase.accentColor),
                                    )
                                    MonoTag(text = phase.shortLabel, accent = phase.accentColor)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = phase.description, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                // Playback + Display Speed Controls
                item {
                    TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = onTogglePlay,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("seismo_play_pause_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = DeepSpaceNavy,
                                ),
                            ) {
                                Icon(
                                    imageVector = if (uiState.seismoPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (uiState.seismoPlaying) "توقف" else "پخش",
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.seismoPlaying) "توقف ثبت" else "ادامه ثبت",
                                    style = MaterialTheme.typography.labelLarge.copy(color = DeepSpaceNavy),
                                )
                            }
                            IconButton(
                                onClick = onRestart,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PanelNavy)
                                    .border(1.dp, HairlineCyan, RoundedCornerShape(10.dp))
                                    .testTag("seismo_restart_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Replay,
                                    contentDescription = "شروع مجدد ثبت",
                                    tint = IceBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("سرعت نمایش نمودار", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "${PersianFormat.float(uiState.seismoSpeed, 1, useFa)}×",
                                style = MaterialTheme.typography.labelMedium.copy(color = ElectricCyan),
                            )
                        }
                        Slider(
                            value = uiState.seismoSpeed,
                            onValueChange = onSetSpeed,
                            valueRange = 0.5f..2.2f,
                            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan),
                            modifier = Modifier.testTag("seismo_speed_slider"),
                        )
                    }
                }

                // Educational Challenge Quiz
                item {
                    val quiz = ScientificContent.arrivalQuiz
                    TechnicalPanel(
                        modifier = Modifier.fillMaxWidth().testTag("seismo_quiz_panel"),
                        borderColor = if (progress.arrivalQuizSolved) SuccessEmerald.copy(alpha = 0.6f) else WarningAmber.copy(alpha = 0.5f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("چالش علمی", style = MaterialTheme.typography.titleMedium.copy(color = WarningAmber))
                            if (progress.arrivalQuizSolved) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                                    Text("حل شد", style = MaterialTheme.typography.labelMedium.copy(color = SuccessEmerald))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(quiz.question, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            quiz.options.forEach { option ->
                                val picked = uiState.selectedQuizOptionId == option.id
                                val borderColor = when {
                                    picked && option.isCorrect -> SuccessEmerald
                                    picked && !option.isCorrect -> ErrorCoral
                                    else -> HairlineCyan
                                }
                                val bgColor = when {
                                    picked && option.isCorrect -> SuccessEmerald.copy(alpha = 0.16f)
                                    picked && !option.isCorrect -> ErrorCoral.copy(alpha = 0.16f)
                                    else -> PanelNavy
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onAnswerQuiz(option) }
                                        .testTag("quiz_option_${option.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.2.dp, borderColor),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                color = SoftWhite,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.quizFeedback != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = uiState.quizFeedback,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (uiState.quizCorrect == true) SuccessEmerald else WarningAmber,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }
                    }
                }

                // Built-in Sample Scenarios
                item {
                    Text(
                        text = "سناریوهای آموزشی آماده (مدل محلی)",
                        style = MaterialTheme.typography.titleMedium.copy(color = IceBlue),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(ScientificContent.seismographScenarios) { sc ->
                    val selected = sc.id == scenario.id
                    TechnicalPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectScenario(sc) }
                            .testTag("scenario_card_${sc.id}"),
                        borderColor = if (selected) ElectricCyan else HairlineCyan,
                        containerColor = if (selected) ElectricCyan.copy(alpha = 0.12f) else PanelNavy.copy(alpha = 0.78f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = sc.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (selected) SoftWhite else IceBlue,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            MonoTag(
                                text = "M ${PersianFormat.float(sc.illustrativeMagnitude, 1, useFa)}",
                                accent = if (selected) ElectricCyan else WarningAmber,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = sc.subtitle,
                            style = MaterialTheme.typography.labelMedium.copy(color = SecondaryText),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = sc.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
