package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PawPrintMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primaryColor: Color,
    accentColor: Color,
    cutoutColor: Color = Color.Transparent,
    animatePulse: Boolean = false
) {
    val scale = if (animatePulse) {
        val transition = rememberInfiniteTransition(label = "paw_pulse")
        val animScale by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "paw_scale"
        )
        animScale
    } else {
        1f
    }

    val rotation = if (animatePulse) {
        val transition = rememberInfiniteTransition(label = "paw_wiggle")
        val animRot by transition.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "paw_rotation"
        )
        animRot
    } else {
        0f
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            }
            .semantics { contentDescription = "Pawfect Match paw print logo" }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Left outer toe
        rotate(degrees = -22f, pivot = Offset(w * 0.22f, h * 0.44f)) {
            drawOval(
                color = primaryColor,
                topLeft = Offset(w * 0.13f, h * 0.31f),
                size = Size(w * 0.18f, h * 0.24f)
            )
        }
        // Left inner toe
        rotate(degrees = -8f, pivot = Offset(w * 0.38f, h * 0.27f)) {
            drawOval(
                color = primaryColor,
                topLeft = Offset(w * 0.29f, h * 0.13f),
                size = Size(w * 0.18f, h * 0.26f)
            )
        }
        // Right inner toe
        rotate(degrees = 8f, pivot = Offset(w * 0.62f, h * 0.27f)) {
            drawOval(
                color = primaryColor,
                topLeft = Offset(w * 0.53f, h * 0.13f),
                size = Size(w * 0.18f, h * 0.26f)
            )
        }
        // Right outer toe
        rotate(degrees = 22f, pivot = Offset(w * 0.78f, h * 0.44f)) {
            drawOval(
                color = primaryColor,
                topLeft = Offset(w * 0.69f, h * 0.31f),
                size = Size(w * 0.18f, h * 0.24f)
            )
        }

        // Main heart-like center pad
        val padPath = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            cubicTo(w * 0.34f, h * 0.42f, w * 0.24f, h * 0.62f, w * 0.27f, h * 0.75f)
            cubicTo(w * 0.30f, h * 0.87f, w * 0.43f, h * 0.86f, w * 0.50f, h * 0.80f)
            cubicTo(w * 0.57f, h * 0.86f, w * 0.70f, h * 0.87f, w * 0.73f, h * 0.75f)
            cubicTo(w * 0.76f, h * 0.62f, w * 0.66f, h * 0.42f, w * 0.50f, h * 0.42f)
            close()
        }
        drawPath(path = padPath, color = primaryColor)

        // Subtle leaf cutout inside main pad when cutoutColor is visible
        if (cutoutColor != Color.Transparent) {
            val leafPath = Path().apply {
                moveTo(w * 0.50f, h * 0.76f)
                cubicTo(w * 0.40f, h * 0.68f, w * 0.41f, h * 0.54f, w * 0.50f, h * 0.49f)
                cubicTo(w * 0.59f, h * 0.54f, w * 0.60f, h * 0.68f, w * 0.50f, h * 0.76f)
                close()
            }
            drawPath(path = leafPath, color = cutoutColor)
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(w * 0.49f, h * 0.56f),
                size = Size(w * 0.02f, h * 0.19f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Small terracotta heart accent between top inner toes
        val heartPath = Path().apply {
            val cx = w * 0.50f
            val cy = h * 0.16f
            val r = w * 0.065f
            moveTo(cx, cy + r * 0.9f)
            cubicTo(cx - r * 1.4f, cy - r * 0.1f, cx - r * 1.1f, cy - r * 1.2f, cx, cy - r * 0.35f)
            cubicTo(cx + r * 1.1f, cy - r * 1.2f, cx + r * 1.4f, cy - r * 0.1f, cx, cy + r * 0.9f)
            close()
        }
        drawPath(path = heartPath, color = accentColor)
    }
}
