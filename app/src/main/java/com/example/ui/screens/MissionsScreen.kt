package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ScientificContent
import com.example.data.model.EarthLayerId
import com.example.data.model.MissionId
import com.example.data.model.QuizOption
import com.example.data.repository.LearningProgressState
import com.example.simulation.PersianFormat
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.TechnicalPanel
import com.example.ui.navigation.SeismoDestination
import com.example.ui.state.MissionFeedback
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun MissionsScreen(
    progress: LearningProgressState,
    missionFeedback: MissionFeedback?,
    onNavigate: (SeismoDestination) -> Unit,
    onVerifyAnswer: (MissionId, QuizOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val useFa = progress.persianDigits
    val doneCount = progress.completedMissions.size
    val totalCount = ScientificContent.missions.size

    ScientificGridBackdrop(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "مأموریت‌های علمی هدایت‌شده",
                subtitle = "GUIDED SCIENTIFIC MISSIONS",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("پیشرفت مأموریت‌ها", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${PersianFormat.int(doneCount, useFa)} از ${PersianFormat.int(totalCount, useFa)} تکمیل‌شده",
                                style = MaterialTheme.typography.labelLarge.copy(color = ElectricCyan),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { doneCount.toFloat() / totalCount.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = SuccessEmerald,
                            trackColor = Color(0xFF132844),
                        )
                    }
                }

                items(ScientificContent.missions) { mission ->
                    val isDone = mission.id in progress.completedMissions
                    val taskReady = when (mission.id) {
                        MissionId.JOURNEY_TO_CENTER -> progress.exploredLayers.size >= EarthLayerId.entries.size
                        MissionId.TRACK_P_WAVE -> progress.pWaveObserved
                        MissionId.IMPASSABLE_BOUNDARY -> progress.sWaveObserved
                        MissionId.READ_SEISMOGRAPH -> progress.inspectedPhases.size >= 2 && progress.arrivalQuizSolved
                        MissionId.DISCOVER_EPICENTER -> progress.depthAdjusted
                    }
                    val statusText = when (mission.id) {
                        MissionId.JOURNEY_TO_CENTER -> "لایه کشف‌شده: ${PersianFormat.int(progress.exploredLayers.size, useFa)} / ۴"
                        MissionId.TRACK_P_WAVE -> if (progress.pWaveObserved) "شبیه‌سازی موج P مشاهده شد ✓" else "ابتدا موج P را در آزمایشگاه امواج اجرا کنید"
                        MissionId.IMPASSABLE_BOUNDARY -> if (progress.sWaveObserved) "شبیه‌سازی موج S مشاهده شد ✓" else "ابتدا موج S را در آزمایشگاه امواج اجرا کنید"
                        MissionId.READ_SEISMOGRAPH -> "فاز بررسی‌شده: ${PersianFormat.int(progress.inspectedPhases.size, useFa)} / ۲ • آزمون: ${if (progress.arrivalQuizSolved) "✓" else "مانده"}"
                        MissionId.DISCOVER_EPICENTER -> if (progress.depthAdjusted) "تغییر عمق کانون بررسی شد ✓" else "ابتدا عمق کانون را در آزمایشگاه امواج تغییر دهید"
                    }
                    val targetDest = when (mission.targetScreenName) {
                        "earth_explorer" -> SeismoDestination.EARTH_EXPLORER
                        "wave_lab" -> SeismoDestination.WAVE_LAB
                        "seismograph" -> SeismoDestination.SEISMOGRAPH
                        else -> SeismoDestination.HOME
                    }
                    val localFeedback = missionFeedback?.takeIf { it.missionId == mission.id }

                    TechnicalPanel(
                        modifier = Modifier.fillMaxWidth().testTag("mission_card_${mission.id.id}"),
                        borderColor = when {
                            isDone -> SuccessEmerald.copy(alpha = 0.65f)
                            taskReady -> WarningAmber.copy(alpha = 0.65f)
                            else -> HairlineCyan
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MonoTag(
                                    text = mission.id.code,
                                    accent = if (isDone) SuccessEmerald else MagmaOrange,
                                )
                                if (isDone) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                                        Text("تکمیل شد", style = MaterialTheme.typography.labelMedium.copy(color = SuccessEmerald))
                                    }
                                }
                            }
                            Text(
                                "+${PersianFormat.int(mission.id.rewardPoints, useFa)} امتیاز",
                                style = MaterialTheme.typography.labelSmall.copy(color = WarningAmber),
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(mission.title, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(mission.objective, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(mission.instruction, style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (taskReady || isDone) SuccessEmerald.copy(alpha = 0.12f) else PanelNavy,
                            border = BorderStroke(
                                1.dp,
                                if (taskReady || isDone) SuccessEmerald.copy(alpha = 0.45f) else HairlineCyan,
                            ),
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (taskReady || isDone) SuccessEmerald else IceBlue,
                                    fontWeight = FontWeight.Medium,
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        if (!isDone) {
                            OutlinedButton(
                                onClick = { onNavigate(targetDest) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("mission_go_${mission.id.id}"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = IceBlue),
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("رفتن به آزمایشگاه مربوطه", style = MaterialTheme.typography.labelLarge.copy(color = IceBlue))
                            }
                        }

                        // Verification Question (only completes after hands-on observation)
                        if (!isDone && mission.verificationQuestion != null && mission.verificationOptions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "پرسش تأیید علمی: ${mission.verificationQuestion}",
                                style = MaterialTheme.typography.titleSmall.copy(color = WarningAmber),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                mission.verificationOptions.forEach { option ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onVerifyAnswer(mission.id, option) }
                                            .testTag("mission_opt_${mission.id.id}_${option.id}"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (taskReady) PanelNavy else PanelNavy.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, if (taskReady) ElectricCyan.copy(alpha = 0.4f) else HairlineCyan),
                                    ) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (taskReady) SoftWhite else SecondaryText,
                                            ),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
                                        )
                                    }
                                }
                            }
                        }

                        if (localFeedback != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = localFeedback.message,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (localFeedback.isSuccess) SuccessEmerald else ErrorCoral,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
