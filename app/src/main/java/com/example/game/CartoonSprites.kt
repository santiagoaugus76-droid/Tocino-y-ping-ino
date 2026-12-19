package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.theme.BaconDark
import com.example.ui.theme.BaconFat
import com.example.ui.theme.BaconRed
import com.example.ui.theme.BoxerBrown
import com.example.ui.theme.BoxerCream
import com.example.ui.theme.BoxerDark
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.MustardGold
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParryPink
import com.example.ui.theme.PenguinBeak
import com.example.ui.theme.PenguinBelly
import com.example.ui.theme.PenguinHighlight
import com.example.ui.theme.PenguinNavy
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.TupperwareTint
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val cleanStroke = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val softThin = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)

fun DrawScope.drawHero(
    kind: HeroKind,
    x: Float,
    y: Float,
    facing: Float,
    animTime: Float,
    ducking: Boolean,
    onGround: Boolean,
    scale: Float = 1f,
    invulnAlpha: Float = 1f,
    shooting: Boolean = false,
    quality: GraphicsQuality = GraphicsQuality.HIGH,
    costume: CostumeKind = CostumeKind.CLASSIC,
    shieldActive: Boolean = false,
    shieldEnergy: Float = 100f,
    shieldFlash: Float = 0f,
    landSquash: Float = 0f,
    celebrate: Boolean = false,
    jumpStretch: Float = 0f
) {
    val victoryHop = if (celebrate) abs(sin(animTime * 9.5f)) * 28f else 0f
    val bob = if (onGround && !ducking && !celebrate) abs(sin(animTime * 11f)) * 7f else 0f
    val tilt = when {
        celebrate -> sin(animTime * 12f) * 10f
        onGround && !ducking -> sin(animTime * 11f) * 4.2f
        facing >= 0 -> -8.5f
        else -> 8.5f
    }
    val landCompress = (landSquash * 0.28f).coerceIn(0f, 0.28f)
    val stretchLift = (jumpStretch * 0.18f).coerceIn(0f, 0.18f)
    val squashY = (if (ducking) 0.58f else 1f) - landCompress + stretchLift
    val squashX = (if (ducking) 1.26f else 1f) + landCompress * 0.9f - stretchLift * 0.55f
    val isPenguin = kind == HeroKind.PINGUINO

    // Crisp modern contact shadow
    if (quality != GraphicsQuality.LOW) {
        val shadowScale = (1f - ((GROUND_Y - (y - victoryHop)) / 420f)).coerceIn(0.42f, 1f)
        drawOval(
            color = Color(0x361F2A44),
            topLeft = Offset(x - 32f * scale * shadowScale, GROUND_Y - 7f),
            size = Size(64f * scale * shadowScale, 15f * shadowScale)
        )
    }

    drawHeroCostumeAuraFx(
        costume = costume,
        x = x,
        y = y - bob - victoryHop,
        animTime = animTime,
        alpha = invulnAlpha,
        facing = facing,
        scale = scale,
        quality = quality
    )

    withTransform({
        translate(left = x, top = y - bob - victoryHop)
        rotate(degrees = tilt * facing, pivot = Offset(0f, -45f))
        scale(scaleX = facing * scale * squashX, scaleY = scale * squashY, pivot = Offset.Zero)
    }) {
        drawHeroCostumeBack(costume = costume, animTime = animTime, alpha = invulnAlpha, isPenguin = isPenguin)
        if (kind == HeroKind.TOCINO) {
            drawMinimalTocino(animTime, invulnAlpha, shooting, quality)
        } else {
            drawMinimalPinguino(animTime, invulnAlpha, shooting, quality)
        }
        drawHeroCostumeFront(costume = costume, animTime = animTime, alpha = invulnAlpha, isPenguin = isPenguin)
    }

    if (shieldActive) {
        drawShieldDome(
            x = x,
            y = y - bob - victoryHop,
            energy = shieldEnergy,
            flash = shieldFlash,
            costume = costume,
            animTime = animTime
        )
    }
}

private fun DrawScope.drawMinimalTocino(
    animTime: Float,
    alpha: Float,
    shooting: Boolean,
    quality: GraphicsQuality
) {
    val wave = sin(animTime * 8.5f) * 3.5f
    val step = sin(animTime * 13f) * 11f

    drawLine(InkEspresso.copy(alpha = alpha), Offset(-11f, -24f), Offset(-13f + step, -5f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(InkEspresso.copy(alpha = alpha), Offset(11f, -24f), Offset(13f - step, -5f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFF334155).copy(alpha = alpha), Offset(-22f + step, -11f), Size(20f, 11f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF334155).copy(alpha = alpha), Offset(2f - step, -11f), Size(20f, 11f), CornerRadius(6f, 6f))

    drawLine(BaconDark.copy(alpha = alpha), Offset(-18f, -52f), Offset(-32f, -38f + wave), strokeWidth = 8f, cap = StrokeCap.Round)
    drawCircle(ParchmentCream.copy(alpha = alpha), 7f, Offset(-34f, -36f + wave))

    val body = Path().apply {
        moveTo(-22f + wave * 0.35f, -96f)
        quadraticTo(0f, -104f, 24f + wave * 0.35f, -95f)
        cubicTo(32f, -72f, 21f, -52f, 27f - wave * 0.15f, -25f)
        quadraticTo(0f, -16f, -25f - wave * 0.15f, -25f)
        cubicTo(-19f, -52f, -31f, -72f, -22f + wave * 0.35f, -96f)
        close()
    }

    if (quality == GraphicsQuality.LOW) {
        drawPath(body, BaconRed.copy(alpha = alpha))
    } else {
        drawPath(
            path = body,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7A70).copy(alpha = alpha), BaconRed.copy(alpha = alpha), BaconDark.copy(alpha = alpha)),
                start = Offset(-24f, -100f),
                end = Offset(26f, -20f)
            )
        )
    }

    val ribbon1 = Path().apply {
        moveTo(-10f + wave * 0.3f, -96f)
        cubicTo(-17f, -72f, -5f, -50f, -11f - wave * 0.15f, -22f)
        lineTo(-2f - wave * 0.15f, -22f)
        cubicTo(4f, -50f, -8f, -72f, -1f + wave * 0.3f, -96f)
        close()
    }
    drawPath(ribbon1, BaconFat.copy(alpha = alpha))

    val ribbon2 = Path().apply {
        moveTo(10f + wave * 0.3f, -95f)
        cubicTo(17f, -71f, 7f, -50f, 13f - wave * 0.15f, -22f)
        lineTo(20f - wave * 0.15f, -22f)
        cubicTo(14f, -50f, 24f, -71f, 17f + wave * 0.3f, -95f)
        close()
    }
    drawPath(ribbon2, BaconFat.copy(alpha = alpha))

    if (quality == GraphicsQuality.HIGH) {
        drawLine(
            Color.White.copy(alpha = 0.45f * alpha),
            Offset(-18f + wave * 0.3f, -90f),
            Offset(-22f, -66f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
    }

    drawPath(body, InkEspresso.copy(alpha = alpha), style = cleanStroke)

    drawOval(Color(0x88FF9AA2).copy(alpha = alpha * 0.65f), Offset(-14f, -59f), Size(10f, 6f))
    drawOval(Color(0x88FF9AA2).copy(alpha = alpha * 0.65f), Offset(16f, -59f), Size(10f, 6f))

    drawGlossyEye(Offset(-2f, -68f), 6.5f, alpha)
    drawGlossyEye(Offset(14f, -68f), 6.5f, alpha)

    val smile = Path().apply {
        moveTo(-1f, -56f)
        quadraticTo(6f, -47f, 13f, -56f)
    }
    drawPath(smile, InkEspresso.copy(alpha = alpha), style = Stroke(3.6f, cap = StrokeCap.Round))

    val hand = Offset(if (shooting) 38f else 31f, if (shooting) -49f else -42f)
    drawLine(BaconDark.copy(alpha = alpha), Offset(19f, -51f), hand, strokeWidth = 8f, cap = StrokeCap.Round)
    drawCircle(ParchmentCream.copy(alpha = alpha), 7.5f, hand)
    drawCircle(InkEspresso.copy(alpha = alpha), 7.5f, hand, style = softThin)
    if (shooting) {
        drawCircle(MustardBright.copy(alpha = 0.92f), 9f, Offset(hand.x + 11f, hand.y))
        drawCircle(Color.White.copy(alpha = 0.95f), 4.5f, Offset(hand.x + 12f, hand.y))
    }
}

private fun DrawScope.drawMinimalPinguino(
    animTime: Float,
    alpha: Float,
    shooting: Boolean,
    quality: GraphicsQuality
) {
    val waddle = sin(animTime * 12f) * 9f

    drawOval(PenguinBeak.copy(alpha = alpha), Offset(-22f + waddle, -10f), Size(20f, 11f))
    drawOval(InkEspresso.copy(alpha = alpha), Offset(-22f + waddle, -10f), Size(20f, 11f), style = softThin)
    drawOval(PenguinBeak.copy(alpha = alpha), Offset(2f - waddle, -10f), Size(20f, 11f))
    drawOval(InkEspresso.copy(alpha = alpha), Offset(2f - waddle, -10f), Size(20f, 11f), style = softThin)

    drawOval(PenguinNavy.copy(alpha = alpha), Offset(-34f, -54f), Size(18f, 34f))

    if (quality == GraphicsQuality.LOW) {
        drawOval(PenguinNavy.copy(alpha = alpha), Offset(-30f, -88f), Size(60f, 82f))
    } else {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(PenguinHighlight.copy(alpha = alpha), PenguinNavy.copy(alpha = alpha), Color(0xFF19203A).copy(alpha = alpha)),
                center = Offset(-8f, -74f),
                radius = 72f
            ),
            topLeft = Offset(-30f, -88f),
            size = Size(60f, 82f)
        )
    }

    drawOval(PenguinBelly.copy(alpha = alpha), Offset(-19f, -60f), Size(40f, 50f))
    drawCircle(PenguinBelly.copy(alpha = alpha), 15f, Offset(-3f, -66f))
    drawCircle(PenguinBelly.copy(alpha = alpha), 15f, Offset(13f, -66f))

    if (quality == GraphicsQuality.HIGH) {
        drawOval(Color.White.copy(alpha = 0.28f * alpha), Offset(-16f, -82f), Size(18f, 8f))
    }

    drawOval(InkEspresso.copy(alpha = alpha), Offset(-30f, -88f), Size(60f, 82f), style = cleanStroke)

    drawOval(Color(0x66FF9EB5).copy(alpha = alpha), Offset(-14f, -60f), Size(9f, 5f))
    drawOval(Color(0x66FF9EB5).copy(alpha = alpha), Offset(18f, -60f), Size(9f, 5f))

    drawGlossyEye(Offset(-2f, -67f), 6f, alpha)
    drawGlossyEye(Offset(14f, -67f), 6f, alpha)

    val beak = Path().apply {
        moveTo(6f, -63f)
        lineTo(17f, -57f)
        lineTo(6f, -50f)
        lineTo(-2f, -57f)
        close()
    }
    drawPath(beak, PenguinBeak.copy(alpha = alpha))
    drawPath(beak, InkEspresso.copy(alpha = alpha), style = softThin)

    drawRoundRect(VintageCrimson.copy(alpha = alpha), Offset(-10f, -45f), Size(20f, 8f), CornerRadius(4f, 4f))
    drawCircle(MustardBright.copy(alpha = alpha), 3.5f, Offset(0f, -41f))

    val end = Offset(if (shooting) 36f else 28f, if (shooting) -49f else -40f)
    drawLine(PenguinNavy.copy(alpha = alpha), Offset(18f, -49f), end, strokeWidth = 11f, cap = StrokeCap.Round)
    if (shooting) {
        drawCircle(Color(0xFF7CE8FF).copy(alpha = 0.92f), 8.5f, Offset(end.x + 11f, end.y))
        drawCircle(Color.White.copy(alpha = 0.95f), 4f, Offset(end.x + 12f, end.y))
    }
}

private fun DrawScope.drawGlossyEye(center: Offset, radius: Float, alpha: Float) {
    drawCircle(InkEspresso.copy(alpha = alpha), radius, center)
    drawCircle(Color.White.copy(alpha = alpha), radius * 0.36f, Offset(center.x - radius * 0.3f, center.y - radius * 0.32f))
    drawCircle(Color.White.copy(alpha = alpha * 0.7f), radius * 0.16f, Offset(center.x + radius * 0.3f, center.y + radius * 0.25f))
}

private fun DrawScope.drawDizzyStars(center: Offset, animTime: Float, count: Int = 3) {
    for (i in 0 until count) {
        val a = animTime * 5.2f + (i * 2f * Math.PI / count).toFloat()
        val sx = center.x + cos(a) * 44f
        val sy = center.y + sin(a) * 14f
        drawCircle(MustardBright, 9f, Offset(sx, sy))
        drawCircle(Color.White, 4f, Offset(sx - 2f, sy - 2f))
        drawCircle(InkEspresso, 9f, Offset(sx, sy), style = softThin)
    }
}

// -----------------------------------------------------------------------------
// BOSS 1: DON CHUY EL TAQUERO + APRENDIZ + TROMPO DE PASTOR
// -----------------------------------------------------------------------------
fun DrawScope.drawTaqueroBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f || boss.phaseBurstTimer > 0.55f
    val x = boss.x
    val y = boss.y
    val dizzyTilt = if (defeated) sin(boss.animTime * 11f) * 16f else if (boss.phaseBurstTimer > 0f) sin(boss.animTime * 28f) * 12f else 0f

    val trompoX = x + 98f
    val trompoY = GROUND_Y - 12f
    drawLine(InkEspresso, Offset(trompoX, trompoY), Offset(trompoX, trompoY - 190f), strokeWidth = 6f)
    val meat = Path().apply {
        moveTo(trompoX - 38f, trompoY - 155f)
        lineTo(trompoX + 38f, trompoY - 155f)
        lineTo(trompoX + 20f, trompoY - 40f)
        lineTo(trompoX - 20f, trompoY - 40f)
        close()
    }
    drawPath(meat, if (flash) Color.White else Color(0xFFD14B2F))
    drawPath(meat, InkEspresso, style = cleanStroke)
    drawOval(MustardBright, Offset(trompoX - 26f, trompoY - 174f), Size(52f, 22f))
    drawOval(InkEspresso, Offset(trompoX - 26f, trompoY - 174f), Size(52f, 22f), style = softThin)

    if (boss.apprenticeVisible) {
        drawMiniTaquero(boss.apprenticeX, GROUND_Y, boss.animTime, flash)
    }

    drawOval(Color(0x361F2A44), Offset(x - 68f, GROUND_Y - 10f), Size(136f, 20f))

    val sway = sin(boss.animTime * 4f) * 5f
    withTransform({
        translate(left = x, top = y)
        rotate(dizzyTilt, pivot = Offset(0f, -90f))
    }) {
        drawRoundRect(InkEspresso, Offset(-34f, -48f), Size(20f, 44f), CornerRadius(10f, 10f))
        drawRoundRect(InkEspresso, Offset(14f, -48f), Size(20f, 44f), CornerRadius(10f, 10f))
        drawRoundRect(Color(0xFF334155), Offset(-46f, -16f), Size(34f, 16f), CornerRadius(8f, 8f))
        drawRoundRect(Color(0xFF334155), Offset(8f, -16f), Size(34f, 16f), CornerRadius(8f, 8f))

        drawOval(if (flash) Color.White else VintageCrimson, Offset(-64f, -158f), Size(128f, 122f))
        drawOval(InkEspresso, Offset(-64f, -158f), Size(128f, 122f), style = cleanStroke)
        drawRoundRect(if (flash) Color.White else ParchmentCream, Offset(-42f, -126f), Size(84f, 88f), CornerRadius(16f, 16f))
        drawRoundRect(InkEspresso, Offset(-42f, -126f), Size(84f, 88f), CornerRadius(16f, 16f), style = softThin)
        drawLine(MustardGold, Offset(-20f, -122f), Offset(-20f, -42f), strokeWidth = 5f)
        drawLine(MustardGold, Offset(20f, -122f), Offset(20f, -42f), strokeWidth = 5f)

        drawCircle(if (flash) Color.White else Color(0xFFE8B088), 44f, Offset(sway * 0.4f, -172f))
        drawCircle(InkEspresso, 44f, Offset(sway * 0.4f, -172f), style = cleanStroke)

        val hat = Path().apply {
            moveTo(-34f, -206f)
            quadraticTo(-48f, -242f, -14f, -244f)
            quadraticTo(0f, -264f, 18f, -244f)
            quadraticTo(48f, -240f, 34f, -206f)
            close()
        }
        drawPath(hat, Color.White)
        drawPath(hat, InkEspresso, style = cleanStroke)
        drawRoundRect(VintageCrimson, Offset(-36f, -214f), Size(72f, 14f), CornerRadius(6f, 6f))

        drawGlossyEye(Offset(-18f, -178f), 7f, 1f)
        drawGlossyEye(Offset(6f, -178f), 7f, 1f)
        drawLine(InkEspresso, Offset(-30f, -195f), Offset(-7f, -189f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkEspresso, Offset(18f, -195f), Offset(-1f, -189f), strokeWidth = 6f, cap = StrokeCap.Round)

        val stache = Path().apply {
            moveTo(-6f, -160f)
            cubicTo(-30f, -172f, -52f, -146f, -42f, -138f)
            quadraticTo(-26f, -144f, -6f, -148f)
            quadraticTo(14f, -144f, 30f, -138f)
            cubicTo(40f, -146f, 18f, -172f, -6f, -160f)
            close()
        }
        drawPath(stache, InkEspresso)

        if (defeated) {
            // Surrender white flag waving!
            drawLine(InkEspresso, Offset(-50f, -126f), Offset(-95f, -225f), strokeWidth = 7f, cap = StrokeCap.Round)
            drawRoundRect(Color.White, Offset(-145f, -238f), Size(56f, 36f), CornerRadius(6f, 6f))
            drawRoundRect(InkEspresso, Offset(-145f, -238f), Size(56f, 36f), CornerRadius(6f, 6f), style = softThin)
        } else {
            val spatAngle = sin(boss.animTime * if (boss.phaseTwo) 9f else 5f) * 18f
            withTransform({ rotate(degrees = spatAngle, pivot = Offset(-52f, -124f)) }) {
                drawLine(InkEspresso, Offset(-50f, -126f), Offset(-112f, -148f), strokeWidth = 10f, cap = StrokeCap.Round)
                drawCircle(ParchmentCream, 12f, Offset(-112f, -148f))
                drawLine(Color(0xFF8C4E2A), Offset(-112f, -148f), Offset(-136f, -196f), strokeWidth = 8f)
                drawRoundRect(Color(0xFFE2E8F0), Offset(-166f, -238f), Size(46f, 44f), CornerRadius(8f, 8f))
                drawRoundRect(InkEspresso, Offset(-166f, -238f), Size(46f, 44f), CornerRadius(8f, 8f), style = softThin)
            }
        }
    }

    if (defeated || boss.phaseBurstTimer > 0f) {
        drawDizzyStars(Offset(x, y - 248f), boss.animTime)
    }
}

private fun DrawScope.drawMiniTaquero(x: Float, y: Float, t: Float, flash: Boolean) {
    val bob = abs(sin(t * 7f)) * 10f
    withTransform({ translate(x, y - bob) }) {
        drawOval(if (flash) Color.White else RetroTeal, Offset(-36f, -104f), Size(72f, 82f))
        drawOval(InkEspresso, Offset(-36f, -104f), Size(72f, 82f), style = softThin)
        drawCircle(if (flash) Color.White else Color(0xFFE8B088), 28f, Offset(0f, -118f))
        drawCircle(InkEspresso, 28f, Offset(0f, -118f), style = softThin)
        drawOval(Color.White, Offset(-24f, -158f), Size(48f, 24f))
        drawOval(InkEspresso, Offset(-24f, -158f), Size(48f, 24f), style = softThin)
        drawGlossyEye(Offset(-10f, -120f), 4.5f, 1f)
        drawGlossyEye(Offset(6f, -120f), 4.5f, 1f)
        drawLine(InkEspresso, Offset(-18f, -106f), Offset(10f, -106f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
}

// -----------------------------------------------------------------------------
// BOSS 2: OLGA Y SU TOPE GIGANTE ("Por no lavar los trastes")
// -----------------------------------------------------------------------------
fun DrawScope.drawMamaTopeBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f || boss.phaseBurstTimer > 0.55f
    val x = boss.x
    val y = boss.y
    val dizzyTilt = if (defeated) 28f + sin(boss.animTime * 9f) * 8f else if (boss.phaseBurstTimer > 0f) sin(boss.animTime * 28f) * 14f else 0f

    drawOval(Color(0x361F2A44), Offset(x - 70f, GROUND_Y - 10f), Size(140f, 20f))

    val swing = sin(boss.animTime * if (boss.phaseTwo) 8f else 4.5f) * 20f
    withTransform({
        translate(x, y)
        rotate(dizzyTilt, pivot = Offset(0f, -70f))
    }) {
        drawRoundRect(ParryPink, Offset(-42f, -18f), Size(36f, 18f), CornerRadius(9f, 9f))
        drawRoundRect(ParryPink, Offset(8f, -18f), Size(36f, 18f), CornerRadius(9f, 9f))

        val dress = Path().apply {
            moveTo(-42f, -148f)
            lineTo(42f, -148f)
            lineTo(72f, -18f)
            lineTo(-72f, -18f)
            close()
        }
        drawPath(dress, if (flash) Color.White else RetroTeal)
        drawPath(dress, InkEspresso, style = cleanStroke)

        drawRoundRect(Color.White, Offset(-34f, -138f), Size(68f, 96f), CornerRadius(14f, 14f))
        drawRoundRect(InkEspresso, Offset(-34f, -138f), Size(68f, 96f), CornerRadius(14f, 14f), style = softThin)

        drawCircle(if (flash) Color.White else Color(0xFFF3C6A8), 44f, Offset(0f, -176f))
        drawCircle(InkEspresso, 44f, Offset(0f, -176f), style = cleanStroke)

        drawCircle(Color(0xFF472D20), 22f, Offset(-32f, -206f))
        drawCircle(Color(0xFF472D20), 26f, Offset(0f, -216f))
        drawCircle(Color(0xFF472D20), 22f, Offset(32f, -206f))
        drawRoundRect(ParryPink, Offset(-44f, -226f), Size(28f, 16f), CornerRadius(7f, 7f))
        drawRoundRect(MustardBright, Offset(-12f, -238f), Size(30f, 16f), CornerRadius(7f, 7f))
        drawRoundRect(SageMint, Offset(18f, -224f), Size(28f, 16f), CornerRadius(7f, 7f))

        if (boss.phaseTwo || defeated) {
            val puff = sin(boss.animTime * 16f) * 8f
            drawCircle(Color.White.copy(alpha = 0.85f), 14f, Offset(-56f, -198f + puff))
            drawCircle(Color.White.copy(alpha = 0.85f), 14f, Offset(56f, -198f - puff))
        }

        drawGlossyEye(Offset(-18f, -182f), 7f, 1f)
        drawGlossyEye(Offset(6f, -182f), 7f, 1f)
        drawLine(InkEspresso, Offset(-32f, -201f), Offset(-5f, -191f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(InkEspresso, Offset(20f, -201f), Offset(-2f, -191f), strokeWidth = 7f, cap = StrokeCap.Round)

        drawOval(VintageCrimson, Offset(-20f, -162f), Size(32f, 18f))
        drawOval(InkEspresso, Offset(-20f, -162f), Size(32f, 18f), style = softThin)

        val topeSwing = if (defeated) 72f else swing - 20f
        withTransform({ rotate(degrees = topeSwing, pivot = Offset(-46f, -132f)) }) {
            drawLine(InkEspresso, Offset(-46f, -132f), Offset(-112f, -168f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFF3C6A8), 11f, Offset(-112f, -168f))
            drawRoundRect(TupperwareTint, Offset(-188f, -220f), Size(86f, 64f), CornerRadius(14f, 14f))
            drawRoundRect(InkEspresso, Offset(-188f, -220f), Size(86f, 64f), CornerRadius(14f, 14f), style = cleanStroke)
            drawRoundRect(
                color = if (boss.phaseNumber >= 3) ParryPink else if (boss.phaseTwo) VintageCrimson else SageMint,
                topLeft = Offset(-196f, -234f),
                size = Size(102f, 18f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            drawRoundRect(InkEspresso, Offset(-196f, -234f), Size(102f, 18f), CornerRadius(7f, 7f), style = cleanStroke)
        }
    }

    if (defeated) {
        // Giant cartoon soap bubble encapsulating Olga's funny defeat!
        drawCircle(Color(0x457CE8FF), 125f, Offset(x, y - 125f))
        drawCircle(Color.White.copy(alpha = 0.72f), 125f, Offset(x, y - 125f), style = Stroke(5f))
        drawDizzyStars(Offset(x, y - 245f), boss.animTime)
    } else if (boss.phaseBurstTimer > 0f) {
        drawDizzyStars(Offset(x, y - 240f), boss.animTime)
    }
}

// -----------------------------------------------------------------------------
// BOSS 3: CHATA (PERRO BÓXER CAFÉ CON MANCHAS BLANCAS)
// -----------------------------------------------------------------------------
fun DrawScope.drawChatalixisDog(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f
    val x = boss.dogChaseX
    val bounce = if (defeated) 0f else abs(sin(boss.animTime * 11f)) * 18f
    val legSwing = if (defeated) 0f else sin(boss.animTime * 14f) * 28f
    val coat = if (flash) Color.White else BoxerBrown
    val patch = if (flash) Color.White else BoxerCream
    val ear = if (flash) Color.White else BoxerDark

    drawOval(Color(0x361F2A44), Offset(x - 108f, GROUND_Y - 11f), Size(216f, 22f))

    withTransform({ translate(left = x, top = GROUND_Y - bounce) }) {
        drawLine(coat, Offset(-68f, -66f), Offset(-94f - legSwing, -8f), strokeWidth = 24f, cap = StrokeCap.Round)
        drawLine(patch, Offset(-88f - legSwing * 0.85f, -22f), Offset(-94f - legSwing, -8f), strokeWidth = 24f, cap = StrokeCap.Round)

        val wag = sin(boss.animTime * (if (defeated) 32f else 22f)) * 14f
        drawLine(coat, Offset(-98f, -104f), Offset(-126f, -122f + wag), strokeWidth = 14f, cap = StrokeCap.Round)

        drawOval(coat, Offset(-108f, -144f), Size(188f, 102f))
        drawOval(patch, Offset(18f, -122f), Size(68f, 76f))
        drawOval(patch, Offset(-62f, -138f), Size(46f, 34f))
        drawOval(patch, Offset(-22f, -110f), Size(32f, 24f))
        drawOval(InkEspresso, Offset(-108f, -144f), Size(188f, 102f), style = cleanStroke)

        drawLine(coat, Offset(42f, -64f), Offset(62f + legSwing, -8f), strokeWidth = 26f, cap = StrokeCap.Round)
        drawCircle(patch, 15f, Offset(68f + legSwing, -8f))
        drawLine(coat, Offset(24f, -60f), Offset(28f - legSwing, -8f), strokeWidth = 24f, cap = StrokeCap.Round)
        drawCircle(patch, 14f, Offset(34f - legSwing, -8f))

        drawLine(VintageCrimson, Offset(42f, -142f), Offset(76f, -96f), strokeWidth = 14f, cap = StrokeCap.Round)
        drawCircle(MustardBright, 11f, Offset(78f, -86f))
        drawCircle(InkEspresso, 11f, Offset(78f, -86f), style = softThin)

        drawRoundRect(coat, Offset(34f, -198f), Size(92f, 82f), CornerRadius(24f, 24f))
        drawRoundRect(patch, Offset(70f, -194f), Size(20f, 52f), CornerRadius(8f, 8f))
        drawOval(patch, Offset(76f, -158f), Size(58f, 44f))
        drawRoundRect(InkEspresso, Offset(34f, -198f), Size(92f, 82f), CornerRadius(24f, 24f), style = cleanStroke)

        val earPath = Path().apply {
            moveTo(42f, -194f)
            quadraticTo(14f, -172f, 26f, -138f)
            quadraticTo(46f, -146f, 52f, -178f)
            close()
        }
        drawPath(earPath, ear)
        drawPath(earPath, InkEspresso, style = cleanStroke)

        drawOval(InkEspresso, Offset(114f, -162f), Size(26f, 20f))
        drawCircle(Color.White, 4.5f, Offset(123f, -156f))

        val jawDrop = if (defeated) 24f else 16f + boss.dogMouthOpen * 22f
        drawOval(VintageCrimson, Offset(88f, -134f), Size(46f, jawDrop))
        drawOval(InkEspresso, Offset(88f, -134f), Size(46f, jawDrop), style = softThin)
        drawRect(Color.White, Offset(96f, -133f), Size(10f, 9f))
        drawRect(Color.White, Offset(112f, -133f), Size(10f, 9f))
        drawCircle(Color(0xFFD5F4FF), 6f, Offset(132f, -112f + jawDrop * 0.4f))

        drawGlossyEye(Offset(64f, -170f), 7f, 1f)
        drawGlossyEye(Offset(92f, -170f), 7f, 1f)
        drawLine(InkEspresso, Offset(52f, -187f), Offset(76f, -181f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkEspresso, Offset(104f, -187f), Offset(82f, -181f), strokeWidth = 6f, cap = StrokeCap.Round)
    }

    if (defeated) {
        drawDizzyStars(Offset(x + 65f, GROUND_Y - 215f), boss.animTime)
    }
}

// -----------------------------------------------------------------------------
// BOSS 4 (NEW): LOS NIÑOS DE LA PIROTECNIA ("¡Cuidado con las chispas!")
// -----------------------------------------------------------------------------
fun DrawScope.drawPirotecniaKidsBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f || boss.phaseBurstTimer > 0.55f
    val x = boss.x
    val y = boss.y

    drawOval(Color(0x361F2A44), Offset(x - 102f, GROUND_Y - 10f), Size(204f, 20f))

    // Cute colorful wooden festival barricade + sparkler crate
    drawRoundRect(Color(0xFFD99B66), Offset(x - 95f, GROUND_Y - 64f), Size(185f, 64f), CornerRadius(12f, 12f))
    drawRoundRect(VintageCrimson, Offset(x - 95f, GROUND_Y - 64f), Size(185f, 16f), CornerRadius(6f, 6f))
    drawRoundRect(InkEspresso, Offset(x - 95f, GROUND_Y - 64f), Size(185f, 64f), CornerRadius(12f, 12f), style = cleanStroke)
    // Sparkler star emblem on the crate
    drawCircle(MustardBright, 16f, Offset(x - 2f, GROUND_Y - 28f))
    drawCircle(InkEspresso, 16f, Offset(x - 2f, GROUND_Y - 28f), style = softThin)

    // Two playful cartoon kids behind the crate throwing festive sparks!
    drawFestivalKid(
        cx = x - 42f,
        cy = y - 54f,
        shirtColor = if (flash) Color.White else Color(0xFF4BD1B4),
        capColor = ParryPink,
        animTime = boss.animTime,
        phase = boss.phaseNumber,
        defeated = defeated,
        offsetPhase = 0f
    )
    drawFestivalKid(
        cx = x + 36f,
        cy = y - 50f,
        shirtColor = if (flash) Color.White else Color(0xFFFFB830),
        capColor = Color(0xFF7C3AED),
        animTime = boss.animTime,
        phase = boss.phaseNumber,
        defeated = defeated,
        offsetPhase = 1.6f
    )

    if (defeated || boss.phaseBurstTimer > 0f) {
        drawDizzyStars(Offset(x, y - 210f), boss.animTime, count = 4)
    }
}

private fun DrawScope.drawFestivalKid(
    cx: Float,
    cy: Float,
    shirtColor: Color,
    capColor: Color,
    animTime: Float,
    phase: Int,
    defeated: Boolean,
    offsetPhase: Float
) {
    val speed = if (defeated) 14f else 6f + phase * 1.8f
    val hop = abs(sin(animTime * speed + offsetPhase)) * (if (defeated) 24f else 14f)
    val armWave = sin(animTime * speed * 1.4f + offsetPhase) * 26f

    withTransform({ translate(cx, cy - hop) }) {
        // Torso
        drawRoundRect(shirtColor, Offset(-26f, -68f), Size(52f, 64f), CornerRadius(14f, 14f))
        drawRoundRect(InkEspresso, Offset(-26f, -68f), Size(52f, 64f), CornerRadius(14f, 14f), style = cleanStroke)
        // Throwing arm holding a sparkling *varita/chispita*!
        val hand = Offset(-46f, -66f + armWave)
        drawLine(Color(0xFFF4C9A5), Offset(-22f, -52f), hand, strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(InkEspresso, hand, Offset(hand.x - 24f, hand.y - 26f), strokeWidth = 4f, cap = StrokeCap.Round)
        // Live sparkling star tip on the wand!
        val tip = Offset(hand.x - 24f, hand.y - 26f)
        val sparkR = 10f + abs(sin(animTime * 22f + offsetPhase)) * 7f
        drawCircle(MustardBright.copy(alpha = 0.85f), sparkR, tip)
        drawCircle(Color.White, 4.5f, tip)

        // Cheerful head
        drawCircle(Color(0xFFF4C9A5), 29f, Offset(0f, -94f))
        drawCircle(InkEspresso, 29f, Offset(0f, -94f), style = cleanStroke)
        // Safety play goggles band & lenses
        drawLine(InkEspresso, Offset(-28f, -96f), Offset(28f, -96f), strokeWidth = 6f)
        drawCircle(Color(0xFFD0F4FF), 9f, Offset(-11f, -96f))
        drawCircle(InkEspresso, 9f, Offset(-11f, -96f), style = softThin)
        drawCircle(Color(0xFFD0F4FF), 9f, Offset(9f, -96f))
        drawCircle(InkEspresso, 9f, Offset(9f, -96f), style = softThin)
        drawCircle(InkEspresso, 3.5f, Offset(-12f, -96f))
        drawCircle(InkEspresso, 3.5f, Offset(8f, -96f))

        // Festive party cap with pom-pom
        val cap = Path().apply {
            moveTo(-24f, -114f)
            lineTo(24f, -114f)
            lineTo(0f, -152f)
            close()
        }
        drawPath(cap, capColor)
        drawPath(cap, InkEspresso, style = cleanStroke)
        drawCircle(MustardBright, 7f, Offset(0f, -154f))

        // Playful wide grin
        drawArc(
            color = InkEspresso,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(-12f, -84f),
            size = Size(22f, 12f),
            style = Stroke(3f, cap = StrokeCap.Round)
        )
    }
}

// -----------------------------------------------------------------------------
// BOSS 5 (NEW): LOS DE LAS MOTOS ("¡Por la Coca-Cola!")
// -----------------------------------------------------------------------------
fun DrawScope.drawBikerGangBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f
    val x = boss.dogChaseX
    val bounce = if (defeated) 0f else abs(sin(boss.animTime * 17f)) * 7f
    val wheelie = if (defeated) 0f else -boss.motoWheelie * 14f

    // Trailing secondary biker slightly behind for exciting gang chase feel!
    drawSingleBikerMoto(
        x = x - 115f,
        y = GROUND_Y - 10f - abs(sin(boss.animTime * 15f + 1.2f)) * 6f,
        bodyColor = if (flash) Color.White else RetroTeal,
        helmetColor = MustardBright,
        animTime = boss.animTime + 0.5f,
        scale = 0.84f,
        wheelieAngle = if (defeated) 0f else sin(boss.animTime * 6f) * 5f,
        defeated = defeated
    )

    // Lead biker rushing after your money & Coca-Cola!
    drawSingleBikerMoto(
        x = x + 12f,
        y = GROUND_Y - bounce,
        bodyColor = if (flash) Color.White else VintageCrimson,
        helmetColor = Color(0xFF1F2A44),
        animTime = boss.animTime,
        scale = 1.0f,
        wheelieAngle = wheelie,
        defeated = defeated
    )

    if (defeated) {
        drawDizzyStars(Offset(x + 25f, GROUND_Y - 175f), boss.animTime)
    }
}

private fun DrawScope.drawSingleBikerMoto(
    x: Float,
    y: Float,
    bodyColor: Color,
    helmetColor: Color,
    animTime: Float,
    scale: Float,
    wheelieAngle: Float,
    defeated: Boolean
) {
    drawOval(Color(0x3A1F2A44), Offset(x - 88f * scale, GROUND_Y - 10f), Size(176f * scale, 18f))

    withTransform({
        translate(left = x, top = y)
        scale(scale, scale, Offset.Zero)
        rotate(degrees = wheelieAngle, pivot = Offset(-36f, -32f))
    }) {
        // Golden headlight beam sweeping ahead across the road!
        if (!defeated) {
            val beam = Path().apply {
                moveTo(58f, -66f)
                lineTo(240f, -108f)
                lineTo(240f, -12f)
                close()
            }
            drawPath(
                beam,
                Brush.linearGradient(
                    colors = listOf(Color(0x55FFF0A3), Color.Transparent),
                    start = Offset(58f, -66f),
                    end = Offset(240f, -60f)
                )
            )
        }

        // Animated exhaust flame & smoke puff behind tailpipe
        val puffR = 10f + abs(sin(animTime * 28f)) * 9f
        drawCircle(Color(0xFFFFA94D).copy(alpha = 0.85f), puffR * 0.7f, Offset(-88f, -34f))
        drawCircle(Color(0xAA475569), puffR * 1.15f, Offset(-112f - (animTime * 40f % 18f), -42f))

        // Wheels (rubber tire + bright metallic rim + spinning spoke!)
        listOf(-46f, 48f).forEach { wx ->
            drawCircle(InkEspresso, 28f, Offset(wx, -28f))
            drawCircle(Color(0xFFCBD5E1), 16f, Offset(wx, -28f))
            val spokeA = animTime * 18f
            drawLine(
                InkEspresso,
                Offset(wx - cos(spokeA) * 14f, -28f - sin(spokeA) * 14f),
                Offset(wx + cos(spokeA) * 14f, -28f + sin(spokeA) * 14f),
                strokeWidth = 4f
            )
            drawCircle(VintageCrimson, 6f, Offset(wx, -28f))
        }

        // Tailpipe & metallic engine frame
        drawLine(Color(0xFF94A3B8), Offset(-28f, -36f), Offset(-78f, -32f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawRoundRect(Color(0xFF334155), Offset(-30f, -62f), Size(62f, 34f), CornerRadius(8f, 8f))

        // Sleek stylized motorcycle body chassis
        val fairing = Path().apply {
            moveTo(-58f, -66f)
            lineTo(-10f, -84f)
            lineTo(44f, -80f)
            lineTo(66f, -54f)
            lineTo(20f, -52f)
            lineTo(-48f, -48f)
            close()
        }
        drawPath(fairing, bodyColor)
        drawPath(fairing, InkEspresso, style = cleanStroke)
        drawCircle(Color(0xFFFFF5B8), 10f, Offset(62f, -66f))
        drawCircle(InkEspresso, 10f, Offset(62f, -66f), style = softThin)

        // Handlebars
        drawLine(InkEspresso, Offset(36f, -78f), Offset(22f, -104f), strokeWidth = 8f, cap = StrokeCap.Round)

        // Rider (leaning forward aggressively in jacket & helmet!)
        drawRoundRect(Color(0xFF1E293B), Offset(-34f, -126f), Size(50f, 52f), CornerRadius(14f, 14f))
        drawRoundRect(InkEspresso, Offset(-34f, -126f), Size(50f, 52f), CornerRadius(14f, 14f), style = cleanStroke)
        // Bandana scarf fluttering behind in the wind!
        val scarfWave = sin(animTime * 20f) * 8f
        val scarf = Path().apply {
            moveTo(-22f, -120f)
            lineTo(-68f, -130f + scarfWave)
            lineTo(-62f, -114f + scarfWave)
            close()
        }
        drawPath(scarf, MustardBright)
        drawPath(scarf, InkEspresso, style = softThin)
        // Reaching arm toward handlebars
        drawLine(Color(0xFF334155), Offset(8f, -114f), Offset(26f, -102f), strokeWidth = 11f, cap = StrokeCap.Round)
        // Helmet & cool glossy visor
        drawCircle(helmetColor, 26f, Offset(-2f, -144f))
        drawCircle(InkEspresso, 26f, Offset(-2f, -144f), style = cleanStroke)
        drawRoundRect(Color(0xFF38BDF8), Offset(2f, -154f), Size(24f, 14f), CornerRadius(6f, 6f))
        drawRoundRect(InkEspresso, Offset(2f, -154f), Size(24f, 14f), CornerRadius(6f, 6f), style = softThin)
        drawLine(Color.White.copy(alpha = 0.7f), Offset(6f, -150f), Offset(18f, -150f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
}

/**
 * Floating visual badge near the heroes during Level 5: glowing bill/coins going TO the store,
 * or an ice-cold sparkling red Coca-Cola bottle coming BACK home!
 */
fun DrawScope.drawHeldErrandItem(
    x: Float,
    y: Float,
    hasCocaCola: Boolean,
    money: Int,
    animTime: Float
) {
    val bob = sin(animTime * 6.5f) * 6f
    withTransform({ translate(x, y - 108f + bob) }) {
        if (hasCocaCola) {
            // Sparkling halo behind the cold Coca-Cola bottle
            drawCircle(Color(0x55FF4D6D), 26f, Offset.Zero)
            drawRoundRect(Color(0xFFE63946), Offset(-10f, -16f), Size(20f, 36f), CornerRadius(7f, 7f))
            drawRoundRect(Color.White, Offset(-10f, -4f), Size(20f, 9f))
            drawRoundRect(Color(0xFFE63946), Offset(-5f, -24f), Size(10f, 10f), CornerRadius(2f, 2f))
            drawRoundRect(Color(0xFFE63946), Offset(-6f, -27f), Size(12f, 4f), CornerRadius(2f, 2f))
            drawRoundRect(InkEspresso, Offset(-10f, -16f), Size(20f, 36f), CornerRadius(7f, 7f), style = softThin)
            // Fizzy sparkle glints
            drawCircle(Color.White.copy(alpha = 0.9f), 3.5f, Offset(-16f, -18f + (animTime * 22f % 10f)))
            drawCircle(MustardBright.copy(alpha = 0.9f), 3f, Offset(16f, -10f - (animTime * 18f % 10f)))
        } else {
            // Glowing emerald money bill representing the cash the bikers want!
            drawCircle(MustardBright.copy(alpha = if (money > 20) 0.45f else 0.25f), 22f, Offset.Zero)
            drawRoundRect(Color(0xFF4CC97E), Offset(-20f, -11f), Size(40f, 22f), CornerRadius(5f, 5f))
            drawCircle(Color(0xFFD1FAE5), 6.5f, Offset.Zero)
            drawRoundRect(InkEspresso, Offset(-20f, -11f), Size(40f, 22f), CornerRadius(5f, 5f), style = softThin)
        }
    }
}

fun DrawScope.drawHomeArrivalDoor(progress: Float) {
    if (progress < 0.86f) return
    val t = ((progress - 0.86f) / 0.14f).coerceIn(0f, 1f)
    val dx = WORLD_W + 120f - t * 340f
    // Cozy glowing home porch frame!
    drawRoundRect(Color(0xFF289F9A), Offset(dx - 36f, GROUND_Y - 220f), Size(140f, 220f), CornerRadius(14f, 14f))
    drawRoundRect(InkEspresso, Offset(dx - 36f, GROUND_Y - 220f), Size(140f, 220f), CornerRadius(14f, 14f), style = cleanStroke)
    drawRoundRect(Color(0xFFB45309), Offset(dx, GROUND_Y - 165f), Size(72f, 165f), CornerRadius(8f, 8f))
    drawRoundRect(InkEspresso, Offset(dx, GROUND_Y - 165f), Size(72f, 165f), CornerRadius(8f, 8f), style = cleanStroke)
    drawCircle(MustardBright, 7f, Offset(dx + 58f, GROUND_Y - 82f))
    drawRoundRect(MustardBright, Offset(dx - 24f, GROUND_Y - 206f), Size(116f, 28f), CornerRadius(8f, 8f))
    drawRoundRect(InkEspresso, Offset(dx - 24f, GROUND_Y - 206f), Size(116f, 28f), CornerRadius(8f, 8f), style = softThin)
}

// -----------------------------------------------------------------------------
// BOSS 6: REINA HORMIGA GIGANTE ("¡Pirotecnia contra hormigas!")
// -----------------------------------------------------------------------------
fun DrawScope.drawGiantAntsBoss(boss: BossState, defeated: Boolean = false) {
    val flash = boss.hitFlash > 0.25f || boss.phaseBurstTimer > 0.55f
    val x = boss.x
    val y = boss.y
    val bob = if (defeated) 0f else abs(sin(boss.animTime * if (boss.phaseTwo) 6.5f else 4.2f)) * 12f
    val legWave = if (defeated) 0f else sin(boss.animTime * 11f) * 18f
    val tilt = if (defeated) 24f + sin(boss.animTime * 10f) * 8f else if (boss.phaseBurstTimer > 0f) sin(boss.animTime * 28f) * 10f else 0f

    val shellDark = if (flash) Color.White else Color(0xFF451A03)
    val shellMid = if (flash) Color.White else Color(0xFF7C2D12)
    val shellRim = if (flash) Color.White else Color(0xFFB45309)

    // Giant queen ground shadow
    drawOval(Color(0x44000000), Offset(x - 135f, GROUND_Y - 14f), Size(270f, 28f))

    // Flanking giant soldier ant peeking menacingly behind the queen in phase 2+
    if (boss.phaseTwo && !defeated) {
        val guardX = (x + 128f).coerceAtMost(WORLD_W - 70f)
        drawMiniGiantAnt(guardX, GROUND_Y - 4f, boss.animTime + 1.2f, flash)
    }

    withTransform({
        translate(left = x, top = y - bob)
        rotate(tilt, pivot = Offset(0f, -90f))
    }) {
        // 6 articulated giant insect legs!
        val legOrigins = listOf(-46f, -6f, 34f)
        legOrigins.forEachIndexed { idx, lx ->
            val phase = if (idx % 2 == 0) legWave else -legWave
            // Back knee joint
            drawLine(shellDark, Offset(lx, -78f), Offset(lx - 26f, -44f + phase * 0.4f), strokeWidth = 13f, cap = StrokeCap.Round)
            drawLine(shellDark, Offset(lx - 26f, -44f + phase * 0.4f), Offset(lx - 48f - phase * 0.5f, -4f), strokeWidth = 11f, cap = StrokeCap.Round)
            // Front knee joint
            drawLine(shellMid, Offset(lx + 10f, -72f), Offset(lx + 38f, -42f - phase * 0.4f), strokeWidth = 12f, cap = StrokeCap.Round)
            drawLine(shellDark, Offset(lx + 38f, -42f - phase * 0.4f), Offset(lx + 54f + phase * 0.5f, -4f), strokeWidth = 10f, cap = StrokeCap.Round)
        }

        // Massive striped abdomen (rear segment)
        drawOval(shellDark, Offset(24f, -182f), Size(128f, 108f))
        drawOval(shellMid, Offset(36f, -172f), Size(104f, 84f))
        // Glowing amber warning stripes (acid sac!)
        drawLine(Color(0xFFF59E0B), Offset(62f, -162f), Offset(54f, -92f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFBBF24), Offset(92f, -166f), Offset(86f, -90f), strokeWidth = 11f, cap = StrokeCap.Round)
        drawLine(Color(0xFFF59E0B), Offset(120f, -156f), Offset(116f, -104f), strokeWidth = 9f, cap = StrokeCap.Round)
        drawOval(InkEspresso, Offset(24f, -182f), Size(128f, 108f), style = cleanStroke)

        // Sturdy middle thorax
        drawOval(shellMid, Offset(-36f, -150f), Size(86f, 78f))
        drawOval(shellRim.copy(alpha = 0.55f), Offset(-24f, -142f), Size(54f, 26f))
        drawOval(InkEspresso, Offset(-36f, -150f), Size(86f, 78f), style = cleanStroke)

        // Towering Queen Ant Head!
        val headCenter = Offset(-56f, -178f)
        drawOval(shellMid, Offset(headCenter.x - 58f, headCenter.y - 52f), Size(116f, 98f))
        drawOval(shellRim.copy(alpha = 0.45f), Offset(headCenter.x - 40f, headCenter.y - 42f), Size(68f, 34f))
        drawOval(InkEspresso, Offset(headCenter.x - 58f, headCenter.y - 52f), Size(116f, 98f), style = cleanStroke)

        // Golden Queen Crown!
        val crown = Path().apply {
            moveTo(headCenter.x - 32f, headCenter.y - 44f)
            lineTo(headCenter.x - 38f, headCenter.y - 84f)
            lineTo(headCenter.x - 12f, headCenter.y - 62f)
            lineTo(headCenter.x + 2f, headCenter.y - 94f)
            lineTo(headCenter.x + 18f, headCenter.y - 62f)
            lineTo(headCenter.x + 38f, headCenter.y - 82f)
            lineTo(headCenter.x + 30f, headCenter.y - 44f)
            close()
        }
        drawPath(crown, MustardBright)
        drawPath(crown, InkEspresso, style = cleanStroke)
        drawCircle(ParryPink, 6.5f, Offset(headCenter.x + 2f, headCenter.y - 72f))
        drawCircle(Color(0xFF4BD1B4), 4.5f, Offset(headCenter.x - 22f, headCenter.y - 66f))
        drawCircle(Color(0xFF4BD1B4), 4.5f, Offset(headCenter.x + 22f, headCenter.y - 66f))

        // Long expressive waving antennae
        val antSway = sin(boss.animTime * 9f) * 14f
        val leftAnt = Path().apply {
            moveTo(headCenter.x - 20f, headCenter.y - 42f)
            quadraticTo(headCenter.x - 68f, headCenter.y - 104f + antSway, headCenter.x - 98f, headCenter.y - 84f + antSway)
        }
        drawPath(leftAnt, InkEspresso, style = Stroke(7f, cap = StrokeCap.Round))
        drawCircle(MustardBright, 6f, Offset(headCenter.x - 98f, headCenter.y - 84f + antSway))

        val rightAnt = Path().apply {
            moveTo(headCenter.x + 4f, headCenter.y - 46f)
            quadraticTo(headCenter.x - 26f, headCenter.y - 116f - antSway, headCenter.x - 62f, headCenter.y - 102f - antSway)
        }
        drawPath(rightAnt, InkEspresso, style = Stroke(6.5f, cap = StrokeCap.Round))
        drawCircle(MustardBright, 5.5f, Offset(headCenter.x - 62f, headCenter.y - 102f - antSway))

        // Fierce snapping mandibles
        val chomp = if (defeated) 4f else abs(sin(boss.animTime * 10f)) * 12f
        val mandTop = Path().apply {
            moveTo(headCenter.x - 42f, headCenter.y + 8f)
            quadraticTo(headCenter.x - 86f, headCenter.y - 2f - chomp, headCenter.x - 102f, headCenter.y + 18f - chomp)
            quadraticTo(headCenter.x - 74f, headCenter.y + 22f, headCenter.x - 36f, headCenter.y + 20f)
            close()
        }
        val mandBot = Path().apply {
            moveTo(headCenter.x - 40f, headCenter.y + 22f)
            quadraticTo(headCenter.x - 82f, headCenter.y + 38f + chomp, headCenter.x - 94f, headCenter.y + 52f + chomp)
            quadraticTo(headCenter.x - 68f, headCenter.y + 44f, headCenter.x - 34f, headCenter.y + 32f)
            close()
        }
        drawPath(mandTop, Color(0xFFD97706))
        drawPath(mandTop, InkEspresso, style = softThin)
        drawPath(mandBot, Color(0xFFB45309))
        drawPath(mandBot, InkEspresso, style = softThin)

        // Glowing fierce insect compound eyes!
        val eyeColor = if (boss.phaseNumber >= 3) Color(0xFFFF4D6D) else if (boss.phaseTwo) MustardBright else Color(0xFFFDE68A)
        drawOval(eyeColor, Offset(headCenter.x - 44f, headCenter.y - 22f), Size(28f, 34f))
        drawOval(InkEspresso, Offset(headCenter.x - 44f, headCenter.y - 22f), Size(28f, 34f), style = softThin)
        drawOval(eyeColor, Offset(headCenter.x - 4f, headCenter.y - 22f), Size(24f, 32f))
        drawOval(InkEspresso, Offset(headCenter.x - 4f, headCenter.y - 22f), Size(24f, 32f), style = softThin)
        drawCircle(InkEspresso, 6f, Offset(headCenter.x - 32f, headCenter.y - 6f))
        drawCircle(InkEspresso, 5.5f, Offset(headCenter.x + 6f, headCenter.y - 6f))
        drawCircle(Color.White, 3f, Offset(headCenter.x - 35f, headCenter.y - 12f))
        drawCircle(Color.White, 2.5f, Offset(headCenter.x + 3f, headCenter.y - 12f))
    }

    if (defeated || boss.phaseBurstTimer > 0f) {
        drawDizzyStars(Offset(x - 52f, y - 275f), boss.animTime, count = 4)
    }
}

private fun DrawScope.drawMiniGiantAnt(x: Float, y: Float, t: Float, flash: Boolean) {
    val bob = abs(sin(t * 10f)) * 8f
    val body = if (flash) Color.White else Color(0xFF7C2D12)
    withTransform({ translate(x, y - bob) }) {
        drawOval(body, Offset(12f, -64f), Size(44f, 36f))
        drawOval(InkEspresso, Offset(12f, -64f), Size(44f, 36f), style = softThin)
        drawOval(body, Offset(-16f, -54f), Size(38f, 30f))
        drawOval(InkEspresso, Offset(-16f, -54f), Size(38f, 30f), style = softThin)
        drawCircle(body, 22f, Offset(-24f, -62f))
        drawCircle(InkEspresso, 22f, Offset(-24f, -62f), style = softThin)
        drawCircle(MustardBright, 5.5f, Offset(-32f, -64f))
        drawCircle(InkEspresso, 2.2f, Offset(-33f, -64f))
        // 4 simple legs
        val l = sin(t * 16f) * 8f
        drawLine(InkEspresso, Offset(-10f, -32f), Offset(-22f + l, -2f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkEspresso, Offset(8f, -32f), Offset(0f - l, -2f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkEspresso, Offset(24f, -32f), Offset(34f + l, -2f), strokeWidth = 6f, cap = StrokeCap.Round)
    }
}

