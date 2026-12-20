package com.tuapp.asistenteinfantil.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.tuapp.asistenteinfantil.voice.Phase
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private class Star(val x: Float, val y: Float, val r: Float, val phase: Float, val speed: Int)

/**
 * Pantalla completa de Gary: fondo con estrellitas y brillo que respira, ondas de sonido,
 * y la carita (dos ojos y una boca) que cambia según lo que esté haciendo.
 */
@Composable
fun GaryFace(phase: Phase, level: Float, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "face")
    val t by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "t")

    val stars = remember {
        val rnd = Random(42)
        List(48) { Star(rnd.nextFloat(), rnd.nextFloat(), 0.6f + rnd.nextFloat() * 1.0f, rnd.nextFloat() * 6.28f, 1 + rnd.nextInt(3)) }
    }

    // Al abrir, Gary "despierta": los ojos se abren y la cara crece un poco.
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }

    // Parpadeo aleatorio (1 = ojos abiertos)
    val blink = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2200, 5200))
            blink.animateTo(0.06f, tween(80))
            blink.animateTo(1f, tween(120))
        }
    }

    val open by animateFloatAsState(
        when (phase) {
            Phase.Starting -> 0.8f; Phase.WaitingWake -> 0.6f; Phase.Listening -> 1f
            Phase.Thinking -> 0.75f; Phase.Speaking -> 0.9f; else -> 0.1f
        }, tween(350), label = "open"
    )
    val color by animateColorAsState(
        when (phase) {
            Phase.Starting, Phase.WaitingWake -> Color(0xFF7FA8FF)
            Phase.Listening -> Color(0xFF5CF2E0)
            Phase.Thinking -> Color(0xFFB79CFF)
            Phase.Speaking -> Color(0xFFFFF3D6)
            else -> Color(0xFF6B7391)
        }, tween(500), label = "color"
    )
    val look by animateFloatAsState(if (phase == Phase.Thinking) 1f else 0f, tween(300), label = "look")
    val speakW by animateFloatAsState(if (phase == Phase.Speaking) 1f else 0f, tween(200), label = "speakW")
    val listenW by animateFloatAsState(if (phase == Phase.Listening) 1f else 0f, tween(200), label = "listenW")
    val thinkW by animateFloatAsState(if (phase == Phase.Thinking) 1f else 0f, tween(250), label = "thinkW")
    val cheek by animateFloatAsState(
        if (phase == Phase.WaitingWake || phase == Phase.Speaking || phase == Phase.Starting) 1f else 0f, tween(400), label = "cheek"
    )
    val mouthWidth by animateFloatAsState(
        when (phase) {
            Phase.WaitingWake -> 0.20f; Phase.Starting -> 0.18f; Phase.Listening -> 0.15f
            Phase.Thinking -> 0.10f; Phase.Speaking -> 0.17f; else -> 0.14f
        }, tween(300), label = "mouthWidth"
    )
    val smile by animateFloatAsState(
        when (phase) {
            Phase.WaitingWake -> 0.035f; Phase.Starting -> 0.03f; Phase.Listening -> 0.012f
            Phase.Speaking -> 0.012f; else -> 0f
        }, tween(300), label = "smile"
    )
    val lvl by animateFloatAsState(level, tween(90), label = "level")

    Canvas(modifier) {
        val m = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        val twoPi = (2.0 * PI).toFloat()
        val faceCenter = Offset(cx, cy)

        // ---- fondo: brillos que respiran y derivan lentamente ----
        val breathe = 0.5f + 0.5f * sin(t * twoPi)
        drawCircle(
            Brush.radialGradient(listOf(color.copy(alpha = 0.16f + 0.07f * breathe), Color.Transparent), center = Offset(cx, cy - m * 0.05f), radius = m * 0.85f),
            radius = m * 0.85f, center = Offset(cx, cy - m * 0.05f)
        )
        val drift = Offset(cx + cos(t * twoPi) * m * 0.22f, cy + sin(t * twoPi) * m * 0.30f + m * 0.15f)
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFF7C8CFF).copy(alpha = 0.10f), Color.Transparent), center = drift, radius = m * 0.6f),
            radius = m * 0.6f, center = drift
        )

        // ---- estrellitas que titilan ----
        stars.forEach { s ->
            val a = 0.12f + 0.38f * (0.5f + 0.5f * sin(t * twoPi * s.speed + s.phase))
            drawCircle(Color.White.copy(alpha = a), radius = m * 0.0022f * s.r, center = Offset(s.x * size.width, s.y * size.height))
        }

        // ---- ondas: al escuchar reaccionan a tu voz; al hablar son suaves ----
        val ringStrength = listenW * (0.40f + lvl * 0.9f) + speakW * 0.45f
        if (ringStrength > 0.01f) {
            for (i in 0 until 3) {
                val p = (t * 2f + i / 3f) % 1f
                drawCircle(
                    color.copy(alpha = ((1f - p) * 0.30f * ringStrength).coerceIn(0f, 1f)),
                    radius = m * (0.30f + 0.46f * p), center = faceCenter,
                    style = Stroke(width = m * 0.004f)
                )
            }
        }

        // ---- carita ----
        val e = enter.value
        val bob = sin(t * twoPi) * m * 0.008f
        withTransform({ scale(0.86f + 0.14f * e, 0.86f + 0.14f * e, pivot = faceCenter) }) {
            val ew = m * 0.17f
            val eh = (m * 0.24f * open * blink.value * e * (1f + lvl * 0.15f * listenW)).coerceAtLeast(m * 0.012f)
            val dx = look * sin(t * twoPi) * m * 0.035f
            val dy = -look * m * 0.02f
            val eyeY = cy - m * 0.10f + bob
            val glow = 0.12f + lvl * 0.30f * listenW
            val g = m * 0.03f * (1f + lvl * 1.5f * listenW)

            fun eye(centerX: Float) {
                val ex = centerX + dx
                val ey = eyeY + dy
                drawRoundRect(
                    color.copy(alpha = glow),
                    topLeft = Offset(ex - ew / 2f - g, ey - eh / 2f - g),
                    size = Size(ew + 2f * g, eh + 2f * g),
                    cornerRadius = CornerRadius(min(ew + 2f * g, eh + 2f * g) / 2f)
                )
                drawRoundRect(
                    color,
                    topLeft = Offset(ex - ew / 2f, ey - eh / 2f),
                    size = Size(ew, eh),
                    cornerRadius = CornerRadius(min(ew, eh) / 2f)
                )
                if (eh > ew * 0.5f) {
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = ew * 0.11f, center = Offset(ex + ew * 0.14f, ey - eh * 0.22f))
                }
            }
            eye(cx - m * 0.21f)
            eye(cx + m * 0.21f)

            // mejillas
            val mouthY = cy + m * 0.17f + bob
            if (cheek > 0.01f) {
                val ca = Color(0xFFFF7FA8).copy(alpha = 0.22f * cheek)
                drawOval(ca, topLeft = Offset(cx - m * 0.31f - m * 0.04f, mouthY - m * 0.03f), size = Size(m * 0.08f, m * 0.04f))
                drawOval(ca, topLeft = Offset(cx + m * 0.31f - m * 0.04f, mouthY - m * 0.03f), size = Size(m * 0.08f, m * 0.04f))
            }

            // boca
            val speak = abs(sin(t * twoPi * 4f)) * 0.65f + abs(sin(t * twoPi * 7f + 1f)) * 0.35f
            val openM = 0.018f + speakW * speak * 0.11f + listenW * (0.01f + lvl * 0.07f)
            val w = mouthWidth * m
            val topCtrl = mouthY + 2f * smile * m
            val botCtrl = mouthY + 2f * (smile + openM) * m
            val mouth = Path().apply {
                moveTo(cx - w / 2f, mouthY)
                quadraticBezierTo(cx, topCtrl, cx + w / 2f, mouthY)
                quadraticBezierTo(cx, botCtrl, cx - w / 2f, mouthY)
                close()
            }
            drawPath(mouth, color)
            drawPath(mouth, color, style = Stroke(width = m * 0.014f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        // ---- pensando: tres puntitos que botan ----
        if (thinkW > 0.01f) {
            for (i in 0 until 3) {
                val hop = abs(sin(t * twoPi * 2f + i * 0.9f)) * m * 0.025f
                drawCircle(
                    color.copy(alpha = 0.85f * thinkW), radius = m * 0.011f,
                    center = Offset(cx + (i - 1) * m * 0.05f, cy + m * 0.33f - hop)
                )
            }
        }
    }
}
