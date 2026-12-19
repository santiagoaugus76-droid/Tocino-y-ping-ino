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
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs
import kotlin.math.sin

private val clubStroke = Stroke(width = 3.2f, cap = StrokeCap.Round)
private val clubThinStroke = Stroke(width = 2.0f, cap = StrokeCap.Round)

/**
 * Full **Little Nightmares-style 2D Cutaway Diorama** for **Club Nocturno Mamitas Puebla**:
 * - Deep moody chiaroscuro multi-room architecture (Callejón, Guardarropa, Salón VIP, Bodega, Corredor Secreto)
 * - Continuous dark concrete underground maintenance tunnel beneath the floorboards
 * - Connecting iron ladder grates, wooden stealth crates, elevated catwalks, heavy blast hatch puzzle
 * - Guard line-of-sight vision cones with ? / ! alert states & raised bottle-throw windup animation
 * - PG-13 cartoonish atmosphere (no nudity, no sexual content, no alcohol promotion)
 */
fun DrawScope.drawClubInfiltrationWorld(
    club: ClubInfiltrationState,
    cameraX: Float,
    animTime: Float,
    elapsedSec: Float
) {
    // 1. Deep atmospheric dark night backdrop (fills full virtual canvas)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF070B14), Color(0xFF101829), Color(0xFF0B0F1A)),
            startY = 0f,
            endY = WORLD_H
        ),
        size = Size(WORLD_W, WORLD_H)
    )

    // Distant moody parallax rafters & faint neon skyline glow behind rooms
    val paraX = -(cameraX * 0.28f) % 320f
    for (i in -1..5) {
        val rx = paraX + i * 320f
        drawRect(Color(0x301E293B), Offset(rx, 0f), Size(44f, CLUB_MAIN_FLOOR_Y))
    }

    withTransform({ translate(left = -cameraX, top = 0f) }) {
        // 2. Room-by-room bespoke architecture
        drawAlleyRoom(animTime, cameraX)
        drawCloakRoom(animTime, cameraX)
        drawVipLoungeRoom(animTime, cameraX)
        drawControlRoom(animTime, cameraX)
        drawSecretCorridorRoom(club, animTime, cameraX)

        // 3. Thick wooden/steel floor slab dividing upper rooms from underground tunnel (broken at grates!)
        drawFloorSlabWithOpenings(club, cameraX)

        // 4. Continuous underground concrete maintenance tunnel (562..720)
        drawUndergroundTunnel(club, animTime, elapsedSec, cameraX)

        // 5. Elevated catwalks & pipe shelves
        club.platforms.forEach { plat ->
            if (plat.x + plat.width > cameraX - 80f && plat.x < cameraX + WORLD_W + 80f) {
                drawElevatedPlatform(plat)
            }
        }

        // 6. Dancing crowd silhouette cover zones inside Salón VIP
        club.crowdZones.forEach { cz ->
            if (cz.x + cz.width > cameraX - 80f && cz.x < cameraX + WORLD_W + 80f) {
                drawCrowdCoverZone(cz, animTime, club.hiddenInCrowd)
            }
        }

        // 7. Stacked wooden stealth crates (climbable & hideable!)
        club.crates.forEach { crate ->
            if (crate.x + crate.width > cameraX - 80f && crate.x < cameraX + WORLD_W + 80f) {
                drawStealthCrate(crate, club.hiddenBehindCrate && club.worldX in (crate.x - 10f)..(crate.x + crate.width + 10f))
            }
        }

        // 8. Interactive puzzle items: Palanca del Túnel (Salón VIP catwalk) & Pase VIP (Bodega pipe shelf)
        drawTunnelLever(club.leverX, club.leverY, club.hasTunnelLever, animTime)
        if (!club.hasVipPass) {
            drawVipPassKey(club.vipPassX, club.vipPassY, animTime)
        }

        // 9. Locked Alley Gate (x = 690) forcing tunnel route
        drawLockedAlleyGate(club.lockedAlleyGateX)

        // 10. Heavy Steel Blast Hatch (x = 3860) lifted by pulling Palanca!
        drawBlastHatch(club.blastHatchX, club.hatchOpenProgress, animTime)

        // 11. Secret VIP Entrance Door at the end (x = 4420)
        drawSecretVipDoor(club.exitDoorX, club.hasVipPass && club.hasTunnelLever, animTime)

        // 12. Patrolling Security Guards with swinging volumetric flashlight cones & bottle throw windup!
        club.guards.forEach { g ->
            if (g.x in (cameraX - 320f)..(cameraX + WORLD_W + 320f)) {
                drawClubGuard(g, animTime)
            }
        }

        // 13. Room-divider towering cutaway walls (drawn over background edges for crisp room separation)
        listOf(720f, 1580f, 2720f, 3720f).forEach { wx ->
            if (wx in (cameraX - 100f)..(cameraX + WORLD_W + 100f)) {
                // Dark arched doorway framing
                drawRect(Color(0xFF090D16), Offset(wx - 22f, 0f), Size(44f, 210f))
                drawRect(Color(0xFF1E293B), Offset(wx - 22f, 0f), Size(44f, 210f), style = Stroke(3f))
                // Hanging iron chain accents beside doorway
                drawLine(Color(0xFF475569), Offset(wx - 26f, 0f), Offset(wx - 26f, 232f), strokeWidth = 3f)
                drawLine(Color(0xFF475569), Offset(wx + 26f, 0f), Offset(wx + 26f, 218f), strokeWidth = 3f)
            }
        }
    }
}

/**
 * Draws deep foreground silhouette girders, ambient floating dust motes & moody
 * Little-Nightmares-style vignette AFTER characters so Tocino & Pingüino feel inside the world!
 */
fun DrawScope.drawClubForegroundOverlay(
    cameraX: Float,
    animTime: Float,
    stealthAlert: Float,
    insideTunnel: Boolean
) {
    // Fast parallax dark silhouette ceiling beams
    val beamShift = -(cameraX * 1.24f) % 680f
    for (i in -1..3) {
        val bx = beamShift + i * 680f
        drawRect(Color(0xBB050810), Offset(bx, 0f), Size(34f, 110f))
        drawRect(Color(0x99050810), Offset(bx - 16f, 0f), Size(66f, 22f))
    }

    // Floating dust motes illuminated in the dark rooms
    repeat(20) { i ->
        val mx = ((i * 113f + animTime * (12f + (i % 3) * 6f)) % WORLD_W)
        val my = 70f + ((i * 79f) % 440f) + sin(animTime * 1.3f + i) * 14f
        val r = 1.8f + (i % 3) * 1.2f
        val alpha = 0.16f + 0.18f * abs(sin(animTime * 1.8f + i))
        drawCircle(Color(0xFFFDE68A).copy(alpha = alpha), r, Offset(mx, my))
    }

    // Atmospheric radial dark vignette (tightens slightly when crawling in tunnel!)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                Color(if (insideTunnel) 0xA803060C else 0x7A04070E)
            ),
            center = Offset(WORLD_W * 0.5f, if (insideTunnel) 610f else 390f),
            radius = if (insideTunnel) 620f else 820f
        ),
        size = Size(WORLD_W, WORLD_H)
    )

    // Subtle red edge pulse when a guard spots you!
    if (stealthAlert > 0.25f) {
        val pulse = (stealthAlert * (0.18f + 0.12f * sin(animTime * 14f))).coerceIn(0f, 0.32f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color(0xFFFF1E56).copy(alpha = pulse)),
                center = Offset(WORLD_W * 0.5f, WORLD_H * 0.5f),
                radius = 740f
            ),
            size = Size(WORLD_W, WORLD_H)
        )
    }
}

private fun DrawScope.drawAlleyRoom(time: Float, cameraX: Float) {
    if (cameraX > 820f) return
    // Cool wet brick night alley backdrop
    drawRect(Color(0xFF0F172A), Offset(0f, 0f), Size(720f, CLUB_MAIN_FLOOR_Y))
    // Subtle brick texture lines
    for (row in 0..9) {
        val by = 36f + row * 48f
        drawLine(Color(0x18FFFFFF), Offset(0f, by), Offset(720f, by), strokeWidth = 1.5f)
    }
    // Tall moody brick archway facade
    drawRoundRect(Color(0xFF1E1B2E), Offset(260f, 110f), Size(440f, 406f), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xFF334155), Offset(260f, 110f), Size(440f, 406f), CornerRadius(24f, 24f), style = Stroke(4f))

    // Glowing flickering neon sign box (MAMITAS)
    val flicker = if (sin(time * 18f) > -0.82f) 1f else 0.45f
    drawRoundRect(Color(0xFF1F102E), Offset(320f, 134f), Size(310f, 74f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFEC4899).copy(alpha = flicker), Offset(320f, 134f), Size(310f, 74f), CornerRadius(14f, 14f), style = Stroke(5f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x44EC4899).copy(alpha = 0.28f * flicker), Color.Transparent),
            center = Offset(475f, 172f),
            radius = 220f
        ),
        radius = 220f,
        center = Offset(475f, 172f)
    )
    // Neon accent bars
    drawLine(Color(0xFF22D3EE).copy(alpha = flicker), Offset(348f, 158f), Offset(602f, 158f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(Color(0xFFEC4899).copy(alpha = flicker), Offset(374f, 182f), Offset(576f, 182f), strokeWidth = 5f, cap = StrokeCap.Round)

    // Streetlamp casting warm moody cone right onto the parked bike!
    drawLine(Color(0xFF334155), Offset(86f, 118f), Offset(86f, CLUB_MAIN_FLOOR_Y), strokeWidth = 10f)
    drawLine(Color(0xFF334155), Offset(86f, 122f), Offset(166f, 122f), strokeWidth = 8f)
    val lampBeam = Path().apply {
        moveTo(156f, 126f)
        lineTo(24f, CLUB_MAIN_FLOOR_Y)
        lineTo(298f, CLUB_MAIN_FLOOR_Y)
        close()
    }
    drawPath(
        lampBeam,
        Brush.verticalGradient(
            colors = listOf(Color(0x3DFEF08A), Color(0x06FEF08A)),
            startY = 126f,
            endY = CLUB_MAIN_FLOOR_Y
        )
    )

    // Parked mission Bici right at the alley entrance!
    drawMissionBicycle(
        centerX = 148f,
        time = time,
        highlighted = false,
        scale = 0.94f,
        floorY = CLUB_MAIN_FLOOR_Y
    )
}

private fun DrawScope.drawCloakRoom(time: Float, cameraX: Float) {
    if (cameraX > 1680f || cameraX + WORLD_W < 640f) return
    drawRect(Color(0xFF131521), Offset(720f, 0f), Size(860f, CLUB_MAIN_FLOOR_Y))
    // Tall dark wood wall paneling
    for (i in 0..10) {
        val px = 740f + i * 78f
        drawRect(Color(0xFF1B1926), Offset(px, 210f), Size(62f, CLUB_MAIN_FLOOR_Y - 210f))
        drawRect(Color(0xFF0E0D15), Offset(px, 210f), Size(62f, CLUB_MAIN_FLOOR_Y - 210f), style = Stroke(2f))
    }
    // Giant oversized coat rack silhouettes (authentic Little Nightmares scale!)
    listOf(1020f, 1340f).forEach { rx ->
        drawLine(Color(0xFF334155), Offset(rx - 70f, 250f), Offset(rx + 70f, 250f), strokeWidth = 8f)
        drawLine(Color(0xFF27272A), Offset(rx - 70f, 250f), Offset(rx - 70f, CLUB_MAIN_FLOOR_Y), strokeWidth = 6f)
        drawLine(Color(0xFF27272A), Offset(rx + 70f, 250f), Offset(rx + 70f, CLUB_MAIN_FLOOR_Y), strokeWidth = 6f)
        repeat(3) { c ->
            val cx = rx - 46f + c * 46f
            val sway = sin(time * 1.1f + c) * 4f
            drawRoundRect(
                color = if (c == 1) Color(0xFF2D1E2F) else Color(0xFF1E293B),
                topLeft = Offset(cx - 18f + sway, 260f),
                size = Size(36f, 135f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
    }
    // Swinging single work bulb casting warm dusty cone!
    drawSwingingLamp(pivotX = 1150f, cordLen = 118f, time = time, phase = 0.4f, color = Color(0xFFFDE68A), spread = 240f)
}

private fun DrawScope.drawVipLoungeRoom(time: Float, cameraX: Float) {
    if (cameraX > 2820f || cameraX + WORLD_W < 1480f) return
    // Grand shadowy ballroom walls
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF160B1E), Color(0xFF24102C), Color(0xFF120B1C)),
            startY = 0f,
            endY = CLUB_MAIN_FLOOR_Y
        ),
        topLeft = Offset(1580f, 0f),
        size = Size(1140f, CLUB_MAIN_FLOOR_Y)
    )
    // Towering crimson velvet drapes flanking the VIP lounge!
    listOf(1580f, 2610f).forEach { cx ->
        repeat(3) { f ->
            drawRect(
                color = if (f % 2 == 0) Color(0xFF4C0D24) else Color(0xFF3B071C),
                topLeft = Offset(cx + f * 36f, 0f),
                size = Size(38f, CLUB_MAIN_FLOOR_Y)
            )
        }
    }
    // Subtle pulsing neon accent beams behind silhouettes (PG-13 stylish nightclub feel)
    repeat(3) { i ->
        val bx = 1810f + i * 330f
        val sway = sin(time * 1.15f + i * 1.3f) * 90f
        val col = if (i % 2 == 0) Color(0x20EC4899) else Color(0x2022D3EE)
        val ray = Path().apply {
            moveTo(bx, 0f)
            lineTo(bx - 95f + sway, CLUB_MAIN_FLOOR_Y)
            lineTo(bx + 95f + sway, CLUB_MAIN_FLOOR_Y)
            close()
        }
        drawPath(ray, col)
    }
    // Massive swaying crystal chandeliers!
    drawSwingingLamp(pivotX = 1920f, cordLen = 96f, time = time, phase = 0f, color = Color(0xFFFBBF24), spread = 290f, chandelier = true)
    drawSwingingLamp(pivotX = 2420f, cordLen = 96f, time = time, phase = 1.9f, color = Color(0xFFF472B6), spread = 290f, chandelier = true)

    // Plush velvet lounge booths in background silhouette
    listOf(1730f, 2140f, 2460f).forEach { bx ->
        drawRoundRect(Color(0xFF2D1226), Offset(bx - 70f, CLUB_MAIN_FLOOR_Y - 120f), Size(140f, 120f), CornerRadius(20f, 20f))
        drawRoundRect(Color(0xFF1E0B1A), Offset(bx - 70f, CLUB_MAIN_FLOOR_Y - 120f), Size(140f, 120f), CornerRadius(20f, 20f), style = Stroke(3f))
    }
}

private fun DrawScope.drawControlRoom(time: Float, cameraX: Float) {
    if (cameraX > 3820f || cameraX + WORLD_W < 2620f) return
    drawRect(Color(0xFF0D1724), Offset(2720f, 0f), Size(1000f, CLUB_MAIN_FLOOR_Y))
    // Giant vertical industrial pipes along wall
    listOf(2880f, 3060f, 3360f, 3550f).forEach { px ->
        drawRect(Color(0xFF1E293B), Offset(px, 0f), Size(32f, CLUB_MAIN_FLOOR_Y))
        drawLine(Color(0xFF475569), Offset(px + 8f, 0f), Offset(px + 8f, CLUB_MAIN_FLOOR_Y), strokeWidth = 4f)
        drawRect(Color(0xFF0F172A), Offset(px, 160f), Size(32f, 18f))
        drawRect(Color(0xFF0F172A), Offset(px, 340f), Size(32f, 18f))
    }
    // Retro audio/lighting control rack with blinking LEDs
    drawRoundRect(Color(0xFF162032), Offset(3165f, CLUB_MAIN_FLOOR_Y - 170f), Size(200f, 170f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF334155), Offset(3165f, CLUB_MAIN_FLOOR_Y - 170f), Size(200f, 170f), CornerRadius(10f, 10f), style = Stroke(3f))
    repeat(8) { col ->
        val bars = 1 + ((sin(time * 7f + col * 0.9f) + 1f) * 2.5f).toInt()
        for (b in 0 until bars) {
            val ledCol = when {
                b >= 4 -> ParryPink
                b >= 2 -> MustardBright
                else -> Color(0xFF22D3EE)
            }
            drawRect(ledCol, Offset(3185f + col * 20f, CLUB_MAIN_FLOOR_Y - 38f - b * 16f), Size(13f, 10f))
        }
    }
    drawSwingingLamp(pivotX = 3260f, cordLen = 104f, time = time, phase = 0.8f, color = Color(0xFF67E8F9), spread = 250f)
}

private fun DrawScope.drawSecretCorridorRoom(club: ClubInfiltrationState, time: Float, cameraX: Float) {
    if (cameraX + WORLD_W < 3620f) return
    drawRect(Color(0xFF11111D), Offset(3720f, 0f), Size(960f, CLUB_MAIN_FLOOR_Y))
    // Repeating vaulted gothic steel arches
    for (i in 0..4) {
        val ax = 3810f + i * 190f
        drawRect(Color(0xFF1E293B), Offset(ax, 0f), Size(26f, CLUB_MAIN_FLOOR_Y))
        drawLine(Color(0xFF334155), Offset(ax, 120f), Offset(ax + 190f, 120f), strokeWidth = 10f)
    }
    val unlocked = club.hasVipPass && club.hasTunnelLever
    drawSwingingLamp(
        pivotX = 4240f,
        cordLen = 112f,
        time = time,
        phase = 2.4f,
        color = if (unlocked) Color(0xFF4ADE80) else Color(0xFFFF4D6D),
        spread = 270f
    )
}

private fun DrawScope.drawSwingingLamp(
    pivotX: Float,
    cordLen: Float,
    time: Float,
    phase: Float,
    color: Color,
    spread: Float,
    chandelier: Boolean = false
) {
    val sway = sin(time * 1.1f + phase) * 26f
    val lx = pivotX + sway
    val ly = cordLen
    drawLine(Color(0xFF475569), Offset(pivotX, 0f), Offset(lx, ly), strokeWidth = if (chandelier) 5f else 3f)
    val cone = Path().apply {
        moveTo(lx - (if (chandelier) 32f else 12f), ly)
        lineTo(lx - spread * 0.65f + sway * 1.4f, CLUB_MAIN_FLOOR_Y)
        lineTo(lx + spread * 0.65f + sway * 1.4f, CLUB_MAIN_FLOOR_Y)
        lineTo(lx + (if (chandelier) 32f else 12f), ly)
        close()
    }
    drawPath(
        cone,
        Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.28f), Color.Transparent),
            startY = ly,
            endY = CLUB_MAIN_FLOOR_Y
        )
    )
    if (chandelier) {
        drawRoundRect(Color(0xFF92400E), Offset(lx - 48f, ly - 8f), Size(96f, 16f), CornerRadius(6f, 6f))
        listOf(-36f, -12f, 12f, 36f).forEach { ox ->
            drawCircle(color, 7f, Offset(lx + ox, ly + 8f))
            drawCircle(Color.White, 3f, Offset(lx + ox, ly + 8f))
        }
    } else {
        drawCircle(color.copy(alpha = 0.55f), 18f, Offset(lx, ly + 6f))
        drawCircle(Color.White, 7f, Offset(lx, ly + 6f))
    }
}

private fun DrawScope.drawFloorSlabWithOpenings(club: ClubInfiltrationState, cameraX: Float) {
    val slabH = CLUB_SLAB_BOTTOM_Y - CLUB_MAIN_FLOOR_Y
    // Draw thick dark concrete/wood floor slab segments skipping ladder openings!
    val sorted = club.ladders.sortedBy { it.x }
    var cursor = 0f
    for (lad in sorted) {
        if (lad.x > cursor) {
            drawFloorSlabSegment(cursor, lad.x, slabH, cameraX)
        }
        cursor = lad.x + lad.width
    }
    if (cursor < club.totalLength) {
        drawFloorSlabSegment(cursor, club.totalLength, slabH, cameraX)
    }

    // Draw open grate collars & iron vertical ladders spanning down into the tunnel!
    club.ladders.forEach { lad ->
        if (lad.x + lad.width > cameraX - 80f && lad.x < cameraX + WORLD_W + 80f) {
            // Iron shaft rim at main floor opening
            drawRect(Color(0xFF06B6D4).copy(alpha = 0.85f), Offset(lad.x - 4f, CLUB_MAIN_FLOOR_Y - 4f), Size(lad.width + 8f, 8f))
            // Metal ladder rails & rungs from main floor straight to tunnel floor!
            val lx1 = lad.x + 22f
            val lx2 = lad.x + lad.width - 22f
            drawLine(Color(0xFF64748B), Offset(lx1, CLUB_MAIN_FLOOR_Y), Offset(lx1, CLUB_TUNNEL_FLOOR_Y), strokeWidth = 6f)
            drawLine(Color(0xFF64748B), Offset(lx2, CLUB_MAIN_FLOOR_Y), Offset(lx2, CLUB_TUNNEL_FLOOR_Y), strokeWidth = 6f)
            var ry = CLUB_MAIN_FLOOR_Y + 22f
            while (ry < CLUB_TUNNEL_FLOOR_Y - 12f) {
                drawLine(Color(0xFF94A3B8), Offset(lx1, ry), Offset(lx2, ry), strokeWidth = 4.5f, cap = StrokeCap.Round)
                ry += 26f
            }
            // Soft cyan glowing cue showing players can climb down/up!
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4422D3EE), Color.Transparent),
                    center = Offset(lad.x + lad.width * 0.5f, CLUB_MAIN_FLOOR_Y + 6f),
                    radius = 48f
                ),
                radius = 48f,
                center = Offset(lad.x + lad.width * 0.5f, CLUB_MAIN_FLOOR_Y + 6f)
            )
        }
    }
}

private fun DrawScope.drawFloorSlabSegment(x1: Float, x2: Float, slabH: Float, cameraX: Float) {
    if (x2 < cameraX - 80f || x1 > cameraX + WORLD_W + 80f) return
    drawRect(Color(0xFF1E293B), Offset(x1, CLUB_MAIN_FLOOR_Y), Size(x2 - x1, slabH))
    drawLine(Color(0xFF475569), Offset(x1, CLUB_MAIN_FLOOR_Y + 2f), Offset(x2, CLUB_MAIN_FLOOR_Y + 2f), strokeWidth = 4f)
    drawLine(Color(0xFF090D16), Offset(x1, CLUB_SLAB_BOTTOM_Y), Offset(x2, CLUB_SLAB_BOTTOM_Y), strokeWidth = 4f)
    // Subtle steel rivets along the cutaway cross-section
    var rx = x1 + 28f
    while (rx < x2 - 20f) {
        drawCircle(Color(0xFF334155), 4f, Offset(rx, CLUB_MAIN_FLOOR_Y + slabH * 0.52f))
        rx += 64f
    }
}

private fun DrawScope.drawUndergroundTunnel(
    club: ClubInfiltrationState,
    time: Float,
    elapsedSec: Float,
    cameraX: Float
) {
    val tTop = CLUB_SLAB_BOTTOM_Y
    val tHeight = WORLD_H - tTop
    // Blocked dirt/concrete earth beneath entrance alley & past exit
    drawRect(Color(0xFF090C12), Offset(0f, tTop), Size(395f, tHeight))
    drawRect(Color(0xFF090C12), Offset(4510f, tTop), Size(club.totalLength - 4510f, tHeight))

    // Continuous dark arched concrete drainage tunnel!
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A101B), Color(0xFF141D2E), Color(0xFF0B121D)),
            startY = tTop,
            endY = WORLD_H
        ),
        topLeft = Offset(395f, tTop),
        size = Size(4115f, tHeight)
    )
    // Horizontal rusty coolant pipe running inside the tunnel ceiling
    drawLine(Color(0xFF334155), Offset(395f, tTop + 18f), Offset(4510f, tTop + 18f), strokeWidth = 10f)
    drawLine(Color(0xFF475569), Offset(395f, tTop + 15f), Offset(4510f, tTop + 15f), strokeWidth = 3f)

    // Tunnel arched support ribs & emergency flickering amber cage lights!
    var rx = 460f
    while (rx < 4480f) {
        if (rx in (cameraX - 120f)..(cameraX + WORLD_W + 120f)) {
            drawRect(Color(0xFF1F2937), Offset(rx - 10f, tTop), Size(20f, CLUB_TUNNEL_FLOOR_Y - tTop))
            if (((rx - 460f) / 380f).toInt() % 1 == 0) {
                val bulbAlpha = 0.25f + 0.14f * abs(sin(time * 2.5f + rx * 0.01f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF59E0B).copy(alpha = bulbAlpha), Color.Transparent),
                        center = Offset(rx + 180f, tTop + 26f),
                        radius = 120f
                    ),
                    radius = 120f,
                    center = Offset(rx + 180f, tTop + 26f)
                )
                drawCircle(Color(0xFFFDE68A), 4f, Offset(rx + 180f, tTop + 26f))
            }
        }
        rx += 380f
    }

    // Animated wet tunnel floor strip
    drawRect(Color(0xFF0F172A), Offset(395f, CLUB_TUNNEL_FLOOR_Y), Size(4115f, WORLD_H - CLUB_TUNNEL_FLOOR_Y))
    drawLine(Color(0xFF22D3EE).copy(alpha = 0.28f), Offset(395f, CLUB_TUNNEL_FLOOR_Y + 2f), Offset(4510f, CLUB_TUNNEL_FLOOR_Y + 2f), strokeWidth = 3f)

    // Timed steam vent hazards inside the tunnel!
    club.steamVents.forEach { vent ->
        if (vent.x in (cameraX - 120f)..(cameraX + WORLD_W + 120f)) {
            val cycle = (elapsedSec + vent.phaseOffset) % vent.period
            val warning = cycle in 1.55f..2.35f
            val bursting = cycle in 2.35f..3.1f
            // Pipe nozzle on ceiling
            drawRoundRect(Color(0xFF475569), Offset(vent.x - 18f, tTop + 6f), Size(36f, 24f), CornerRadius(5f, 5f))
            if (warning) {
                drawCircle(Color(0xFFF97316).copy(alpha = 0.55f * abs(sin(time * 18f))), 22f, Offset(vent.x, tTop + 34f))
            }
            if (bursting) {
                val pAlpha = 0.72f + 0.2f * sin(time * 24f)
                drawRoundRect(
                    Color(0xFFBAE6FD).copy(alpha = pAlpha),
                    Offset(vent.x - 28f, tTop + 26f),
                    Size(56f, CLUB_TUNNEL_FLOOR_Y - (tTop + 26f)),
                    CornerRadius(22f, 22f)
                )
                drawRoundRect(
                    Color.White.copy(alpha = 0.8f),
                    Offset(vent.x - 14f, tTop + 32f),
                    Size(28f, CLUB_TUNNEL_FLOOR_Y - (tTop + 36f)),
                    CornerRadius(14f, 14f)
                )
            }
        }
    }
}

private fun DrawScope.drawElevatedPlatform(plat: ClubPlatform) {
    val isCatwalk = plat.style == "CATWALK"
    val topCol = if (isCatwalk) Color(0xFF475569) else Color(0xFF0E7490)
    // Support chains up to ceiling
    drawLine(Color(0xFF334155), Offset(plat.x + 28f, 0f), Offset(plat.x + 28f, plat.topY), strokeWidth = 4f)
    drawLine(Color(0xFF334155), Offset(plat.x + plat.width - 28f, 0f), Offset(plat.x + plat.width - 28f, plat.topY), strokeWidth = 4f)
    // Platform deck
    drawRoundRect(topCol, Offset(plat.x, plat.topY), Size(plat.width, 20f), CornerRadius(6f, 6f))
    drawLine(Color(0xFFCBD5E1).copy(alpha = 0.55f), Offset(plat.x + 6f, plat.topY + 3f), Offset(plat.x + plat.width - 6f, plat.topY + 3f), strokeWidth = 3f)
    drawRoundRect(InkEspresso, Offset(plat.x, plat.topY), Size(plat.width, 20f), CornerRadius(6f, 6f), style = clubThinStroke)
    // Subtle safety railing behind catwalk
    if (isCatwalk) {
        drawLine(Color(0xFF64748B), Offset(plat.x, plat.topY - 34f), Offset(plat.x + plat.width, plat.topY - 34f), strokeWidth = 3f)
    }
}

private fun DrawScope.drawStealthCrate(crate: ClubCrate, playerHiding: Boolean) {
    val topY = CLUB_MAIN_FLOOR_Y - crate.height
    if (playerHiding) {
        drawOval(
            Color(0x5522D3EE),
            Offset(crate.x - 14f, CLUB_MAIN_FLOOR_Y - 12f),
            Size(crate.width + 28f, 24f)
        )
    }
    drawRoundRect(Color(0xFF5C3A21), Offset(crate.x, topY), Size(crate.width, crate.height), CornerRadius(6f, 6f))
    // Diagonal wooden cross brace
    drawLine(Color(0xFF784E2D), Offset(crate.x + 8f, topY + 8f), Offset(crate.x + crate.width - 8f, CLUB_MAIN_FLOOR_Y - 8f), strokeWidth = 6f)
    drawLine(Color(0xFF432818), Offset(crate.x + crate.width - 8f, topY + 8f), Offset(crate.x + 8f, CLUB_MAIN_FLOOR_Y - 8f), strokeWidth = 5f)
    drawRoundRect(InkEspresso, Offset(crate.x, topY), Size(crate.width, crate.height), CornerRadius(6f, 6f), style = clubStroke)
}

private fun DrawScope.drawCrowdCoverZone(cz: ClubCrowdZone, time: Float, activeHide: Boolean) {
    // Deep indigo floor glow indicating safe shadow crowd cover!
    drawOval(
        color = if (activeHide) Color(0x664ADE80) else Color(0x448B5CF6),
        topLeft = Offset(cz.x - 14f, CLUB_MAIN_FLOOR_Y - 14f),
        size = Size(cz.width + 28f, 28f)
    )
    val count = 4
    repeat(count) { k ->
        val px = cz.x + 26f + k * ((cz.width - 52f) / (count - 1))
        val bob = abs(sin(time * (3.5f + (k % 2) * 0.9f) + cz.seed + k)) * 10f
        drawRoundRect(Color(0xFF1E1B4B), Offset(px - 22f, CLUB_MAIN_FLOOR_Y - 104f - bob), Size(44f, 102f), CornerRadius(18f, 18f))
        drawCircle(Color(0xFF1E1B4B), 21f, Offset(px, CLUB_MAIN_FLOOR_Y - 122f - bob))
        drawRoundRect(
            color = if (k % 2 == 0) Color(0x99EC4899) else Color(0x9922D3EE),
            topLeft = Offset(px - 22f, CLUB_MAIN_FLOOR_Y - 104f - bob),
            size = Size(44f, 102f),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(2f)
        )
    }
}

private fun DrawScope.drawTunnelLever(lx: Float, ly: Float, pulled: Boolean, time: Float) {
    if (!pulled) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x88FF4D94), Color.Transparent),
                center = Offset(lx, ly - 58f),
                radius = 58f + sin(time * 5f) * 8f
            ),
            radius = 66f,
            center = Offset(lx, ly - 58f)
        )
    }
    drawRoundRect(Color(0xFF334155), Offset(lx - 22f, ly - 28f), Size(44f, 28f), CornerRadius(6f, 6f))
    drawRoundRect(InkEspresso, Offset(lx - 22f, ly - 28f), Size(44f, 28f), CornerRadius(6f, 6f), style = clubThinStroke)
    val ang = if (pulled) 36f else -36f
    withTransform({ rotate(ang, pivot = Offset(lx, ly - 20f)) }) {
        drawLine(Color(0xFFCBD5E1), Offset(lx, ly - 20f), Offset(lx, ly - 80f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawCircle(if (pulled) Color(0xFF4ADE80) else ParryPink, 14f, Offset(lx, ly - 84f))
        drawCircle(InkEspresso, 14f, Offset(lx, ly - 84f), style = clubThinStroke)
    }
}

private fun DrawScope.drawVipPassKey(vx: Float, vy: Float, time: Float) {
    val bob = sin(time * 4.5f) * 8f
    val cy = vy - 54f + bob
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x99FACC15), Color.Transparent),
            center = Offset(vx, cy),
            radius = 60f
        ),
        radius = 60f,
        center = Offset(vx, cy)
    )
    drawRoundRect(MustardBright, Offset(vx - 30f, cy - 18f), Size(60f, 36f), CornerRadius(8f, 8f))
    drawRoundRect(InkEspresso, Offset(vx - 30f, cy - 18f), Size(60f, 36f), CornerRadius(8f, 8f), style = clubStroke)
    drawRoundRect(VintageCrimson, Offset(vx - 22f, cy - 10f), Size(44f, 9f), CornerRadius(3f, 3f))
    drawCircle(Color.White, 5f, Offset(vx + 16f, cy + 7f))
}

private fun DrawScope.drawLockedAlleyGate(gx: Float) {
    drawRect(Color(0xFF0F172A), Offset(gx - 12f, 180f), Size(24f, CLUB_MAIN_FLOOR_Y - 180f))
    repeat(6) { i ->
        val by = 220f + i * 48f
        drawRect(Color(0xFF475569), Offset(gx - 16f, by), Size(32f, 8f))
    }
    // Red locked padlock badge
    drawCircle(VintageCrimson, 16f, Offset(gx, CLUB_MAIN_FLOOR_Y - 110f))
    drawCircle(MustardBright, 7f, Offset(gx, CLUB_MAIN_FLOOR_Y - 110f))
}

private fun DrawScope.drawBlastHatch(hx: Float, openProgress: Float, time: Float) {
    val liftUpper = openProgress * 220f
    val liftLower = openProgress * 92f
    // Upper corridor heavy steel door
    drawRect(Color(0xFF334155), Offset(hx - 16f, 200f - liftUpper), Size(32f, CLUB_MAIN_FLOOR_Y - 200f))
    drawLine(MustardBright, Offset(hx - 16f, CLUB_MAIN_FLOOR_Y - 14f - liftUpper), Offset(hx + 16f, CLUB_MAIN_FLOOR_Y - 14f - liftUpper), strokeWidth = 8f)
    // Lower tunnel steel hatch!
    drawRect(Color(0xFF334155), Offset(hx - 14f, CLUB_SLAB_BOTTOM_Y - liftLower), Size(28f, CLUB_TUNNEL_FLOOR_Y - CLUB_SLAB_BOTTOM_Y))
    val led = if (openProgress > 0.7f) Color(0xFF4ADE80) else Color(0xFFFF4D6D)
    drawCircle(led.copy(alpha = 0.75f + 0.25f * sin(time * 8f)), 10f, Offset(hx - 20f, CLUB_MAIN_FLOOR_Y - 150f))
}

private fun DrawScope.drawSecretVipDoor(dx: Float, unlocked: Boolean, time: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(if (unlocked) Color(0x664ADE80) else Color(0x44FF4D94), Color.Transparent),
            center = Offset(dx, CLUB_MAIN_FLOOR_Y - 115f),
            radius = 120f + sin(time * 3f) * 10f
        ),
        radius = 130f,
        center = Offset(dx, CLUB_MAIN_FLOOR_Y - 115f)
    )
    drawRoundRect(
        color = if (unlocked) Color(0xFF15803D) else Color(0xFF27272A),
        topLeft = Offset(dx - 52f, CLUB_MAIN_FLOOR_Y - 210f),
        size = Size(104f, 210f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = if (unlocked) Color(0xFF4ADE80) else ParryPink,
        topLeft = Offset(dx - 52f, CLUB_MAIN_FLOOR_Y - 210f),
        size = Size(104f, 210f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(6f)
    )
    drawCircle(MustardBright, 9f, Offset(dx + 32f, CLUB_MAIN_FLOOR_Y - 96f))
}

private fun DrawScope.drawClubGuard(g: ClubGuard, time: Float) {
    val spotted = g.alertLevel >= 0.55f || g.throwWindupTimer > 0f
    val suspicious = g.alertLevel in 0.1f..0.55f
    val coneColor = when {
        spotted -> Color(0x66FF1E56)
        suspicious -> Color(0x55FACC15)
        else -> Color(0x3EFEF08A)
    }
    val coneEndX = g.x + g.facing * g.beamRange
    val cone = Path().apply {
        moveTo(g.x + g.facing * 24f, g.floorY - 104f)
        lineTo(coneEndX, g.floorY - 156f)
        lineTo(coneEndX, g.floorY + 2f)
        close()
    }
    drawPath(
        cone,
        Brush.linearGradient(
            colors = listOf(coneColor, Color.Transparent),
            start = Offset(g.x, g.floorY - 100f),
            end = Offset(coneEndX, g.floorY - 88f)
        )
    )

    val step = if (g.throwWindupTimer > 0f) 0f else sin(time * 6.5f + g.id) * 9f
    withTransform({
        translate(left = g.x, top = g.floorY)
        scale(scaleX = g.facing, scaleY = 1f, pivot = Offset.Zero)
    }) {
        // Tall looming Little-Nightmares-style coat & boots silhouette!
        drawLine(Color(0xFF0B0F1A), Offset(-12f, -44f), Offset(-14f + step, -4f), strokeWidth = 14f, cap = StrokeCap.Round)
        drawLine(Color(0xFF0B0F1A), Offset(12f, -44f), Offset(14f - step, -4f), strokeWidth = 14f, cap = StrokeCap.Round)
        drawRoundRect(Color(0xFF1E293B), Offset(-30f, -126f), Size(60f, 88f), CornerRadius(14f, 14f))
        drawRoundRect(InkEspresso, Offset(-30f, -126f), Size(60f, 88f), CornerRadius(14f, 14f), style = clubStroke)
        drawCircle(MustardBright, 6f, Offset(14f, -104f))
        // Head + dark shades + security cap
        drawCircle(Color(0xFFE8B088), 26f, Offset(0f, -150f))
        drawCircle(InkEspresso, 26f, Offset(0f, -150f), style = clubStroke)
        drawRoundRect(Color(0xFF090D16), Offset(-4f, -158f), Size(26f, 11f), CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF090D16), Offset(-26f, -180f), Size(52f, 18f), CornerRadius(6f, 6f))
        drawLine(InkEspresso, Offset(0f, -166f), Offset(36f, -166f), strokeWidth = 5f, cap = StrokeCap.Round)

        // Flashlight hand OR raised arm holding sparkling green glass bottle during throw windup!
        if (g.throwWindupTimer > 0f) {
            drawLine(Color(0xFF1E293B), Offset(10f, -112f), Offset(-18f, -162f), strokeWidth = 10f, cap = StrokeCap.Round)
            withTransform({
                translate(-20f, -172f)
                rotate(-28f, Offset.Zero)
            }) {
                drawFallingBottleHazard(28f, 46f)
            }
        } else {
            drawRoundRect(Color(0xFF64748B), Offset(16f, -108f), Size(26f, 13f), CornerRadius(4f, 4f))
            drawCircle(if (spotted) Color(0xFFFF4D6D) else MustardBright, 6f, Offset(42f, -101f))
        }
    }

    // Floating alert diamond above guard head when suspicious (?) or spotted (!)
    if (spotted || suspicious) {
        val badgeColor = if (spotted) Color(0xFFFF1E56) else MustardBright
        val by = g.floorY - 208f + sin(time * 12f) * 3f
        drawCircle(badgeColor, 15f, Offset(g.x, by))
        drawCircle(InkEspresso, 15f, Offset(g.x, by), style = clubThinStroke)
        if (spotted) {
            drawLine(Color.White, Offset(g.x, by - 7f), Offset(g.x, by + 2f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawCircle(Color.White, 2.5f, Offset(g.x, by + 7f))
        } else {
            drawCircle(InkEspresso, 4f, Offset(g.x, by - 2f), style = Stroke(2.2f))
            drawCircle(InkEspresso, 2f, Offset(g.x, by + 6f))
        }
    }
}

/**
 * Draws the spinning sparkling glass bottle thrown by alerted guards (`FALLING_BOTTLE`)
 * and pressurized tunnel steam (`STEAM_JET`).
 */
fun DrawScope.drawFallingBottleHazard(w: Float, h: Float) {
    drawRoundRect(Color(0xFF10B981), Offset(-w * 0.36f, -h * 0.25f), Size(w * 0.72f, h * 0.72f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF059669), Offset(-w * 0.16f, -h * 0.56f), Size(w * 0.32f, h * 0.34f), CornerRadius(4f, 4f))
    drawRoundRect(ParchmentCream, Offset(-w * 0.34f, 0f), Size(w * 0.68f, h * 0.22f))
    drawLine(Color.White.copy(alpha = 0.78f), Offset(-w * 0.18f, -h * 0.16f), Offset(-w * 0.18f, h * 0.36f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawRoundRect(InkEspresso, Offset(-w * 0.36f, -h * 0.25f), Size(w * 0.72f, h * 0.72f), CornerRadius(8f, 8f), style = clubStroke)
}

fun DrawScope.drawSteamJetHazard(w: Float, h: Float) {
    drawRoundRect(Color(0xBBBAE6FD), Offset(-w * 0.45f, -h * 0.5f), Size(w * 0.9f, h), CornerRadius(22f, 22f))
    drawCircle(Color.White.copy(alpha = 0.85f), w * 0.38f, Offset(0f, -h * 0.38f))
    drawCircle(Color.White.copy(alpha = 0.72f), w * 0.32f, Offset(-8f, -h * 0.1f))
}
