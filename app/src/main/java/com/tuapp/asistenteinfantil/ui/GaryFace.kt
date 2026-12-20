package com.tuapp.asistenteinfantil.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.tuapp.asistenteinfantil.voice.Phase
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Carita de Gary: dos ojos y una boca que cambian según lo que esté haciendo. */
@Composable
fun GaryFace(phase: Phase, level: Float, modifier: Modifier = Modifier, onTap: () -> Unit = {}) {
    val infinite = rememberInfiniteTransition(label = "face")
    val t by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "t")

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

    Canvas(modifier.clickable(onClick = onTap)) {
        val m = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        val twoPi = (2.0 * PI).toFloat()

        // ---- ojos ----
        val ew = m * 0.17f
        val eh = (m * 0.24f * open * blink.value * (1f + lvl * 0.15f * listenW)).coerceAtLeast(m * 0.012f)
        val dx = look * sin(t * twoPi) * m * 0.035f
        val dy = -look * m * 0.02f
        val eyeY = cy - m * 0.10f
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

        // ---- boca ----
        val speak = abs(sin(t * twoPi * 4f)) * 0.65f + abs(sin(t * twoPi * 7f + 1f)) * 0.35f
        val openM = 0.018f + speakW * speak * 0.11f + listenW * (0.01f + lvl * 0.07f)
        val w = mouthWidth * m
        val mouthY = cy + m * 0.17f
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
}
