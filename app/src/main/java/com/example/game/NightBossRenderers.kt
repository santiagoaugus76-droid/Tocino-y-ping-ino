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
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParryPink
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val bossStroke = Stroke(width = 3.4f, cap = StrokeCap.Round)
private val detailStroke = Stroke(width = 2.4f, cap = StrokeCap.Round)

/**
 * BOSS: LA LLORONA (Night-only Folklore Boss at Río de las Ánimas)
 * Floating spectral weeping lady in billowing translucent teal-white veil,
 * glowing spectral tears, swirling river mist rings, and dramatic defeat fade!
 */
fun DrawScope.drawLaLloronaBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f || boss.phaseBurstTimer > 0.55f
    val x = boss.x
    val hover = if (defeated) 45f else sin(boss.animTime * 2.8f) * 18f
    val y = boss.y - 36f + hover
    val sway = sin(boss.animTime * 2.2f) * 12f
    val alpha = if (defeated) (1f - boss.defeatProgress * 0.65f).coerceIn(0.25f, 1f) else 0.96f

    // Ethereal glowing ground mist beneath her floating gown
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x664BD1B4).copy(alpha = 0.55f * alpha), Color.Transparent),
            center = Offset(x, GROUND_Y),
            radius = 128f
        ),
        topLeft = Offset(x - 128f, GROUND_Y - 26f),
        size = Size(256f, 52f)
    )

    withTransform({
        translate(left = x, top = y)
        rotate(degrees = if (defeated) -24f + sin(boss.animTime * 8f) * 8f else sway * 0.35f, pivot = Offset(0f, -130f))
    }) {
        // Outer ghostly aura halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x4480EDFF).copy(alpha = alpha), Color.Transparent),
                center = Offset(0f, -150f),
                radius = 138f
            ),
            radius = 138f,
            center = Offset(0f, -150f)
        )

        // Billowing spectral white-teal gown with wavy jagged bottom hem
        val gownWave = sin(boss.animTime * 5.2f) * 14f
        val gown = Path().apply {
            moveTo(-36f, -156f)
            quadraticTo(-82f, -92f, -94f + gownWave, -10f)
            quadraticTo(-58f, 18f - gownWave * 0.4f, -26f, -14f)
            quadraticTo(0f, 16f + gownWave * 0.5f, 28f, -12f)
            quadraticTo(62f, 22f - gownWave * 0.4f, 94f - gownWave, -8f)
            quadraticTo(82f, -92f, 36f, -156f)
            close()
        }
        drawPath(
            gown,
            if (flash) Color.White else Brush.verticalGradient(
                colors = listOf(Color(0xFFE0F7FA), Color(0xFF99F6E4), Color(0xFF0E7490))
            ).let { Color(0xFFD5F4FF).copy(alpha = alpha) }
        )
        if (!flash) {
            drawPath(
                gown,
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF0FDFA).copy(alpha = alpha), Color(0xFF5EEAD4).copy(alpha = alpha * 0.85f), Color(0xFF0D9488).copy(alpha = alpha * 0.55f))
                )
            )
        }
        drawPath(gown, InkEspresso.copy(alpha = alpha), style = bossStroke)

        // Floating long dark hair swirling behind veil
        val hair = Path().apply {
            moveTo(-46f, -212f)
            cubicTo(-88f, -172f, -72f, -95f, -98f + gownWave * 0.6f, -45f)
            lineTo(98f - gownWave * 0.6f, -45f)
            cubicTo(72f, -95f, 88f, -172f, 46f, -212f)
            close()
        }
        drawPath(hair, Color(0xFF0F172A).copy(alpha = alpha * 0.85f))

        // Pale ghostly face
        drawOval(
            color = if (flash) Color.White else Color(0xFFE2F1F8).copy(alpha = alpha),
            topLeft = Offset(-36f, -220f),
            size = Size(72f, 78f)
        )
        drawOval(InkEspresso.copy(alpha = alpha), Offset(-36f, -220f), Size(72f, 78f), style = bossStroke)

        // Flowing translucent bridal veil arching over head
        val veil = Path().apply {
            moveTo(-42f, -198f)
            quadraticTo(0f, -268f, 42f, -198f)
            quadraticTo(76f, -162f, 78f - gownWave * 0.5f, -110f)
            quadraticTo(46f, -148f, 36f, -184f)
            quadraticTo(0f, -238f, -36f, -184f)
            quadraticTo(-46f, -148f, -78f + gownWave * 0.5f, -110f)
            quadraticTo(-76f, -162f, -42f, -198f)
            close()
        }
        drawPath(veil, Color(0xCCF0FDFA).copy(alpha = alpha * 0.85f))
        drawPath(veil, InkEspresso.copy(alpha = alpha * 0.7f), style = detailStroke)

        // Glowing cyan weeping eyes & streaming tears!
        val tearPulse = (boss.animTime * 2.4f) % 1f
        val eyeCol = if (boss.phaseNumber >= 3) ParryPink else Color(0xFF38BDF8)
        drawCircle(eyeCol, 8f, Offset(-14f, -186f))
        drawCircle(eyeCol, 8f, Offset(14f, -186f))
        drawCircle(Color.White, 3f, Offset(-15f, -188f))
        drawCircle(Color.White, 3f, Offset(13f, -188f))
        // Streaming tear ribbons
        drawLine(Color(0xFF7CE8FF), Offset(-14f, -176f), Offset(-16f, -142f + tearPulse * 14f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(Color(0xFF7CE8FF), Offset(14f, -176f), Offset(16f, -142f + tearPulse * 14f), strokeWidth = 5f, cap = StrokeCap.Round)

        // Dramatic wailing oval mouth!
        val wailOpen = if (boss.telegraphTimer > 0f) 24f else 13f + abs(sin(boss.animTime * 6f)) * 8f
        drawOval(Color(0xFF0F172A), Offset(-12f, -164f), Size(24f, wailOpen))

        // Reaching ghostly arms waving spectral sleeves
        val armWave = sin(boss.animTime * 4.5f) * 16f
        drawLine(Color(0xFFE2F1F8).copy(alpha = alpha), Offset(-34f, -144f), Offset(-96f, -138f + armWave), strokeWidth = 14f, cap = StrokeCap.Round)
        drawLine(Color(0xFFE2F1F8).copy(alpha = alpha), Offset(34f, -144f), Offset(86f, -124f - armWave), strokeWidth = 13f, cap = StrokeCap.Round)
        drawCircle(Color(0xFF99F6E4).copy(alpha = alpha * 0.7f), 14f, Offset(-98f, -138f + armWave))
    }

    if (defeated || boss.phaseBurstTimer > 0f) {
        drawDizzyRing(Offset(x, y - 245f), boss.animTime, Color(0xFF7CE8FF))
    }
}

/**
 * BOSS: EL CHARRO NEGRO (Night-only Folklore Boss at Camino del Diablo)
 * Imposing phantom mariachi charro riding a dark fiery shadow steed with golden trim,
 * wide embroidered sombrero, glowing amber eyes, and spectral golden whip!
 */
fun DrawScope.drawCharroNegroBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f || boss.phaseBurstTimer > 0.55f
    val x = boss.x
    val gallop = if (defeated) 0f else abs(sin(boss.animTime * 7.5f)) * 16f
    val y = boss.y - gallop
    val legSwing = if (defeated) 0f else sin(boss.animTime * 9.5f) * 24f

    // Fiery amber shadow under the phantom horse
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88F97316), Color.Transparent),
            center = Offset(x, GROUND_Y),
            radius = 148f
        ),
        topLeft = Offset(x - 148f, GROUND_Y - 24f),
        size = Size(296f, 48f)
    )

    withTransform({
        translate(left = x, top = y)
        rotate(degrees = if (defeated) 18f + sin(boss.animTime * 9f) * 6f else -sin(boss.animTime * 7.5f) * 3f, pivot = Offset(0f, -110f))
    }) {
        val horseBody = if (flash) Color.White else Color(0xFF1E1B2E)
        val goldTrim = Color(0xFFFBBF24)
        val ember = Color(0xFFF97316)

        // Blazing spectral tail
        val tailWave = sin(boss.animTime * 11f) * 14f
        val tail = Path().apply {
            moveTo(76f, -116f)
            quadraticTo(128f, -104f + tailWave, 142f, -48f + tailWave)
            quadraticTo(116f, -68f, 84f, -86f)
            close()
        }
        drawPath(tail, ember)
        drawPath(tail, goldTrim, style = detailStroke)

        // Horse legs with glowing hooves
        listOf(-54f, -26f, 28f, 54f).forEachIndexed { idx, lx ->
            val swing = if (idx % 2 == 0) legSwing else -legSwing
            drawLine(horseBody, Offset(lx, -74f), Offset(lx + swing * 0.8f, -8f), strokeWidth = 18f, cap = StrokeCap.Round)
            drawCircle(ember, 10f, Offset(lx + swing * 0.8f, -6f))
        }

        // Shadow steed muscular body
        drawOval(horseBody, Offset(-88f, -142f), Size(176f, 84f))
        drawOval(InkEspresso, Offset(-88f, -142f), Size(176f, 84f), style = bossStroke)

        // Horse neck & head rearing menacingly to the left
        val neck = Path().apply {
            moveTo(-58f, -124f)
            lineTo(-96f, -198f)
            lineTo(-56f, -208f)
            lineTo(-28f, -132f)
            close()
        }
        drawPath(neck, horseBody)
        drawPath(neck, InkEspresso, style = bossStroke)
        drawOval(horseBody, Offset(-138f, -218f), Size(72f, 44f))
        drawOval(InkEspresso, Offset(-138f, -218f), Size(72f, 44f), style = bossStroke)
        // Fiery horse eye & mane
        drawCircle(MustardBright, 7f, Offset(-92f, -198f))
        drawCircle(Color.White, 2.5f, Offset(-94f, -200f))
        drawLine(ember, Offset(-72f, -212f), Offset(-48f, -152f), strokeWidth = 10f, cap = StrokeCap.Round)

        // Ornate silver/gold charro saddle blanket
        drawRoundRect(VintageCrimson, Offset(-34f, -148f), Size(68f, 48f), CornerRadius(10f, 10f))
        drawRoundRect(goldTrim, Offset(-34f, -148f), Size(68f, 48f), CornerRadius(10f, 10f), style = Stroke(4f))

        // EL CHARRO NEGRO RIDER (black embroidered jacket + golden buttons + skull/shadow face)
        drawRoundRect(if (flash) Color.White else Color(0xFF0F172A), Offset(-36f, -216f), Size(72f, 78f), CornerRadius(16f, 16f))
        drawRoundRect(goldTrim, Offset(-36f, -216f), Size(72f, 78f), CornerRadius(16f, 16f), style = Stroke(3.5f))
        // Golden chest frogs / buttons
        listOf(-198f, -180f, -162f).forEach { by ->
            drawLine(goldTrim, Offset(-18f, by), Offset(18f, by), strokeWidth = 4f, cap = StrokeCap.Round)
            drawCircle(goldTrim, 4.5f, Offset(0f, by))
        }
        // Red bow tie (moño charro)
        drawOval(VintageCrimson, Offset(-16f, -220f), Size(16f, 10f))
        drawOval(VintageCrimson, Offset(0f, -220f), Size(16f, 10f))

        // Mysterious shadowed head with glowing golden-amber eyes
        drawCircle(if (flash) Color.White else Color(0xFF1E1B2E), 32f, Offset(0f, -248f))
        drawCircle(InkEspresso, 32f, Offset(0f, -248f), style = bossStroke)
        val eyeGlow = if (boss.phaseNumber >= 3) ParryPink else MustardBright
        drawCircle(eyeGlow, 6.5f, Offset(-13f, -248f))
        drawCircle(eyeGlow, 6.5f, Offset(7f, -248f))
        drawLine(goldTrim, Offset(-12f, -230f), Offset(8f, -230f), strokeWidth = 4f, cap = StrokeCap.Round)

        // ICONIC WIDE BLACK CHARRO SOMBRERO WITH GOLDEN EMBROIDERY!
        val crown = Path().apply {
            moveTo(-30f, -270f)
            lineTo(-22f, -314f)
            lineTo(22f, -314f)
            lineTo(30f, -270f)
            close()
        }
        drawPath(crown, Color(0xFF0F172A))
        drawPath(crown, goldTrim, style = Stroke(3.5f))
        drawOval(Color(0xFF0F172A), Offset(-88f, -284f), Size(176f, 34f))
        drawOval(goldTrim, Offset(-88f, -284f), Size(176f, 34f), style = Stroke(4.5f))

        // Raised arm cracking a glowing whip or holding a golden cursed coin
        val whipAngle = sin(boss.animTime * 8f) * 20f
        withTransform({ rotate(whipAngle, pivot = Offset(-36f, -198f)) }) {
            drawLine(Color(0xFF0F172A), Offset(-34f, -198f), Offset(-86f, -214f), strokeWidth = 12f, cap = StrokeCap.Round)
            drawLine(goldTrim, Offset(-86f, -214f), Offset(-140f, -182f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
    }

    if (defeated || boss.phaseBurstTimer > 0f) {
        drawDizzyRing(Offset(x, y - 325f), boss.animTime, MustardBright)
    }
}

/**
 * BOSS: ABUELITA MALICE (¡A barrer bien! Chase level)
 * Energetic cartoon Mexican grandma wearing floral apron, purple glasses, hair bun,
 * and wildly swinging a giant wooden broom while chasing Tocino & Pingüino!
 */
fun DrawScope.drawAbuelitaMaliceBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f
    val x = boss.dogChaseX
    val hop = if (defeated) 0f else abs(sin(boss.animTime * 15f)) * 16f
    val step = if (defeated) 0f else sin(boss.animTime * 18f) * 20f
    val broomSwing = if (defeated) 45f else sin(boss.animTime * 16f) * 32f

    drawOval(Color(0x3C1F2A44), Offset(x - 74f, GROUND_Y - 10f), Size(148f, 20f))

    withTransform({ translate(left = x, top = GROUND_Y - hop) }) {
        // Sprinting cozy slippers!
        drawRoundRect(Color(0xFF9333EA), Offset(-28f - step, -18f), Size(34f, 18f), CornerRadius(9f, 9f))
        drawRoundRect(InkEspresso, Offset(-28f - step, -18f), Size(34f, 18f), CornerRadius(9f, 9f), style = detailStroke)
        drawRoundRect(Color(0xFF9333EA), Offset(6f + step, -18f), Size(34f, 18f), CornerRadius(9f, 9f))
        drawRoundRect(InkEspresso, Offset(6f + step, -18f), Size(34f, 18f), CornerRadius(9f, 9f), style = detailStroke)

        // Bright magenta dress & white floral apron
        val dress = Path().apply {
            moveTo(-40f, -138f)
            lineTo(38f, -138f)
            lineTo(66f, -18f)
            lineTo(-68f, -18f)
            close()
        }
        drawPath(dress, if (flash) Color.White else Color(0xFFBE185D))
        drawPath(dress, InkEspresso, style = bossStroke)
        drawRoundRect(ParchmentCream, Offset(-18f, -124f), Size(54f, 88f), CornerRadius(12f, 12f))
        drawRoundRect(InkEspresso, Offset(-18f, -124f), Size(54f, 88f), CornerRadius(12f, 12f), style = detailStroke)
        // Cute tiny polka dots on apron
        drawCircle(ParryPink, 4f, Offset(2f, -92f))
        drawCircle(MustardBright, 4f, Offset(20f, -72f))
        drawCircle(RetroTeal, 4f, Offset(4f, -54f))

        // Head with white hair & high bun!
        drawCircle(Color(0xFFE2E8F0), 26f, Offset(-32f, -214f)) // hair bun
        drawCircle(InkEspresso, 26f, Offset(-32f, -214f), style = bossStroke)
        drawCircle(if (flash) Color.White else Color(0xFFF3C6A8), 42f, Offset(2f, -172f))
        drawCircle(InkEspresso, 42f, Offset(2f, -172f), style = bossStroke)
        drawArc(Color(0xFFE2E8F0), 180f, 180f, true, Offset(-40f, -218f), Size(84f, 52f))
        drawArc(InkEspresso, 180f, 180f, true, Offset(-40f, -218f), Size(84f, 52f), style = bossStroke)

        // Round glasses gleaming fiercely!
        drawCircle(Color(0xFFD0F4FF), 12f, Offset(6f, -176f))
        drawCircle(Color(0xFFD0F4FF), 12f, Offset(28f, -176f))
        drawCircle(Color(0xFF7E22CE), 12f, Offset(6f, -176f), style = Stroke(3.5f))
        drawCircle(Color(0xFF7E22CE), 12f, Offset(28f, -176f), style = Stroke(3.5f))
        drawCircle(InkEspresso, 5f, Offset(8f, -176f))
        drawCircle(InkEspresso, 5f, Offset(30f, -176f))

        // Angry expressive eyebrows & shouting mouth!
        drawLine(InkEspresso, Offset(-4f, -194f), Offset(18f, -186f), strokeWidth = 5.5f, cap = StrokeCap.Round)
        drawLine(InkEspresso, Offset(38f, -194f), Offset(22f, -186f), strokeWidth = 5.5f, cap = StrokeCap.Round)
        drawOval(VintageCrimson, Offset(8f, -158f), Size(24f, 14f))
        drawOval(InkEspresso, Offset(8f, -158f), Size(24f, 14f), style = detailStroke)

        // Giant Wooden Broom held forward swinging furiously!
        withTransform({ rotate(degrees = broomSwing - 28f, pivot = Offset(26f, -112f)) }) {
            drawLine(Color(0xFF8C4E2A), Offset(-14f, -86f), Offset(118f, -162f), strokeWidth = 11f, cap = StrokeCap.Round)
            drawLine(InkEspresso, Offset(-14f, -86f), Offset(118f, -162f), strokeWidth = 3f, cap = StrokeCap.Round)
            // Golden straw bristle head
            val bristles = Path().apply {
                moveTo(104f, -156f)
                lineTo(154f, -206f)
                lineTo(182f, -168f)
                lineTo(120f, -138f)
                close()
            }
            drawPath(bristles, MustardBright)
            drawPath(bristles, InkEspresso, style = bossStroke)
            // Red binding strap
            drawLine(VintageCrimson, Offset(112f, -152f), Offset(128f, -142f), strokeWidth = 9f, cap = StrokeCap.Round)
            // Hand gripping handle
            drawCircle(Color(0xFFF3C6A8), 11f, Offset(38f, -116f))
            drawCircle(InkEspresso, 11f, Offset(38f, -116f), style = detailStroke)
        }

        // Little steam puffs of pure grandma energy!
        if (!defeated) {
            val puff = sin(boss.animTime * 20f) * 6f
            drawCircle(Color.White.copy(alpha = 0.85f), 11f, Offset(-42f, -196f + puff))
            drawCircle(Color.White.copy(alpha = 0.85f), 9f, Offset(44f, -204f - puff))
        }
    }

    if (defeated) {
        drawDizzyRing(Offset(x + 12f, GROUND_Y - 236f), boss.animTime, MustardBright)
    }
}

private fun DrawScope.drawDizzyRing(center: Offset, animTime: Float, color: Color) {
    for (i in 0 until 4) {
        val a = animTime * 5.2f + (i * Math.PI / 2f).toFloat()
        val sx = center.x + cos(a) * 46f
        val sy = center.y + sin(a) * 14f
        drawCircle(color, 9f, Offset(sx, sy))
        drawCircle(Color.White, 4f, Offset(sx - 2f, sy - 2f))
        drawCircle(InkEspresso, 9f, Offset(sx, sy), style = detailStroke)
    }
}

/**
 * Dynamic Day / Sunset / Night sky & ambient lighting overlay drawn over **El Barrio**.
 * Smoothly transforms the sunny neighborhood into a golden sunset or starry indigo night
 * with crescent moon, twinkling stars, and glowing drifting fireflies!
 */
fun DrawScope.drawWorldDayNightOverlay(
    hour: Float,
    time: Float,
    cameraX: Float,
    visibleW: Float
) {
    val h = ((hour % 24f) + 24f) % 24f
    val isNight = h >= 19f || h < 6f
    val isSunset = (h >= 17f && h < 19f) || (h >= 6f && h < 7.5f)

    when {
        isNight -> {
            val depth = when {
                h >= 21f || h < 4.5f -> 0.56f
                h in 19f..21f -> 0.28f + ((h - 19f) / 2f) * 0.28f
                else -> 0.28f + ((6f - h) / 1.5f) * 0.28f
            }
            drawRect(
                color = Color(0xFF0B1130).copy(alpha = depth),
                topLeft = Offset(cameraX, 0f),
                size = Size(visibleW + 4f, WORLD_H)
            )

            // Glowing Moon anchored gently across the night sky viewport
            val moonPos = Offset(cameraX + visibleW * 0.80f, 128f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66E0F2FE), Color(0x00E0F2FE)),
                    center = moonPos,
                    radius = 120f
                ),
                radius = 120f,
                center = moonPos
            )
            drawCircle(Color(0xFFFEF9C3), 38f, moonPos)
            drawCircle(Color(0xFF172042).copy(alpha = 0.8f), 32f, Offset(moonPos.x + 14f, moonPos.y - 8f))

            // Twinkling stars
            repeat(28) { i ->
                val sx = cameraX + ((i * 97f + 40f) % visibleW.coerceAtLeast(320f))
                val sy = 28f + ((i * 43f) % 190f)
                val tw = 0.35f + 0.65f * abs(sin(time * (1.8f + (i % 4) * 0.5f) + i))
                drawCircle(Color(0xFFFFFBEB).copy(alpha = tw), if (i % 5 == 0) 3.2f else 2f, Offset(sx, sy))
            }

            // Drifting glowing fireflies along El Barrio at night!
            repeat(12) { i ->
                val fx = cameraX + ((i * 128f + time * (16f + (i % 3) * 6f)) % visibleW.coerceAtLeast(320f))
                val fy = 360f + sin(time * 2.1f + i * 1.3f) * 90f
                val pulse = 0.35f + 0.65f * abs(sin(time * 3.8f + i))
                drawCircle(Color(0xFFFEF08A).copy(alpha = pulse * 0.45f), 11f, Offset(fx, fy))
                drawCircle(Color(0xFFFFFFC2).copy(alpha = pulse), 3.4f, Offset(fx, fy))
            }
        }
        isSunset -> {
            val sunsetAlpha = 0.24f + 0.10f * sin(time * 0.3f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF7C2D12).copy(alpha = sunsetAlpha * 0.8f), Color(0xFFFB923C).copy(alpha = sunsetAlpha), Color(0xFFFDE047).copy(alpha = 0.08f))
                ),
                topLeft = Offset(cameraX, 0f),
                size = Size(visibleW + 4f, WORLD_H)
            )
        }
    }
}
