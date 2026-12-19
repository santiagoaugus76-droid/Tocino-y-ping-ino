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
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParryPink
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val cStroke = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)

/**
 * Renders behind-the-body elements of each costume (twin-tails, spiral drills, dino tail, pug tail).
 */
fun DrawScope.drawHeroCostumeBack(
    costume: CostumeKind,
    animTime: Float,
    alpha: Float,
    isPenguin: Boolean
) {
    val sway = sin(animTime * 9.5f) * 8f
    val topY = if (isPenguin) -84f else -94f

    when (costume) {
        CostumeKind.CLASSIC -> Unit
        CostumeKind.HATSUNE_MIKU -> {
            // Iconic long turquoise-cyan flowing twin-tails!
            val teal = Color(0xFF39C5BB).copy(alpha = alpha)
            val tealDark = Color(0xFF1F9D95).copy(alpha = alpha)
            val leftTail = Path().apply {
                moveTo(-20f, topY + 6f)
                cubicTo(-54f, topY + 18f, -64f + sway * 0.5f, -34f, -48f + sway, -6f)
                quadraticTo(-34f + sway * 0.6f, -18f, -30f, -52f)
                close()
            }
            drawPath(leftTail, tealDark)
            drawPath(leftTail, InkEspresso.copy(alpha = alpha), style = cStroke)

            val rightTail = Path().apply {
                moveTo(20f, topY + 8f)
                cubicTo(52f, topY + 18f, 60f - sway * 0.4f, -34f, 44f - sway * 0.8f, -6f)
                quadraticTo(32f - sway * 0.5f, -18f, 28f, -54f)
                close()
            }
            drawPath(rightTail, teal)
            drawPath(rightTail, InkEspresso.copy(alpha = alpha), style = cStroke)
        }
        CostumeKind.PUG -> {
            // Cute curly fawn pug tail peeking behind!
            val wag = sin(animTime * 14f) * 4f
            drawCircle(Color(0xFFD4A775).copy(alpha = alpha), 11f, Offset(-29f, -26f + wag))
            drawCircle(Color(0xFF5A3E2B).copy(alpha = alpha), 4.5f, Offset(-29f, -26f + wag))
            drawCircle(InkEspresso.copy(alpha = alpha), 11f, Offset(-29f, -26f + wag), style = cStroke)
        }
        CostumeKind.DINO_PAJAMA -> {
            // Cozy mint-green plush dinosaur tail + dorsal spikes down the back!
            val wag = sin(animTime * 8f) * 5f
            val tail = Path().apply {
                moveTo(-18f, -26f)
                quadraticTo(-48f, -28f + wag, -54f, -10f + wag)
                quadraticTo(-38f, -2f + wag, -16f, -14f)
                close()
            }
            drawPath(tail, Color(0xFF4CC97E).copy(alpha = alpha))
            drawPath(tail, InkEspresso.copy(alpha = alpha), style = cStroke)
            // Rounded yellow spikes along tail & back
            val spikeColor = Color(0xFFFFD166).copy(alpha = alpha)
            val spikes = listOf(
                Offset(-38f, -24f + wag * 0.5f),
                Offset(-29f, -44f),
                Offset(-30f, -62f),
                Offset(-25f, -79f)
            )
            spikes.forEach { pt ->
                drawCircle(spikeColor, 7f, pt)
                drawCircle(InkEspresso.copy(alpha = alpha), 7f, pt, style = cStroke)
            }
        }
        CostumeKind.KASANE_TETO -> {
            // Vibrant crimson-red layered spiral twin-drills!
            val red = Color(0xFFE63946).copy(alpha = alpha)
            val redDark = Color(0xFFB51F2B).copy(alpha = alpha)
            drawDrillTail(Offset(-23f, topY + 14f), dir = -1f, sway = sway, fill = redDark, alpha = alpha)
            drawDrillTail(Offset(23f, topY + 14f), dir = 1f, sway = -sway * 0.8f, fill = red, alpha = alpha)
        }
        CostumeKind.TANJIRO -> {
            // Iconic green-and-black checkered haori flowing cape behind + mini wooden sword hilt!
            val haoriGreen = Color(0xFF16A34A).copy(alpha = alpha)
            val haoriDark = Color(0xFF111827).copy(alpha = alpha)
            val cape = Path().apply {
                moveTo(-18f, -54f)
                lineTo(-42f + sway * 0.5f, -14f)
                lineTo(-10f + sway * 0.3f, -12f)
                lineTo(-10f, -50f)
                close()
            }
            drawPath(cape, haoriGreen)
            drawRect(haoriDark, Offset(-34f + sway * 0.35f, -34f), Size(11f, 11f))
            drawRect(haoriDark, Offset(-22f + sway * 0.25f, -22f), Size(10f, 10f))
            drawPath(cape, InkEspresso.copy(alpha = alpha), style = cStroke)
            // Nichirin blade hilt peeking over shoulder
            drawLine(Color(0xFF1E293B).copy(alpha = alpha), Offset(-14f, -66f), Offset(-36f, -94f), strokeWidth = 7f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF475569).copy(alpha = alpha), 5f, Offset(-22f, -76f))
        }
        CostumeKind.TOKITO -> {
            // Long flowing obsidian hair fading smoothly to mint-cyan tips!
            val dark = Color(0xFF0F172A).copy(alpha = alpha)
            val mint = Color(0xFF2DD4BF).copy(alpha = alpha)
            val backHair = Path().apply {
                moveTo(-22f, topY + 6f)
                cubicTo(-46f, topY + 24f, -52f + sway * 0.6f, -28f, -36f + sway, -4f)
                quadraticTo(-18f + sway * 0.5f, -12f, -14f, -30f)
                lineTo(14f, -30f)
                quadraticTo(18f - sway * 0.4f, -12f, 34f - sway * 0.7f, -4f)
                cubicTo(48f - sway * 0.5f, -28f, 44f, topY + 22f, 22f, topY + 6f)
                close()
            }
            drawPath(
                backHair,
                Brush.verticalGradient(
                    colors = listOf(dark, dark, mint),
                    startY = topY + 6f,
                    endY = -4f
                )
            )
            drawPath(backHair, InkEspresso.copy(alpha = alpha), style = cStroke)
        }
        CostumeKind.GOKU -> {
            // Subtle radiant golden Super Saiyan energy aura behind the body!
            val auraPulse = 1f + sin(animTime * 16f) * 0.08f
            val auraGold = Color(0xFFFACC15).copy(alpha = 0.28f * alpha)
            val auraOrange = Color(0xFFF97316).copy(alpha = 0.16f * alpha)
            drawOval(auraOrange, Offset(-48f * auraPulse, topY - 26f), Size(96f * auraPulse, 128f))
            drawOval(auraGold, Offset(-38f * auraPulse, topY - 14f), Size(76f * auraPulse, 108f))
            // Classic flowing blue belt sash tails
            val sash = Path().apply {
                moveTo(-18f, -28f)
                lineTo(-42f + sway * 0.7f, -14f)
                lineTo(-36f + sway * 0.7f, -4f)
                lineTo(-14f, -20f)
                close()
            }
            drawPath(sash, Color(0xFF1D4ED8).copy(alpha = alpha))
            drawPath(sash, InkEspresso.copy(alpha = alpha), style = Stroke(2.2f))
        }
    }
}

private fun DrawScope.drawDrillTail(
    origin: Offset,
    dir: Float,
    sway: Float,
    fill: Color,
    alpha: Float
) {
    for (seg in 0..3) {
        val t = seg / 3f
        val cx = origin.x + dir * (16f + seg * 7f) + sway * t * 0.55f
        val cy = origin.y + 8f + seg * 13f
        val w = 22f - seg * 3.5f
        val h = 15f
        drawOval(fill, Offset(cx - w * 0.5f, cy - h * 0.5f), Size(w, h))
        drawOval(InkEspresso.copy(alpha = alpha), Offset(cx - w * 0.5f, cy - h * 0.5f), Size(w, h), style = cStroke)
    }
    // Black & gold drill ribbon tie
    drawRoundRect(Color(0xFF1F2A44).copy(alpha = alpha), Offset(origin.x - 6f, origin.y - 6f), Size(14f, 10f), CornerRadius(3f, 3f))
    drawRoundRect(MustardBright.copy(alpha = alpha), Offset(origin.x - 4f, origin.y - 3f), Size(10f, 4f), CornerRadius(2f, 2f))
}

/**
 * Renders front headgear, ears, hair bands, ties, hoods & cozy accents cleanly on top of Tocino or Pingüino.
 */
fun DrawScope.drawHeroCostumeFront(
    costume: CostumeKind,
    animTime: Float,
    alpha: Float,
    isPenguin: Boolean
) {
    val topY = if (isPenguin) -86f else -96f
    val chestY = if (isPenguin) -44f else -46f

    when (costume) {
        CostumeKind.CLASSIC -> Unit
        CostumeKind.HATSUNE_MIKU -> {
            val cyan = Color(0xFF39C5BB).copy(alpha = alpha)
            val pink = ParryPink.copy(alpha = alpha)
            // Sleek cyan bangs sweep
            val bangs = Path().apply {
                moveTo(-26f, topY + 12f)
                quadraticTo(-6f, topY - 12f, 24f, topY + 4f)
                quadraticTo(28f, topY + 18f, 14f, topY + 16f)
                lineTo(6f, topY + 8f)
                lineTo(-4f, topY + 17f)
                lineTo(-14f, topY + 9f)
                close()
            }
            drawPath(bangs, cyan)
            drawPath(bangs, InkEspresso.copy(alpha = alpha), style = cStroke)

            // Iconic black-and-pink square twin-tail hair ties
            drawRoundRect(Color(0xFF1F2A44).copy(alpha = alpha), Offset(-29f, topY + 2f), Size(11f, 12f), CornerRadius(3f, 3f))
            drawRoundRect(pink, Offset(-27f, topY + 5f), Size(7f, 6f), CornerRadius(2f, 2f))
            drawRoundRect(Color(0xFF1F2A44).copy(alpha = alpha), Offset(18f, topY + 2f), Size(11f, 12f), CornerRadius(3f, 3f))
            drawRoundRect(pink, Offset(20f, topY + 5f), Size(7f, 6f), CornerRadius(2f, 2f))

            // Sleek headset + cyan necktie
            drawRoundRect(Color(0xFF1F2A44).copy(alpha = alpha), Offset(-31f, topY + 17f), Size(9f, 14f), CornerRadius(4f, 4f))
            drawLine(cyan, Offset(-22f, topY + 25f), Offset(-11f, topY + 30f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            // Cyan tie on chest
            val tie = Path().apply {
                moveTo(2f, chestY)
                lineTo(9f, chestY + 2f)
                lineTo(11f, chestY + 22f)
                lineTo(4f, chestY + 27f)
                lineTo(-1f, chestY + 20f)
                close()
            }
            drawPath(tie, cyan)
            drawPath(tie, InkEspresso.copy(alpha = alpha), style = Stroke(2.2f))
        }
        CostumeKind.PUG -> {
            val fawn = Color(0xFFD4A775).copy(alpha = alpha)
            val darkEar = Color(0xFF4A3123).copy(alpha = alpha)
            // Cute fawn pug hood crest
            val hood = Path().apply {
                moveTo(-26f, topY + 16f)
                quadraticTo(0f, topY - 14f, 26f, topY + 16f)
                quadraticTo(10f, topY + 4f, -26f, topY + 16f)
                close()
            }
            drawPath(hood, fawn)
            drawPath(hood, InkEspresso.copy(alpha = alpha), style = cStroke)

            // Cute dark velvety floppy pug ears!
            val leftEar = Path().apply {
                moveTo(-22f, topY + 4f)
                quadraticTo(-40f, topY + 12f, -32f, topY + 30f)
                quadraticTo(-18f, topY + 24f, -18f, topY + 10f)
                close()
            }
            drawPath(leftEar, darkEar)
            drawPath(leftEar, InkEspresso.copy(alpha = alpha), style = cStroke)

            val rightEar = Path().apply {
                moveTo(20f, topY + 4f)
                quadraticTo(39f, topY + 12f, 32f, topY + 30f)
                quadraticTo(19f, topY + 24f, 18f, topY + 10f)
                close()
            }
            drawPath(rightEar, darkEar)
            drawPath(rightEar, InkEspresso.copy(alpha = alpha), style = cStroke)

            // Adorable wrinkled forehead lines & mini pug snout badge on hood
            drawLine(darkEar, Offset(-6f, topY + 3f), Offset(6f, topY + 3f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawOval(darkEar, Offset(-4f, topY - 4f), Size(8f, 6f))
            // Cozy tan chest collar tag
            drawRoundRect(Color(0xFFC8322D).copy(alpha = alpha), Offset(-14f, chestY + 1f), Size(28f, 6f), CornerRadius(3f, 3f))
            drawCircle(MustardBright.copy(alpha = alpha), 4.5f, Offset(5f, chestY + 8f))
        }
        CostumeKind.DINO_PAJAMA -> {
            val mint = Color(0xFF4CC97E).copy(alpha = alpha)
            val yellow = Color(0xFFFFD166).copy(alpha = alpha)
            val cream = Color(0xFFFFF8E1).copy(alpha = alpha)
            // Plush dinosaur hoodie dome with friendly crest spikes
            val hood = Path().apply {
                moveTo(-26f, topY + 14f)
                quadraticTo(0f, topY - 15f, 26f, topY + 12f)
                quadraticTo(4f, topY + 3f, -26f, topY + 14f)
                close()
            }
            drawPath(hood, mint)
            drawPath(hood, InkEspresso.copy(alpha = alpha), style = cStroke)

            // Top yellow dorsal hood spikes!
            listOf(Offset(-11f, topY - 3f), Offset(2f, topY - 9f), Offset(14f, topY - 2f)).forEach { pt ->
                drawCircle(yellow, 6.5f, pt)
                drawCircle(InkEspresso.copy(alpha = alpha), 6.5f, pt, style = cStroke)
            }
            // Cute dino sleeping eyes embroidered on top of hood
            drawCircle(InkEspresso.copy(alpha = alpha), 2.8f, Offset(6f, topY + 5f))
            drawCircle(InkEspresso.copy(alpha = alpha), 2.8f, Offset(17f, topY + 5f))
            // Soft pajama cream belly buttons strip
            drawRoundRect(cream, Offset(-5f, chestY + 2f), Size(14f, 19f), CornerRadius(7f, 7f))
            drawCircle(mint, 2.3f, Offset(2f, chestY + 7f))
            drawCircle(mint, 2.3f, Offset(2f, chestY + 15f))
        }
        CostumeKind.KASANE_TETO -> {
            val red = Color(0xFFE63946).copy(alpha = alpha)
            // Crimson bangs with sleek center ahoge!
            val bangs = Path().apply {
                moveTo(-26f, topY + 13f)
                quadraticTo(-6f, topY - 12f, 25f, topY + 6f)
                lineTo(14f, topY + 17f)
                lineTo(6f, topY + 8f)
                lineTo(-4f, topY + 18f)
                lineTo(-14f, topY + 10f)
                close()
            }
            drawPath(bangs, red)
            drawPath(bangs, InkEspresso.copy(alpha = alpha), style = cStroke)
            // Bouncy ahoge hair strand on top
            val ahoge = Path().apply {
                moveTo(0f, topY - 3f)
                quadraticTo(10f, topY - 22f, 18f, topY - 10f)
            }
            drawPath(ahoge, red, style = Stroke(4.5f, cap = StrokeCap.Round))
            // Crisp dark-grey & red idol jacket collar + red bow tie
            drawRoundRect(Color(0xFF334155).copy(alpha = alpha), Offset(-14f, chestY), Size(28f, 9f), CornerRadius(4f, 4f))
            drawRoundRect(red, Offset(-11f, chestY + 1f), Size(22f, 6f), CornerRadius(3f, 3f))
            drawCircle(MustardBright.copy(alpha = alpha), 3.4f, Offset(0f, chestY + 4f))
            // Tiny iconic red chevron clip
            drawLine(MustardBright.copy(alpha = alpha), Offset(-28f, topY + 18f), Offset(-18f, topY + 18f), strokeWidth = 3f)
        }
        CostumeKind.TANJIRO -> {
            val burgundy = Color(0xFF7F1D1D).copy(alpha = alpha)
            val haoriGreen = Color(0xFF16A34A).copy(alpha = alpha)
            val haoriDark = Color(0xFF111827).copy(alpha = alpha)
            // Swept spiky burgundy bangs
            val hair = Path().apply {
                moveTo(-28f, topY + 14f)
                lineTo(-22f, topY - 12f)
                lineTo(-8f, topY - 2f)
                lineTo(2f, topY - 16f)
                lineTo(14f, topY - 4f)
                lineTo(28f, topY + 10f)
                lineTo(16f, topY + 16f)
                lineTo(4f, topY + 8f)
                lineTo(-10f, topY + 15f)
                close()
            }
            drawPath(hair, burgundy)
            drawPath(hair, InkEspresso.copy(alpha = alpha), style = cStroke)
            // Signature forehead flame scar
            drawLine(Color(0xFFB91C1C).copy(alpha = alpha), Offset(-12f, topY + 16f), Offset(-4f, topY + 10f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            // Iconic hanafuda earrings (mini cream & crimson rectangles)
            drawRoundRect(Color.White.copy(alpha = alpha), Offset(-31f, topY + 25f), Size(7f, 12f), CornerRadius(1.5f, 1.5f))
            drawCircle(Color(0xFFDC2626).copy(alpha = alpha), 2.3f, Offset(-27.5f, topY + 30f))
            // Checkered green/black haori collar & scarf band
            drawRoundRect(haoriGreen, Offset(-18f, chestY), Size(18f, 10f), CornerRadius(3f, 3f))
            drawRoundRect(haoriDark, Offset(0f, chestY), Size(18f, 10f), CornerRadius(3f, 3f))
            drawRoundRect(haoriDark, Offset(-18f, chestY + 10f), Size(10f, 10f), CornerRadius(2f, 2f))
            drawRoundRect(haoriGreen, Offset(-8f, chestY + 10f), Size(10f, 10f), CornerRadius(2f, 2f))
            drawRoundRect(haoriDark, Offset(2f, chestY + 10f), Size(10f, 10f), CornerRadius(2f, 2f))
            drawRoundRect(haoriGreen, Offset(12f, chestY + 10f), Size(6f, 10f), CornerRadius(2f, 2f))
            drawRoundRect(InkEspresso.copy(alpha = alpha), Offset(-18f, chestY), Size(36f, 20f), CornerRadius(3f, 3f), style = Stroke(2.2f))
        }
        CostumeKind.TOKITO -> {
            val dark = Color(0xFF0F172A).copy(alpha = alpha)
            val mint = Color(0xFF2DD4BF).copy(alpha = alpha)
            // Center-parted dark bangs with bright turquoise-mint side tips
            val bangs = Path().apply {
                moveTo(-28f, topY + 14f)
                quadraticTo(-10f, topY - 14f, 0f, topY - 4f)
                quadraticTo(10f, topY - 14f, 28f, topY + 14f)
                lineTo(18f, topY + 24f)
                lineTo(10f, topY + 8f)
                lineTo(0f, topY + 16f)
                lineTo(-10f, topY + 8f)
                lineTo(-18f, topY + 24f)
                close()
            }
            drawPath(
                bangs,
                Brush.verticalGradient(
                    colors = listOf(dark, dark, mint),
                    startY = topY - 8f,
                    endY = topY + 24f
                )
            )
            drawPath(bangs, InkEspresso.copy(alpha = alpha), style = cStroke)
            // Mist Hashira dark uniform + bright turquoise-cyan collar buttons & sash
            drawRoundRect(Color(0xFF1E293B).copy(alpha = alpha), Offset(-18f, chestY), Size(36f, 19f), CornerRadius(5f, 5f))
            drawLine(mint, Offset(-14f, chestY + 3f), Offset(14f, chestY + 3f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawCircle(MustardBright.copy(alpha = alpha), 2.5f, Offset(0f, chestY + 10f))
            drawCircle(MustardBright.copy(alpha = alpha), 2.5f, Offset(0f, chestY + 16f))
            drawRoundRect(InkEspresso.copy(alpha = alpha), Offset(-18f, chestY), Size(36f, 19f), CornerRadius(5f, 5f), style = Stroke(2.2f))
        }
        CostumeKind.GOKU -> {
            val orange = Color(0xFFF97316).copy(alpha = alpha)
            val blue = Color(0xFF1D4ED8).copy(alpha = alpha)
            val gold = Color(0xFFFACC15).copy(alpha = alpha)
            // Iconic spiky golden Super Saiyan hair!
            val spikes = Path().apply {
                moveTo(-28f, topY + 12f)
                lineTo(-34f, topY - 6f)
                lineTo(-18f, topY - 2f)
                lineTo(-16f, topY - 26f)
                lineTo(-4f, topY - 12f)
                lineTo(6f, topY - 30f)
                lineTo(14f, topY - 10f)
                lineTo(30f, topY - 22f)
                lineTo(24f, topY - 2f)
                lineTo(34f, topY + 6f)
                lineTo(20f, topY + 12f)
                lineTo(8f, topY + 4f)
                lineTo(-4f, topY + 15f)
                lineTo(-14f, topY + 5f)
                close()
            }
            drawPath(
                spikes,
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFEF08A).copy(alpha = alpha), gold, Color(0xFFEAB308).copy(alpha = alpha)),
                    startY = topY - 30f,
                    endY = topY + 15f
                )
            )
            drawPath(spikes, InkEspresso.copy(alpha = alpha), style = cStroke)
            // Turtle Hermit bright orange gi + blue undershirt triangle + blue belt!
            drawRoundRect(orange, Offset(-19f, chestY), Size(38f, 22f), CornerRadius(5f, 5f))
            val shirt = Path().apply {
                moveTo(-8f, chestY)
                lineTo(8f, chestY)
                lineTo(0f, chestY + 11f)
                close()
            }
            drawPath(shirt, blue)
            drawRoundRect(blue, Offset(-20f, chestY + 15f), Size(40f, 7f), CornerRadius(3f, 3f))
            drawRoundRect(InkEspresso.copy(alpha = alpha), Offset(-19f, chestY), Size(38f, 22f), CornerRadius(5f, 5f), style = Stroke(2.2f))
        }
    }
}

/**
 * Translucent glossy energy bubble dome when holding the CUBRIR shield button!
 */
fun DrawScope.drawShieldDome(
    x: Float,
    y: Float,
    energy: Float,
    flash: Float,
    costume: CostumeKind,
    animTime: Float
) {
    val ratio = (energy / 100f).coerceIn(0f, 1f)
    val accent = if (flash > 0.1f) Color.White else Color(costume.accentArgb)
    val pulse = 1f + sin(animTime * 16f) * 0.03f
    val r = (58f + ratio * 8f) * pulse
    val center = Offset(x, y - 50f)

    // Soft glowing fill
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.08f), accent.copy(alpha = 0.34f + flash * 0.4f)),
            center = center,
            radius = r
        ),
        radius = r,
        center = center
    )
    // Crisp bright rim
    drawCircle(
        color = accent.copy(alpha = 0.88f),
        radius = r,
        center = center,
        style = Stroke(width = if (flash > 0.1f) 7f else 4.5f)
    )
    // Glossy reflection arc on upper left
    drawArc(
        color = Color.White.copy(alpha = 0.72f),
        startAngle = 205f,
        sweepAngle = 60f,
        useCenter = false,
        topLeft = Offset(center.x - r + 10f, center.y - r + 10f),
        size = Size((r - 10f) * 2f, (r - 10f) * 2f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
    // Energy indicator arc underneath
    drawArc(
        color = if (ratio < 0.3f) Color(0xFFFF4D6D) else Color(0xFFFFE066),
        startAngle = 60f,
        sweepAngle = 60f * ratio,
        useCenter = false,
        topLeft = Offset(center.x - r - 6f, center.y - r - 6f),
        size = Size((r + 6f) * 2f, (r + 6f) * 2f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )

    // Subtle warning wobble ring when shield energy is nearly empty
    if (ratio < 0.25f) {
        val alpha = 0.3f + abs(sin(animTime * 22f)) * 0.45f
        drawCircle(Color(0xFFFF4D6D).copy(alpha = alpha), r + 4f, center, style = Stroke(3f))
    }
}

/**
 * Special animated aura & signature particle effects tailored to each costume!
 * Tanjiro (Water/Sun Breathing), Tokito (Mist Breathing), Goku (Super Saiyan Ki),
 * Hatsune Miku (floating musical notes), Kasane Teto (crimson sound rings),
 * Pug (golden stars), Pijama Dino (emerald embers).
 */
fun DrawScope.drawHeroCostumeAuraFx(
    costume: CostumeKind,
    x: Float,
    y: Float,
    animTime: Float,
    alpha: Float,
    facing: Float,
    scale: Float,
    quality: GraphicsQuality
) {
    if (costume == CostumeKind.CLASSIC || quality == GraphicsQuality.LOW) return
    val center = Offset(x, y - 50f * scale)
    val high = quality == GraphicsQuality.HIGH

    when (costume) {
        CostumeKind.CLASSIC -> Unit
        CostumeKind.TANJIRO -> {
            // Swirling Water Breathing cyan arcs + Sun Breathing crimson/orange embers!
            val waveCol = Color(0xFF38BDF8).copy(alpha = 0.72f * alpha)
            val sunCol = Color(0xFFEF4444).copy(alpha = 0.78f * alpha)
            val r = 56f * scale
            val spin = animTime * 240f * facing
            drawArc(
                color = waveCol,
                startAngle = spin,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(center.x - r, center.y - r * 0.85f),
                size = Size(r * 2f, r * 1.7f),
                style = Stroke(width = 6.5f * scale, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFFE0F2FE).copy(alpha = 0.82f * alpha),
                startAngle = spin + 18f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(center.x - r * 0.82f, center.y - r * 0.7f),
                size = Size(r * 1.64f, r * 1.4f),
                style = Stroke(width = 3.2f * scale, cap = StrokeCap.Round)
            )
            drawArc(
                color = sunCol,
                startAngle = spin + 185f,
                sweepAngle = 92f,
                useCenter = false,
                topLeft = Offset(center.x - r * 0.92f, center.y - r * 0.78f),
                size = Size(r * 1.84f, r * 1.56f),
                style = Stroke(width = 5.5f * scale, cap = StrokeCap.Round)
            )
            val count = if (high) 6 else 3
            repeat(count) { i ->
                val a = animTime * 3.8f + i * (6.283f / count)
                val px = center.x + cos(a) * (48f * scale)
                val py = center.y + sin(a) * (42f * scale)
                val col = if (i % 2 == 0) Color(0xFF7DD3FC) else Color(0xFFFBBF24)
                drawCircle(col.copy(alpha = 0.86f * alpha), 4.5f * scale, Offset(px, py))
            }
        }
        CostumeKind.TOKITO -> {
            // Ethereal Mist Breathing swirling turquoise-white mist clouds orbiting hero!
            val count = if (high) 6 else 4
            repeat(count) { i ->
                val cyc = (animTime * 0.85f + i / count.toFloat()) % 1f
                val driftX = sin(animTime * 2.4f + i * 1.5f) * 38f * scale
                val my = y - (12f + cyc * 88f) * scale
                val mAlpha = sin(cyc * Math.PI).toFloat() * 0.42f * alpha
                val col = if (i % 2 == 0) Color(0xFF99F6E4) else Color(0xFFFFFFFF)
                drawOval(
                    color = col.copy(alpha = mAlpha),
                    topLeft = Offset(x + driftX - 24f * scale, my - 11f * scale),
                    size = Size(48f * scale, 22f * scale)
                )
            }
            // Crisp cyan wind slash crescent
            val arcR = 52f * scale
            drawArc(
                color = Color(0xFF2DD4BF).copy(alpha = 0.52f * alpha),
                startAngle = -animTime * 200f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(center.x - arcR, center.y - arcR * 0.7f),
                size = Size(arcR * 2f, arcR * 1.4f),
                style = Stroke(width = 4.2f * scale, cap = StrokeCap.Round)
            )
        }
        CostumeKind.GOKU -> {
            // Blazing Super Saiyan golden ki aura flames + crackling blue-gold sparks!
            val pulse = 1f + sin(animTime * 18f) * 0.11f
            val r = 64f * scale * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66FEF08A), Color(0x33F97316), Color.Transparent),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )
            // Rising golden flame tongues
            val flameCount = if (high) 6 else 4
            repeat(flameCount) { i ->
                val cyc = (animTime * 1.6f + i * (1f / flameCount)) % 1f
                val fx = x + ((i - (flameCount - 1) / 2f) * 18f * scale) + sin(animTime * 9f + i) * 5f
                val fy = y - (14f + cyc * 98f) * scale
                drawOval(
                    color = (if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFFB923C)).copy(alpha = (1f - cyc) * 0.78f * alpha),
                    topLeft = Offset(fx - 7f * scale, fy - 12f * scale),
                    size = Size(14f * scale, 24f * scale)
                )
            }
            // Electric blue-white Super Saiyan sparks!
            if (high && ((animTime * 10f).toInt() % 2 == 0)) {
                val a = animTime * 7f
                val p1 = Offset(center.x + cos(a) * 44f * scale, center.y + sin(a) * 46f * scale)
                val p2 = Offset(p1.x + cos(a + 1.1f) * 16f * scale, p1.y - 12f * scale)
                val p3 = Offset(p2.x + cos(a - 0.8f) * 14f * scale, p2.y - 10f * scale)
                drawLine(Color(0xFFE0F2FE).copy(alpha = 0.9f * alpha), p1, p2, strokeWidth = 3f * scale, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047).copy(alpha = 0.9f * alpha), p2, p3, strokeWidth = 2.6f * scale, cap = StrokeCap.Round)
            }
        }
        CostumeKind.HATSUNE_MIKU -> {
            // Floating glowing cyan musical notes!
            val count = if (high) 3 else 2
            repeat(count) { i ->
                val cyc = (animTime * 0.75f + i * 0.34f) % 1f
                val nx = x + sin(animTime * 3.1f + i * 2.1f) * 38f * scale
                val ny = y - (24f + cyc * 94f) * scale
                val na = sin(cyc * Math.PI).toFloat() * 0.9f * alpha
                drawCircle(Color(0xFF39C5BB).copy(alpha = na), 5f * scale, Offset(nx, ny))
                drawLine(Color(0xFF39C5BB).copy(alpha = na), Offset(nx + 4f * scale, ny), Offset(nx + 4f * scale, ny - 14f * scale), strokeWidth = 2.6f * scale)
                drawLine(Color(0xFFE0F2FE).copy(alpha = na), Offset(nx + 4f * scale, ny - 14f * scale), Offset(nx + 12f * scale, ny - 10f * scale), strokeWidth = 2.6f * scale)
            }
        }
        CostumeKind.KASANE_TETO -> {
            // Pulsing crimson idol soundwave rings
            val t = (animTime * 1.15f) % 1f
            val r = (24f + t * 44f) * scale
            drawCircle(
                color = Color(0xFFE63946).copy(alpha = (1f - t) * 0.55f * alpha),
                radius = r,
                center = center,
                style = Stroke(width = 3.5f * scale)
            )
        }
        CostumeKind.PUG -> {
            // Twinkling golden paw/star sparkles around Pug costume!
            val count = if (high) 4 else 2
            repeat(count) { i ->
                val a = animTime * 2.6f + i * 1.57f
                val sx = center.x + cos(a) * 44f * scale
                val sy = center.y + sin(a) * 34f * scale
                drawCircle(Color(0xFFFFE066).copy(alpha = 0.85f * alpha), 4f * scale, Offset(sx, sy))
            }
        }
        CostumeKind.DINO_PAJAMA -> {
            // Cute rising mint & gold cozy dragon sparks!
            val count = if (high) 4 else 2
            repeat(count) { i ->
                val cyc = (animTime * 0.9f + i * 0.25f) % 1f
                val ex = x + sin(animTime * 3.5f + i * 1.7f) * 34f * scale
                val ey = y - (18f + cyc * 88f) * scale
                val col = if (i % 2 == 0) Color(0xFF4ADE80) else Color(0xFFFDE047)
                drawCircle(col.copy(alpha = (1f - cyc) * 0.82f * alpha), 4.2f * scale, Offset(ex, ey))
            }
        }
    }
}
