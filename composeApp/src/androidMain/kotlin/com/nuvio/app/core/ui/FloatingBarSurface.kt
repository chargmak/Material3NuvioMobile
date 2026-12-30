package com.nuvio.app.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** The floating bar's tonal container. The glow setting adds an accent light along its top edge. */
@Composable
internal fun FloatingBarSurface(modifier: Modifier = Modifier, glowStrength: Float = 1f) {
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    val glow = MaterialTheme.colorScheme.primary
    Box(
        modifier.drawWithCache {
            val light = Brush.verticalGradient(listOf(glow.copy(alpha = 0.14f), glow.copy(alpha = 0f)))
            val edge = Brush.verticalGradient(listOf(glow.copy(alpha = 0.5f), glow.copy(alpha = 0.04f)))
            val width = 1.dp.toPx()
            onDrawBehind {
                drawRect(container)
                if (glowStrength <= 0f) return@onDrawBehind
                drawRect(light, alpha = glowStrength)
                drawRoundRect(
                    brush = edge,
                    topLeft = Offset(width / 2, width / 2),
                    size = Size(size.width - width, size.height - width),
                    cornerRadius = CornerRadius((size.height - width) / 2),
                    style = Stroke(width),
                    alpha = glowStrength,
                )
            }
        },
    )
}
