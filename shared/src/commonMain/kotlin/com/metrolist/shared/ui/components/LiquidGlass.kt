package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Applies BubuOS-inspired Liquid Glass surface treatment optimized for low-end devices.
 *
 * Mirrors the visual layers of BubuOS's `glass.hlsl` (`KitFill`, `KitInner`, `hairlineEdge`,
 * and directional specular sheen) using cached GPU gradients in `drawWithCache`—zero offscreen
 * RenderEffect allocations, zero multi-tap shader overhead, and zero OEM `nativePtr` crashes.
 */
fun Modifier.liquidGlass(
    scrimColor: Color = Color(0xFF141416).copy(alpha = 0.78f),
    @Suppress("UNUSED_PARAMETER") blurRadius: Float = 30f,
): Modifier =
    composed {
        this
            .background(scrimColor)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val sheenBrush =
                    Brush.linearGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.03f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.06f),
                            ),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                val topRimBrush =
                    Brush.horizontalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.08f),
                            ),
                    )
                val bottomRimBrush =
                    Brush.horizontalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.03f),
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.03f),
                            ),
                    )
                val innerGlowBrush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = 0.09f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.04f),
                            ),
                    )
                val topStrokePx = 1.5.dp.toPx()
                val bottomStrokePx = 1.dp.toPx()

                onDrawWithContent {
                    // Subtle inner glass volume + directional sheen behind content
                    drawRect(brush = innerGlowBrush)
                    drawRect(brush = sheenBrush)

                    drawContent()

                    // BubuOS KitInner top & bottom specular lip + hairline edge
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
