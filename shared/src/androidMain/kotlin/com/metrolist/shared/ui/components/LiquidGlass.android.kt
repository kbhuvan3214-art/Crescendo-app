package com.metrolist.shared.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush

@org.intellij.lang.annotations.Language("AGSL")
private const val LIQUID_GLASS_AGSL = """
uniform float2 uSize;
uniform float uRadius;
uniform float4 uTint;

float sdRoundRect(float2 p, float2 b, float r) {
    float2 d = abs(p) - b + r;
    return min(max(d.x, d.y), 0.0) + length(max(d, 0.0)) - r;
}

half4 main(float2 fragCoord) {
    float2 halfSize = uSize * 0.5;
    float2 p = fragCoord - halfSize;
    float sd = sdRoundRect(p, halfSize, uRadius);
    float dEdge = max(-sd, 0.0);
    float minDim = max(min(halfSize.x, halfSize.y), 1.0);
    float normEdge = clamp(dEdge / (minDim * 0.38), 0.0, 1.0);

    // Optical lens rim refraction & Fresnel falloff
    float rim = 1.0 - smoothstep(0.0, 1.0, normEdge);
    float2 n = normalize(p + float2(0.0001, 0.0001));
    float2 lightDir = normalize(float2(-0.55, -0.83));
    float spec = pow(max(dot(n, lightDir), 0.0), 2.0);

    // Prismatic chromatic dispersion along curved glass edge
    float disp = 0.055 * rim;
    float3 chroma = float3(
        clamp(0.85 + n.x * disp * 4.0, 0.0, 1.0),
        0.92,
        clamp(0.85 - n.x * disp * 4.0, 0.0, 1.0)
    );

    // BubuOS KitInner top & bottom bright specular lips
    float topLip = exp(-pow(max(dEdge - 1.5, 0.0) / 2.2, 2.0)) * smoothstep(0.2, -0.8, p.y / minDim);
    float botLip = exp(-pow(max(dEdge - 1.5, 0.0) / 2.2, 2.0)) * smoothstep(-0.2, 0.8, p.y / minDim) * 0.55;

    // Diagonal light-refracting glass sheen
    float diag = smoothstep(0.9, -0.6, (p.x / max(halfSize.x, 1.0) + p.y / max(halfSize.y, 1.0)) * 0.5);
    float3 glass = uTint.rgb * 0.65;
    glass += chroma * (0.20 * rim + 0.14 * spec * rim);
    glass += float3(1.0) * (0.34 * topLip + 0.18 * botLip + 0.08 * diag);

    float alpha = clamp(uTint.a * 0.55 + 0.24 * rim + 0.22 * topLip + 0.06 * diag, 0.0, 1.0);
    return half4(glass * alpha, alpha);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun buildAgslBrush(
    width: Float,
    height: Float,
    cornerRadiusPx: Float,
    scrimColor: Color,
): Brush? =
    runCatching {
        val shader = RuntimeShader(LIQUID_GLASS_AGSL)
        shader.setFloatUniform("uSize", width, height)
        shader.setFloatUniform("uRadius", cornerRadiusPx)
        shader.setFloatUniform("uTint", scrimColor.red, scrimColor.green, scrimColor.blue, scrimColor.alpha)
        ShaderBrush(shader)
    }.getOrNull()

internal actual fun createLiquidGlassShaderBrush(
    width: Float,
    height: Float,
    cornerRadiusPx: Float,
    scrimColor: Color,
): Brush? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        buildAgslBrush(width, height, cornerRadiusPx, scrimColor)
    } else {
        null
    }
