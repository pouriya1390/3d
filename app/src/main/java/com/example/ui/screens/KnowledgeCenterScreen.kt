package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ScientificContent
import com.example.data.repository.LearningProgressState
import com.example.ui.components.KnowledgeDiagramView
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.TechnicalPanel
import com.example.ui.navigation.SeismoDestination
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite

@Composable
fun KnowledgeCenterScreen(
    expandedTopicId: String?,
    progress: LearningProgressState,
    onToggleTopic: (String) -> Unit,
    onNavigate: (SeismoDestination) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScientificGridBackdrop(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "دانشنامه علمی SEISMO 3D",
                subtitle = "SCIENTIFIC KNOWLEDGE CENTER",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(ScientificContent.knowledgeTopics, key = { it.id }) { topic ->
                    val expanded = expandedTopicId == topic.id
                    TechnicalPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleTopic(topic.id) }
                            .testTag("topic_card_${topic.id}"),
                        borderColor = if (expanded) topic.accentColor.copy(alpha = 0.6f) else HairlineCyan,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                MonoTag(text = topic.category, accent = topic.accentColor)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (expanded) "بستن" else "باز کردن",
                                tint = IceBlue,
                                modifier = Modifier.size(26.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topic.summary,
                            style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                        )

                        AnimatedVisibility(
                            visible = expanded,
                            enter = expandVertically(),
                            exit = shrinkVertically(),
                        ) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                KnowledgeDiagramView(
                                    type = topic.diagramType,
                                    reducedMotion = progress.reducedMotion,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                topic.keyPoints.forEach { pt ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "◆",
                                            color = topic.accentColor,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = pt,
                                            style = MaterialTheme.typography.bodyLarge.copy(color = SoftWhite),
                                        )
                                    }
                                }
                                if (topic.relatedMissionId != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { onNavigate(SeismoDestination.MISSIONS) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IceBlue),
                                    ) {
                                        Text("انجام مأموریت مرتبط", style = MaterialTheme.typography.labelLarge.copy(color = IceBlue))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
