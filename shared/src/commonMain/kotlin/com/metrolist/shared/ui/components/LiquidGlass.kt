package com.metrolist.shared.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/** Provides the active [HazeState] for backdrop-blurred glass surfaces on the current screen. */
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

internal expect fun createLiquidGlassShaderBrush(
    width: Float,
    height: Float,
    cornerRadiusPx: Float,
    scrimColor: Color,
): Brush?

/**
 * Glass surface with real backdrop blur via Haze when a [LocalHazeState] is provided,
 * and a readable tinted frosted-glass fallback (sheen + corner-matched hairline rim)
 * when backdrop blur is unavailable or disabled.
 */
fun Modifier.liquidGlass(
    scrimColor: Color = Color.White.copy(alpha = 0.10f),
    blurRadius: Float = 24f,
    cornerRadiusDp: Float = 16f,
    useBackdropBlur: Boolean = true,
): Modifier =
    composed {
        val hazeState = if (useBackdropBlur) LocalHazeState.current else null
        val scheme = MaterialTheme.colorScheme
        val isLight = scheme.surface.luminance() >= 0.5f
        val isPureBlack = !isLight && scheme.background == Color.Black

        val glassTint =
            if (hazeState != null) {
                if (scrimColor.alpha > 0.55f) {
                    scrimColor.copy(alpha = 0.55f)
                } else {
                    scrimColor
                }
            } else {
                if (scrimColor.alpha > 0.32f) scrimColor.copy(alpha = 0.78f) else scrimColor
            }

        val fallbackColor =
            when {
                isLight -> scheme.surfaceContainerHigh.copy(alpha = 0.82f)
                isPureBlack -> scheme.surfaceContainer.copy(alpha = 0.84f)
                else -> scheme.surfaceContainerHigh.copy(alpha = 0.78f)
            }

        val blurModifier =
            if (hazeState != null) {
                Modifier.hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style =
                        HazeBlurStyle {
                            backgroundColor(fallbackColor)
                            blurRadius(blurRadius.dp)
                            colorEffects(listOf(HazeColorEffect.tint(glassTint)))
                            noiseFactor(0.04f)
                        },
                )
            } else {
                Modifier
            }

        this
            .then(blurModifier)
            .drawWithCache {
                val radius = CornerRadius(cornerRadiusDp.dp.toPx().coerceAtMost(size.minDimension / 2f))
                val sheen =
                    if (isLight) {
                        Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.42f),
                            0.45f to Color.White.copy(alpha = 0.12f),
                            1f to Color.White.copy(alpha = 0.22f),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                    } else {
                        Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.14f),
                            0.45f to Color.White.copy(alpha = 0.03f),
                            1f to Color.White.copy(alpha = 0.07f),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                    }
                val rim =
                    if (isLight) {
                        Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.78f),
                            0.45f to scheme.outlineVariant.copy(alpha = 0.45f),
                            1f to scheme.outline.copy(alpha = 0.28f),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                    } else {
                        Brush.linearGradient(
                            0f to Color.White.copy(alpha = if (isPureBlack) 0.46f else 0.50f),
                            0.4f to Color.White.copy(alpha = 0.08f),
                            0.7f to Color.White.copy(alpha = 0.05f),
                            1f to Color.White.copy(alpha = 0.24f),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                    }
                val line = 1.dp.toPx()
                val inner = Size((size.width - line).coerceAtLeast(0f), (size.height - line).coerceAtLeast(0f))
                val innerRadius = CornerRadius((radius.x - line / 2f).coerceAtLeast(0f))

                onDrawWithContent {
                    if (hazeState == null) {
                        drawRoundRect(color = glassTint, cornerRadius = radius)
                    }
                    drawRoundRect(brush = sheen, cornerRadius = radius)
                    drawContent()
                    if (inner.width > 0f && inner.height > 0f) {
                        drawRoundRect(
                            brush = rim,
                            topLeft = Offset(line / 2f, line / 2f),
                            size = inner,
                            cornerRadius = innerRadius,
                            style = Stroke(line),
                        )
                    }
                }
            }
    }
