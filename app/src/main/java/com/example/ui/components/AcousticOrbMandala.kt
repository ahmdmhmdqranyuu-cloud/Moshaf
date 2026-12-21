package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas geometric Islamic 8-point acoustic mandala that breathes silently
 * behind the blank canvas before recitation starts and ripples with voice activity.
 */
@Composable
fun AcousticMandalaCanvas(
    statusColor: Color,
    isActiveSpeech: Boolean,
    isErrorHalted: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "mandala")

    val slowRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActiveSpeech) 18_000 else 44_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slowRotation"
    )

    val breath by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = if (isActiveSpeech) 1.08f else 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    isErrorHalted -> 680
                    isActiveSpeech -> 920
                    else -> 2_400
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val ripplePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActiveSpeech) 1_400 else 3_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripplePhase"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.34f * breath

        // Ambient glow pool
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    statusColor.copy(alpha = if (isActiveSpeech) 0.24f else 0.14f),
                    statusColor.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                center = center,
                radius = size.minDimension * 0.52f
            ),
            radius = size.minDimension * 0.52f,
            center = center
        )

        // Expanding acoustic ripple rings
        for (i in 0..1) {
            val phase = (ripplePhase + i * 0.5f) % 1f
            val ringRadius = baseRadius * (0.95f + phase * 0.58f)
            val ringAlpha = (1f - phase) * if (isActiveSpeech) 0.42f else 0.20f
            drawCircle(
                color = statusColor.copy(alpha = ringAlpha),
                radius = ringRadius,
                center = center,
                style = Stroke(width = if (isErrorHalted) 2.2f else 1.4f)
            )
        }

        // Rotating Islamic 8-point Rub el Hizb star geometry (two overlapped rotated squares)
        rotate(degrees = slowRotation, pivot = center) {
            val starSize = baseRadius * 1.42f
            val half = starSize / 2f
            val squareColor = statusColor.copy(alpha = 0.26f)
            val stroke = Stroke(width = 1.4f)
            drawRect(
                color = squareColor,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(starSize, starSize),
                style = stroke
            )
            rotate(degrees = 45f, pivot = center) {
                drawRect(
                    color = squareColor,
                    topLeft = Offset(center.x - half, center.y - half),
                    size = Size(starSize, starSize),
                    style = stroke
                )
            }
        }

        // Inner petal acoustic wave ring
        val wavePoints = 48
        val wavePath = Path()
        val amplitude = if (isActiveSpeech) baseRadius * 0.085f else baseRadius * 0.025f
        for (i in 0..wavePoints) {
            val angle = (i.toFloat() / wavePoints) * 2.0 * PI
            val harmonic = sin(angle * 8.0 + ripplePhase * 2.0 * PI).toFloat()
            val r = baseRadius * 0.78f + harmonic * amplitude
            val x = center.x + cos(angle).toFloat() * r
            val y = center.y + sin(angle).toFloat() * r
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        wavePath.close()
        drawPath(
            path = wavePath,
            color = statusColor.copy(alpha = if (isActiveSpeech) 0.58f else 0.34f),
            style = Stroke(width = 2.0f)
        )

        // Core delicate ring
        drawCircle(
            color = statusColor.copy(alpha = 0.45f),
            radius = baseRadius * 0.52f,
            center = center,
            style = Stroke(width = 1.2f)
        )
    }
}
