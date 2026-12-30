package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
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
 * Applies BubuOS-inspired light-refracting Liquid Glass surface treatment.
 *
 * - On Android 13+ (API 33+): uses an AGSL `RuntimeShader` behind the content for real
 *   optical edge refraction, chromatic RGB rim dispersion, and `KitInner` specular lips.
 * - On low-end / older devices (API 24-32), Desktop, and iOS: uses cached GPU gradients in
 *   `drawWithCache` with zero offscreen RenderEffect allocations or OEM `nativePtr` crashes.
 */
fun Modifier.liquidGlass(
    scrimColor: Color = Color(0xFF141416).copy(alpha = 0.78f),
    @Suppress("UNUSED_PARAMETER") blurRadius: Float = 30f,
    cornerRadiusDp: Float = 16f,
): Modifier =
    composed {
        this
            .background(scrimColor)
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val radiusPx = cornerRadiusDp.dp.toPx().coerceAtMost(minOf(w, h) * 0.5f)
                val agslBrush = createLiquidGlassShaderBrush(w, h, radiusPx, scrimColor)

                val sheenBrush =
                    Brush.linearGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.07f),
                            ),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                val topRimBrush =
                    Brush.horizontalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.10f),
                            ),
                    )
                val bottomRimBrush =
                    Brush.horizontalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.04f),
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.04f),
                            ),
                    )
                val innerGlowBrush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.11f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.05f),
                            ),
                    )
                val topStrokePx = 1.5.dp.toPx()
                val bottomStrokePx = 1.dp.toPx()

                onDrawWithContent {
                    if (agslBrush != null) {
                        drawRect(brush = agslBrush)
                    } else {
                        drawRect(brush = innerGlowBrush)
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
