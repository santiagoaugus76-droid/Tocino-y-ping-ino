package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParryPink
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rich live stage-matched lighting & animated atmospheric overlays painted on top of
 * the detailed modern illustrated backgrounds (`img_mod_*`).
 * Scales dynamically with GraphicsQuality (Bajos / Medios / Altos).
 */
fun DrawScope.drawModernAtmosphereFx(
    level: LevelId,
    time: Float,
    quality: GraphicsQuality
) {
    if (quality == GraphicsQuality.LOW) return

    when (level) {
        LevelId.TAQUEROS -> drawTaqueriaAtmosphere(time, quality)
        LevelId.MAMA_TOPE -> drawKitchenAtmosphere(time, quality)
        LevelId.CHATALIXIS -> drawStreetAtmosphere(time, quality)
        LevelId.PIROTECNIA -> drawPirotecniaAtmosphere(time, quality)
        LevelId.TIENDITA -> drawTienditaAtmosphere(time, quality)
        LevelId.HORMIGAS -> drawHormigasAtmosphere(time, quality)
        LevelId.ABUELITA_MALICE -> drawMaliceAtmosphere(time, quality)
        LevelId.CLUB_MAMITAS -> drawClubAtmosphere(time, quality)
        LevelId.LA_LLORONA -> drawLloronaAtmosphere(time, quality)
        LevelId.CHARRO_NEGRO -> drawCharroAtmosphere(time, quality)
        LevelId.DUELO_SEPTIEMBRE -> drawSeptiembreAtmosphere(time, quality)
    }
}

private fun DrawScope.drawTaqueriaAtmosphere(time: Float, quality: GraphicsQuality) {
    // Warm sunset horizon glow
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x28FFD166), Color(0x00FF9F5A)),
            center = Offset(WORLD_W * 0.23f, WORLD_H * 0.50f),
            radius = 360f
        )
    )

    // Rising gentle grill steam/aroma smoke wisps from the taco trompo stall!
    repeat(4) { i ->
        val cycle = ((time * 0.55f + i * 0.25f) % 1f)
        val sx = 1095f + sin(time * 2.2f + i * 1.4f) * 24f
        val sy = 440f - cycle * 190f
        val alpha = sin(cycle * Math.PI).toFloat() * 0.28f
        drawCircle(Color(0xFFFFF8E8).copy(alpha = alpha), 16f + cycle * 24f, Offset(sx, sy))
    }

    if (quality != GraphicsQuality.HIGH) return

    // Flickering warm halos around the taquería stall bulbs
    val bulbs = listOf(
        Offset(912f, 340f), Offset(944f, 345f), Offset(980f, 348f),
        Offset(1018f, 346f), Offset(1056f, 342f), Offset(1100f, 332f)
    )
    bulbs.forEachIndexed { idx, pos ->
        val pulse = 26f + sin(time * 3.1f + idx * 1.1f) * 6f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x52FFE588), Color(0x00FFCE4B)),
                center = pos,
                radius = pulse
            ),
            radius = pulse,
            center = pos
        )
    }

    // Sizzling golden embers popping lightly off the grill
    repeat(6) { i ->
        val cycle = ((time * 1.1f + i * 0.17f) % 1f)
        val ex = 1060f + sin(time * 5f + i * 2.1f) * 42f
        val ey = 468f - cycle * 88f
        val a = (1f - cycle) * 0.8f
        drawCircle(MustardBright.copy(alpha = a), 3.5f, Offset(ex, ey))
    }

    // Floating warm twilight bokeh motes
    repeat(12) { i ->
        val mx = (i * 119f + time * 16f) % WORLD_W
        val my = 160f + ((i * 73f) % 340f) + sin(time * 1.3f + i) * 20f
        val r = 4f + (i % 4) * 2.5f
        drawCircle(Color(0x38FFE484), r, Offset(mx, my))
    }
}

private fun DrawScope.drawKitchenAtmosphere(time: Float, quality: GraphicsQuality) {
    // Crisp sunlit haze drifting in from left garden door
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0x28FFF9D2), Color(0x00FFFFFF)),
            start = Offset(0f, 180f),
            end = Offset(580f, GROUND_Y)
        )
    )

    // Subtle animated breeze shimmer along the left patio curtain
    val curtainShift = sin(time * 1.9f) * 14f
    drawOval(
        Color.White.copy(alpha = 0.16f),
        Offset(150f + curtainShift, 120f),
        Size(72f, 340f)
    )

    // Animated soapy water droplets splashing at the kitchen sink on the right
    repeat(4) { i ->
        val t = ((time * 1.8f + i * 0.25f) % 1f)
        val bx = 975f + (i - 1.5f) * 28f
        val by = 435f - sin(t * Math.PI).toFloat() * 44f
        drawCircle(Color(0xAA9CEBFF), 5f + (i % 2) * 3f, Offset(bx, by))
    }

    if (quality != GraphicsQuality.HIGH) return

    // Diagonal sunbeams across the kitchen tiles
    val ray1 = Path().apply {
        moveTo(50f, 60f)
        lineTo(250f, 80f)
        lineTo(620f, GROUND_Y)
        lineTo(270f, GROUND_Y)
        close()
    }
    drawPath(ray1, Color(0x1EFFF6BD))

    val ray2 = Path().apply {
        moveTo(150f, 160f)
        lineTo(260f, 220f)
        lineTo(740f, GROUND_Y)
        lineTo(520f, GROUND_Y)
        close()
    }
    drawPath(ray2, Color(0x14FFFFFF))

    // Translucent iridescent soap bubbles rising from the soapy sink
    repeat(12) { i ->
        val drift = sin(time * 1.8f + i * 0.9f) * 22f
        val bx = 885f + (i * 31f % 275f) + drift
        val by = 468f - ((time * (38f + (i % 3) * 12f) + i * 52f) % 410f)
        val r = 7f + (i % 4) * 4.5f
        drawCircle(Color(0x3E7CE8FF), r, Offset(bx, by))
        drawCircle(Color.White.copy(alpha = 0.7f), r * 0.25f, Offset(bx - r * 0.3f, by - r * 0.3f))
    }
}

private fun DrawScope.drawStreetAtmosphere(time: Float, quality: GraphicsQuality) {
    // Warm sunlit sky sheen
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x22FFF8C4), Color(0x00FFFFFF)),
            center = Offset(220f, 90f),
            radius = 480f
        )
    )

    // Tumbling cartoon leaves swept across the sidewalk by the breeze!
    val leafColors = listOf(Color(0xFF4CC97E), Color(0xFFFFB830), Color(0xFF69DB7C))
    repeat(5) { i ->
        val lx = ((i * 290f - time * (210f + i * 28f)) % WORLD_W).let { if (it < -20f) it + WORLD_W + 20f else it }
        val ly = 320f + sin(time * 3.1f + i * 1.7f) * 95f + (i % 3) * 60f
        drawOval(leafColors[i % leafColors.size].copy(alpha = 0.85f), Offset(lx, ly), Size(18f, 9f))
    }

    if (quality != GraphicsQuality.HIGH) return

    // Dynamic breeze / chase speed streaks across the sidewalk
    repeat(8) { i ->
        val sx = ((i * 210f - time * 720f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val sy = 210f + (i % 5) * 74f
        drawLine(
            color = Color.White.copy(alpha = 0.28f),
            start = Offset(sx, sy),
            end = Offset(sx + 88f, sy),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }

    // Floating sunlit pollen dust motes
    repeat(8) { i ->
        val px = ((i * 173f - time * 44f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val py = 260f + sin(time * 2.1f + i) * 90f
        drawCircle(Color(0x45FFF5B8), 3.5f + (i % 3) * 1.5f, Offset(px, py))
    }
}

private fun DrawScope.drawPirotecniaAtmosphere(time: Float, quality: GraphicsQuality) {
    // Festive animated twinkling fireworks bursting high across the twilight plaza sky!
    val burstSpecs = listOf(
        Triple(Offset(260f, 165f), Color(0xFFFF6BA6), 0.0f),
        Triple(Offset(640f, 128f), Color(0xFFFFE066), 0.35f),
        Triple(Offset(960f, 175f), Color(0xFF4BD1B4), 0.68f)
    )
    burstSpecs.forEachIndexed { idx, (center, color, phaseOffset) ->
        val cycle = ((time * 0.48f + phaseOffset) % 1f)
        if (cycle < 0.72f) {
            val t = cycle / 0.72f
            val alpha = (1f - t).coerceIn(0f, 1f) * 0.85f
            val radius = 14f + t * (if (quality == GraphicsQuality.HIGH) 92f else 62f)
            val spokes = if (quality == GraphicsQuality.HIGH) 12 else 8
            for (k in 0 until spokes) {
                val angle = (k * 2f * Math.PI / spokes).toFloat() + idx * 0.25f
                val ex = center.x + cos(angle) * radius
                val ey = center.y + sin(angle) * radius + t * t * 18f
                drawLine(
                    color = color.copy(alpha = alpha),
                    start = Offset(center.x + cos(angle) * (radius * 0.32f), center.y + sin(angle) * (radius * 0.32f)),
                    end = Offset(ex, ey),
                    strokeWidth = if (quality == GraphicsQuality.HIGH) 4f else 3f,
                    cap = StrokeCap.Round
                )
                drawCircle(Color.White.copy(alpha = alpha), 3f, Offset(ex, ey))
            }
        }
    }

    // Subtle warm festival bulb shimmer along overhead string wires
    if (quality == GraphicsQuality.HIGH) {
        val lights = listOf(
            Offset(180f, 130f), Offset(320f, 165f), Offset(490f, 182f),
            Offset(650f, 185f), Offset(820f, 170f), Offset(1020f, 145f)
        )
        lights.forEachIndexed { idx, pos ->
            val rad = 20f + sin(time * 4.2f + idx * 1.3f) * 6f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FFD166), Color.Transparent),
                    center = pos,
                    radius = rad
                ),
                radius = rad,
                center = pos
            )
        }

        // Drifting warm glowing spark embers across the plaza
        repeat(16) { i ->
            val ex = (i * 97f + sin(time * 1.4f + i) * 32f) % WORLD_W
            val ey = GROUND_Y - ((time * (48f + (i % 4) * 14f) + i * 44f) % 480f)
            val col = when (i % 3) {
                0 -> MustardBright
                1 -> ParryPink
                else -> Color(0xFF7CE8FF)
            }
            drawCircle(col.copy(alpha = 0.65f), 2.8f + (i % 3) * 1.2f, Offset(ex, ey))
        }
    }
}

private fun DrawScope.drawTienditaAtmosphere(time: Float, quality: GraphicsQuality) {
    // Rich golden-hour sunset bloom across the street
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x36FFD166), Color(0x18FF7A59), Color.Transparent),
            center = Offset(WORLD_W * 0.56f, WORLD_H * 0.36f),
            radius = 520f
        )
    )

    // Warm asphalt sunlight sheen
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, Color(0x28FFB347)),
            start = Offset(0f, GROUND_Y - 120f),
            end = Offset(0f, WORLD_H)
        )
    )

    if (quality == GraphicsQuality.HIGH) {
        // Diagonal golden-hour rays across the neighborhood street
        val ray = Path().apply {
            moveTo(520f, 40f)
            lineTo(800f, 40f)
            lineTo(1160f, GROUND_Y)
            lineTo(740f, GROUND_Y)
            close()
        }
        drawPath(ray, Color(0x16FFE49E))

        // Dynamic speed lines emphasizing the motorcycle chase!
        repeat(10) { i ->
            val sx = ((i * 195f - time * 860f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
            val sy = 250f + (i % 5) * 72f
            drawLine(
                color = Color(0x40FFF4D2),
                start = Offset(sx, sy),
                end = Offset(sx + 104f, sy),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }

        // Glowing warm halos along the overhead tiendita string lights
        val bulbs = listOf(
            Offset(360f, 178f), Offset(510f, 198f), Offset(660f, 202f),
            Offset(820f, 188f), Offset(970f, 170f)
        )
        bulbs.forEachIndexed { idx, pos ->
            val rad = 24f + sin(time * 3.8f + idx * 1.2f) * 6f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x52FFE588), Color.Transparent),
                    center = pos,
                    radius = rad
                ),
                radius = rad,
                center = pos
            )
        }

        // Floating golden-hour embers/dust motes
        repeat(14) { i ->
        val mx = ((i * 131f - time * 64f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val my = 200f + ((i * 61f) % 340f) + sin(time * 1.6f + i) * 20f
        drawCircle(Color(0x48FFE484), 3f + (i % 3) * 2f, Offset(mx, my))
    }
    }
}

private fun DrawScope.drawHormigasAtmosphere(time: Float, quality: GraphicsQuality) {
    // Warm sunlit backyard garden haze
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x28FEF08A), Color(0x00F59E0B)),
            center = Offset(WORLD_W * 0.28f, WORLD_H * 0.25f),
            radius = 480f
        )
    )
    // Rising earthy dust puffs near the giant anthill mound
    repeat(5) { i ->
        val cyc = (time * 0.55f + i * 0.2f) % 1f
        val dx = 920f + sin(time * 1.8f + i * 1.3f) * 85f
        val dy = GROUND_Y - 18f - cyc * 110f
        drawCircle(Color(0xFFD97706).copy(alpha = sin(cyc * Math.PI).toFloat() * 0.24f), 14f + cyc * 24f, Offset(dx, dy))
    }
    if (quality != GraphicsQuality.HIGH) return

    // Diagonal sunbeams slicing between giant grass blades
    val beam = Path().apply {
        moveTo(140f, 0f)
        lineTo(390f, 0f)
        lineTo(740f, GROUND_Y)
        lineTo(360f, GROUND_Y)
        close()
    }
    drawPath(beam, Color(0x1EFFF9C4))

    // Glowing drifting garden pollen & firecracker sparks
    repeat(14) { i ->
        val px = (i * 113f + time * 24f) % WORLD_W
        val py = 180f + ((i * 79f) % 340f) + sin(time * 2.1f + i) * 22f
        val col = if (i % 3 == 0) ParryPink else MustardBright
        drawCircle(col.copy(alpha = 0.52f), 3f + (i % 3) * 1.6f, Offset(px, py))
    }
}

private fun DrawScope.drawMaliceAtmosphere(time: Float, quality: GraphicsQuality) {
    // Sunny patio warmth + speedy broom-chase streaks
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x28FFF3C4), Color.Transparent),
            center = Offset(WORLD_W * 0.35f, 120f),
            radius = 540f
        )
    )
    if (quality != GraphicsQuality.HIGH) return
    repeat(9) { i ->
        val sx = ((i * 210f - time * 800f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val sy = 220f + (i % 5) * 76f
        drawLine(Color.White.copy(alpha = 0.32f), Offset(sx, sy), Offset(sx + 84f, sy), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    repeat(10) { i ->
        val px = ((i * 161f - time * 55f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val py = 260f + sin(time * 2.8f + i) * 85f
        drawCircle(Color(0x55FDE68A), 4f + (i % 3) * 2f, Offset(px, py))
    }
}

private fun DrawScope.drawClubAtmosphere(time: Float, quality: GraphicsQuality) {
    // Subtle magenta/cyan disco floor reflections
    val pulse = 0.14f + 0.08f * sin(time * 4.5f)
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFEC4899).copy(alpha = pulse), Color(0xFF22D3EE).copy(alpha = pulse * 0.8f)),
            start = Offset(0f, 0f),
            end = Offset(WORLD_W, WORLD_H)
        )
    )
    if (quality != GraphicsQuality.HIGH) return
    repeat(16) { i ->
        val mx = (i * 97f + time * 18f) % WORLD_W
        val my = 120f + ((i * 61f) % 420f) + sin(time * 2.2f + i) * 18f
        val col = if (i % 2 == 0) Color(0x66EC4899) else Color(0x6622D3EE)
        drawCircle(col, 3.5f + (i % 3) * 2f, Offset(mx, my))
    }
}

private fun DrawScope.drawLloronaAtmosphere(time: Float, quality: GraphicsQuality) {
    // Drifting glowing cyan river mist layers near the ground
    repeat(6) { i ->
        val mx = ((i * 250f + time * (26f + (i % 3) * 9f)) % (WORLD_W + 260f)) - 130f
        val my = GROUND_Y - 24f - (i % 2) * 32f
        drawOval(Color(0x285EEAD4), Offset(mx, my), Size(280f, 72f))
    }
    if (quality != GraphicsQuality.HIGH) return
    // Floating spirit wisps rising from the canal
    repeat(14) { i ->
        val wx = (i * 107f + sin(time * 1.4f + i) * 35f) % WORLD_W
        val wy = GROUND_Y - ((time * (32f + (i % 3) * 14f) + i * 48f) % 460f)
        drawCircle(Color(0x4599F6E4), 5f + (i % 3) * 2.2f, Offset(wx, wy))
    }
}

private fun DrawScope.drawCharroAtmosphere(time: Float, quality: GraphicsQuality) {
    // Dramatic golden moon glow behind storm clouds
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x32FBBF24), Color(0x14EA580C), Color.Transparent),
            center = Offset(WORLD_W * 0.35f, 190f),
            radius = 480f
        )
    )
    if (quality != GraphicsQuality.HIGH) return
    // Rising fiery amber embers carried across the cobblestone road
    repeat(18) { i ->
        val ex = ((i * 93f - time * 42f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val ey = GROUND_Y - ((time * (48f + (i % 4) * 18f) + i * 38f) % 480f)
        drawCircle(if (i % 2 == 0) Color(0xAAFB923C) else Color(0xAAFDE047), 3.4f + (i % 3) * 1.8f, Offset(ex, ey))
    }
}

private fun DrawScope.drawSeptiembreAtmosphere(time: Float, quality: GraphicsQuality) {
    // Festive tricolor overhead glow wash
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x28FDE047), Color(0x1616A34A), Color.Transparent),
            center = Offset(WORLD_W * 0.50f, 160f),
            radius = 520f
        )
    )
    // Animated green, white & red fireworks bursting over the Mexican Independence plaza!
    val bursts = listOf(
        Triple(Offset(250f, 145f), Color(0xFF22C55E), 0.0f),
        Triple(Offset(640f, 118f), Color(0xFFFFF8E1), 0.34f),
        Triple(Offset(1020f, 152f), Color(0xFFEF4444), 0.67f)
    )
    bursts.forEachIndexed { idx, (center, color, offset) ->
        val cyc = (time * 0.52f + offset) % 1f
        if (cyc < 0.72f) {
            val t = cyc / 0.72f
            val alpha = (1f - t).coerceIn(0f, 1f) * 0.88f
            val radius = 16f + t * (if (quality == GraphicsQuality.HIGH) 98f else 64f)
            val spokes = if (quality == GraphicsQuality.HIGH) 12 else 8
            for (k in 0 until spokes) {
                val a = (k * 2f * Math.PI / spokes).toFloat() + idx * 0.25f
                val ex = center.x + cos(a) * radius
                val ey = center.y + sin(a) * radius + t * t * 20f
                drawLine(
                    color = color.copy(alpha = alpha),
                    start = Offset(center.x + cos(a) * radius * 0.3f, center.y + sin(a) * radius * 0.3f),
                    end = Offset(ex, ey),
                    strokeWidth = if (quality == GraphicsQuality.HIGH) 4.2f else 3f,
                    cap = StrokeCap.Round
                )
                drawCircle(Color.White.copy(alpha = alpha), 3f, Offset(ex, ey))
            }
        }
    }
    if (quality != GraphicsQuality.HIGH) return
    // Drifting tricolor confetti & warm fiesta spark motes
    val confettiCols = listOf(Color(0xFF22C55E), Color(0xFFFFFFFF), Color(0xFFEF4444), MustardBright)
    repeat(18) { i ->
        val cx = ((i * 83f + sin(time * 1.9f + i) * 34f) % WORLD_W).let { if (it < 0f) it + WORLD_W else it }
        val cy = ((time * (42f + (i % 4) * 16f) + i * 52f) % (GROUND_Y + 20f))
        drawRoundRect(
            color = confettiCols[i % confettiCols.size].copy(alpha = 0.78f),
            topLeft = Offset(cx, cy),
            size = Size(8f, 4.5f),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }
}

/**
 * Delicate live lighting, rising grill steam, soap bubbles, potion bottle sparkles & interactive
 * ground glow aligned directly to the 4 REAL illustrated neighborhood panels (`5120f` wide).
 * ZERO boxy primitive buildings — every house and stall comes from the crisp painted artwork!
 */
fun DrawScope.drawWorldAtmosphereFx(
    time: Float,
    quality: GraphicsQuality,
    taqueriaGlow: Boolean,
    tienditaGlow: Boolean,
    casaGlow: Boolean,
    npcGlow: Boolean,
    plazaGlow: Boolean,
    banquetaGlow: Boolean,
    hormigasGlow: Boolean = false
) {
    // Interactive glowing spotlight ring on the paved sidewalk beneath whichever destination is active
    val highlight: Pair<Color, Float>? = when {
        taqueriaGlow -> Pair(Color(0x66FFCE4B), 225f)
        casaGlow -> Pair(Color(0x664BD1B4), 638f)
        tienditaGlow -> Pair(Color(0x66E63946), 1778f)
        npcGlow -> Pair(Color(0x6639C5BB), 2378f)
        plazaGlow -> Pair(Color(0x66FF6BA6), 3346f)
        banquetaGlow -> Pair(Color(0x66C48A5A), 4105f)
        hormigasGlow -> Pair(Color(0x66F59E0B), 5348f)
        else -> null
    }
    if (highlight != null) {
        val pulse = 1f + sin(time * 4.5f) * 0.08f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(highlight.first, Color.Transparent),
                center = Offset(highlight.second, GROUND_Y + 2f),
                radius = 128f * pulse
            ),
            topLeft = Offset(highlight.second - 128f * pulse, GROUND_Y - 24f * pulse),
            size = Size(256f * pulse, 54f * pulse)
        )
    }

    if (quality == GraphicsQuality.LOW) return

    // Panel 0 (0..1280): Gentle grill aroma steam wisps rising from Taquería de Sol window
    repeat(3) { i ->
        val cyc = (time * 0.45f + i * 0.33f) % 1f
        val sx = 148f + sin(time * 2.0f + i * 1.4f) * 14f
        val sy = 450f - cyc * 110f
        drawCircle(
            Color(0xFFFFF8E8).copy(alpha = sin(cyc * Math.PI).toFloat() * 0.32f),
            12f + cyc * 18f,
            Offset(sx, sy)
        )
    }

    // Panel 0 (0..1280): Soft soap bubbles drifting lazily over Casa de Olga
    repeat(4) { i ->
        val bx = 680f + i * 32f + sin(time * 1.5f + i) * 12f
        val by = 220f - ((time * 22f + i * 36f) % 110f)
        drawCircle(Color(0x527CE8FF), 6.5f + (i % 3) * 2.5f, Offset(bx, by))
        drawCircle(Color.White.copy(alpha = 0.72f), 2.2f, Offset(bx - 2f, by - 2f))
    }

    // Twinkling potion sparkles above El Vagabundo's cart & shopping cart!
    val sparkleColors = listOf(Color(0xFFFF4D6D), Color(0xFF4BD1B4), MustardBright, ParryPink)
    val bottleCenters = listOf(
        Offset(2248f, 438f),
        Offset(2288f, 444f),
        Offset(2325f, 435f),
        Offset(2365f, 446f),
        Offset(2575f, 456f)
    )
    bottleCenters.forEachIndexed { i, pos ->
        val pulse = 0.38f + 0.25f * abs(sin(time * 3.4f + i * 1.3f))
        val col = sparkleColors[i % sparkleColors.size]
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(col.copy(alpha = pulse), Color.Transparent),
                center = pos,
                radius = 28f
            ),
            radius = 28f,
            center = pos
        )
        val rise = (time * 32f + i * 19f) % 64f
        drawCircle(
            Color.White.copy(alpha = (1f - rise / 64f) * 0.85f),
            3.2f,
            Offset(pos.x + sin(time * 3.2f + i) * 8f, pos.y - rise)
        )
    }

    // Fountain water mist shimmer at Plaza de la Pirotecnia
    repeat(3) { i ->
        val t = (time * 1.2f + i * 0.33f) % 1f
        val mx = 3346f + (i - 1) * 18f
        val my = 430f - sin(t * Math.PI).toFloat() * 34f
        drawCircle(Color(0x66A8EEFF), 5f + i * 1.5f, Offset(mx, my))
    }

    // Floating golden pollen & subtle anthill dust motes at El Hormiguero
    repeat(4) { i ->
        val cyc = (time * 0.48f + i * 0.25f) % 1f
        val ax = 5348f + sin(time * 1.9f + i) * 58f
        val ay = GROUND_Y - 35f - cyc * 140f
        drawCircle(Color(0x45F59E0B), 8f + cyc * 14f, Offset(ax, ay))
    }

    if (quality != GraphicsQuality.HIGH) return

    // Soft warm halos aligned to the real illustrated string bulbs across the seamless panorama
    val warmBulbs = listOf(
        // Taquería de Sol bulbs
        Offset(132f, 206f), Offset(185f, 212f), Offset(240f, 208f), Offset(295f, 196f),
        // La Tiendita bulbs
        Offset(1568f, 128f), Offset(1672f, 148f), Offset(1788f, 148f), Offset(1898f, 128f),
        // Plaza archway bulbs
        Offset(3206f, 192f), Offset(3346f, 215f), Offset(3476f, 192f),
        // Vintage street lamps
        Offset(932f, 290f), Offset(3948f, 290f)
    )
    warmBulbs.forEachIndexed { idx, pos ->
        val rad = 24f + sin(time * 2.8f + idx * 0.9f) * 6f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x52FFE588), Color(0x00FFCE4B)),
                center = pos,
                radius = rad
            ),
            radius = rad,
            center = pos
        )
    }

    // Subtle sunlit golden motes drifting gently across the whole panorama
    repeat(18) { i ->
        val mx = ((i * 223f + time * 18f) % WORLD_MAP_W)
        val my = 150f + ((i * 71f) % 360f) + sin(time * 1.4f + i) * 18f
        drawCircle(Color(0x38FFF3C4), 3f + (i % 3) * 1.8f, Offset(mx, my))
    }

    // Soft natural golden-hour sun bloom in upper sky
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0x16FFF5CC), Color.Transparent),
            start = Offset(0f, 0f),
            end = Offset(0f, GROUND_Y)
        ),
        size = Size(WORLD_MAP_W, GROUND_Y)
    )
}
