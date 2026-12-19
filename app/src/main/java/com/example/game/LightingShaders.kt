package com.example.game

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class TimeOfDayGrade(
    val hour: Float,
    val nightFactor: Float,
    val sunsetFactor: Float,
    val windowGlow: Float,
    val darknessAlpha: Float
)

fun computeTimeOfDayGrade(rawHour: Float): TimeOfDayGrade {
    val h = ((rawHour % 24f) + 24f) % 24f
    val nightFactor = when {
        h >= 21f || h < 4.5f -> 1f
        h in 18.5f..21f -> ((h - 18.5f) / 2.5f).coerceIn(0f, 1f)
        h in 4.5f..6.5f -> (1f - (h - 4.5f) / 2f).coerceIn(0f, 1f)
        else -> 0f
    }
    val sunsetFactor = when {
        h in 16.5f..19.5f -> sin(((h - 16.5f) / 3f) * Math.PI).toFloat().coerceIn(0f, 1f)
        h in 5.5f..8.0f -> sin(((h - 5.5f) / 2.5f) * Math.PI).toFloat().coerceIn(0f, 1f) * 0.85f
        else -> 0f
    }
    val windowGlow = (nightFactor * 0.95f + sunsetFactor * 0.55f).coerceIn(0f, 1f)
    val darknessAlpha = (nightFactor * 0.60f + sunsetFactor * 0.14f).coerceIn(0f, 0.65f)
    return TimeOfDayGrade(
        hour = h,
        nightFactor = nightFactor,
        sunsetFactor = sunsetFactor,
        windowGlow = windowGlow,
        darknessAlpha = darknessAlpha
    )
}

private const val DAY_NIGHT_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float nightFactor;
    uniform float sunsetFactor;
    uniform float time;

    half4 main(float2 coord) {
        half4 base = content.eval(coord);
        float2 uv = coord / max(resolution, float2(1.0, 1.0));

        // 1. Unified sunlight / golden-hour / deep moonlight color grade
        half3 dayCol = base.rgb;
        half3 sunsetGrade = base.rgb * half3(1.10, 0.88, 0.72) + half3(0.06, 0.02, 0.0) * (1.0 - uv.y);
        float lum = dot(base.rgb, half3(0.299, 0.587, 0.114));
        half3 desat = mix(base.rgb, half3(lum), 0.34);
        half3 nightGrade = desat * half3(0.40, 0.48, 0.76) + half3(0.01, 0.02, 0.07);

        half3 col = mix(dayCol, sunsetGrade, sunsetFactor * 0.85);
        col = mix(col, nightGrade, nightFactor * 0.86);

        // 2. Subtle atmospheric sky mist band near horizon
        float mist = smoothstep(0.68, 0.35, uv.y) * smoothstep(0.02, 0.45, uv.y);
        col += half3(0.06, 0.09, 0.18) * mist * nightFactor * 0.35;
        col += half3(0.12, 0.05, 0.01) * mist * sunsetFactor * 0.25;

        // 3. Soft cinematic edge vignette that deepens softly at night
        float2 d = uv - float2(0.5, 0.52);
        float vig = 1.0 - dot(d, d) * (0.28 + 0.38 * nightFactor + 0.14 * sunsetFactor);
        col *= clamp(vig, 0.62, 1.0);

        return half4(clamp(col, 0.0, 1.0), base.a);
    }
"""

/**
 * Real GPU AGSL post-processing lighting shader on Android 13+ (API 33+)
 * that unifies the panorama tiles, Casa de Malice, Bici, 15 de Septiembre ring,
 * Night Bosses, and Heroes under ONE single cohesive Day / Sunset / Night color grade!
 * On API 24-32 it safely becomes a no-op because `drawUnifiedDayNightGrade` handles shading.
 */
fun Modifier.dayNightAtmosphericShader(hour: Float, time: Float): Modifier = composed {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(DAY_NIGHT_AGSL) }
        val grade = computeTimeOfDayGrade(hour)
        this.graphicsLayer {
            shader.setFloatUniform("resolution", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
            shader.setFloatUniform("nightFactor", grade.nightFactor)
            shader.setFloatUniform("sunsetFactor", grade.sunsetFactor)
            shader.setFloatUniform("time", time)
            renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
                .asComposeRenderEffect()
        }
    } else {
        this
    }
}

/**
 * Unified Canvas color-grade overlay drawn OVER background tiles, recessed buildings,
 * bicycle, AND heroes so EVERYTHING shifts seamlessly between Day, Sunset, and Night!
 * Works identically on ALL Android versions (API 24+).
 */
fun DrawScope.drawUnifiedDayNightGrade(
    hour: Float,
    time: Float,
    cameraX: Float,
    visibleW: Float
) {
    val grade = computeTimeOfDayGrade(hour)
    val useAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    if (grade.nightFactor > 0.01f) {
        // Lighter tint when AGSL shader already grades pixels; fuller multiply tint on older devices
        val tintAlpha = grade.nightFactor * (if (useAgsl) 0.22f else 0.56f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0A102E).copy(alpha = tintAlpha * 1.1f),
                    Color(0xFF141E4A).copy(alpha = tintAlpha),
                    Color(0xFF080D20).copy(alpha = tintAlpha * 0.92f)
                ),
                startY = 0f,
                endY = WORLD_H
            ),
            topLeft = Offset(cameraX, 0f),
            size = Size(visibleW + 4f, WORLD_H)
        )
    }

    if (grade.sunsetFactor > 0.01f) {
        val warmAlpha = grade.sunsetFactor * (if (useAgsl) 0.14f else 0.30f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9A3412).copy(alpha = warmAlpha * 0.85f),
                    Color(0xFFFB923C).copy(alpha = warmAlpha),
                    Color(0xFFFDE047).copy(alpha = warmAlpha * 0.25f)
                ),
                startY = 0f,
                endY = WORLD_H
            ),
            topLeft = Offset(cameraX, 0f),
            size = Size(visibleW + 4f, WORLD_H)
        )
    }

    // Subtle sunlit directional shaft in bright daytime
    if (grade.nightFactor < 0.2f && grade.sunsetFactor < 0.35f) {
        val sunRay = Path().apply {
            moveTo(cameraX + visibleW * 0.08f, 0f)
            lineTo(cameraX + visibleW * 0.34f, 0f)
            lineTo(cameraX + visibleW * 0.62f, WORLD_H)
            lineTo(cameraX + visibleW * 0.20f, WORLD_H)
            close()
        }
        drawPath(sunRay, Color(0x0EFFF9C4))
    }

    // Moon & twinkling stars in night sky
    if (grade.nightFactor > 0.18f) {
        val skyAlpha = grade.nightFactor
        val moonPos = Offset(cameraX + visibleW * 0.80f, 122f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x70E0F2FE).copy(alpha = 0.52f * skyAlpha), Color.Transparent),
                center = moonPos,
                radius = 128f
            ),
            radius = 128f,
            center = moonPos
        )
        drawCircle(Color(0xFFFEF9C3).copy(alpha = skyAlpha), 36f, moonPos)
        drawCircle(Color(0xFF131B3C).copy(alpha = 0.90f * skyAlpha), 30f, Offset(moonPos.x + 13f, moonPos.y - 7f))

        repeat(30) { i ->
            val sx = cameraX + ((i * 97f + 36f) % visibleW.coerceAtLeast(320f))
            val sy = 24f + ((i * 41f) % 192f)
            val tw = (0.35f + 0.65f * abs(sin(time * (1.7f + (i % 4) * 0.5f) + i))) * skyAlpha
            drawCircle(Color(0xFFFFFBEB).copy(alpha = tw), if (i % 5 == 0) 3.2f else 2f, Offset(sx, sy))
        }
    }
}

/**
 * Post-grade EMISSIVE LIGHT BLOOM layer drawn AFTER the Day/Sunset/Night shade pass
 * so streetlamps, Casa de Malice windows, Bici headlight, 15 de Septiembre bulbs,
 * fireflies, and Night Boss auras cast genuine soft light pools into the darkness!
 */
fun DrawScope.drawUnifiedNightEmissives(
    hour: Float,
    time: Float,
    cameraX: Float,
    visibleW: Float,
    maliceX: Float,
    bikeX: Float,
    septiembreX: Float,
    lloronaX: Float,
    charroX: Float
) {
    val grade = computeTimeOfDayGrade(hour)
    if (grade.windowGlow <= 0.04f) return
    val glow = grade.windowGlow

    // Helper for soft warm additive light pools
    fun lampPool(x: Float, y: Float, radius: Float, color: Color, strength: Float) {
        if (x !in (cameraX - radius)..(cameraX + visibleW + radius)) return
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = strength * glow), Color.Transparent),
                center = Offset(x, y),
                radius = radius
            ),
            radius = radius,
            center = Offset(x, y),
            blendMode = BlendMode.Screen
        )
    }

    // Panorama building lights & street lamps
    lampPool(225f, 340f, 150f, Color(0xFFFDE047), 0.34f) // Taquería de Sol
    lampPool(638f, 385f, 155f, Color(0xFFFBBF24), 0.32f) // Casa Olga porch/windows
    lampPool(932f, 290f, 145f, Color(0xFFFEF08A), 0.44f) // Street lamp 0
    lampPool(1778f, 375f, 165f, Color(0xFFFDE68A), 0.38f) // La Tiendita glow
    lampPool(2320f, 435f, 125f, Color(0xFF38BDF8), 0.32f) // El Vagabundo magical bottles
    lampPool(3346f, 290f, 160f, Color(0xFFF472B6), 0.32f) // Plaza arch
    lampPool(3948f, 290f, 145f, Color(0xFFFEF08A), 0.44f) // Street lamp 2

    // Casa de Malice warm window & porch lantern glow!
    lampPool(maliceX - 84f, 432f, 70f, Color(0xFFFDE047), 0.45f)
    lampPool(maliceX + 84f, 432f, 70f, Color(0xFFFDE047), 0.45f)
    lampPool(maliceX, 405f, 88f, Color(0xFFFBBF24), 0.42f)

    // Bici headlight beam & neon teal mission pulse!
    lampPool(bikeX + 38f, 520f, 86f, Color(0xFFFEF08A), 0.46f)
    lampPool(bikeX, 535f, 92f, Color(0xFF22D3EE), 0.28f)

    // 15 de Septiembre festive tricolor bulbs & glowing archway!
    lampPool(septiembreX - 90f, 355f, 86f, Color(0xFF22C55E), 0.36f)
    lampPool(septiembreX, 342f, 108f, Color(0xFFFEF9C3), 0.42f)
    lampPool(septiembreX + 90f, 355f, 86f, Color(0xFFEF4444), 0.36f)

    // La Llorona eerie cyan moonlight aura & El Charro Negro fiery embers (brightest at night!)
    if (grade.nightFactor > 0.25f) {
        lampPool(lloronaX, 460f, 155f, Color(0xFF2DD4BF), 0.42f * grade.nightFactor)
        lampPool(charroX, 470f, 165f, Color(0xFFF97316), 0.45f * grade.nightFactor)

        // Drifting fireflies across the neighborhood
        repeat(14) { i ->
            val fx = cameraX + ((i * 124f + time * (15f + (i % 3) * 6f)) % visibleW.coerceAtLeast(320f))
            val fy = 335f + sin(time * 2.1f + i * 1.3f) * 95f
            val pulse = (0.35f + 0.65f * abs(sin(time * 3.8f + i))) * grade.nightFactor
            drawCircle(Color(0xFFFEF08A).copy(alpha = pulse * 0.42f), 11f, Offset(fx, fy), blendMode = BlendMode.Screen)
            drawCircle(Color(0xFFFFFFD6).copy(alpha = pulse), 3.2f, Offset(fx, fy))
        }

        // Gentle celebratory distant mini-fireworks above the 15 de Septiembre arch at night!
        if (septiembreX in (cameraX - 240f)..(cameraX + visibleW + 240f)) {
            listOf(Color(0xFF22C55E), Color(0xFFFFF8E1), Color(0xFFEF4444)).forEachIndexed { idx, col ->
                val cyc = ((time * 0.45f + idx * 0.33f) % 1f)
                if (cyc < 0.72f) {
                    val t = cyc / 0.72f
                    val alpha = (1f - t) * 0.72f * grade.nightFactor
                    val cx = septiembreX + (idx - 1) * 76f
                    val cy = 128f + (idx % 2) * 32f
                    val r = 10f + t * 44f
                    repeat(8) { k ->
                        val a = k * (Math.PI / 4.0).toFloat() + idx * 0.3f
                        drawCircle(col.copy(alpha = alpha), 2.8f, Offset(cx + cos(a) * r, cy + sin(a) * r))
                    }
                }
            }
        }
    }
}
