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
    float normEdge = clamp(dEdge / (minDim * 0.42), 0.0, 1.0);

    // Curved lens surface normal & Fresnel light bending at the corners/edges
    float rim = pow(1.0 - smoothstep(0.0, 1.0, normEdge), 1.5);
    float2 n = normalize(p + float2(0.0001, 0.0001));
    float2 lightDir = normalize(float2(-0.55, -0.83));
    float2 refracted = reflect(-lightDir, n);
    float spec = pow(max(dot(n, lightDir), 0.0), 2.2) + 0.35 * max(refracted.y, 0.0);

    // Prismatic chromatic dispersion along the curved glass rim
    float disp = 0.14 * rim;
    float3 chroma = float3(
        clamp(0.88 + n.x * disp, 0.0, 1.0),
        0.94,
        clamp(0.88 - n.x * disp, 0.0, 1.0)
    );

    // BubuOS KitInner bright top & bottom curved specular lips
    float topLip = exp(-pow(max(dEdge - 1.2, 0.0) / 2.0, 2.0)) * smoothstep(0.15, -0.85, p.y / minDim);
    float botLip = exp(-pow(max(dEdge - 1.2, 0.0) / 2.0, 2.0)) * smoothstep(-0.15, 0.85, p.y / minDim) * 0.55;

    // Translucent diagonal glass reflection
    float diag = smoothstep(0.95, -0.55, (p.x / max(halfSize.x, 1.0) + p.y / max(halfSize.y, 1.0)) * 0.5);

    float3 glass = uTint.rgb * 0.50;
    glass += chroma * (0.28 * rim + 0.22 * spec * rim);
    glass += float3(1.0) * (0.48 * topLip + 0.24 * botLip + 0.11 * diag);

    // Translucent center (0.14..0.22) rising smoothly at the curved refracting rim
    float alpha = clamp(uTint.a * 0.65 + 0.26 * rim + 0.32 * topLip + 0.12 * botLip + 0.08 * diag, 0.0, 0.82);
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
