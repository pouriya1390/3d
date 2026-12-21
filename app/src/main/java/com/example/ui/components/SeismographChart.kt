package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SeismicScenario
import com.example.data.model.SeismographPhase
import com.example.simulation.PersianFormat
import com.example.simulation.SeismogramSample
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.VoidAbyss
import com.example.ui.theme.WarningAmber

@Composable
fun SeismographChart(
    scenario: SeismicScenario,
    samples: List<SeismogramSample>,
    playheadFraction: Float,
    inspectedPhase: SeismographPhase?,
    usePersianDigits: Boolean,
    onPhaseClicked: (SeismographPhase) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(VoidAbyss.copy(alpha = 0.92f))
            .border(1.dp, HairlineCyan, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        // Header strip: Time / Amplitude axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "دامنه ارتعاش (نسبی)",
                style = MaterialTheme.typography.labelMedium.copy(color = SecondaryText),
            )
            Text(
                text = "S − P = ${PersianFormat.int((scenario.sArrivalSec - scenario.pArrivalSec).toInt(), usePersianDigits)} ثانیه",
                style = MaterialTheme.typography.labelSmall.copy(color = WarningAmber),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main live waveform canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF040D1A))
                .border(0.5.dp, HairlineCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .testTag("seismograph_canvas"),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPad = 30.dp.toPx()
                val rightPad = 10.dp.toPx()
                val topPad = 24.dp.toPx()
                val bottomPad = 22.dp.toPx()
                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val midY = topPad + chartH * 0.5f

                // Scientific grid
                val gridColor = ElectricCyan.copy(alpha = 0.08f)
                for (i in 0..4) {
                    val y = topPad + (chartH / 4f) * i
                    drawLine(gridColor, Offset(leftPad, y), Offset(size.width - rightPad, y), strokeWidth = 1f)
                }
                for (j in 0..6) {
                    val x = leftPad + (chartW / 6f) * j
                    drawLine(gridColor, Offset(x, topPad), Offset(x, topPad + chartH), strokeWidth = 1f)
                }

                // Zero baseline
                drawLine(
                    color = SecondaryText.copy(alpha = 0.35f),
                    start = Offset(leftPad, midY),
                    end = Offset(size.width - rightPad, midY),
                    strokeWidth = 1.2f,
                )

                // Phase marker helper
                fun xForTime(t: Float): Float =
                    leftPad + (t / scenario.durationSec).coerceIn(0f, 1f) * chartW

                val pX = xForTime(scenario.pArrivalSec)
                val sX = xForTime(scenario.sArrivalSec)
                val surfX = xForTime(scenario.surfaceArrivalSec)
                val headX = leftPad + playheadFraction.coerceIn(0f, 1f) * chartW

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

                // P, S, Surface vertical phase markers
                listOf(
                    Triple(pX, ElectricCyan, SeismographPhase.P_ARRIVAL),
                    Triple(sX, MagmaOrange, SeismographPhase.S_ARRIVAL),
                    Triple(surfX, WarningAmber, SeismographPhase.SURFACE_ARRIVAL),
                ).forEach { (px, color, phase) ->
                    val highlighted = inspectedPhase == phase
                    drawLine(
                        color = color.copy(alpha = if (highlighted) 0.95f else 0.58f),
                        start = Offset(px, topPad - 6.dp.toPx()),
                        end = Offset(px, topPad + chartH),
                        strokeWidth = if (highlighted) 3.2f else 1.8f,
                        pathEffect = if (highlighted) null else dashEffect,
                    )
                    drawCircle(
                        color = color,
                        radius = if (highlighted) 6.dp.toPx() else 4.dp.toPx(),
                        center = Offset(px, topPad - 6.dp.toPx()),
                    )
                }

                // S - P time interval bar at bottom of chart
                val barY = topPad + chartH + 8.dp.toPx()
                drawLine(
                    color = WarningAmber.copy(alpha = 0.72f),
                    start = Offset(pX, barY),
                    end = Offset(sX, barY),
                    strokeWidth = 2.2f,
                )
                drawCircle(ElectricCyan, 3.dp.toPx(), Offset(pX, barY))
                drawCircle(MagmaOrange, 3.dp.toPx(), Offset(sX, barY))

                // Waveform paths: dim preview behind playhead + glowing live trace up to playhead
                if (samples.size > 1) {
                    val ghostPath = Path()
                    val activePath = Path()
                    var activeStarted = false

                    samples.forEachIndexed { idx, sample ->
                        val x = xForTime(sample.timeSec)
                        val y = midY - sample.amplitude * (chartH * 0.44f)
                        if (idx == 0) {
                            ghostPath.moveTo(x, y)
                        } else {
                            ghostPath.lineTo(x, y)
                        }
                        if (x <= headX) {
                            if (!activeStarted) {
                                activePath.moveTo(x, y)
                                activeStarted = true
                            } else {
                                activePath.lineTo(x, y)
                            }
                        }
                    }

                    // Faint preview waveform
                    drawPath(
                        path = ghostPath,
                        color = ElectricCyan.copy(alpha = 0.14f),
                        style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    // Glow pass
                    if (activeStarted) {
                        drawPath(
                            path = activePath,
                            color = ElectricCyan.copy(alpha = 0.28f),
                            style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                        // Sharp active trace
                        drawPath(
                            path = activePath,
                            color = Color(0xFF8BE9F7),
                            style = Stroke(width = 2.3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }

                // Moving playhead cursor
                drawLine(
                    color = Color.White.copy(alpha = 0.72f),
                    start = Offset(headX, topPad),
                    end = Offset(headX, topPad + chartH),
                    strokeWidth = 1.5f,
                )
            }

            // Static amplitude axis labels on left side (LTR coordinates inside Box)
            Column(
                modifier = Modifier
                    .padding(start = 6.dp, top = 20.dp, bottom = 22.dp)
                    .align(Alignment.CenterStart),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("+1", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SecondaryText)
                Spacer(modifier = Modifier.height(60.dp))
                Text("0", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SecondaryText)
                Spacer(modifier = Modifier.height(60.dp))
                Text("-1", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = SecondaryText)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Time axis scale row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "۰ ثانیه",
                style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText),
            )
            Text(
                text = "زمان: ${PersianFormat.int((scenario.durationSec * playheadFraction).toInt(), usePersianDigits)} / ${PersianFormat.int(scenario.durationSec.toInt(), usePersianDigits)} ثانیه",
                style = MaterialTheme.typography.labelSmall.copy(color = ElectricCyan),
            )
            Text(
                text = "${PersianFormat.int(scenario.durationSec.toInt(), usePersianDigits)} ثانیه",
                style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive phase selector legend chips (48dp min touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SeismographPhase.entries.forEach { phase ->
                val selected = inspectedPhase == phase
                val timeSec = when (phase) {
                    SeismographPhase.P_ARRIVAL -> scenario.pArrivalSec
                    SeismographPhase.S_ARRIVAL -> scenario.sArrivalSec
                    SeismographPhase.SURFACE_ARRIVAL -> scenario.surfaceArrivalSec
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) phase.accentColor.copy(alpha = 0.22f) else PanelNavy)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) phase.accentColor else phase.accentColor.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { onPhaseClicked(phase) }
                        .testTag("phase_chip_${phase.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(phase.accentColor),
                            )
                            Text(
                                text = phase.persianLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else phase.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = "${PersianFormat.int(timeSec.toInt(), usePersianDigits)}s",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = SecondaryText,
                        )
                    }
                }
            }
        }
    }
}
