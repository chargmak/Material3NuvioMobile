package com.nuvio.app.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import kotlin.math.floor

private const val FrameCount = 60f

/** The determinate indicator turns back by 180 degrees over its range, so this nets one full turn. */
private const val RotationPerCycle = 540f

/** Starts and ends on the same shape so the loop has no seam. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val LoadingShapes by lazy {
    listOf(
        MaterialShapes.SoftBurst,
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Pill,
        MaterialShapes.SoftBurst,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NuvioLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    size: Dp = NuvioTokens.Space.s40,
    active: Boolean = LocalScreenActive.current,
) {
    val accentBrush = MaterialTheme.themePalette.accentBrush()
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        val frame = rememberLoadingIndicatorFrame(active)
        LoadingIndicator(
            progress = { loadingMorphProgress(frame.value / FrameCount) },
            modifier = Modifier
                .fillMaxSize()
                .clearAndSetSemantics {}
                .then(if (color == Color.Unspecified) Modifier.gradientMask(accentBrush) else Modifier)
                .graphicsLayer {
                    val progress = frame.value / FrameCount
                    rotationZ = progress * RotationPerCycle +
                        (loadingMorphProgress(progress) - progress) * 180f
                },
            color = if (color == Color.Unspecified) Color.White else color,
            polygons = LoadingShapes,
        )
    }
}

/** Eases each shape change on its own, so every shape settles for a moment before the next one. */
private fun loadingMorphProgress(progress: Float): Float {
    val steps = LoadingShapes.size - 1
    val position = progress.coerceIn(0f, 1f) * steps
    val step = floor(position).coerceAtMost(steps - 1f)
    return (step + NuvioTokens.Motion.standard.transform(position - step)) / steps
}

@Composable
internal fun rememberLoadingIndicatorFrame(active: Boolean): State<Float> =
    if (active) {
        rememberInfiniteTransition(label = "loading_indicator").animateFloat(
            initialValue = 0f,
            targetValue = 60f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 2000, easing = LinearEasing)),
            label = "loading_frame",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
