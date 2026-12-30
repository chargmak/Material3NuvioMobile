package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Slider as MaterialSlider

private val TrackHeight = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    trackBrush: Brush? = null,
) {
    val state = remember(valueRange, steps) { SliderState(steps = steps, trackRange = valueRange) }
    state.value = value
    val interactionSource = remember { MutableInteractionSource() }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val colors = if (trackBrush != null) {
        SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.onSurface)
    } else {
        SliderDefaults.colors()
    }

    MaterialSlider(
        state = state,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier,
        thumb = {
            SliderDefaults.Thumb(
                interactionSource = interactionSource,
                colors = colors,
                enabled = enabled,
            )
        },
        track = { sliderState ->
            Box(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (trackBrush != null) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(TrackHeight)
                            .clip(MaterialTheme.shapes.small)
                            .graphicsLayer {
                                scaleX = if (isRtl) -1f else 1f
                                alpha = if (enabled) 1f else NuvioTokens.Opacity.disabled
                            }
                            .background(trackBrush),
                    )
                } else {
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        enabled = enabled,
                        colors = colors,
                        // Dense step counts would turn the track into a dotted line.
                        drawTick = { _, _ -> },
                    )
                }
            }
        },
    )
}
