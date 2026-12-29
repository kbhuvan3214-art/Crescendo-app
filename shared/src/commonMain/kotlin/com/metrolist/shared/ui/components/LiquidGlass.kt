package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Applies Crescendo's liquid glass surface treatment across all KMP platforms.
 * Uses a translucent frosted scrim and a refractive top-edge highlight without
 * blurring child text or risking OEM RenderEffect crashes on older/restricted GPUs.
 */
fun Modifier.liquidGlass(
    scrimColor: Color = Color.Black.copy(alpha = 0.85f),
    @Suppress("UNUSED_PARAMETER") blurRadius: Float = 30f,
): Modifier =
    composed {
        this
            .background(scrimColor)
            .drawWithContent {
                drawContent()
                drawLine(
                    brush =
                        Brush.horizontalGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = 0.0f),
                                    Color.White.copy(alpha = 0.4f),
                                    Color.White.copy(alpha = 0.0f),
                                ),
                        ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2.dp.toPx(),
                )
            }
    }
