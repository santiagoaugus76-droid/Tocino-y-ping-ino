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
import com.example.ui.theme.BaconRed
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParryPink
import com.example.ui.theme.ParryPinkGlow
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.SalsaGreen
import com.example.ui.theme.SalsaRed
import com.example.ui.theme.SoapBlue
import com.example.ui.theme.TupperwareTint
import com.example.ui.theme.VintageCrimson
import kotlin.math.cos
import kotlin.math.sin

private val outlineStroke = Stroke(width = 3.5f, cap = StrokeCap.Round)

fun DrawScope.drawPlayerBullets(bullets: List<PlayerBullet>) {
    for (b in bullets) {
        // Subtle modern glow halo behind every shot for cleaner readability & polish
        val glowColor = when (b.kind) {
            BulletKind.PEPPER, BulletKind.EX_BACON_WAVE -> MustardBright
            BulletKind.ICICLE, BulletKind.EX_SNOWBALL -> Color(0xFF7CE8FF)
            BulletKind.SPARKLER_SHOT, BulletKind.EX_FIREWORK -> ParryPink
            BulletKind.PARTNER_DOT -> Color.White
        }
        drawCircle(glowColor.copy(alpha = 0.25f), b.radius * 2.0f, Offset(b.x, b.y))
        when (b.kind) {
            BulletKind.PEPPER -> {
                drawCircle(MustardBright, b.radius + 3f, Offset(b.x, b.y))
                drawCircle(BaconRed, b.radius, Offset(b.x, b.y))
                drawCircle(InkEspresso, b.radius, Offset(b.x, b.y), style = Stroke(2.5f))
            }
            BulletKind.ICICLE -> {
                drawOval(Color(0xFFC2F0FF), Offset(b.x - b.radius * 1.6f, b.y - b.radius * 0.7f), Size(b.radius * 3.2f, b.radius * 1.4f))
                drawOval(InkEspresso, Offset(b.x - b.radius * 1.6f, b.y - b.radius * 0.7f), Size(b.radius * 3.2f, b.radius * 1.4f), style = Stroke(2.2f))
            }
            BulletKind.SPARKLER_SHOT -> {
                drawCircle(MustardBright.copy(alpha = 0.55f), b.radius * 2.1f, Offset(b.x, b.y))
                drawCircle(ParryPink, b.radius + 2f, Offset(b.x, b.y))
                drawCircle(Color.White, b.radius * 0.55f, Offset(b.x, b.y))
            }
            BulletKind.EX_FIREWORK -> {
                drawCircle(Color(0xFF4BD1B4).copy(alpha = 0.45f), b.radius + 14f, Offset(b.x, b.y))
                drawCircle(MustardBright, b.radius, Offset(b.x, b.y))
                drawCircle(ParryPink, b.radius * 0.6f, Offset(b.x, b.y))
                drawCircle(Color.White, b.radius * 0.3f, Offset(b.x, b.y))
            }
            BulletKind.PARTNER_DOT -> {
                drawCircle(ParchmentCream, b.radius, Offset(b.x, b.y))
                drawCircle(InkEspresso, b.radius, Offset(b.x, b.y), style = Stroke(2f))
            }
            BulletKind.EX_BACON_WAVE -> {
                drawOval(MustardBright.copy(alpha = 0.85f), Offset(b.x - 32f, b.y - 24f), Size(64f, 48f))
                drawOval(BaconRed, Offset(b.x - 24f, b.y - 16f), Size(48f, 32f))
                drawOval(InkEspresso, Offset(b.x - 24f, b.y - 16f), Size(48f, 32f), style = outlineStroke)
            }
            BulletKind.EX_SNOWBALL -> {
                drawCircle(SoapBlue.copy(alpha = 0.6f), b.radius + 8f, Offset(b.x, b.y))
                drawCircle(Color.White, b.radius, Offset(b.x, b.y))
                drawCircle(InkEspresso, b.radius, Offset(b.x, b.y), style = outlineStroke)
            }
        }
    }
}

fun DrawScope.drawHazards(hazards: List<Hazard>, animTime: Float) {
    for (h in hazards) {
        if (h.telegraphTime > 0f) {
            val pulse = 0.4f + 0.5f * kotlin.math.abs(sin(animTime * 20f))
            when (h.kind) {
                HazardKind.VOLCANO_FLAME, HazardKind.FOUNTAIN_BURST -> {
                    drawOval(MustardBright.copy(alpha = pulse), Offset(h.x - 38f, GROUND_Y - 12f), Size(76f, 22f))
                }
                HazardKind.TOPE_LID_FALL, HazardKind.CRACKER_RAIN, HazardKind.ANT_LEAP -> {
                    drawOval(InkEspresso.copy(alpha = pulse * 0.65f), Offset(h.x - 42f, GROUND_Y - 10f), Size(84f, 18f))
                }
                HazardKind.FALLING_BOTTLE -> {
                    drawOval(Color(0xFF4ADE80).copy(alpha = pulse * 0.7f), Offset(h.x - 28f, GROUND_Y - 10f), Size(56f, 16f))
                    drawLine(Color(0xFF4ADE80).copy(alpha = pulse * 0.4f), Offset(h.x, 40f), Offset(h.x, GROUND_Y), strokeWidth = 3f)
                }
                HazardKind.LLORONA_WAIL, HazardKind.MIST_WAVE, HazardKind.FIRE_HOOF_WAVE -> {
                    drawLine(Color(0xFF7CE8FF).copy(alpha = pulse), Offset(0f, h.y), Offset(WORLD_W, h.y), strokeWidth = 5f)
                }
                HazardKind.CARTOON_PUNCH, HazardKind.TRICOLOR_CONF_WAVE -> {
                    drawLine(Color(0xFF22C55E).copy(alpha = pulse), Offset(0f, h.y), Offset(WORLD_W, h.y), strokeWidth = 5f)
                }
                else -> {
                    drawLine(VintageCrimson.copy(alpha = pulse), Offset(0f, h.y), Offset(WORLD_W, h.y), strokeWidth = 5f)
                }
            }
            continue
        }

        if (h.parryable) {
            val glow = 1f + 0.14f * sin(animTime * 12f)
            drawCircle(ParryPinkGlow.copy(alpha = 0.45f), h.width * 0.72f * glow, Offset(h.x, h.y))
        }

        withTransform({
            translate(h.x, h.y)
            rotate(h.rotation, Offset.Zero)
        }) {
            when (h.kind) {
                HazardKind.TACO_DORADO -> drawTacoDorado(h.width, h.height)
                HazardKind.SALSA_DROP_RED -> drawSalsaDrop(SalsaRed, h.width, h.height)
                HazardKind.SALSA_DROP_GREEN -> drawSalsaDrop(SalsaGreen, h.width, h.height)
                HazardKind.LIME_PINK, HazardKind.RADISH_PINK -> {
                    drawCircle(ParryPink, h.width * 0.48f, Offset.Zero)
                    drawCircle(Color.White.copy(alpha = 0.7f), h.width * 0.18f, Offset(-8f, -8f))
                    drawCircle(InkEspresso, h.width * 0.48f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.TROMPO_DASH -> {
                    val path = Path().apply {
                        moveTo(-36f, -52f); lineTo(36f, -52f); lineTo(18f, 52f); lineTo(-18f, 52f); close()
                    }
                    drawPath(path, Color(0xFFB34424))
                    drawPath(path, InkEspresso, style = outlineStroke)
                    drawOval(MustardBright, Offset(-24f, -64f), Size(48f, 20f))
                    drawOval(InkEspresso, Offset(-24f, -64f), Size(48f, 20f), style = Stroke(2.5f))
                }
                HazardKind.VOLCANO_FLAME -> {
                    drawOval(SalsaRed, Offset(-30f, -72f), Size(60f, 144f))
                    drawOval(MustardBright, Offset(-16f, -40f), Size(32f, 100f))
                    drawOval(InkEspresso, Offset(-30f, -72f), Size(60f, 144f), style = outlineStroke)
                }
                HazardKind.TOPE_BOOMERANG -> {
                    drawRoundRect(TupperwareTint, Offset(-42f, -30f), Size(84f, 60f), CornerRadius(10f, 10f))
                    drawRoundRect(InkEspresso, Offset(-42f, -30f), Size(84f, 60f), CornerRadius(10f, 10f), style = outlineStroke)
                    drawRoundRect(SageMint, Offset(-48f, -36f), Size(96f, 16f), CornerRadius(5f, 5f))
                    drawRoundRect(InkEspresso, Offset(-48f, -36f), Size(96f, 16f), CornerRadius(5f, 5f), style = outlineStroke)
                }
                HazardKind.PLATE_SLIDE -> {
                    drawOval(Color.White, Offset(-36f, -14f), Size(72f, 28f))
                    drawOval(InkEspresso, Offset(-36f, -14f), Size(72f, 28f), style = outlineStroke)
                    drawOval(RetroTeal, Offset(-22f, -7f), Size(44f, 14f), style = Stroke(2.5f))
                }
                HazardKind.SOAP_BUBBLE_PINK -> {
                    drawCircle(ParryPink.copy(alpha = 0.85f), h.width * 0.48f, Offset.Zero)
                    drawCircle(Color.White.copy(alpha = 0.85f), 8f, Offset(-9f, -10f))
                    drawCircle(InkEspresso, h.width * 0.48f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.SPONGE_BOUNCE -> {
                    drawRoundRect(MustardBright, Offset(-31f, -22f), Size(62f, 44f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFF4C8036), Offset(-31f, 8f), Size(62f, 14f), CornerRadius(4f, 4f))
                    drawRoundRect(InkEspresso, Offset(-31f, -22f), Size(62f, 44f), CornerRadius(8f, 8f), style = outlineStroke)
                    drawCircle(InkEspresso, 3f, Offset(-12f, -6f))
                    drawCircle(InkEspresso, 3f, Offset(8f, -10f))
                }
                HazardKind.TOPE_LID_FALL -> {
                    drawRoundRect(VintageCrimson, Offset(-44f, -13f), Size(88f, 26f), CornerRadius(8f, 8f))
                    drawRoundRect(InkEspresso, Offset(-44f, -13f), Size(88f, 26f), CornerRadius(8f, 8f), style = outlineStroke)
                }
                HazardKind.SHOCKWAVE_FOAM -> {
                    drawCircle(Color.White, 34f, Offset(-10f, 8f))
                    drawCircle(SoapBlue, 26f, Offset(18f, 12f))
                    drawCircle(InkEspresso, 34f, Offset(-10f, 8f), style = outlineStroke)
                }
                HazardKind.CRATE_OBSTACLE -> {
                    drawRoundRect(Color(0xFFB37B42), Offset(-37f, -38f), Size(74f, 76f), CornerRadius(6f, 6f))
                    drawLine(Color(0xFF7B4423), Offset(-32f, -32f), Offset(32f, 32f), strokeWidth = 6f)
                    drawLine(Color(0xFF7B4423), Offset(32f, -32f), Offset(-32f, 32f), strokeWidth = 6f)
                    drawRoundRect(InkEspresso, Offset(-37f, -38f), Size(74f, 76f), CornerRadius(6f, 6f), style = outlineStroke)
                }
                HazardKind.FLOWERPOT -> {
                    val pot = Path().apply {
                        moveTo(-26f, -12f); lineTo(26f, -12f); lineTo(18f, 34f); lineTo(-18f, 34f); close()
                    }
                    drawPath(pot, Color(0xFFC45B38))
                    drawPath(pot, InkEspresso, style = outlineStroke)
                    drawCircle(SalsaGreen, 18f, Offset(0f, -24f))
                    drawCircle(InkEspresso, 18f, Offset(0f, -24f), style = Stroke(3f))
                }
                HazardKind.CLOTHESLINE_LOW -> {
                    drawLine(InkEspresso, Offset(-72f, -34f), Offset(72f, -34f), strokeWidth = 5f)
                    drawRoundRect(ParchmentCream, Offset(-50f, -30f), Size(44f, 64f), CornerRadius(5f, 5f))
                    drawRoundRect(InkEspresso, Offset(-50f, -30f), Size(44f, 64f), CornerRadius(5f, 5f), style = outlineStroke)
                    drawRoundRect(RetroTeal, Offset(6f, -30f), Size(44f, 58f), CornerRadius(5f, 5f))
                    drawRoundRect(InkEspresso, Offset(6f, -30f), Size(44f, 58f), CornerRadius(5f, 5f), style = outlineStroke)
                }
                HazardKind.BONE_PINK -> {
                    drawRoundRect(ParryPink, Offset(-24f, -10f), Size(48f, 20f), CornerRadius(8f, 8f))
                    drawCircle(ParryPink, 11f, Offset(-24f, -8f))
                    drawCircle(ParryPink, 11f, Offset(-24f, 8f))
                    drawCircle(ParryPink, 11f, Offset(24f, -8f))
                    drawCircle(ParryPink, 11f, Offset(24f, 8f))
                    drawRoundRect(InkEspresso, Offset(-24f, -10f), Size(48f, 20f), CornerRadius(8f, 8f), style = Stroke(3f))
                }
                HazardKind.BALL_PINK -> {
                    drawCircle(ParryPink, 25f, Offset.Zero)
                    drawLine(Color.White, Offset(-18f, -14f), Offset(18f, 14f), strokeWidth = 5f)
                    drawCircle(InkEspresso, 25f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.BARK_RING -> {
                    drawArc(MustardBright, -65f, 130f, false, Offset(-28f, -42f), Size(56f, 84f), style = Stroke(12f, cap = StrokeCap.Round))
                    drawArc(VintageCrimson, -65f, 130f, false, Offset(-28f, -42f), Size(56f, 84f), style = Stroke(4f, cap = StrokeCap.Round))
                }
                HazardKind.CHILE_WAVE -> {
                    val body = Path().apply {
                        moveTo(-26f, 4f); quadraticTo(-4f, -18f, 22f, -6f); quadraticTo(10f, 18f, -26f, 4f); close()
                    }
                    drawPath(body, SalsaRed)
                    drawPath(body, InkEspresso, style = outlineStroke)
                    drawLine(SalsaGreen, Offset(20f, -6f), Offset(32f, -14f), strokeWidth = 5f, cap = StrokeCap.Round)
                }
                HazardKind.SPATULA_BOOMERANG -> {
                    drawLine(Color(0xFF7B4423), Offset(-42f, 0f), Offset(10f, 0f), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawRoundRect(Color(0xFFDCE2E6), Offset(8f, -20f), Size(38f, 40f), CornerRadius(6f, 6f))
                    drawRoundRect(InkEspresso, Offset(8f, -20f), Size(38f, 40f), CornerRadius(6f, 6f), style = outlineStroke)
                    drawLine(InkEspresso, Offset(18f, -10f), Offset(18f, 10f), strokeWidth = 3f)
                    drawLine(InkEspresso, Offset(32f, -10f), Offset(32f, 10f), strokeWidth = 3f)
                }
                HazardKind.FLYING_CUP -> {
                    drawRoundRect(ParchmentCream, Offset(-22f, -24f), Size(44f, 48f), CornerRadius(8f, 8f))
                    drawRoundRect(InkEspresso, Offset(-22f, -24f), Size(44f, 48f), CornerRadius(8f, 8f), style = outlineStroke)
                    drawArc(RetroTeal, -80f, 160f, false, Offset(14f, -12f), Size(20f, 24f), style = Stroke(7f, cap = StrokeCap.Round))
                    drawLine(VintageCrimson, Offset(-16f, -4f), Offset(16f, -4f), strokeWidth = 5f)
                }
                HazardKind.SOAP_JET -> {
                    drawRoundRect(SoapBlue.copy(alpha = 0.88f), Offset(-26f, -86f), Size(52f, 172f), CornerRadius(24f, 24f))
                    drawCircle(Color.White, 18f, Offset(-6f, -72f))
                    drawCircle(Color.White, 14f, Offset(10f, -52f))
                    drawCircle(Color.White, 16f, Offset(-8f, -24f))
                    drawRoundRect(InkEspresso, Offset(-26f, -86f), Size(52f, 172f), CornerRadius(24f, 24f), style = outlineStroke)
                }
                HazardKind.DROOL_GLOB -> {
                    drawOval(Color(0xFFD5F4FF), Offset(-18f, -14f), Size(36f, 28f))
                    drawCircle(Color.White, 5f, Offset(-6f, -5f))
                    drawOval(InkEspresso, Offset(-18f, -14f), Size(36f, 28f), style = Stroke(3f))
                }
                HazardKind.CHEWED_SLIPPER -> {
                    drawOval(Color(0xFFC45B38), Offset(-28f, -14f), Size(56f, 28f))
                    drawOval(ParchmentCream, Offset(-18f, -10f), Size(28f, 18f))
                    drawOval(InkEspresso, Offset(-28f, -14f), Size(56f, 28f), style = outlineStroke)
                }
                // NEW: Plaza de la Pirotecnia playful sparkler hazards!
                HazardKind.SPARK_ARC -> {
                    drawCircle(MustardBright.copy(alpha = 0.6f), 26f, Offset.Zero)
                    drawCircle(Color(0xFFFF7B3D), 16f, Offset.Zero)
                    drawCircle(Color.White, 8f, Offset.Zero)
                    for (k in 0..5) {
                        val a = k * 1.047f
                        drawLine(MustardBright, Offset(0f, 0f), Offset(cos(a) * 24f, sin(a) * 24f), strokeWidth = 3f, cap = StrokeCap.Round)
                    }
                }
                HazardKind.PINWHEEL_ROLL -> {
                    val cols = listOf(ParryPink, MustardBright, Color(0xFF4BD1B4), VintageCrimson)
                    for (k in 0..3) {
                        val a = k * 1.57f
                        drawOval(cols[k], Offset(cos(a) * 14f - 10f, sin(a) * 14f - 10f), Size(20f, 20f))
                    }
                    drawCircle(Color.White, 9f, Offset.Zero)
                    drawCircle(InkEspresso, 26f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.ROCKET_VOLLEY -> {
                    drawRoundRect(VintageCrimson, Offset(-28f, -10f), Size(46f, 20f), CornerRadius(6f, 6f))
                    val tip = Path().apply {
                        moveTo(-28f, -12f); lineTo(-46f, 0f); lineTo(-28f, 12f); close()
                    }
                    drawPath(tip, MustardBright)
                    drawCircle(Color.White.copy(alpha = 0.9f), 9f, Offset(24f, 0f))
                    drawRoundRect(InkEspresso, Offset(-28f, -10f), Size(46f, 20f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                }
                HazardKind.FIREWORK_PINK -> {
                    drawCircle(ParryPink, 22f, Offset.Zero)
                    for (k in 0..5) {
                        val a = k * 1.047f
                        drawLine(Color.White, Offset(cos(a) * 10f, sin(a) * 10f), Offset(cos(a) * 28f, sin(a) * 28f), strokeWidth = 4f, cap = StrokeCap.Round)
                    }
                    drawCircle(InkEspresso, 22f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.FOUNTAIN_BURST -> {
                    drawOval(MustardBright.copy(alpha = 0.9f), Offset(-30f, -72f), Size(60f, 144f))
                    drawOval(ParryPink, Offset(-16f, -44f), Size(32f, 106f))
                    drawCircle(Color.White, 12f, Offset(0f, -54f))
                }
                HazardKind.CRACKER_RAIN -> {
                    drawRoundRect(Color(0xFF7C3AED), Offset(-18f, -24f), Size(36f, 48f), CornerRadius(8f, 8f))
                    drawRoundRect(MustardBright, Offset(-20f, -6f), Size(40f, 12f), CornerRadius(4f, 4f))
                    drawCircle(Color.White, 8f, Offset(0f, -28f))
                    drawRoundRect(InkEspresso, Offset(-18f, -24f), Size(36f, 48f), CornerRadius(8f, 8f), style = Stroke(2.6f))
                }
                // NEW: La Tiendita motorcycle chase hazards!
                HazardKind.TRAFFIC_CONE -> {
                    val cone = Path().apply {
                        moveTo(0f, -34f); lineTo(24f, 26f); lineTo(-24f, 26f); close()
                    }
                    drawPath(cone, Color(0xFFFF6B35))
                    drawLine(Color.White, Offset(-11f, -2f), Offset(11f, -2f), strokeWidth = 9f)
                    drawRoundRect(Color(0xFFFF6B35), Offset(-28f, 22f), Size(56f, 10f), CornerRadius(4f, 4f))
                    drawPath(cone, InkEspresso, style = outlineStroke)
                }
                HazardKind.SPEED_BUMP -> {
                    drawRoundRect(MustardBright, Offset(-42f, -12f), Size(84f, 28f), CornerRadius(14f, 14f))
                    drawRect(InkEspresso, Offset(-20f, -12f), Size(14f, 28f))
                    drawRect(InkEspresso, Offset(12f, -12f), Size(14f, 28f))
                    drawRoundRect(InkEspresso, Offset(-42f, -12f), Size(84f, 28f), CornerRadius(14f, 14f), style = outlineStroke)
                }
                HazardKind.ROLLING_TIRE -> {
                    drawCircle(Color(0xFF1F2937), 29f, Offset.Zero)
                    drawCircle(Color(0xFF94A3B8), 14f, Offset.Zero)
                    drawCircle(InkEspresso, 29f, Offset.Zero, style = outlineStroke)
                    drawLine(Color.White, Offset(-10f, 0f), Offset(10f, 0f), strokeWidth = 4f)
                }
                HazardKind.EXHAUST_CLOUD -> {
                    drawCircle(Color(0xFF64748B), 24f, Offset(-22f, 4f))
                    drawCircle(Color(0xFF475569), 30f, Offset(0f, -6f))
                    drawCircle(Color(0xFF64748B), 22f, Offset(24f, 6f))
                    drawCircle(Color(0xFFCBD5E1).copy(alpha = 0.6f), 10f, Offset(-8f, -14f))
                }
                HazardKind.GRAB_WRENCH -> {
                    drawRoundRect(Color(0xFFCBD5E1), Offset(-26f, -7f), Size(52f, 14f), CornerRadius(6f, 6f))
                    drawCircle(Color(0xFFCBD5E1), 13f, Offset(-26f, 0f))
                    drawCircle(Color(0xFFCBD5E1), 13f, Offset(26f, 0f))
                    drawCircle(VintageCrimson, 5f, Offset(-28f, 0f))
                    drawRoundRect(InkEspresso, Offset(-26f, -7f), Size(52f, 14f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                }
                HazardKind.SODA_CAP_PINK -> {
                    drawCircle(ParryPink, 23f, Offset.Zero)
                    drawCircle(Color.White, 14f, Offset.Zero, style = Stroke(3.5f))
                    drawCircle(InkEspresso, 23f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.MOTO_RUSH -> {
                    drawRoundRect(VintageCrimson, Offset(-36f, -18f), Size(72f, 36f), CornerRadius(10f, 10f))
                    drawCircle(MustardBright, 12f, Offset(-34f, 0f))
                    drawRoundRect(InkEspresso, Offset(-36f, -18f), Size(72f, 36f), CornerRadius(10f, 10f), style = outlineStroke)
                }
                // NEW: Giant Anthill (El Hormiguero) hazards!
                HazardKind.ANT_MARCHER -> {
                    drawOval(Color(0xFF7C2D12), Offset(4f, -18f), Size(28f, 26f))
                    drawOval(Color(0xFF451A03), Offset(-14f, -14f), Size(22f, 20f))
                    drawCircle(Color(0xFF7C2D12), 14f, Offset(-18f, -8f))
                    drawCircle(MustardBright, 4f, Offset(-22f, -10f))
                    drawLine(InkEspresso, Offset(-24f, -18f), Offset(-34f, -28f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(InkEspresso, Offset(-12f, 6f), Offset(-18f, 18f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(InkEspresso, Offset(4f, 6f), Offset(2f, 18f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(InkEspresso, Offset(18f, 6f), Offset(22f, 18f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawCircle(InkEspresso, 14f, Offset(-18f, -8f), style = Stroke(2.5f))
                }
                HazardKind.ANT_ACID_DROP -> {
                    drawCircle(Color(0xFF84CC16).copy(alpha = 0.45f), 26f, Offset.Zero)
                    drawOval(Color(0xFFA3E635), Offset(-18f, -15f), Size(36f, 30f))
                    drawCircle(Color.White, 5f, Offset(-6f, -6f))
                    drawOval(InkEspresso, Offset(-18f, -15f), Size(36f, 30f), style = outlineStroke)
                }
                HazardKind.SUGAR_CUBE_PINK -> {
                    drawRoundRect(ParryPink, Offset(-22f, -22f), Size(44f, 44f), CornerRadius(8f, 8f))
                    drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(-14f, -14f), Size(14f, 14f), CornerRadius(3f, 3f))
                    drawRoundRect(InkEspresso, Offset(-22f, -22f), Size(44f, 44f), CornerRadius(8f, 8f), style = outlineStroke)
                }
                HazardKind.ANT_LEAP -> {
                    drawOval(Color(0xFFB45309), Offset(-24f, -20f), Size(48f, 38f))
                    drawCircle(Color(0xFF451A03), 16f, Offset(-12f, -10f))
                    drawCircle(Color(0xFFFF4D6D), 4.5f, Offset(-16f, -12f))
                    drawOval(InkEspresso, Offset(-24f, -20f), Size(48f, 38f), style = outlineStroke)
                }
                HazardKind.ANT_DIRT_WAVE -> {
                    val mound = Path().apply {
                        moveTo(-36f, 22f); quadraticTo(0f, -38f, 36f, 22f); close()
                    }
                    drawPath(mound, Color(0xFF92400E))
                    drawPath(mound, InkEspresso, style = outlineStroke)
                    drawCircle(Color(0xFFF59E0B), 6f, Offset(-8f, -2f))
                    drawCircle(Color(0xFFF59E0B), 5f, Offset(10f, 6f))
                }
                // NEW: Abuelita Malice broom chase hazards!
                HazardKind.CHANCLA_SPIN -> {
                    drawOval(Color(0xFFE11D48), Offset(-28f, -12f), Size(56f, 24f))
                    drawArc(MustardBright, 200f, 140f, false, Offset(-14f, -14f), Size(30f, 20f), style = Stroke(5f, cap = StrokeCap.Round))
                    drawOval(InkEspresso, Offset(-28f, -12f), Size(56f, 24f), style = outlineStroke)
                }
                HazardKind.MOP_BUCKET -> {
                    drawRoundRect(Color(0xFF0284C7), Offset(-28f, -22f), Size(56f, 48f), CornerRadius(8f, 8f))
                    drawOval(Color(0xFF7CE8FF), Offset(-26f, -28f), Size(52f, 14f))
                    drawRoundRect(InkEspresso, Offset(-28f, -22f), Size(56f, 48f), CornerRadius(8f, 8f), style = outlineStroke)
                    drawLine(Color(0xFFCBD5E1), Offset(-28f, -20f), Offset(28f, -20f), strokeWidth = 5f)
                }
                HazardKind.DUST_BUNNY -> {
                    drawCircle(Color(0xFF94A3B8), 22f, Offset(-10f, 4f))
                    drawCircle(Color(0xFFCBD5E1), 24f, Offset(6f, -4f))
                    drawCircle(Color(0xFF64748B), 16f, Offset(14f, 10f))
                    drawCircle(InkEspresso, 4f, Offset(-2f, -6f))
                    drawCircle(InkEspresso, 4f, Offset(12f, -6f))
                }
                HazardKind.BROOM_SWEEP -> {
                    drawLine(Color(0xFF8C4E2A), Offset(-36f, -16f), Offset(22f, 10f), strokeWidth = 9f, cap = StrokeCap.Round)
                    drawOval(MustardBright, Offset(8f, -14f), Size(38f, 36f))
                    drawOval(InkEspresso, Offset(8f, -14f), Size(38f, 36f), style = outlineStroke)
                }
                HazardKind.SOAP_BAR_PINK -> {
                    drawRoundRect(ParryPink, Offset(-24f, -15f), Size(48f, 30f), CornerRadius(12f, 12f))
                    drawCircle(Color.White.copy(alpha = 0.7f), 6f, Offset(-10f, -6f))
                    drawRoundRect(InkEspresso, Offset(-24f, -15f), Size(48f, 30f), CornerRadius(12f, 12f), style = outlineStroke)
                }
                // NEW: La Llorona night boss hazards!
                HazardKind.GHOST_TEAR -> {
                    drawCircle(Color(0x557CE8FF), 24f, Offset.Zero)
                    drawSalsaDrop(Color(0xFF38BDF8), h.width, h.height)
                    drawCircle(Color.White, 5f, Offset(-5f, -6f))
                }
                HazardKind.LLORONA_WAIL -> {
                    drawArc(Color(0xFF99F6E4), -72f, 144f, false, Offset(-34f, -52f), Size(68f, 104f), style = Stroke(14f, cap = StrokeCap.Round))
                    drawArc(Color.White, -72f, 144f, false, Offset(-24f, -42f), Size(48f, 84f), style = Stroke(6f, cap = StrokeCap.Round))
                }
                HazardKind.SOUL_LANTERN_PINK -> {
                    drawCircle(ParryPink.copy(alpha = 0.65f), 28f, Offset.Zero)
                    drawRoundRect(ParryPink, Offset(-18f, -22f), Size(36f, 44f), CornerRadius(10f, 10f))
                    drawCircle(Color.White, 8f, Offset.Zero)
                    drawRoundRect(InkEspresso, Offset(-18f, -22f), Size(36f, 44f), CornerRadius(10f, 10f), style = outlineStroke)
                }
                HazardKind.MIST_WAVE -> {
                    drawOval(Color(0x995EEAD4), Offset(-36f, -28f), Size(72f, 56f))
                    drawOval(Color(0xCCF0FDFA), Offset(-22f, -18f), Size(44f, 34f))
                }
                // NEW: El Charro Negro night boss hazards!
                HazardKind.CURSED_COIN_PINK -> {
                    drawCircle(ParryPink, 23f, Offset.Zero)
                    drawCircle(MustardBright, 15f, Offset.Zero, style = Stroke(4f))
                    drawCircle(InkEspresso, 23f, Offset.Zero, style = outlineStroke)
                }
                HazardKind.CHARRO_WHIP -> {
                    drawRoundRect(Color(0xFFFBBF24), Offset(-48f, -10f), Size(96f, 20f), CornerRadius(10f, 10f))
                    drawLine(Color(0xFFF97316), Offset(-46f, 0f), Offset(46f, 0f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawRoundRect(InkEspresso, Offset(-48f, -10f), Size(96f, 20f), CornerRadius(10f, 10f), style = Stroke(2.5f))
                }
                HazardKind.FIRE_HOOF_WAVE -> {
                    drawOval(Color(0xFFF97316), Offset(-30f, -44f), Size(60f, 82f))
                    drawOval(MustardBright, Offset(-16f, -24f), Size(32f, 50f))
                    drawOval(InkEspresso, Offset(-30f, -44f), Size(60f, 82f), style = outlineStroke)
                }
                HazardKind.SOMBRERO_BOOMERANG -> {
                    drawOval(Color(0xFF0F172A), Offset(-48f, -14f), Size(96f, 28f))
                    drawRoundRect(Color(0xFF0F172A), Offset(-20f, -34f), Size(40f, 24f), CornerRadius(8f, 8f))
                    drawOval(MustardBright, Offset(-48f, -14f), Size(96f, 28f), style = Stroke(4f))
                }
                // NEW: Club Nocturno Mamitas Puebla infiltration hazards!
                HazardKind.FALLING_BOTTLE -> drawFallingBottleHazard(h.width, h.height)
                HazardKind.STEAM_JET -> drawSteamJetHazard(h.width, h.height)
                // NEW: 15 de Septiembre slapstick Free Fire duel hazards!
                HazardKind.FREEFIRE_PAN -> {
                    // Classic cartoon frying pan boomerang (PG-13 slapstick!)
                    drawLine(Color(0xFF475569), Offset(-44f, 0f), Offset(-6f, 0f), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(Color(0xFF1E293B), 26f, Offset(14f, 0f))
                    drawCircle(Color(0xFF334155), 18f, Offset(14f, 0f))
                    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.5f), 6f, Offset(8f, -6f))
                    drawCircle(InkEspresso, 26f, Offset(14f, 0f), style = outlineStroke)
                }
                HazardKind.CARTOON_PUNCH -> {
                    // Oversized silly red boxing glove flying forward with speed streaks!
                    drawLine(MustardBright.copy(alpha = 0.85f), Offset(28f, -12f), Offset(54f, -12f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawLine(MustardBright.copy(alpha = 0.85f), Offset(28f, 12f), Offset(54f, 12f), strokeWidth = 5f, cap = StrokeCap.Round)
                    drawRoundRect(Color.White, Offset(12f, -18f), Size(18f, 36f), CornerRadius(6f, 6f))
                    drawOval(Color(0xFFDC2626), Offset(-34f, -26f), Size(50f, 52f))
                    drawOval(Color(0xFFEF4444), Offset(-26f, 6f), Size(28f, 18f))
                    drawCircle(Color.White.copy(alpha = 0.45f), 7f, Offset(-16f, -12f))
                    drawOval(InkEspresso, Offset(-34f, -26f), Size(50f, 52f), style = outlineStroke)
                    drawRoundRect(InkEspresso, Offset(12f, -18f), Size(18f, 36f), CornerRadius(6f, 6f), style = Stroke(2.5f))
                }
                HazardKind.CONTROLLER_PINK -> {
                    // Parryable pink gamepad thrown in gamer rage!
                    drawRoundRect(ParryPink, Offset(-26f, -16f), Size(52f, 32f), CornerRadius(14f, 14f))
                    drawCircle(Color.White, 6f, Offset(-11f, -2f))
                    drawCircle(MustardBright, 4.5f, Offset(12f, -5f))
                    drawCircle(Color(0xFF22C55E), 4.5f, Offset(16f, 3f))
                    drawRoundRect(InkEspresso, Offset(-26f, -16f), Size(52f, 32f), CornerRadius(14f, 14f), style = outlineStroke)
                }
                HazardKind.TRICOLOR_CONF_WAVE -> {
                    // Festive Mexican tricolor stomp shockwave (verde, blanco, rojo)!
                    val arc = Path().apply {
                        moveTo(-36f, 24f); quadraticTo(0f, -38f, 36f, 24f); close()
                    }
                    drawPath(arc, Color(0xFF16A34A))
                    drawOval(Color.White, Offset(-18f, -12f), Size(36f, 24f))
                    drawCircle(Color(0xFFDC2626), 10f, Offset(0f, -2f))
                    drawPath(arc, InkEspresso, style = outlineStroke)
                }
            }
        }
    }
}

private fun DrawScope.drawTacoDorado(w: Float, h: Float) {
    val halfW = w * 0.5f
    val taco = Path().apply {
        moveTo(-halfW, h * 0.35f)
        quadraticTo(0f, -h * 1.15f, halfW, h * 0.35f)
        close()
    }
    drawPath(taco, MustardBright)
    drawPath(Path().apply {
        moveTo(-halfW + 6f, h * 0.1f)
        quadraticTo(0f, -h * 0.55f, halfW - 6f, h * 0.1f)
    }, SalsaGreen, style = Stroke(8f, cap = StrokeCap.Round))
    drawPath(taco, InkEspresso, style = outlineStroke)
}

private fun DrawScope.drawSalsaDrop(color: Color, w: Float, h: Float) {
    val drop = Path().apply {
        moveTo(0f, -h * 0.55f)
        cubicTo(w * 0.65f, -h * 0.05f, w * 0.5f, h * 0.55f, 0f, h * 0.55f)
        cubicTo(-w * 0.5f, h * 0.55f, -w * 0.65f, -h * 0.05f, 0f, -h * 0.55f)
        close()
    }
    drawPath(drop, color)
    drawPath(drop, InkEspresso, style = outlineStroke)
}

/**
 * Dramatic stage-specific celebratory KO explosion shown during BOSS_DEFEAT_CINEMATIC!
 */
fun DrawScope.drawBossDefeatExplosion(
    boss: BossState,
    level: LevelId,
    time: Float
) {
    val t = boss.defeatProgress.coerceIn(0f, 1f)
    val origin = Offset(if (level.isChase) boss.dogChaseX + 70f else boss.x, GROUND_Y - 140f)

    // Expanding radial shockwave rings
    val ringR = 45f + t * 380f
    val ringAlpha = (1f - t).coerceIn(0f, 1f) * 0.72f
    val mainCol = when (level) {
        LevelId.TAQUEROS -> MustardBright
        LevelId.MAMA_TOPE -> Color(0xFF7CE8FF)
        LevelId.CHATALIXIS -> ParryPink
        LevelId.PIROTECNIA -> Color(0xFFFFE066)
        LevelId.TIENDITA -> Color(0xFFE63946)
        LevelId.HORMIGAS -> Color(0xFFF59E0B)
        LevelId.ABUELITA_MALICE -> Color(0xFFEC4899)
        LevelId.CLUB_MAMITAS -> Color(0xFF22D3EE)
        LevelId.LA_LLORONA -> Color(0xFF5EEAD4)
        LevelId.CHARRO_NEGRO -> Color(0xFFF97316)
        LevelId.DUELO_SEPTIEMBRE -> Color(0xFF22C55E)
    }
    drawCircle(mainCol.copy(alpha = ringAlpha), ringR, origin, style = Stroke(12f * (1f - t * 0.7f)))

    // Stage-themed confetti fireworks bursting outward
    val cols = listOf(MustardBright, ParryPink, Color(0xFF4BD1B4), VintageCrimson, Color.White)
    repeat(14) { i ->
        val angle = (i * 2f * Math.PI / 14f).toFloat() + time * 0.7f
        val dist = 30f + t * (180f + (i % 4) * 65f)
        val px = origin.x + cos(angle) * dist
        val py = origin.y + sin(angle) * dist + t * t * 140f
        drawCircle(cols[i % cols.size].copy(alpha = (1f - t * 0.5f)), 9f + (i % 3) * 4f, Offset(px, py))
    }

    // Extra grand sky fireworks finale across the entire screen on PIROTECNIA, HORMIGAS & 15 DE SEPTIEMBRE!
    if (level == LevelId.PIROTECNIA || level == LevelId.HORMIGAS || level == LevelId.DUELO_SEPTIEMBRE) {
        listOf(Offset(280f, 190f), Offset(640f, 150f), Offset(1000f, 200f)).forEachIndexed { idx, fc ->
            val lt = ((time * 1.4f + idx * 0.3f) % 1f)
            val rad = 20f + lt * 125f
            for (k in 0..9) {
                val a = k * 0.628f
                val ex = fc.x + cos(a) * rad
                val ey = fc.y + sin(a) * rad
                drawCircle(cols[(idx + k) % cols.size].copy(alpha = 1f - lt), 6f, Offset(ex, ey))
            }
        }
    }
}

/**
 * Animated mid-level store purchase cinematic: shimmering frosty Coca-Cola bottle bursts
 * upward with golden rays & fizzy bubbles!
 */
fun DrawScope.drawStoreCinematicScene(progress: Float, animTime: Float) {
    val pop = kotlin.math.sin((progress * 1.4f).coerceIn(0f, 1f) * Math.PI.toFloat() * 0.5f)
    val center = Offset(WORLD_W * 0.5f, WORLD_H * 0.43f)

    // Radiant rotating golden sunburst rays behind the ice-cold bottle
    for (i in 0 until 12) {
        val a = animTime * 0.6f + i * (Math.PI.toFloat() / 6f)
        val endX = center.x + cos(a) * (240f * pop)
        val endY = center.y + sin(a) * (240f * pop)
        drawLine(
            color = MustardBright.copy(alpha = 0.28f * pop),
            start = center,
            end = Offset(endX, endY),
            strokeWidth = 22f,
            cap = StrokeCap.Round
        )
    }

    drawCircle(Color(0x55FF4D6D), 125f * pop, center)
    withTransform({
        translate(center.x, center.y)
        scale(pop * 1.3f, pop * 1.3f, Offset.Zero)
        rotate(sin(animTime * 4.5f) * 6f, Offset.Zero)
    }) {
        drawRoundRect(Color(0xFFE63946), Offset(-36f, -60f), Size(72f, 134f), CornerRadius(22f, 22f))
        drawRoundRect(Color.White, Offset(-36f, -12f), Size(72f, 34f))
        drawRoundRect(Color(0xFFE63946), Offset(-18f, -92f), Size(36f, 38f), CornerRadius(10f, 10f))
        drawRoundRect(Color(0xFF991B1B), Offset(-22f, -104f), Size(44f, 14f), CornerRadius(6f, 6f))
        drawLine(Color.White.copy(alpha = 0.65f), Offset(-20f, -44f), Offset(-20f, 52f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawRoundRect(InkEspresso, Offset(-36f, -60f), Size(72f, 134f), CornerRadius(22f, 22f), style = Stroke(4.5f))
    }

    // Sparkling fizzy bubbles bursting outward
    repeat(10) { i ->
        val bt = (animTime * 1.3f + i * 0.1f) % 1f
        val bx = center.x + cos(i * 0.63f) * (50f + bt * 150f)
        val by = center.y + sin(i * 0.63f) * (40f + bt * 110f) - bt * 40f
        drawCircle(Color.White.copy(alpha = 1f - bt), 6f + (i % 3) * 3f, Offset(bx, by))
    }
}

fun DrawScope.drawParticles(particles: List<Particle>) {
    for (p in particles) {
        val alpha = (1f - (p.age / p.maxAge)).coerceIn(0f, 1f)
        drawCircle(
            color = Color(p.colorArgb).copy(alpha = alpha),
            radius = p.size * (0.5f + 0.5f * alpha),
            center = Offset(p.x, p.y)
        )
    }
}

fun DrawScope.drawSafeGate(chaseProgress: Float) {
    if (chaseProgress < 0.85f) return
    val t = ((chaseProgress - 0.85f) / 0.15f).coerceIn(0f, 1f)
    val gateX = WORLD_W + 90f - t * 290f
    drawRoundRect(Color(0xFF7B4423), Offset(gateX, GROUND_Y - 190f), Size(28f, 190f), CornerRadius(6f, 6f))
    drawRoundRect(InkEspresso, Offset(gateX, GROUND_Y - 190f), Size(28f, 190f), CornerRadius(6f, 6f), style = outlineStroke)
    drawRoundRect(VintageCrimson, Offset(gateX - 18f, GROUND_Y - 220f), Size(92f, 44f), CornerRadius(8f, 8f))
    drawRoundRect(InkEspresso, Offset(gateX - 18f, GROUND_Y - 220f), Size(92f, 44f), CornerRadius(8f, 8f), style = outlineStroke)
}

fun DrawScope.drawVintageFilmOverlay(frameTick: Long, quality: GraphicsQuality = GraphicsQuality.HIGH) {
    if (quality == GraphicsQuality.LOW) return
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color(0x161F2A44)),
            center = Offset(WORLD_W * 0.5f, WORLD_H * 0.5f),
            radius = WORLD_W * 0.72f
        ),
        size = Size(WORLD_W, WORLD_H)
    )
}
