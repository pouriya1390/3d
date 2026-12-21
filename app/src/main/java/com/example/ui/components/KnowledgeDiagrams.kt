package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.KnowledgeDiagramType
import com.example.ui.theme.CrustColor
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineCyan
import com.example.ui.theme.InnerCoreColor
import com.example.ui.theme.MagmaOrange
import com.example.ui.theme.MantleColor
import com.example.ui.theme.OuterCoreColor
import com.example.ui.theme.VoidAbyss
import com.example.ui.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KnowledgeDiagramView(
    type: KnowledgeDiagramType,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "diagram_anim")
    val animPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) 9000 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "diagram_phase",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(VoidAbyss.copy(alpha = 0.86f))
            .border(1.dp, HairlineCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        when (type) {
            KnowledgeDiagramType.EARTH_LAYERS -> {
                val r = size.height * 0.41f
                drawCircle(CrustColor, r, Offset(cx, cy))
                drawCircle(MantleColor, r * 0.86f, Offset(cx, cy))
                drawCircle(OuterCoreColor, r * 0.53f, Offset(cx, cy))
                drawCircle(InnerCoreColor, r * 0.24f, Offset(cx, cy))
                // Cutaway guide lines
                drawLine(Color.White.copy(alpha = 0.5f), Offset(cx, cy), Offset(cx + r, cy), 1.5f)
                drawLine(Color.White.copy(alpha = 0.5f), Offset(cx, cy), Offset(cx, cy - r), 1.5f)
            }

            KnowledgeDiagramType.P_WAVE_MOTION -> {
                // Longitudinal compression dots moving parallel to propagation
                val rows = 5
                val cols = 14
                val padX = size.width * 0.1f
                val spanX = size.width * 0.8f
                val padY = size.height * 0.2f
                val spanY = size.height * 0.6f
                for (r in 0 until rows) {
                    val y = padY + (spanY / (rows - 1)) * r
                    for (c in 0 until cols) {
                        val baseX = padX + (spanX / (cols - 1)) * c
                        val wave = sin(c * 0.85f - animPhase) * 9.dp.toPx()
                        val density = 0.5f + 0.5f * cos(c * 0.85f - animPhase)
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.45f + 0.5f * density),
                            radius = (2.6f + 1.8f * density).dp.toPx(),
                            center = Offset(baseX + wave, y),
                        )
                    }
                }
            }

            KnowledgeDiagramType.S_WAVE_MOTION -> {
                // Transverse shear wave undulating vertically while propagating horizontally
                val cols = 20
                val padX = size.width * 0.08f
                val spanX = size.width * 0.84f
                for (row in listOf(-1f, 0f, 1f)) {
                    val baseY = cy + row * 24.dp.toPx()
                    val path = Path()
                    for (c in 0 until cols) {
                        val x = padX + (spanX / (cols - 1)) * c
                        val y = baseY + sin(c * 0.65f - animPhase) * 10.dp.toPx()
                        if (c == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(MagmaOrange, 2.6.dp.toPx(), Offset(x, y))
                    }
                    drawPath(path, MagmaOrange.copy(alpha = 0.45f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            KnowledgeDiagramType.SURFACE_WAVE_MOTION -> {
                // Undulating ground profile
                val path = Path()
                val steps = 42
                val padX = size.width * 0.05f
                val spanX = size.width * 0.9f
                for (i in 0..steps) {
                    val x = padX + (spanX / steps) * i
                    val amp = 14.dp.toPx() * (0.4f + 0.6f * (i.toFloat() / steps))
                    val y = cy + sin(i * 0.45f - animPhase) * amp
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, WarningAmber, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                // Subsurface reference grid decaying downward
                for (d in 1..3) {
                    val p2 = Path()
                    val decay = 1f - d * 0.28f
                    for (i in 0..steps) {
                        val x = padX + (spanX / steps) * i
                        val y = cy + d * 14.dp.toPx() + sin(i * 0.45f - animPhase) * (10.dp.toPx() * decay)
                        if (i == 0) p2.moveTo(x, y) else p2.lineTo(x, y)
                    }
                    drawPath(p2, WarningAmber.copy(alpha = 0.45f * decay), style = Stroke(1.3.dp.toPx()))
                }
            }

            KnowledgeDiagramType.SHADOW_ZONE -> {
                val r = size.height * 0.42f
                drawCircle(MantleColor.copy(alpha = 0.3f), r, Offset(cx, cy))
                drawCircle(OuterCoreColor.copy(alpha = 0.72f), r * 0.54f, Offset(cx, cy))
                drawCircle(InnerCoreColor, r * 0.24f, Offset(cx, cy))
                // Epicenter at top
                val epi = Offset(cx, cy - r)
                drawCircle(WarningAmber, 4.5.dp.toPx(), epi)
                // S-wave rays deflected/stopped at Outer Core boundary
                listOf(-1f, 1f).forEach { dir ->
                    val hit = Offset(cx + dir * r * 0.45f, cy - r * 0.29f)
                    drawLine(MagmaOrange, epi, hit, strokeWidth = 2.4.dp.toPx())
                    drawCircle(Color(0xFFFF4040), 3.5.dp.toPx(), hit)
                    // Non-core ray curving around outer core
                    val outerHit = Offset(cx + dir * r * 0.96f, cy + r * 0.24f)
                    drawLine(MagmaOrange.copy(alpha = 0.65f), epi, outerHit, strokeWidth = 1.6.dp.toPx())
                }
                // Highlight shadow arc at bottom
                drawArc(
                    color = Color(0xFFFF4D5A).copy(alpha = 0.6f),
                    startAngle = 22f,
                    sweepAngle = 136f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            KnowledgeDiagramType.FOCUS_EPICENTER -> {
                val surfaceY = size.height * 0.30f
                val hypoY = size.height * 0.74f
                drawLine(CrustColor, Offset(size.width * 0.08f, surfaceY), Offset(size.width * 0.92f, surfaceY), 4.dp.toPx())
                drawLine(WarningAmber, Offset(cx, surfaceY), Offset(cx, hypoY), 2.dp.toPx())
                val pulseR = 8.dp.toPx() + (sin(animPhase) * 0.5f + 0.5f) * 18.dp.toPx()
                drawCircle(ElectricCyan.copy(alpha = 0.32f), pulseR, Offset(cx, hypoY), style = Stroke(2.dp.toPx()))
                drawCircle(MagmaOrange, 6.dp.toPx(), Offset(cx, hypoY))
                drawCircle(WarningAmber, 5.dp.toPx(), Offset(cx, surfaceY))
            }

            KnowledgeDiagramType.SEISMOGRAPH_READING -> {
                val path = Path()
                val steps = 80
                val padX = size.width * 0.06f
                val spanX = size.width * 0.88f
                for (i in 0..steps) {
                    val f = i.toFloat() / steps
                    val x = padX + spanX * f
                    val amp = when {
                        f < 0.22f -> 2f
                        f < 0.48f -> 10f
                        f < 0.70f -> 22f
                        else -> 34f
                    }
                    val y = cy + sin(i * 1.15f - animPhase * 0.7f) * amp * (if (f > 0.88f) 0.5f else 1f)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, ElectricCyan, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}
