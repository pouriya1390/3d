package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScientificContent
import com.example.data.repository.LearningProgressState
import com.example.engine.EarthSceneState
import com.example.engine.SceneMode
import com.example.simulation.PersianFormat
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.SeismoGLView
import com.example.ui.components.TechnicalPanel
import com.example.ui.navigation.SeismoDestination
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun HomeScreen(
    sceneState: EarthSceneState,
    progress: LearningProgressState,
    onNavigate: (SeismoDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val nextMission = remember(progress.completedMissions) {
        ScientificContent.missions.firstOrNull { it.id !in progress.completedMissions }
            ?: ScientificContent.missions.first()
    }
    val useFa = progress.persianDigits

    ScientificGridBackdrop(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            // Hero 3D Earth Section
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                ) {
                    SeismoGLView(
                        sceneState = sceneState.copy(mode = SceneMode.HOME_GLOBE),
                        interactive = true,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Top subtle gradient for status bar legibility
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(DeepSpaceNavy.copy(alpha = 0.88f), Color.Transparent),
                                ),
                            ),
                    )

                    // Bottom gradient seamlessly blending 3D Earth into scientific dashboard
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(125.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepSpaceNavy.copy(alpha = 0.92f), DeepSpaceNavy),
                                ),
                            ),
                    )

                    // Top-left/right instrument header overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SuccessEmerald),
                            )
                            MonoTag(text = "LIVE 3D ENGINE", accent = ElectricCyan)
                        }

                        IconButton(
                            onClick = { onNavigate(SeismoDestination.SETTINGS) },
                            modifier = Modifier.testTag("home_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "تنظیمات",
                                tint = IceBlue,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // SEISMO 3D Title Overlay at lower hero
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "SEISMO 3D",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp,
                            color = SoftWhite,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "آزمایشگاه سه‌بعدی زمین‌لرزه",
                            style = MaterialTheme.typography.titleMedium.copy(color = IceBlue),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "کاوش درون زمین • درک فیزیک امواج لرزه‌ای",
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText),
                        )
                    }
                }
            }

            // Primary & Secondary CTAs
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { 28 }),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onNavigate(SeismoDestination.WAVE_LAB) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("cta_enter_wave_lab"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = DeepSpaceNavy,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Waves,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ورود به آزمایشگاه سه‌بعدی",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = DeepSpaceNavy,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }

                        OutlinedButton(
                            onClick = { onNavigate(SeismoDestination.EARTH_EXPLORER) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("cta_explore_earth"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = IceBlue,
                                containerColor = PanelNavy.copy(alpha = 0.55f),
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "کاوش ساختار زمین",
                                style = MaterialTheme.typography.labelLarge.copy(color = IceBlue),
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Compact Learning Progress Card
            item {
                TechnicalPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigate(SeismoDestination.PROGRESS) }
                        .testTag("home_progress_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "پیشرفت پژوهشی شما",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${PersianFormat.int(progress.exploredLayers.size, useFa)} از ۴ لایه • ${PersianFormat.int(progress.completedMissions.size, useFa)} از ۵ مأموریت",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ElectricCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = "${PersianFormat.int(progress.totalScore, useFa)} امتیاز",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = IceBlue,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress.overallCompletionFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = ElectricCyan,
                        trackColor = Color(0xFF132844),
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Active Scientific Mission Card
            item {
                val isDone = nextMission.id in progress.completedMissions
                TechnicalPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigate(SeismoDestination.MISSIONS) }
                        .testTag("home_mission_card"),
                    borderColor = MagmaOrange.copy(alpha = 0.48f),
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
                            MonoTag(text = nextMission.id.code, accent = MagmaOrange)
                            Text(
                                text = if (isDone) "مأموریت تکمیل‌شده" else "مأموریت علمی پیشنهادی",
                                style = MaterialTheme.typography.labelMedium.copy(color = WarningAmber),
                            )
                        }
                        Text(
                            text = "+${PersianFormat.int(nextMission.id.rewardPoints, useFa)} امتیاز",
                            style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = nextMission.title,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = nextMission.objective,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MagmaOrange,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "مشاهده و شروع مأموریت",
                            style = MaterialTheme.typography.labelLarge.copy(color = MagmaOrange),
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Quick Access Modules Header
            item {
                Text(
                    text = "بخش‌های آزمایشگاه علمی",
                    style = MaterialTheme.typography.titleMedium.copy(color = IceBlue),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HomeModuleTile(
                            title = "تحلیل لرزه‌نگار",
                            subtitle = "موج‌نگاری زنده P و S",
                            icon = Icons.Filled.GraphicEq,
                            accent = ElectricCyan,
                            testTag = "tile_seismograph",
                            onClick = { onNavigate(SeismoDestination.SEISMOGRAPH) },
                            modifier = Modifier.weight(1f),
                        )
                        HomeModuleTile(
                            title = "دانشنامه علمی",
                            subtitle = "۱۱ مبحث با نمودار",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accent = WarningAmber,
                            testTag = "tile_knowledge",
                            onClick = { onNavigate(SeismoDestination.KNOWLEDGE) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HomeModuleTile(
                            title = "نشان‌ها و پیشرفت",
                            subtitle = "${PersianFormat.int(progress.earnedBadgeIds.size, useFa)} از ۵ نشان علمی",
                            icon = Icons.Filled.EmojiEvents,
                            accent = SuccessEmerald,
                            testTag = "tile_progress",
                            onClick = { onNavigate(SeismoDestination.PROGRESS) },
                            modifier = Modifier.weight(1f),
                        )
                        HomeModuleTile(
                            title = "لایه‌های زمین",
                            subtitle = "برش و انفجار سه‌بعدی",
                            icon = Icons.Filled.Layers,
                            accent = MagmaOrange,
                            testTag = "tile_layers",
                            onClick = { onNavigate(SeismoDestination.EARTH_EXPLORER) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = PanelNavy.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, HairlineCyan),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SecondaryText,
                        fontSize = 10.5.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
