package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScientificContent
import com.example.data.model.EarthLayerId
import com.example.data.repository.LearningProgressState
import com.example.engine.EarthSceneState
import com.example.engine.SceneMode
import com.example.simulation.PersianFormat
import com.example.ui.components.MetricPill
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.SeismoGLView
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun EarthExplorerScreen(
    sceneState: EarthSceneState,
    progress: LearningProgressState,
    onToggleCutaway: () -> Unit,
    onToggleExplode: () -> Unit,
    onRestoreIntact: () -> Unit,
    onResetCamera: () -> Unit,
    onSelectLayer: (EarthLayerId) -> Unit,
    onToggleLayerVisibility: (EarthLayerId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedInfo = sceneState.selectedLayer?.let { ScientificContent.layerInfo(it) }
    val useFa = progress.persianDigits

    ScientificGridBackdrop(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "کاوشگر سه‌بعدی ساختار زمین",
                subtitle = "EARTH INTERIOR • INTERACTIVE 3D",
                onBack = onBack,
                trailing = {
                    IconButton(
                        onClick = onResetCamera,
                        modifier = Modifier.testTag("explorer_reset_camera"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "بازنشانی دوربین",
                            tint = IceBlue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
            )

            // Interactive 3D Cutaway Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(296.dp)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, HairlineCyan, RoundedCornerShape(14.dp)),
            ) {
                SeismoGLView(
                    sceneState = sceneState.copy(mode = SceneMode.EARTH_EXPLORER),
                    onLayerTapped = onSelectLayer,
                    interactive = true,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top-right HUD instruction hint
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC06101E),
                    border = BorderStroke(0.8.dp, HairlineCyan),
                ) {
                    Text(
                        text = "چرخش با لمس • بزرگ‌نمایی • ضربه روی لایه",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = IceBlue,
                            fontSize = 10.sp,
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                // Explored counter pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC06101E),
                    border = BorderStroke(0.8.dp, SuccessEmerald.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SuccessEmerald,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${PersianFormat.int(progress.exploredLayers.size, useFa)} / ۴ لایه کشف‌شده",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SoftWhite,
                                fontSize = 10.5.sp,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary 3D Mode Controls: Cutaway, Explode, Restore Intact
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ExplorerModeButton(
                    label = "برش زمین",
                    icon = Icons.Filled.ContentCut,
                    active = sceneState.cutawayEnabled,
                    accent = ElectricCyan,
                    testTag = "toggle_cutaway_button",
                    onClick = onToggleCutaway,
                    modifier = Modifier.weight(1f),
                )
                ExplorerModeButton(
                    label = "نمای انفجاری",
                    icon = Icons.Filled.OpenWith,
                    active = sceneState.explodeEnabled,
                    accent = MagmaOrange,
                    testTag = "toggle_explode_button",
                    onClick = onToggleExplode,
                    modifier = Modifier.weight(1f),
                )
                ExplorerModeButton(
                    label = "کره کامل",
                    icon = Icons.Filled.Public,
                    active = !sceneState.cutawayEnabled && !sceneState.explodeEnabled,
                    accent = WarningAmber,
                    testTag = "restore_earth_button",
                    onClick = onRestoreIntact,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable Layer Controls + Scientific Inspector Panel
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Interactive layer chips with visibility toggles
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(ScientificContent.earthLayers) { info ->
                            val isSelected = sceneState.selectedLayer == info.id
                            val isVisible = info.id in sceneState.visibleLayers
                            val isExplored = info.id in progress.exploredLayers
                            Surface(
                                modifier = Modifier
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectLayer(info.id) }
                                    .testTag("layer_chip_${info.id.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) info.accentColor.copy(alpha = 0.22f) else PanelNavy,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) info.accentColor else info.accentColor.copy(alpha = 0.35f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(info.accentColor),
                                    )
                                    Column {
                                        Text(
                                            text = info.id.persianName,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = if (isSelected) SoftWhite else IceBlue,
                                                fontSize = 12.sp,
                                            ),
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = if (isExplored) "بررسی شده" else "ضربه بزنید",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (isExplored) SuccessEmerald else SecondaryText,
                                                fontSize = 9.5.sp,
                                            ),
                                            maxLines = 1,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleLayerVisibility(info.id) },
                                        modifier = Modifier.testTag("layer_vis_${info.id.id}"),
                                    ) {
                                        Icon(
                                            imageVector = if (isVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                            contentDescription = if (isVisible) "پنهان کردن ${info.id.persianName}" else "نمایش ${info.id.persianName}",
                                            tint = if (isVisible) IceBlue else SecondaryText.copy(alpha = 0.55f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Detailed Persian Layer Info Card
                item {
                    AnimatedVisibility(visible = selectedInfo != null, enter = fadeIn()) {
                        if (selectedInfo != null) {
                            TechnicalPanel(
                                borderColor = selectedInfo.accentColor.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth().testTag("layer_info_panel"),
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
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(selectedInfo.accentColor),
                                        )
                                        Text(
                                            text = selectedInfo.id.persianName,
                                            style = MaterialTheme.typography.headlineMedium,
                                        )
                                    }
                                    MonoTag(
                                        text = selectedInfo.id.englishName.uppercase(),
                                        accent = selectedInfo.accentColor,
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Key Physical Properties Grid
                                MetricPill(
                                    label = "حالت فیزیکی:",
                                    value = selectedInfo.physicalState,
                                    accent = selectedInfo.accentColor,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                MetricPill(
                                    label = "محدوده عمق:",
                                    value = selectedInfo.depthRange,
                                    accent = ElectricCyan,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                MetricPill(
                                    label = "دمای تقریبی:",
                                    value = selectedInfo.temperatureRange,
                                    accent = MagmaOrange,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                MetricPill(
                                    label = "چگالی:",
                                    value = selectedInfo.densityRange,
                                    accent = WarningAmber,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "ترکیب اصلی: ${selectedInfo.composition}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = IceBlue,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = selectedInfo.explanation,
                                    style = MaterialTheme.typography.bodyLarge,
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = selectedInfo.accentColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, selectedInfo.accentColor.copy(alpha = 0.38f)),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "رفتار امواج لرزه‌ای",
                                            style = MaterialTheme.typography.labelLarge.copy(color = selectedInfo.accentColor),
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = selectedInfo.waveBehaviorNote,
                                            style = MaterialTheme.typography.bodySmall.copy(color = SoftWhite),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "نکته آموزشی: ${selectedInfo.educationalFact}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber),
                                )
                            }
                        } else {
                            TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "برای مشاهده مشخصات علمی، روی یکی از لایه‌های زمین در مدل سه‌بعدی یا دکمه‌های بالا ضربه بزنید.",
                                    style = MaterialTheme.typography.bodyMedium,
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
private fun ExplorerModeButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = if (active) accent.copy(alpha = 0.2f) else PanelNavy.copy(alpha = 0.85f),
        border = BorderStroke(if (active) 1.4.dp else 1.dp, if (active) accent else HairlineCyan),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) accent else SecondaryText,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (active) SoftWhite else SecondaryText,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.5.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
