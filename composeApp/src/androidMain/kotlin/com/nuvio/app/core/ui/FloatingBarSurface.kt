package com.nuvio.app.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush

/** The floating bar's tonal container. The glow setting adds a soft accent light from its top edge. */
@Composable
internal fun FloatingBarSurface(modifier: Modifier = Modifier, glowStrength: Float = 1f) {
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    val glow = MaterialTheme.colorScheme.primary
    Box(
        modifier.drawWithCache {
            val light = Brush.verticalGradient(listOf(glow.copy(alpha = 0.14f), glow.copy(alpha = 0f)))
            onDrawBehind {
                drawRect(container)
                if (glowStrength > 0f) drawRect(light, alpha = glowStrength)
            }
        },
    )
}
