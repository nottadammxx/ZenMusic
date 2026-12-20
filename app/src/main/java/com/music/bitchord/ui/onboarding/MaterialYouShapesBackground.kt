package com.music.bitchord.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Backdrop for the welcome pages: soft expressive shapes (a scalloped cookie, a
 * flower, a pill, a clover, a squircle, a dot) that drift, turn and breathe
 * forever, and glide to a new arrangement with a spring when the page changes.
 *
 * Every colour comes from the theme, so on Android 12+ the whole page follows
 * the wallpaper (Material You) and in light or dark alike.
 */
@Composable
internal fun MaterialYouShapesBackground(page: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme

    val transition = rememberInfiniteTransition(label = "zenShapes")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(70_000, easing = LinearEasing)),
        label = "spin",
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(4_600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe",
    )
    // Springy on purpose: it overshoots a little and settles, like the expressive motion.
    val shift by animateFloatAsState(
        targetValue = if (page == 0) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 70f),
        label = "shift",
    )

    val blobs = remember(scheme.primaryContainer, scheme.secondaryContainer, scheme.tertiaryContainer, scheme.primary, scheme.secondary, scheme.tertiary) {
        listOf(
            Blob(lobed(9, 0.06f), scheme.primaryContainer, 0.46f, 0.88f, 0.20f, 0.10f, 0.30f, 1f, 0.00f),
            Blob(lobed(6, 0.16f), scheme.tertiaryContainer, 0.30f, 0.12f, 0.56f, 0.92f, 0.60f, -1f, 0.25f),
            Blob(pill(), scheme.secondaryContainer, 0.34f, 0.80f, 0.80f, 0.30f, 0.86f, 1f, 0.50f),
            Blob(circle(), scheme.primary.copy(alpha = 0.35f), 0.12f, 0.30f, 0.32f, 0.78f, 0.12f, 0f, 0.75f),
            Blob(squircle(), scheme.tertiary.copy(alpha = 0.30f), 0.16f, 0.58f, 0.52f, 0.46f, 0.42f, 2f, 0.10f),
            Blob(lobed(4, 0.22f), scheme.secondary.copy(alpha = 0.35f), 0.20f, 0.18f, 0.90f, 0.86f, 0.34f, -1f, 0.60f),
        )
    }

    Canvas(modifier.fillMaxSize().background(scheme.background)) {
        val w = size.width
        val h = size.height
        val twoPi = (2.0 * PI).toFloat()
        for (b in blobs) {
            val cx = (b.x0 + (b.x1 - b.x0) * shift) * w + sin(twoPi * (drift + b.phase)) * 0.05f * w
            val cy = (b.y0 + (b.y1 - b.y0) * shift) * h + cos(twoPi * (drift + b.phase)) * 0.03f * h
            val radius = b.radius * w * breathe
            withTransform({
                translate(cx, cy)
                rotate(spin * b.spin, Offset.Zero)
                scale(radius, radius, Offset.Zero)
            }) {
                drawPath(b.path, b.color)
            }
        }
    }
}

private class Blob(
    val path: Path,
    val color: Color,
    /** Radius as a fraction of the width. */
    val radius: Float,
    val x0: Float,
    val y0: Float,
    val x1: Float,
    val y1: Float,
    /** Whole turns per 70 s cycle (whole, so the loop never jumps); negative turns the other way. */
    val spin: Float,
    val phase: Float,
)

/** A unit-radius outline with [lobes] scallops of relative [depth]. */
private fun lobed(lobes: Int, depth: Float, steps: Int = 180): Path {
    val path = Path()
    for (i in 0..steps) {
        val t = i.toFloat() / steps * (2.0 * PI).toFloat()
        val r = 1f + depth * cos(lobes * t)
        val x = r * cos(t)
        val y = r * sin(t)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun circle(): Path = Path().apply { addOval(Rect(-1f, -1f, 1f, 1f)) }

private fun squircle(): Path = Path().apply {
    addRoundRect(RoundRect(-1f, -1f, 1f, 1f, CornerRadius(0.42f, 0.42f)))
}

private fun pill(): Path = Path().apply {
    addRoundRect(RoundRect(-1f, -0.45f, 1f, 0.45f, CornerRadius(0.45f, 0.45f)))
}
