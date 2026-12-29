package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Wraps player artwork in Crescendo's spinning vinyl record presentation with a
 * subtle radial groove vignette and center spindle hole.
 */
@Composable
fun SpinningVinylBox(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    var rotation by remember { mutableFloatStateOf(0f) }
    var lastUpdate by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isPlaying, enabled) {
        if (isPlaying && enabled) {
            lastUpdate = withFrameMillis { it }
            while (true) {
                withFrameMillis { frameTime ->
                    val delta = frameTime - lastUpdate
                    rotation = (rotation + (delta * 360f / 10000f)) % 360f
                    lastUpdate = frameTime
                }
            }
        }
    }

    Box(
        modifier =
            modifier.graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                if (enabled) {
                    rotationZ = rotation
                    shape = CircleShape
                    clip = true
                }
            },
    ) {
        content()
        if (enabled) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            brush =
                                Brush.radialGradient(
                                    colors =
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Black.copy(alpha = 0.75f),
                                        ),
                                ),
                        ),
            ) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .fillMaxSize(0.15f)
                            .background(Color.Black, CircleShape)
                            .background(
                                brush =
                                    Brush.radialGradient(
                                        colors =
                                            listOf(
                                                MaterialTheme.colorScheme.surfaceVariant,
                                                Color.DarkGray,
                                            ),
                                    ),
                                shape = CircleShape,
                            ),
                )
            }
        }
    }
}
