package com.example.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Small, reusable bits of life. Every one of them stands still when the person has reduced motion on.
 */

/** A slow, calm pulse in size: for the one thing on a screen that should invite a tap. */
fun Modifier.breathing(amount: Float = 0.02f, periodMs: Int = 2600): Modifier = composed {
    if (!rememberMotionEnabled()) return@composed this
    val t = rememberInfiniteTransition(label = "breathing")
    val scale by t.animateFloat(
        initialValue = 1f, targetValue = 1f + amount,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathing_scale"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/** A gentle up-and-down drift. */
fun Modifier.floatY(amplitude: Dp = 3.dp, periodMs: Int = 3200): Modifier = composed {
    if (!rememberMotionEnabled()) return@composed this
    val t = rememberInfiniteTransition(label = "float")
    val y by t.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_y"
    )
    graphicsLayer { translationY = y * amplitude.toPx() }
}

/** A border whose colours keep flowing around the shape. Apply after the shape clip. */
fun Modifier.flowingBorder(
    shape: Shape,
    colors: List<Color>,
    width: Dp = 1.5.dp,
    periodMs: Int = 4200
): Modifier = composed {
    val motion = rememberMotionEnabled()
    val t = rememberInfiniteTransition(label = "flowing_border")
    val phase by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Restart),
        label = "flowing_border_phase"
    )
    drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        val shift = if (motion) phase else 0f
        val brush = Brush.linearGradient(
            colors = colors + colors.first(),
            start = Offset(size.width * shift, 0f),
            end = Offset(size.width * (shift + 1f), size.height),
            tileMode = TileMode.Repeated
        )
        // Half of a centred stroke is cut by the clip, so draw it twice as wide.
        drawOutline(outline, brush, style = Stroke(width = width.toPx() * 2f))
    }
}

/** A soft band of light that sweeps across the content now and then. Apply after the shape clip. */
fun Modifier.shimmer(periodMs: Int = 2400, strength: Float = 0.22f): Modifier = composed {
    if (!rememberMotionEnabled()) return@composed this
    val t = rememberInfiniteTransition(label = "shimmer")
    val phase by t.animateFloat(
        initialValue = -0.6f, targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer_phase"
    )
    drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        drawRect(
            Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = strength), Color.Transparent),
                start = Offset(w * phase, 0f),
                end = Offset(w * (phase + 0.5f), h)
            )
        )
    }
}

/** A springy little pop when something becomes chosen. */
fun Modifier.popOnSelect(selected: Boolean): Modifier = composed {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.045f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pop_on_select"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}
