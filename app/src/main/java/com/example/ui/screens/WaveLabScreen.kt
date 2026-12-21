package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestartAlt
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WaveType
import com.example.data.repository.LearningProgressState
import com.example.engine.EarthSceneState
import com.example.engine.SceneMode
import com.example.simulation.PersianFormat
import com.example.simulation.SeismicWaveSimulation
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.SeismoGLView
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.WarningAmber

@Composable
fun WaveLabScreen(
    sceneState: EarthSceneState,
    progress: LearningProgressState,
    onSelectWaveType: (WaveType) -> Unit,
    onTogglePlay: () -> Unit,
    onRestart: () -> Unit,
    onSeekTime: (Float) -> Unit,
    onSetDepth: (Float) -> Unit,
    onSetMagnitude: (Float) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onResetCamera: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val useFa = progress.persianDigits
    val sBlockedNow = (sceneState.waveType == WaveType.S_WAVE || sceneState.waveType == WaveType.ALL) &&
        SeismicWaveSimulation.hasSWaveReachedOuterCore(sceneState.sourceDepthKm, sceneState.waveTimeNormalized)
    val pInInnerCore = (sceneState.waveType == WaveType.P_WAVE || sceneState.waveType == WaveType.ALL) &&
        SeismicWaveSimulation.hasPWaveReachedInnerCore(sceneState.sourceDepthKm, sceneState.waveTimeNormalized)

    ScientificGridBackdrop(modifier = modifier, glowColor = sceneState.waveType.accentColor.copy(alpha = 0.08f)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "آزمایشگاه امواج لرزه‌ای",
                subtitle = "SEISMIC WAVE PROPAGATION LAB",
                onBack = onBack,
                trailing = {
                    IconButton(
                        onClick = onResetCamera,
                        modifier = Modifier.testTag("wave_reset_camera"),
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

            // Live 3D Seismic Wave Cutaway Earth
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, sceneState.waveType.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            ) {
                SeismoGLView(
                    sceneState = sceneState.copy(mode = SceneMode.WAVE_LAB, cutawayEnabled = true, explodeEnabled = false),
                    interactive = true,
                    modifier = Modifier.fillMaxSize(),
                )

                // Scientific legend badge top-start
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC06101E),
                    border = BorderStroke(0.8.dp, HairlineCyan),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LegendDot("کانون", Color(0xFFFF5238))
                        LegendDot("مرکز سطحی", WarningAmber)
                    }
                }

                // Real-time phenomenon badge bottom-center
                if (sBlockedNow || pInInnerCore) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = if (sBlockedNow) Color(0xDD3E1818) else Color(0xDD0B2E3D),
                        border = BorderStroke(
                            1.dp,
                            if (sBlockedNow) MagmaOrange else ElectricCyan,
                        ),
                    ) {
                        Text(
                            text = if (sBlockedNow && pInInnerCore) {
                                "موج P به هسته داخلی رسید • موج S در هسته خارجی مایع متوقف شد!"
                            } else if (sBlockedNow) {
                                "موج S در مرز ۲۹۰۰ کیلومتری (هسته خارجی مایع) متوقف شد — منطقه سایه فعال است"
                            } else {
                                "موج P از هسته خارجی مایع عبور کرد و وارد هسته داخلی جامد شد"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SoftWhite,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Wave Type Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WaveType.entries.forEach { wt ->
                    val selected = sceneState.waveType == wt
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectWaveType(wt) }
                            .testTag("wave_type_${wt.id}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) wt.accentColor.copy(alpha = 0.22f) else PanelNavy,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) wt.accentColor else wt.accentColor.copy(alpha = 0.3f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = when (wt) {
                                    WaveType.P_WAVE -> "موج P"
                                    WaveType.S_WAVE -> "موج S"
                                    WaveType.SURFACE_WAVE -> "سطحی"
                                    WaveType.ALL -> "همه"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) SoftWhite else wt.accentColor,
                                    fontSize = 12.sp,
                                ),
                                maxLines = 1,
                            )
                            Text(
                                text = wt.shortCode,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SecondaryText,
                                    fontSize = 9.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable Controls & Scientific Explanation
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Playback Controls + Timeline Scrubber
                item {
                    TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onTogglePlay,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wave_play_pause_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = sceneState.waveType.accentColor,
                                    contentColor = DeepSpaceNavy,
                                ),
                            ) {
                                Icon(
                                    imageVector = if (sceneState.wavePlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (sceneState.wavePlaying) "توقف" else "پخش",
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (sceneState.wavePlaying) "توقف" else "پخش شبیه‌سازی",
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
                                    .testTag("wave_restart_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Replay,
                                    contentDescription = "شروع مجدد",
                                    tint = IceBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("پیشروی موج", style = MaterialTheme.typography.labelMedium)
                            Text(
                                PersianFormat.percent(sceneState.waveTimeNormalized, useFa),
                                style = MaterialTheme.typography.labelSmall.copy(color = ElectricCyan),
                            )
                        }
                        Slider(
                            value = sceneState.waveTimeNormalized,
                            onValueChange = onSeekTime,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = sceneState.waveType.accentColor,
                                activeTrackColor = sceneState.waveType.accentColor,
                            ),
                            modifier = Modifier.testTag("wave_time_slider"),
                        )
                    }
                }

                // Scientific Model Parameters
                item {
                    TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("پارامترهای مدل مفهومی", style = MaterialTheme.typography.titleMedium)
                            MonoTag(text = "ILLUSTRATIVE", accent = WarningAmber)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "این شبیه‌سازی کاملاً آموزشی است و برای پیش‌بینی زمین‌لرزه واقعی یا محاسبات دقیق مهندسی کاربرد ندارد.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText),
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("عمق کانون (Hypocenter)", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "${PersianFormat.int(sceneState.sourceDepthKm.toInt(), useFa)} کیلومتر",
                                style = MaterialTheme.typography.labelMedium.copy(color = MagmaOrange, fontWeight = FontWeight.Bold),
                            )
                        }
                        Slider(
                            value = sceneState.sourceDepthKm,
                            onValueChange = onSetDepth,
                            valueRange = 5f..600f,
                            colors = SliderDefaults.colors(thumbColor = MagmaOrange, activeTrackColor = MagmaOrange),
                            modifier = Modifier.testTag("wave_depth_slider"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("بزرگی نمایشی (مقیاس بصری)", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "M ${PersianFormat.float(sceneState.illustrativeMagnitude, 1, useFa)}",
                                style = MaterialTheme.typography.labelMedium.copy(color = WarningAmber, fontWeight = FontWeight.Bold),
                            )
                        }
                        Slider(
                            value = sceneState.illustrativeMagnitude,
                            onValueChange = onSetMagnitude,
                            valueRange = 4.0f..8.0f,
                            colors = SliderDefaults.colors(thumbColor = WarningAmber, activeTrackColor = WarningAmber),
                            modifier = Modifier.testTag("wave_magnitude_slider"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("سرعت پخش انیمیشن", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "${PersianFormat.float(sceneState.waveSpeed, 1, useFa)}×",
                                style = MaterialTheme.typography.labelMedium.copy(color = ElectricCyan, fontWeight = FontWeight.Bold),
                            )
                        }
                        Slider(
                            value = sceneState.waveSpeed,
                            onValueChange = onSetSpeed,
                            valueRange = 0.4f..2.2f,
                            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan),
                            modifier = Modifier.testTag("wave_speed_slider"),
                        )
                    }
                }

                // Active Wave Explanation Panel
                item {
                    TechnicalPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = sceneState.waveType.accentColor.copy(alpha = 0.5f),
                    ) {
                        val (title, body, speedLabel) = when (sceneState.waveType) {
                            WaveType.P_WAVE -> Triple(
                                "مشاهده موج P (فشاری / طولی)",
                                "امواج P سریع‌ترین امواج لرزه‌ای هستند و ذرات سنگ را در راستای انتشار فشرده و منبسط می‌کنند. همان‌طور که در مدل سه‌بعدی می‌بینید، موج P از پوسته، گوشته، هسته خارجی مایع و هسته داخلی جامد عبور می‌کند. سرعت نمایشی مدل: حدود ۸.۲ کیلومتر بر ثانیه.",
                                "P ≈ ${PersianFormat.float(SeismicWaveSimulation.ILLUSTRATIVE_P_SPEED_KMS, 1, useFa)} km/s (نمایشی)",
                            )
                            WaveType.S_WAVE -> Triple(
                                "مشاهده موج S (برشی / عرضی)",
                                "امواج S ارتعاش عمود بر جهت حرکت دارند و فقط در محیط‌های جامد منتشر می‌شوند. هنگامی که این موج به مرز ۲۹۰۰ کیلومتری (هسته خارجی مایع) می‌رسد، به‌طور کامل متوقف می‌شود و در سوی دیگر زمین منطقه سایه موج S (${SeismicWaveSimulation.sWaveShadowZoneLabel()}) را می‌سازد.",
                                "S ≈ ${PersianFormat.float(SeismicWaveSimulation.ILLUSTRATIVE_S_SPEED_KMS, 1, useFa)} km/s (نمایشی)",
                            )
                            WaveType.SURFACE_WAVE -> Triple(
                                "مشاهده امواج سطحی (لاو و رایلی)",
                                "این امواج در نزدیکی سطح زمین و از مرکز سطحی (Epicenter) به اطراف گسترش می‌یابند. گرچه کندتر از امواج P و S هستند، معمولاً بیشترین دامنه لرزش احساس‌شده در سطح زمین را ایجاد می‌کنند.",
                                "L/R ≈ ${PersianFormat.float(SeismicWaveSimulation.ILLUSTRATIVE_SURFACE_SPEED_KMS, 1, useFa)} km/s (نمایشی)",
                            )
                            WaveType.ALL -> Triple(
                                "مقایسه هم‌زمان هر سه موج لرزه‌ای",
                                "تفاوت سرعت و مسیر حرکت امواج را هم‌زمان مقایسه کنید: موج آبی (P) از هسته‌ها عبور می‌کند و زودتر به آن سوی زمین می‌رسد؛ موج نارنجی (S) پشت مرز هسته خارجی مایع متوقف می‌شود؛ و حلقه‌های کهربایی سطحی روی پوسته حرکت می‌کنند.",
                                "مقایسه مفهومی",
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        MonoTag(text = speedLabel, accent = sceneState.waveType.accentColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(body, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "نکته: کانون (نقطه قرمز درون زمین) محل آغاز گسیختگی است و مرکز سطحی (حلقه طلایی روی سطح) تصویر عمودی آن روی پوسته زمین است.",
                            style = MaterialTheme.typography.bodySmall.copy(color = IceBlue),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = SoftWhite,
                fontSize = 10.sp,
            ),
        )
    }
}
