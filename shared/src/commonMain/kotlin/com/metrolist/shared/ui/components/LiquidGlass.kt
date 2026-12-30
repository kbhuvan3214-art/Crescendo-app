package com.metrolist.shared.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal expect fun createLiquidGlassShaderBrush(
    width: Float,
    height: Float,
    cornerRadiusPx: Float,
    scrimColor: Color,
): Brush?

/**
 * Applies real translucent light-refracting Liquid Glass surface treatment.
 *
 * - On Android 13+ (API 33+): uses an AGSL `RuntimeShader` behind the content for real
 *   curved-edge light refraction, chromatic RGB rim dispersion, and `KitInner` specular lips
 *   over a translucent glass interior so underlying artwork/content shines through.
 * - On older/low-end devices (API 24-32), Desktop, and iOS: uses cached GPU gradients in
 *   `drawWithCache` (zero per-frame allocations, zero RenderEffect crashes).
 */
fun Modifier.liquidGlass(
    scrimColor: Color = Color.White.copy(alpha = 0.12f),
    @Suppress("UNUSED_PARAMETER") blurRadius: Float = 30f,
    cornerRadiusDp: Float = 16f,
): Modifier =
    composed {
        this.drawWithCache {
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val radiusPx = cornerRadiusDp.dp.toPx().coerceAtMost(minOf(w, h) * 0.5f)
            val glassTint =
                if (scrimColor.alpha > 0.32f) {
                    scrimColor.copy(alpha = 0.24f)
                } else {
                    scrimColor
                }
            val agslBrush = createLiquidGlassShaderBrush(w, h, radiusPx, glassTint)

            val fillBrush =
                Brush.verticalGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            glassTint,
                            Color.Black.copy(alpha = 0.18f),
                        ),
                )
            val sheenBrush =
                Brush.linearGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.09f),
                        ),
                    start = Offset.Zero,
                    end = Offset(w, h),
                )
            val topRimBrush =
                Brush.horizontalGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.12f),
                        ),
                )
            val bottomRimBrush =
                Brush.horizontalGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = 0.05f),
                            Color.White.copy(alpha = 0.32f),
                            Color.White.copy(alpha = 0.05f),
                        ),
                )
            val topStrokePx = 1.5.dp.toPx()
            val bottomStrokePx = 1.dp.toPx()

            onDrawWithContent {
                if (agslBrush != null) {
                    drawRect(brush = agslBrush)
                } else {
                    drawRect(brush = fillBrush)
                    drawRect(brush = sheenBrush)
                }

                drawContent()

                if (agslBrush == null) {
                    drawLine(
                        brush = topRimBrush,
                        start = Offset(0f, topStrokePx * 0.5f),
                        end = Offset(w, topStrokePx * 0.5f),
                        strokeWidth = topStrokePx,
                    )
                    drawLine(
                        brush = bottomRimBrush,
                        start = Offset(0f, h - bottomStrokePx * 0.5f),
                        end = Offset(w, h - bottomStrokePx * 0.5f),
                        strokeWidth = bottomStrokePx,
                    )
                }
            }
        }
    }
