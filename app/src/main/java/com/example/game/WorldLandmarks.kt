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
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.VintageCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val landmarkStroke = Stroke(width = 3.0f, cap = StrokeCap.Round)
private val landmarkThinStroke = Stroke(width = 2.0f, cap = StrokeCap.Round)

/**
 * Draws **Casa de Malice** cleanly recessed behind the sidewalk curb at [baseY] (default 556f)
 * matching the EXACT depth, scale, and line-art style of **Taquería de Sol** & **Casa Olga**!
 */
fun DrawScope.drawCasaDeMalice(
    centerX: Float,
    time: Float,
    highlighted: Boolean,
    baseY: Float = 556f,
    scale: Float = 0.88f
) {
    // Soft ground contact shadow tucked right onto the lawn edge
    drawOval(
        color = Color(0x44000000),
        topLeft = Offset(centerX - 156f * scale, baseY - 9f * scale),
        size = Size(312f * scale, 20f * scale)
    )
    if (highlighted) {
        val pulse = 1f + sin(time * 4.5f) * 0.06f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55EC4899), Color.Transparent),
                center = Offset(centerX, baseY + 2f),
                radius = 152f * pulse * scale
            ),
            topLeft = Offset(centerX - 152f * pulse * scale, baseY - 22f * pulse * scale),
            size = Size(304f * pulse * scale, 48f * pulse * scale)
        )
    }

    withTransform({
        translate(left = centerX, top = baseY)
        scale(scale, scale, Offset.Zero)
    }) {
        // Animated chimney smoke wisps
        repeat(3) { i ->
            val cyc = ((time * 0.42f + i * 0.33f) % 1f)
            val sx = 98f + sin(time * 1.9f + i * 1.3f) * (8f + cyc * 14f)
            val sy = -336f - cyc * 88f
            val alpha = sin(cyc * PI).toFloat() * 0.32f
            drawCircle(Color(0xFFFDE2E4).copy(alpha = alpha), 10f + cyc * 16f, Offset(sx, sy))
        }

        // Brick chimney
        drawRoundRect(Color(0xFF9F1239), Offset(80f, -334f), Size(38f, 80f), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFF881337), Offset(74f, -340f), Size(50f, 13f), CornerRadius(4f, 4f))
        drawRoundRect(InkEspresso, Offset(80f, -334f), Size(38f, 80f), CornerRadius(5f, 5f), style = landmarkStroke)

        // Small front walkway connecting cleanly to the sidewalk!
        val walkway = Path().apply {
            moveTo(-36f, 0f)
            lineTo(36f, 0f)
            lineTo(48f, 22f)
            lineTo(-48f, 22f)
            close()
        }
        drawPath(walkway, Color(0xFFD6CFC2))
        drawPath(walkway, InkEspresso.copy(alpha = 0.65f), style = landmarkThinStroke)

        // Stucco house walls
        val wallBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF1E6), Color(0xFFF2C9BC)),
            startY = -238f,
            endY = 0f
        )
        drawRoundRect(wallBrush, Offset(-144f, -238f), Size(288f, 238f), CornerRadius(8f, 8f))
        drawRoundRect(Color(0xFFC2410C).copy(alpha = 0.72f), Offset(-144f, -48f), Size(288f, 48f), CornerRadius(4f, 4f))
        drawRoundRect(InkEspresso, Offset(-144f, -238f), Size(288f, 238f), CornerRadius(8f, 8f), style = landmarkStroke)

        // Porch step
        drawRoundRect(Color(0xFF94A3B8), Offset(-74f, -14f), Size(148f, 14f), CornerRadius(4f, 4f))
        drawRoundRect(InkEspresso, Offset(-74f, -14f), Size(148f, 14f), CornerRadius(4f, 4f), style = landmarkThinStroke)

        // Terracotta tiled roof
        val roofPath = Path().apply {
            moveTo(-172f, -228f)
            lineTo(0f, -334f)
            lineTo(172f, -228f)
            close()
        }
        drawPath(
            roofPath,
            Brush.verticalGradient(
                colors = listOf(Color(0xFFBE185D), Color(0xFF831843)),
                startY = -334f,
                endY = -228f
            )
        )
        drawPath(roofPath, InkEspresso, style = Stroke(3.6f, cap = StrokeCap.Round))
        for (i in 0 until 11) {
            val tx = -156f + i * 31.2f
            drawOval(Color(0xFF9D174D), Offset(tx - 15f, -236f), Size(30f, 18f))
            drawOval(InkEspresso, Offset(tx - 15f, -236f), Size(30f, 18f), style = landmarkThinStroke)
        }

        // Attic round window
        drawCircle(Color(0xFFFEF08A), 20f, Offset(0f, -274f))
        drawCircle(InkEspresso, 20f, Offset(0f, -274f), style = landmarkStroke)
        drawLine(InkEspresso, Offset(-20f, -274f), Offset(20f, -274f), strokeWidth = 2.4f)
        drawLine(InkEspresso, Offset(0f, -294f), Offset(0f, -254f), strokeWidth = 2.4f)

        // Left & right windows with shutters & flower boxes
        listOf(-92f, 92f).forEach { wx ->
            drawRoundRect(Color(0xFF0F766E), Offset(wx - 42f, -172f), Size(14f, 66f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF0F766E), Offset(wx + 28f, -172f), Size(14f, 66f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFFDE68A), Offset(wx - 28f, -172f), Size(56f, 66f), CornerRadius(5f, 5f))
            drawLine(InkEspresso, Offset(wx, -172f), Offset(wx, -106f), strokeWidth = 2.4f)
            drawLine(InkEspresso, Offset(wx - 28f, -139f), Offset(wx + 28f, -139f), strokeWidth = 2.4f)
            drawRoundRect(InkEspresso, Offset(wx - 28f, -172f), Size(56f, 66f), CornerRadius(5f, 5f), style = landmarkStroke)
            drawRoundRect(Color(0xFF92400E), Offset(wx - 32f, -108f), Size(64f, 15f), CornerRadius(4f, 4f))
            drawRoundRect(InkEspresso, Offset(wx - 32f, -108f), Size(64f, 15f), CornerRadius(4f, 4f), style = landmarkThinStroke)
            listOf(-18f, -4f, 10f, 22f).forEachIndexed { fi, fx ->
                drawCircle(if (fi % 2 == 0) Color(0xFFEC4899) else MustardBright, 6.5f, Offset(wx + fx, -112f))
            }
        }

        // Arched wooden door
        val doorPath = Path().apply {
            moveTo(-34f, -14f)
            lineTo(-34f, -112f)
            quadraticTo(0f, -154f, 34f, -112f)
            lineTo(34f, -14f)
            close()
        }
        drawPath(doorPath, Color(0xFF7C2D12))
        drawPath(doorPath, InkEspresso, style = landmarkStroke)
        drawCircle(MustardBright, 5f, Offset(15f, -68f))
        drawCircle(InkEspresso, 5f, Offset(15f, -68f), style = landmarkThinStroke)

        // Small porch lantern
        drawRoundRect(Color(0xFFFEF08A), Offset(-9f, -186f), Size(18f, 22f), CornerRadius(4f, 4f))
        drawRoundRect(InkEspresso, Offset(-9f, -186f), Size(18f, 22f), CornerRadius(4f, 4f), style = landmarkThinStroke)

        // Abuelita Malice's iconic wooden broom leaning against the front wall!
        withTransform({ rotate(14f, pivot = Offset(52f, -14f)) }) {
            drawLine(Color(0xFF92400E), Offset(52f, -120f), Offset(52f, -32f), strokeWidth = 7.5f, cap = StrokeCap.Round)
            val bristles = Path().apply {
                moveTo(42f, -42f)
                lineTo(62f, -42f)
                lineTo(72f, -6f)
                lineTo(32f, -6f)
                close()
            }
            drawPath(bristles, MustardBright)
            drawPath(bristles, InkEspresso, style = landmarkThinStroke)
            drawLine(VintageCrimson, Offset(40f, -34f), Offset(64f, -34f), strokeWidth = 4.5f)
        }

        // Potted flowers beside the left porch edge
        val potPath = Path().apply {
            moveTo(-64f, -40f)
            lineTo(-38f, -40f)
            lineTo(-42f, -14f)
            lineTo(-60f, -14f)
            close()
        }
        drawPath(potPath, Color(0xFFEA580C))
        drawPath(potPath, InkEspresso, style = landmarkThinStroke)
        drawCircle(Color(0xFF16A34A), 13f, Offset(-51f, -50f))
        drawCircle(Color(0xFFF472B6), 5.5f, Offset(-54f, -58f))
        drawCircle(MustardBright, 4.5f, Offset(-44f, -52f))

        // Signboard plaque
        drawRoundRect(Color(0xFF831843), Offset(-66f, -216f), Size(132f, 24f), CornerRadius(7f, 7f))
        drawRoundRect(MustardBright, Offset(-66f, -216f), Size(132f, 24f), CornerRadius(7f, 7f), style = Stroke(2.2f))
    }
}

/**
 * Draws the **15 de Septiembre** fiesta plaza archway recessed behind the sidewalk curb!
 * Features tricolor Mexican papel picado banners (verde, blanco, rojo), wooden duel stage,
 * string lanterns, and warm festive accents — all shaded seamlessly with the Day/Night shader!
 */
fun DrawScope.drawSeptiembrePlazaLandmark(
    centerX: Float,
    time: Float,
    highlighted: Boolean,
    baseY: Float = 556f
) {
    drawOval(
        color = Color(0x44000000),
        topLeft = Offset(centerX - 134f, baseY - 8f),
        size = Size(268f, 18f)
    )
    if (highlighted) {
        val pulse = 1f + sin(time * 4.5f) * 0.06f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5522C55E), Color(0x33EF4444), Color.Transparent),
                center = Offset(centerX, baseY + 2f),
                radius = 148f * pulse
            ),
            topLeft = Offset(centerX - 148f * pulse, baseY - 22f * pulse),
            size = Size(296f * pulse, 44f * pulse)
        )
    }

    withTransform({ translate(left = centerX, top = baseY) }) {
        // Wooden duel platform deck tucked onto the back edge of the sidewalk
        drawRoundRect(Color(0xFF78350F), Offset(-118f, -24f), Size(236f, 24f), CornerRadius(5f, 5f))
        drawLine(Color(0xFFD97706), Offset(-114f, -20f), Offset(114f, -20f), strokeWidth = 4f)
        drawRoundRect(InkEspresso, Offset(-118f, -24f), Size(236f, 24f), CornerRadius(5f, 5f), style = landmarkStroke)

        // Two tall festive corner posts framing the duel arch
        listOf(-104f, 104f).forEach { px ->
            drawRoundRect(Color(0xFF451A03), Offset(px - 9f, -214f), Size(18f, 192f), CornerRadius(4f, 4f))
            drawRoundRect(InkEspresso, Offset(px - 9f, -214f), Size(18f, 192f), CornerRadius(4f, 4f), style = landmarkThinStroke)
        }

        // Mini boxing-ring style tricolor ropes for the hilarious Free Fire slapstick fight!
        listOf(
            Pair(-76f, Color(0xFF16A34A)),
            Pair(-108f, Color(0xFFFFFFFF)),
            Pair(-140f, Color(0xFFDC2626))
        ).forEach { (ry, col) ->
            drawLine(col, Offset(-102f, ry), Offset(102f, ry), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(InkEspresso.copy(alpha = 0.55f), Offset(-102f, ry), Offset(102f, ry), strokeWidth = 1.6f)
        }

        // Overhead curved banner wire with swaying tricolor Papel Picado flags!
        val sway = sin(time * 2.2f) * 3f
        val wire = Path().apply {
            moveTo(-104f, -206f)
            quadraticTo(0f, -172f + sway, 104f, -206f)
        }
        drawPath(wire, InkEspresso, style = Stroke(2.5f))

        val triColors = listOf(Color(0xFF16A34A), Color(0xFFFFF8E1), Color(0xFFDC2626))
        val flags = 9
        for (i in 0 until flags) {
            val t = (i + 0.5f) / flags
            val fx = -96f + t * 192f
            val sag = sin(t * PI).toFloat() * (18f + sway * 0.4f)
            val fy = -202f + sag
            val fCol = triColors[i % 3]
            drawRoundRect(fCol, Offset(fx - 10f, fy), Size(20f, 22f), CornerRadius(2f, 2f))
            drawRoundRect(InkEspresso, Offset(fx - 10f, fy), Size(20f, 22f), CornerRadius(2f, 2f), style = Stroke(1.6f))
            // Tiny warm fairy bulb between flags
            drawCircle(Color(0xFFFEF08A), 3.6f, Offset(fx, fy - 3f))
        }

        // Cute mini retro game controller / boxing glove emblem floating above center!
        val emblemY = -236f + sin(time * 3.8f) * 4f
        drawRoundRect(Color(0xFF1E293B), Offset(-36f, emblemY - 14f), Size(72f, 28f), CornerRadius(10f, 10f))
        drawRoundRect(MustardBright, Offset(-36f, emblemY - 14f), Size(72f, 28f), CornerRadius(10f, 10f), style = Stroke(2.5f))
        drawCircle(Color(0xFF16A34A), 6f, Offset(-18f, emblemY))
        drawCircle(Color(0xFFEF4444), 6f, Offset(18f, emblemY))
        drawCircle(MustardBright, 5f, Offset(0f, emblemY))
    }
}

/**
 * Draws the parked **Bicicleta (Bici)** at [centerX], [floorY] to ride to **Mamitas Puebla**.
 * Note: Drawn BEFORE the unified Day/Sunset/Night grade so it darkens naturally at night,
 * while its headlight cone glows cleanly in the post-grade emissive pass!
 */
fun DrawScope.drawMissionBicycle(
    centerX: Float,
    time: Float,
    highlighted: Boolean,
    scale: Float = 0.88f,
    floorY: Float = 568f
) {
    val bob = if (highlighted) sin(time * 5.2f) * 2.5f else 0f

    drawOval(
        color = Color(0x4A000000),
        topLeft = Offset(centerX - 64f * scale, floorY - 8f * scale),
        size = Size(128f * scale, 16f * scale)
    )

    withTransform({
        translate(left = centerX, top = floorY + bob)
        scale(scale, scale, Offset.Zero)
    }) {
        val rearHub = Offset(-40f, -26f)
        val frontHub = Offset(42f, -26f)
        val pedalHub = Offset(-2f, -22f)
        val seatPost = Offset(-18f, -64f)
        val headTube = Offset(28f, -68f)

        // Wheels
        listOf(rearHub, frontHub).forEach { hub ->
            drawCircle(Color(0xFF0F172A), 27f, hub, style = Stroke(8f))
            drawCircle(Color(0xFFE2E8F0), 21f, hub, style = Stroke(2.2f))
            repeat(6) { s ->
                val ang = s * (PI / 3.0).toFloat()
                drawLine(
                    color = Color(0xFFCBD5E1),
                    start = hub,
                    end = Offset(hub.x + cos(ang) * 20f, hub.y + sin(ang) * 20f),
                    strokeWidth = 1.6f
                )
            }
            drawCircle(MustardBright, 5.5f, hub)
            drawCircle(InkEspresso, 5.5f, hub, style = landmarkThinStroke)
        }

        // Kickstand
        drawLine(Color(0xFF475569), Offset(-14f, -22f), Offset(-26f, -2f), strokeWidth = 4f, cap = StrokeCap.Round)

        // Frame tubes (retro teal & magenta cruiser)
        val frameColor = Color(0xFF06B6D4)
        drawLine(frameColor, rearHub, pedalHub, strokeWidth = 6.5f, cap = StrokeCap.Round)
        drawLine(frameColor, rearHub, seatPost, strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(frameColor, pedalHub, seatPost, strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(frameColor, pedalHub, headTube, strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(Color(0xFFEC4899), seatPost, headTube, strokeWidth = 6.5f, cap = StrokeCap.Round)
        drawLine(frameColor, frontHub, headTube, strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkEspresso, seatPost, headTube, strokeWidth = 2f)

        // Crank & pedals
        drawCircle(Color(0xFF334155), 10f, pedalHub)
        drawCircle(InkEspresso, 10f, pedalHub, style = landmarkThinStroke)
        drawLine(Color(0xFF94A3B8), pedalHub, Offset(pedalHub.x + 12f, pedalHub.y + 8f), strokeWidth = 4f, cap = StrokeCap.Round)

        // Saddle
        drawLine(Color(0xFFE2E8F0), seatPost, Offset(seatPost.x - 4f, seatPost.y - 12f), strokeWidth = 5f)
        drawRoundRect(Color(0xFF92400E), Offset(seatPost.x - 18f, seatPost.y - 18f), Size(30f, 10f), CornerRadius(6f, 6f))
        drawRoundRect(InkEspresso, Offset(seatPost.x - 18f, seatPost.y - 18f), Size(30f, 10f), CornerRadius(6f, 6f), style = landmarkThinStroke)

        // Handlebars & basket
        drawLine(Color(0xFFE2E8F0), headTube, Offset(headTube.x + 4f, headTube.y - 18f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(Color(0xFFEC4899), Offset(headTube.x - 8f, headTube.y - 18f), Offset(headTube.x + 10f, headTube.y - 18f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawCircle(MustardBright, 7.5f, Offset(headTube.x + 14f, headTube.y + 2f))
        drawCircle(InkEspresso, 7.5f, Offset(headTube.x + 14f, headTube.y + 2f), style = landmarkThinStroke)
        drawRoundRect(Color(0xFFD97706), Offset(headTube.x + 12f, headTube.y - 24f), Size(22f, 18f), CornerRadius(4f, 4f))
        drawRoundRect(InkEspresso, Offset(headTube.x + 12f, headTube.y - 24f), Size(22f, 18f), CornerRadius(4f, 4f), style = landmarkThinStroke)
    }
}

/**
 * Renders the **real animated night folklore bosses** right on the **El Barrio** map when it's nighttime
 * (`La Llorona` at the misty path & `El Charro Negro` on the dirt ridge past El Hormiguero)!
 * During daytime, shows subtle eerie stone/lantern markers so players know where they appear at night.
 */
fun DrawScope.drawNightBossMapPresence(
    lloronaX: Float,
    charroX: Float,
    time: Float,
    isNight: Boolean
) {
    if (isNight) {
        // Real floating spectral La Llorona sprite in El Barrio!
        withTransform({
            translate(left = lloronaX, top = 562f)
            scale(0.62f, 0.62f, Offset.Zero)
            translate(left = 0f, top = -GROUND_Y)
        }) {
            drawLaLloronaBoss(BossState(x = 0f, y = GROUND_Y, animTime = time), defeated = false)
        }
        // Real towering El Charro Negro phantom horse sprite in El Barrio!
        withTransform({
            translate(left = charroX, top = 566f)
            scale(0.58f, 0.58f, Offset.Zero)
            translate(left = 0f, top = -GROUND_Y)
        }) {
            drawCharroNegroBoss(BossState(x = 0f, y = GROUND_Y, animTime = time), defeated = false)
        }
    } else {
        // Subtle spooky weathered post / spirit lantern markers during daytime
        listOf(Pair(lloronaX, Color(0xFF0D9488)), Pair(charroX, Color(0xFF312E81))).forEach { (mx, col) ->
            drawOval(Color(0x33000000), Offset(mx - 28f, 550f), Size(56f, 14f))
            drawLine(Color(0xFF475569), Offset(mx, 466f), Offset(mx, 556f), strokeWidth = 8f, cap = StrokeCap.Round)
            drawRoundRect(col.copy(alpha = 0.72f), Offset(mx - 14f, 444f), Size(28f, 34f), CornerRadius(8f, 8f))
            drawRoundRect(InkEspresso, Offset(mx - 14f, 444f), Size(28f, 34f), CornerRadius(8f, 8f), style = landmarkThinStroke)
            drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.55f + 0.25f * sin(time * 3f)), 7f, Offset(mx, 461f))
        }
    }
}
