package com.metrolist.shared.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Applies Crescendo's skeuomorphic button effect with 3D drop shadows and a press-down scale animation.
 */
fun Modifier.skeuomorphicButton(
    interactionSource: InteractionSource,
): Modifier =
    composed {
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.92f else 1f,
            label = "skeuomorphicButtonScale",
        )
        val shadowAlpha = if (isPressed) 0f else 0.5f

        this
            .scale(scale)
            .graphicsLayer {
                shadowElevation = if (isPressed) 0f else 8f
                ambientShadowColor = Color.Black.copy(alpha = shadowAlpha)
                spotShadowColor = Color.Black.copy(alpha = shadowAlpha)
            }
    }
