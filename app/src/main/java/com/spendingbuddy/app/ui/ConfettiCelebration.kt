package com.spendingbuddy.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import com.spendingbuddy.app.ui.system.PennyHaptic
import com.spendingbuddy.app.ui.system.PennyHaptics

internal const val CONFETTI_PARTICLES = 160
internal const val CONFETTI_DURATION_MS = 3400L

internal class ConfettiPiece(
    val x0: Float, val vx: Float, val vy: Float,
    val w: Float, val h: Float,
    val rot: Float, val spin: Float,
    val colorIndex: Int, val round: Boolean, val delayMs: Long
)

/** Piece position/rotation at time tMillis; null before its launch delay. */
internal fun confettiState(p: ConfettiPiece, tMillis: Long, widthPx: Float, heightPx: Float): Triple<Offset, Float, Float>? {
    if (tMillis < p.delayMs) return null
    val t = (tMillis - p.delayMs) / 1000f
    val g = 2100f
    // Pieces burst upward from bottom-centre, then fall; a little horizontal drift and flutter.
    val x = p.x0 * widthPx + p.vx * t + sin(t * 5f + p.rot) * 14f * t
    val y = heightPx - (p.vy * t - 0.5f * g * t * t)
    val alpha = (1f - t / (CONFETTI_DURATION_MS / 1000f)).coerceIn(0f, 1f)
    return Triple(Offset(x, y), p.rot + p.spin * t, alpha)
}

/** Two cannons at the bottom corners firing inward and upward, Raycast-style. */
internal fun confettiPieces(random: Random = Random(7)): List<ConfettiPiece> =
    List(CONFETTI_PARTICLES) { i ->
        val fromLeft = i % 2 == 0
        ConfettiPiece(
            x0 = if (fromLeft) 0.03f else 0.97f,
            vx = (if (fromLeft) 1f else -1f) * (350f + random.nextFloat() * 1150f),
            vy = 1500f + random.nextFloat() * 2000f,
            w = 8f + random.nextFloat() * 10f,
            h = 10f + random.nextFloat() * 14f,
            rot = random.nextFloat() * 360f,
            spin = (random.nextFloat() - 0.5f) * 900f,
            colorIndex = random.nextInt(5),
            round = random.nextFloat() < 0.35f,
            delayMs = (random.nextFloat() * 220).toLong()
        )
    }

/**
 * Full-screen Raycast-style confetti burst. Never intercepts touches.
 * Reduced motion shows a brief still sprinkle instead of motion.
 */
@Composable
fun ConfettiCelebration(play: Boolean, haptics: Boolean, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val reducedMotion = LocalReducedMotion.current
    val tokens = LocalPennyTokens.current
    val view = LocalView.current
    val currentOnFinished = rememberUpdatedState(onFinished)
    var elapsed by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(play) {
        if (!play) return@LaunchedEffect
        PennyHaptics.perform(view, PennyHaptic.Cheer, haptics)
        if (reducedMotion) {
            elapsed = 400L
            delay(500L)
            running = false
            currentOnFinished.value()
            return@LaunchedEffect
        }
        elapsed = 0L
        running = true
        val start = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            elapsed = now - start
            if (elapsed > CONFETTI_DURATION_MS) break
        }
        running = false
        currentOnFinished.value()
    }

    if (play) {
        val colors = listOf(tokens.accent, tokens.ringWeek, tokens.ringCalm, tokens.accent2, tokens.accent3)
        val pieces = remember { confettiPieces() }
        Canvas(modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val densityF = density
            pieces.forEach { p ->
                val state = confettiState(p, elapsed, w, h) ?: return@forEach
                val (pos, rotation, alpha) = state
                if (pos.y > h + 60f) return@forEach
                val color = colors[p.colorIndex].copy(alpha = alpha)
                val pw = p.w * densityF
                val ph = p.h * densityF
                rotate(rotation, pivot = pos) {
                    if (p.round) drawCircle(color, radius = pw / 2f, center = pos)
                    else drawRect(color, topLeft = Offset(pos.x - pw / 2f, pos.y - ph / 2f), size = Size(pw, ph))
                }
            }
        }
    }
}