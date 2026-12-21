package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.data.repository.LearningProgressState
import com.example.simulation.PersianFormat
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun ProgressScreen(
    progress: LearningProgressState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val useFa = progress.persianDigits
    val earnedBadges = progress.earnedBadgeIds

    ScientificGridBackdrop(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "پیشرفت و دستاوردها",
                subtitle = "PROGRESS & ACHIEVEMENTS",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Summary Score Card
                item {
                    TechnicalPanel(
                        modifier = Modifier.fillMaxWidth().testTag("progress_summary_card"),
                        borderColor = ElectricCyan.copy(alpha = 0.55f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("امتیاز کل علمی", style = MaterialTheme.typography.labelMedium.copy(color = SecondaryText))
                                Text(
                                    text = PersianFormat.int(progress.totalScore, useFa),
                                    style = MaterialTheme.typography.displayMedium.copy(color = ElectricCyan),
                                )
                            }
                            MonoTag(
                                text = PersianFormat.percent(progress.overallCompletionFraction, useFa),
                                accent = SuccessEmerald,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress.overallCompletionFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = ElectricCyan,
                            trackColor = Color(0xFF132844),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatBox("مأموریت‌ها", "${PersianFormat.int(progress.completedMissions.size, useFa)}/۵", MagmaOrange, Modifier.weight(1f))
                            StatBox("لایه‌ها", "${PersianFormat.int(progress.exploredLayers.size, useFa)}/۴", ElectricCyan, Modifier.weight(1f))
                            StatBox("پاسخ درست", PersianFormat.int(progress.correctAnswers, useFa), SuccessEmerald, Modifier.weight(1f))
                            StatBox("چالش‌ها", PersianFormat.int(progress.completedChallenges, useFa), WarningAmber, Modifier.weight(1f))
                        }
                    }
                }

                // Badges Header
                item {
                    Text(
                        text = "نشان‌های افتخار علمی (${PersianFormat.int(earnedBadges.size, useFa)} از ۵)",
                        style = MaterialTheme.typography.titleMedium.copy(color = IceBlue),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(ScientificContent.badges) { badge ->
                    val unlocked = badge.id in earnedBadges
                    TechnicalPanel(
                        modifier = Modifier.fillMaxWidth().testTag("badge_card_${badge.id}"),
                        borderColor = if (unlocked) badge.accentColor.copy(alpha = 0.65f) else HairlineCyan,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) badge.accentColor.copy(alpha = 0.2f) else Color(0xFF0E1D33))
                                    .border(
                                        1.5.dp,
                                        if (unlocked) badge.accentColor else SecondaryText.copy(alpha = 0.35f),
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                    contentDescription = badge.title,
                                    tint = if (unlocked) badge.accentColor else SecondaryText.copy(alpha = 0.5f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = if (unlocked) SoftWhite else SecondaryText,
                                        ),
                                    )
                                    if (unlocked) {
                                        MonoTag(text = "UNLOCKED", accent = SuccessEmerald)
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF09172B))
            .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(color = accent, fontWeight = FontWeight.Bold),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = SecondaryText),
            maxLines = 1,
        )
    }
}
