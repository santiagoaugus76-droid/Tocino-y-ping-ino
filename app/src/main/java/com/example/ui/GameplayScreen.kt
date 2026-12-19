package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Cinematics
import com.example.game.CostumeKind
import com.example.game.ErrandStage
import com.example.game.GameEngine
import com.example.game.GamePhase
import com.example.game.GameSnapshot
import com.example.game.GraphicsQuality
import com.example.game.HeroKind
import com.example.game.InputState
import com.example.game.LevelId
import com.example.game.RemotePlayerState
import com.example.game.SnackKind
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.game.drawAbuelitaMaliceBoss
import com.example.game.drawBikerGangBoss
import com.example.game.drawBossDefeatExplosion
import com.example.game.drawCharroNegroBoss
import com.example.game.drawChatalixisDog
import com.example.game.drawClubForegroundOverlay
import com.example.game.drawClubInfiltrationWorld
import com.example.game.drawGiantAntsBoss
import com.example.game.drawHazards
import com.example.game.drawHeldErrandItem
import com.example.game.drawHero
import com.example.game.drawHomeArrivalDoor
import com.example.game.drawLaLloronaBoss
import com.example.game.drawMamaTopeBoss
import com.example.game.drawModernAtmosphereFx
import com.example.game.drawParticles
import com.example.game.drawPirotecniaKidsBoss
import com.example.game.drawPlayerBullets
import com.example.game.drawSafeGate
import com.example.game.drawStoreCinematicScene
import com.example.game.drawTaqueroBoss
import com.example.game.drawVintageFilmOverlay
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.ParryPink
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun GameplayScreen(
    engine: GameEngine,
    snapshot: GameSnapshot,
    selectedHero: HeroKind,
    tocinoCostume: CostumeKind,
    pinguinoCostume: CostumeKind,
    playerName: String,
    player2Name: String,
    localMultiplayer: Boolean,
    lanRemotePlayer: RemotePlayerState?,
    snackInventory: Map<SnackKind, Int>,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    largeControls: Boolean,
    graphicsQuality: GraphicsQuality,
    onFrameStep: (Float) -> Unit,
    onInputChange: (InputState) -> Unit,
    onSwapDuo: () -> Unit,
    onUseSnack: (SnackKind) -> Unit,
    onSkipCinematic: () -> Unit,
    onSelectHero: (HeroKind) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onSetLargeControls: (Boolean) -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit,
    onExitToWorld: () -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { nowNs ->
                if (lastNs != 0L) {
                    val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                    onFrameStep(dt)
                }
                lastNs = nowNs
            }
        }
    }

    BackHandler {
        when {
            showSettings -> showSettings = false
            snapshot.phase == GamePhase.ACTIVE -> onPause()
            snapshot.phase == GamePhase.PAUSED -> onResume()
            else -> onExitToWorld()
        }
    }

    var moveX by remember { mutableStateOf(0f) }
    var duck by remember { mutableStateOf(false) }
    var jumpHeld by remember { mutableStateOf(false) }
    var shootHeld by remember { mutableStateOf(false) }
    var shieldHeld by remember { mutableStateOf(false) }
    var dashHeld by remember { mutableStateOf(false) }
    var exHeld by remember { mutableStateOf(false) }

    fun pushInput() {
        onInputChange(
            InputState(
                moveX = moveX,
                duck = duck,
                jumpHeld = jumpHeld,
                jumpPressed = jumpHeld,
                shootHeld = shootHeld,
                shieldHeld = shieldHeld,
                dashPressed = dashHeld,
                exPressed = exHeld
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Richly detailed modern stage illustration (CLUB_MAMITAS uses its own full cutaway diorama!)
        when {
            snapshot.level.isInfiltration -> Unit
            snapshot.level.isChase -> SeamlessScrollingStreet(
                scrollOffset = engine.scrollOffset,
                drawableRes = snapshot.level.bgRes,
                modifier = Modifier.fillMaxSize()
            )
            else -> Image(
                painter = painterResource(snapshot.level.bgRes),
                contentDescription = snapshot.level.placeName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Crisp modern 60 FPS gameplay Canvas layered over the detailed stage backdrop
        val shake = engine.screenShake
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tick = snapshot.frameTick
            val scaleX = size.width / WORLD_W
            val scaleY = size.height / WORLD_H
            val shakeX = if (shake > 0.2f) (Random.nextFloat() - 0.5f) * shake * 2f else 0f
            val shakeY = if (shake > 0.2f) (Random.nextFloat() - 0.5f) * shake * 2f else 0f

            withTransform({
                scale(scaleX, scaleY, Offset.Zero)
                translate(shakeX, shakeY)
            }) {
                // Live lighting, bokeh halos, sunbeams, bubbles & speed streaks scaled by GraphicsQuality
                if (!snapshot.level.isInfiltration) {
                    drawModernAtmosphereFx(
                        level = snapshot.level,
                        time = engine.player.animTime,
                        quality = graphicsQuality
                    )
                }

                // Boss / Chata boxer dog / Pirotecnia kids / Los de las Motos / Malice / Club / Night Bosses
                val bossDefeated = snapshot.phase == GamePhase.BOSS_DEFEAT_CINEMATIC || snapshot.phase == GamePhase.VICTORY
                when (snapshot.level) {
                    LevelId.TAQUEROS -> drawTaqueroBoss(engine.boss, defeated = bossDefeated)
                    LevelId.MAMA_TOPE -> drawMamaTopeBoss(engine.boss, defeated = bossDefeated)
                    LevelId.CHATALIXIS -> {
                        drawSafeGate(engine.chaseProgress)
                        drawChatalixisDog(engine.boss, defeated = bossDefeated)
                    }
                    LevelId.PIROTECNIA -> drawPirotecniaKidsBoss(engine.boss, defeated = bossDefeated)
                    LevelId.HORMIGAS -> drawGiantAntsBoss(engine.boss, defeated = bossDefeated)
                    LevelId.ABUELITA_MALICE -> {
                        drawSafeGate(engine.chaseProgress)
                        drawAbuelitaMaliceBoss(engine.boss, defeated = bossDefeated)
                    }
                    LevelId.CLUB_MAMITAS -> drawClubInfiltrationWorld(
                        club = engine.club,
                        cameraX = engine.clubCameraX,
                        animTime = engine.player.animTime,
                        elapsedSec = engine.elapsedSec
                    )
                    LevelId.LA_LLORONA -> drawLaLloronaBoss(engine.boss, defeated = bossDefeated)
                    LevelId.CHARRO_NEGRO -> drawCharroNegroBoss(engine.boss, defeated = bossDefeated)
                    LevelId.DUELO_SEPTIEMBRE -> {
                        val rivalKind = if (engine.player.leader == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
                        val rivalCostume = if (rivalKind == HeroKind.TOCINO) tocinoCostume else pinguinoCostume
                        drawOval(
                            color = Color(0x55000000),
                            topLeft = Offset(engine.boss.x - 48f, 592f),
                            size = Size(96f, 22f)
                        )
                        drawHero(
                            kind = rivalKind,
                            x = engine.boss.x,
                            y = engine.boss.y,
                            facing = -1f,
                            animTime = engine.boss.animTime * 1.45f,
                            ducking = false,
                            onGround = engine.boss.y >= 596f,
                            scale = 1.32f,
                            invulnAlpha = if (engine.boss.hitFlash > 0.3f) 0.58f else 1f,
                            shooting = engine.boss.telegraphTimer > 0f,
                            quality = graphicsQuality,
                            costume = rivalCostume,
                            celebrate = bossDefeated
                        )
                    }
                    LevelId.TIENDITA -> {
                        if (engine.boss.errandStage == ErrandStage.RETURN) {
                            drawHomeArrivalDoor(engine.chaseProgress)
                        }
                        if (snapshot.phase != GamePhase.STORE_CINEMATIC) {
                            drawBikerGangBoss(engine.boss, defeated = bossDefeated)
                        }
                    }
                }

                // Minimalist elaborated partner & active lead hero with grounded shadows + chosen costumes!
                val p = engine.player
                val partnerKind = if (p.leader == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
                val partnerCostume = if (partnerKind == HeroKind.TOCINO) tocinoCostume else pinguinoCostume
                val leadCostume = if (p.leader == HeroKind.TOCINO) tocinoCostume else pinguinoCostume

                // Soft grounded shadow beneath live LAN peer (if connected in same battle!)
                if (lanRemotePlayer != null) {
                    drawOval(
                        color = Color(0x44000000),
                        topLeft = Offset(lanRemotePlayer.x - 30f, 594f),
                        size = Size(60f, 16f)
                    )
                    drawHero(
                        kind = lanRemotePlayer.hero,
                        x = lanRemotePlayer.x,
                        y = lanRemotePlayer.y,
                        facing = lanRemotePlayer.facing,
                        animTime = lanRemotePlayer.animTime,
                        ducking = lanRemotePlayer.ducking,
                        onGround = lanRemotePlayer.onGround,
                        scale = 0.96f,
                        invulnAlpha = 0.95f,
                        shooting = lanRemotePlayer.shooting,
                        quality = graphicsQuality,
                        costume = lanRemotePlayer.costume,
                        shieldActive = lanRemotePlayer.shieldActive,
                        celebrate = bossDefeated || snapshot.phase == GamePhase.STORE_CINEMATIC
                    )
                }

                // Contact shadows for autonomous AI partner & active hero (skip duplicate partner during 1v1 duel!)
                if (snapshot.level != LevelId.DUELO_SEPTIEMBRE) {
                    val shadowPartnerY = if (snapshot.level.isInfiltration) p.partnerY - 7f else 595f
                    val partnerAlive = p.partnerHp > 0 || snapshot.level.isInfiltration
                    val partnerAlpha = when {
                        !partnerAlive -> 0.28f
                        p.partnerInvulnTimer > 0f && ((tick / 3L) % 2L == 0L) -> 0.35f
                        else -> 0.96f
                    }
                    drawOval(
                        color = Color(if (partnerAlive) 0x44000000 else 0x22000000),
                        topLeft = Offset(p.partnerX - 24f, shadowPartnerY),
                        size = Size(48f, 13f)
                    )
                    drawHero(
                        kind = partnerKind,
                        x = p.partnerX,
                        y = p.partnerY,
                        facing = if (snapshot.level.isInfiltration) p.facing else p.partnerFacing,
                        animTime = if (partnerAlive) p.animTime + 0.4f else 0.1f,
                        ducking = !snapshot.level.isInfiltration && p.partnerDucking,
                        onGround = if (snapshot.level.isInfiltration) p.onGround else p.partnerOnGround,
                        scale = 0.86f,
                        invulnAlpha = partnerAlpha,
                        shooting = partnerAlive && !snapshot.level.isInfiltration && !p.partnerShieldActive && p.partnerFireTimer < 0.15f,
                        quality = graphicsQuality,
                        costume = partnerCostume,
                        shieldActive = partnerAlive && !snapshot.level.isInfiltration && p.partnerShieldActive,
                        shieldEnergy = 85f,
                        celebrate = bossDefeated || snapshot.phase == GamePhase.STORE_CINEMATIC
                    )
                }

                val floorRef = if (snapshot.level.isInfiltration) p.y else 602f
                val jumpHeight = (floorRef - p.y).coerceAtLeast(0f)
                val leadShadowScale = (1f - (jumpHeight / 260f) * 0.55f).coerceIn(0.42f, 1f)
                drawOval(
                    color = Color(0x52000000),
                    topLeft = Offset(p.x - 34f * leadShadowScale, floorRef - 8f),
                    size = Size(68f * leadShadowScale, 16f * leadShadowScale)
                )
                // Smooth motion afterimage trail when dashing or airborne fast!
                if (p.dashTimer > 0f || abs(p.vx) > 360f) {
                    drawHero(
                        kind = p.leader,
                        x = p.trailX2,
                        y = p.trailY2,
                        facing = p.facing,
                        animTime = p.animTime - 0.1f,
                        ducking = p.ducking,
                        onGround = p.onGround,
                        scale = 0.96f,
                        invulnAlpha = 0.22f,
                        quality = GraphicsQuality.LOW,
                        costume = leadCostume
                    )
                    drawHero(
                        kind = p.leader,
                        x = p.trailX1,
                        y = p.trailY1,
                        facing = p.facing,
                        animTime = p.animTime - 0.05f,
                        ducking = p.ducking,
                        onGround = p.onGround,
                        scale = 0.98f,
                        invulnAlpha = 0.36f,
                        quality = GraphicsQuality.LOW,
                        costume = leadCostume
                    )
                }

                val blinkAlpha = if (p.invulnTimer > 0f && ((tick / 3L) % 2L == 0L)) 0.35f else 1f
                drawHero(
                    kind = p.leader,
                    x = p.x,
                    y = p.y,
                    facing = p.facing,
                    animTime = p.animTime,
                    ducking = p.ducking,
                    onGround = p.onGround,
                    scale = 1.0f,
                    invulnAlpha = blinkAlpha,
                    shooting = shootHeld && !p.shieldActive,
                    quality = graphicsQuality,
                    costume = leadCostume,
                    shieldActive = p.shieldActive,
                    shieldEnergy = p.shieldEnergy,
                    shieldFlash = p.shieldFlashTimer,
                    landSquash = p.landSquashTimer / 0.18f,
                    celebrate = bossDefeated || snapshot.phase == GamePhase.STORE_CINEMATIC,
                    jumpStretch = p.jumpStretchTimer / 0.22f
                )

                // Floating errand item during Level 5: glowing bill ($50) or frosty red Coca-Cola!
                if (snapshot.level == LevelId.TIENDITA && snapshot.phase != GamePhase.STORE_CINEMATIC) {
                    drawHeldErrandItem(
                        x = p.x,
                        y = p.y,
                        hasCocaCola = engine.boss.hasCocaCola,
                        money = engine.boss.money,
                        animTime = p.animTime
                    )
                }

                drawPlayerBullets(engine.bullets)
                drawHazards(engine.hazards, p.animTime)
                drawParticles(engine.particles)
                if (snapshot.level.isInfiltration) {
                    drawClubForegroundOverlay(
                        cameraX = engine.clubCameraX,
                        animTime = p.animTime,
                        stealthAlert = engine.club.stealthAlert,
                        insideTunnel = engine.club.insideTunnel
                    )
                }
                if (snapshot.phase == GamePhase.STORE_CINEMATIC) {
                    drawStoreCinematicScene(snapshot.storeCinematicProgress, p.animTime)
                }
                if (snapshot.phase == GamePhase.BOSS_DEFEAT_CINEMATIC) {
                    drawBossDefeatExplosion(engine.boss, snapshot.level, p.animTime)
                }
                if (!snapshot.level.isInfiltration) {
                    drawVintageFilmOverlay(tick, graphicsQuality)
                }
            }
        }

        // Floating crisp callouts + HERO NAMES directly above Tocino & Pingüino!
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wDp = maxWidth
            val hDp = maxHeight
            val p = engine.player
            val partnerKind = if (p.leader == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
            val leadNameTag = if (localMultiplayer && p.leader != selectedHero) player2Name else if (localMultiplayer) playerName else p.leader.label
            val partnerNameTag = if (localMultiplayer && partnerKind != selectedHero) player2Name else if (localMultiplayer) playerName else partnerKind.label

            // Partner name badge (or rival hero name in 15 de Septiembre 1v1 duel!)
            if (snapshot.level == LevelId.DUELO_SEPTIEMBRE) {
                val rivalX = wDp * (engine.boss.x / WORLD_W).coerceIn(0.05f, 0.95f)
                val rivalY = hDp * ((engine.boss.y - 148f) / WORLD_H).coerceIn(0.06f, 0.88f)
                HeroNameBadge(
                    label = partnerKind.label,
                    accent = if (partnerKind == HeroKind.TOCINO) MustardBright else RetroTeal,
                    downed = false,
                    modifier = Modifier.graphicsLayer {
                        translationX = (rivalX - 36.dp).toPx()
                        translationY = rivalY.toPx()
                    }
                )
            } else {
                val pxDp = wDp * (p.partnerX / WORLD_W).coerceIn(0.04f, 0.96f)
                val pyDp = hDp * ((p.partnerY - if (p.partnerDucking) 76f else 112f) / WORLD_H).coerceIn(0.06f, 0.88f)
                val partnerDown = !snapshot.level.isInfiltration && p.partnerHp <= 0
                HeroNameBadge(
                    label = if (partnerDown) "$partnerNameTag · KO" else partnerNameTag,
                    accent = if (partnerKind == HeroKind.TOCINO) MustardBright else RetroTeal,
                    downed = partnerDown,
                    modifier = Modifier.graphicsLayer {
                        translationX = (pxDp - 36.dp).toPx()
                        translationY = pyDp.toPx()
                    }
                )
            }

            // Active lead hero name badge
            val lxDp = wDp * (p.x / WORLD_W).coerceIn(0.04f, 0.96f)
            val lyDp = hDp * ((p.y - if (p.ducking) 82f else 122f) / WORLD_H).coerceIn(0.06f, 0.88f)
            HeroNameBadge(
                label = leadNameTag,
                accent = if (p.leader == HeroKind.TOCINO) MustardBright else RetroTeal,
                downed = false,
                modifier = Modifier.graphicsLayer {
                    translationX = (lxDp - 36.dp).toPx()
                    translationY = lyDp.toPx()
                }
            )

            for (ft in engine.floatingTexts) {
                val alpha = (1f - (ft.age / ft.maxAge)).coerceIn(0f, 1f)
                val xDp = wDp * (ft.x / WORLD_W).coerceIn(0.05f, 0.95f)
                val yDp = hDp * (ft.y / WORLD_H).coerceIn(0.05f, 0.90f)
                Text(
                    text = ft.text,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                    color = Color(ft.colorArgb).copy(alpha = alpha),
                    modifier = Modifier.graphicsLayer {
                        translationX = (xDp - 50.dp).toPx()
                        translationY = (yDp - 16.dp).toPx()
                    }
                )
            }
            if (snapshot.activeBuffLabel.isNotEmpty() && snapshot.phase == GamePhase.ACTIVE) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xDD1E1B4B),
                    border = BorderStroke(1.5.dp, MustardBright),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                ) {
                    Text(
                        text = snapshot.activeBuffLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MustardBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            if (engine.boss.telegraphTimer > 0f && engine.boss.telegraphLabel.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VintageCrimson,
                    border = BorderStroke(2.5.dp, InkEspresso),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (snapshot.activeBuffLabel.isNotEmpty()) 88.dp else 64.dp)
                ) {
                    Text(
                        text = engine.boss.telegraphLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MustardBright,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (snapshot.phase == GamePhase.ACTIVE) {
            val activePlayerName = if (localMultiplayer && snapshot.leader != selectedHero) player2Name else if (localMultiplayer) playerName else snapshot.leader.label
            val companionKind = if (snapshot.leader == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
            val companionName = if (localMultiplayer && companionKind != selectedHero) player2Name else if (localMultiplayer) playerName else companionKind.label
            val currentRoom = if (snapshot.level.isInfiltration) {
                engine.club.rooms.firstOrNull { engine.club.worldX in it.startX..it.endX }?.title ?: "CLUB VIP"
            } else null
            TopGameHud(
                snapshot = snapshot,
                activePlayerName = activePlayerName,
                companionName = companionName,
                roomLabel = currentRoom,
                musicEnabled = musicEnabled,
                onToggleMusic = onToggleMusic,
                onSwapDuo = onSwapDuo,
                onPause = onPause
            )
            // Quick-use bar for bought Mexican snacks during active battle!
            val ownedSnacks = SnackKind.entries.filter { (snackInventory[it] ?: 0) > 0 }
            if (ownedSnacks.isNotEmpty()) {
                SnackQuickBar(
                    snacks = ownedSnacks,
                    inventory = snackInventory,
                    onUseSnack = onUseSnack,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = 14.dp)
                )
            }
            TouchControlsLayer(
                superReady = snapshot.superMeter >= 100f,
                shieldEnergy = snapshot.shieldEnergy,
                shieldBroken = snapshot.shieldBroken,
                largeControls = largeControls,
                activeMoveX = moveX,
                activeDuck = duck,
                onMoveChange = { mx, d ->
                    moveX = mx
                    duck = d
                    pushInput()
                },
                onJumpChange = {
                    jumpHeld = it
                    pushInput()
                },
                onShootChange = {
                    shootHeld = it
                    pushInput()
                },
                onShieldChange = {
                    shieldHeld = it
                    pushInput()
                },
                onDashChange = {
                    dashHeld = it
                    pushInput()
                },
                onExChange = {
                    exHeld = it
                    pushInput()
                }
            )
        }

        // Animated opening story cutscene for every level!
        if (snapshot.phase == GamePhase.INTRO) {
            CinematicOverlay(
                title = "${snapshot.level.placeName} · ${snapshot.level.title}",
                beats = Cinematics.introBeats(snapshot.level),
                progress = snapshot.introProgress,
                showSkip = true,
                onSkip = onSkipCinematic
            )
        }

        // Mid-level Coca-Cola purchase cutscene in La Tiendita!
        if (snapshot.phase == GamePhase.STORE_CINEMATIC) {
            CinematicOverlay(
                title = "¡LA TIENDITA! · COMPRA DE COCA-COLA",
                beats = Cinematics.storeBeats(),
                progress = snapshot.storeCinematicProgress,
                showSkip = true,
                onSkip = onSkipCinematic
            )
        }

        // Dramatic Victory / Boss Defeat letterbox finale!
        AnimatedVisibility(
            visible = snapshot.phase == GamePhase.BOSS_DEFEAT_CINEMATIC,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut()
        ) {
            VictoryCinematicOverlay(
                bannerText = when {
                    snapshot.level == LevelId.TIENDITA -> stringResource(R.string.victory_cola)
                    snapshot.level == LevelId.CLUB_MAMITAS -> "¡INFILTRACIÓN COMPLETADA!"
                    snapshot.level == LevelId.ABUELITA_MALICE -> "¡ESCAPARON DE LA ESCOBA!"
                    snapshot.level == LevelId.DUELO_SEPTIEMBRE -> "¡HICIERON LAS PACES!"
                    snapshot.level.isChase -> stringResource(R.string.victory_escaped)
                    else -> "¡JEFE DERROTADO!"
                },
                caption = Cinematics.victoryCaption(snapshot.level)
            )
        }

        if (snapshot.phase == GamePhase.PAUSED && !showSettings) {
            PauseOverlay(
                onResume = onResume,
                onSettings = { showSettings = true },
                onRetry = onRetry,
                onWorld = onExitToWorld
            )
        }

        if (showSettings) {
            SettingsDialog(
                selectedHero = selectedHero,
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                largeControls = largeControls,
                graphicsQuality = graphicsQuality,
                onSelectHero = onSelectHero,
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                onSetLargeControls = onSetLargeControls,
                onSelectGraphics = onSelectGraphics,
                onDismiss = { showSettings = false }
            )
        }

        if (snapshot.phase == GamePhase.VICTORY || snapshot.phase == GamePhase.DEFEAT) {
            ResultOverlay(
                snapshot = snapshot,
                onRetry = onRetry,
                onNext = onNextLevel,
                onWorld = onExitToWorld
            )
        }
    }
}

@Composable
private fun HeroNameBadge(
    label: String,
    accent: Color,
    downed: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (downed) Color(0xCC7F1D1D) else Color(0xCC162038),
        border = BorderStroke(1.5.dp, if (downed) Color(0xFFFCA5A5) else accent),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.White,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun SnackQuickBar(
    snacks: List<SnackKind>,
    inventory: Map<SnackKind, Int>,
    onUseSnack: (SnackKind) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(Color(0xAA162038), RoundedCornerShape(16.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        items(snacks) { snack ->
            val count = inventory[snack] ?: 0
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(snack.accentArgb),
                border = BorderStroke(2.dp, InkEspresso),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("use_snack_${snack.name.lowercase()}")
                    .clickable { onUseSnack(snack) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = snack.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = Color.White
                    )
                    Text(
                        text = "x$count",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MustardBright
                    )
                }
            }
        }
    }
}

@Composable
private fun TopGameHud(
    snapshot: GameSnapshot,
    activePlayerName: String,
    companionName: String,
    roomLabel: String?,
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onSwapDuo: () -> Unit,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ParchmentCream.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, InkEspresso)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = activePlayerName.take(3).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = InkEspresso
                        )
                        repeat(snapshot.maxHp) { i ->
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (i < snapshot.hp) VintageCrimson else Color(0x381F2A44),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(9.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(InkEspresso)
                                .padding(1.5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((snapshot.superMeter / 100f).coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (snapshot.superMeter >= 100f) ParryPink else MustardBright)
                            )
                        }
                    }
                    if (!snapshot.level.isInfiltration && snapshot.level != LevelId.DUELO_SEPTIEMBRE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = companionName.take(3).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (snapshot.partnerAlive) RetroTeal else Color(0xFF991B1B)
                            )
                            repeat(snapshot.partnerMaxHp) { i ->
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = if (i < snapshot.partnerHp) Color(0xFF0D9488) else Color(0x381F2A44),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            if (!snapshot.partnerAlive) {
                                Text(
                                    text = "KO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = VintageCrimson
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (snapshot.leader == HeroKind.TOCINO) VintageCrimson else RetroTeal,
                border = BorderStroke(2.5.dp, InkEspresso),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("swap_duo_button")
                    .clickable(onClick = onSwapDuo)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = stringResource(R.string.btn_swap_duo),
                        tint = ParchmentCream,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = activePlayerName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentCream,
                        maxLines = 1
                    )
                }
            }
        }

        // Boss HP / Chata escape progress bar with F1–F3 phase notches
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ParchmentCream.copy(alpha = 0.94f),
            border = BorderStroke(2.5.dp, InkEspresso),
            modifier = Modifier.width(260.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerText = when {
                        snapshot.level == LevelId.CLUB_MAMITAS -> buildString {
                            if (roomLabel != null) append("$roomLabel · ")
                            append(if (snapshot.clubHasVipPass) "✓VIP " else "○VIP ")
                            append(if (snapshot.clubHasLever) "✓PAL" else "○PAL")
                        }
                        snapshot.level == LevelId.ABUELITA_MALICE -> "ESCAPE · ABUELITA MALICE"
                        snapshot.level == LevelId.DUELO_SEPTIEMBRE -> "15 SEP · FREE FIRE 1v1"
                        snapshot.level == LevelId.TIENDITA && snapshot.hasCocaCola -> "REGRESO · 🥤 COCA-COLA"
                        snapshot.level == LevelId.TIENDITA -> "IDA · \$${snapshot.money} A TIENDITA"
                        snapshot.level.isChase -> "ESCAPE · CHATA"
                        else -> snapshot.level.bossName.uppercase()
                    }
                    Text(
                        text = headerText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (snapshot.level == LevelId.CLUB_MAMITAS && snapshot.clubHidden) Color(0xFF15803D) else InkEspresso,
                        maxLines = 1
                    )
                    Text(
                        text = when {
                            snapshot.level == LevelId.CLUB_MAMITAS -> if (snapshot.clubHasVipPass && snapshot.clubHasLever) "PUERTA" else "INFILTRAR"
                            snapshot.level == LevelId.TIENDITA -> if (snapshot.hasCocaCola) "CASA" else "TIENDA"
                            snapshot.level == LevelId.ABUELITA_MALICE -> "META"
                            else -> "F${snapshot.phaseNumber}/3"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = when {
                            snapshot.level == LevelId.CLUB_MAMITAS && snapshot.clubHasVipPass && snapshot.clubHasLever -> Color(0xFF15803D)
                            snapshot.level == LevelId.TIENDITA && snapshot.hasCocaCola -> VintageCrimson
                            snapshot.phaseNumber == 3 -> VintageCrimson
                            snapshot.phaseNumber == 2 -> RetroTeal
                            else -> InkEspresso
                        }
                    )
                }
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(InkEspresso)
                        .padding(2.dp)
                ) {
                    val ratio = if (snapshot.level.isChase || snapshot.level.isInfiltration) snapshot.chaseProgress else snapshot.bossHpRatio
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    snapshot.level == LevelId.CLUB_MAMITAS -> if (snapshot.clubHasVipPass && snapshot.clubHasLever) Color(0xFF4ADE80) else Color(0xFF22D3EE)
                                    snapshot.level == LevelId.ABUELITA_MALICE -> Color(0xFFEC4899)
                                    snapshot.level == LevelId.TIENDITA && snapshot.hasCocaCola -> VintageCrimson
                                    snapshot.level == LevelId.TIENDITA -> MustardBright
                                    snapshot.level.isChase -> SageMint
                                    snapshot.phaseNumber == 3 -> ParryPink
                                    snapshot.phaseNumber == 2 -> MustardBright
                                    else -> VintageCrimson
                                }
                            )
                    )
                    if (snapshot.level == LevelId.TIENDITA) {
                        // Midpoint store marker inside the round-trip progress bar
                        Box(Modifier.fillMaxHeight().padding(start = 118.dp).width(3.dp).background(Color.White))
                    } else if (!snapshot.level.isChase && !snapshot.level.isInfiltration) {
                        Box(Modifier.fillMaxHeight().padding(start = 82.dp).width(2.dp).background(Color.White.copy(alpha = 0.7f)))
                        Box(Modifier.fillMaxHeight().padding(start = 160.dp).width(2.dp).background(Color.White.copy(alpha = 0.7f)))
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (musicEnabled) RetroTeal else ParchmentCream.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, InkEspresso)
            ) {
                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier.testTag("music_toggle_button")
                ) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = stringResource(if (musicEnabled) R.string.cd_music_off else R.string.cd_music_on),
                        tint = if (musicEnabled) MustardBright else InkEspresso
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = ParchmentCream.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, InkEspresso)
            ) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier.testTag("pause_button")
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.btn_pause), tint = InkEspresso)
                }
            }
        }
    }
}

@Composable
private fun TouchControlsLayer(
    superReady: Boolean,
    shieldEnergy: Float,
    shieldBroken: Boolean,
    largeControls: Boolean,
    activeMoveX: Float,
    activeDuck: Boolean,
    onMoveChange: (Float, Boolean) -> Unit,
    onJumpChange: (Boolean) -> Unit,
    onShootChange: (Boolean) -> Unit,
    onShieldChange: (Boolean) -> Unit,
    onDashChange: (Boolean) -> Unit,
    onExChange: (Boolean) -> Unit
) {
    val scale = if (largeControls) 1.0f else 0.86f
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Upgraded ergonomic D-Pad: discrete non-overlapping tactile buttons (zero accidental duck!)
        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            horizontalArrangement = Arrangement.spacedBy((8 * scale).dp),
            verticalAlignment = Alignment.Bottom
        ) {
            DiscretePadButton(
                symbol = stringResource(R.string.ctrl_left),
                active = activeMoveX < -0.5f,
                widthDp = (70 * scale).toInt(),
                heightDp = (74 * scale).toInt(),
                testTag = "btn_left",
                onPressedChange = { down ->
                    if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveChange(if (down) -1f else if (activeMoveX < 0f) 0f else activeMoveX, activeDuck)
                }
            )
            DiscretePadButton(
                symbol = stringResource(R.string.ctrl_down),
                active = activeDuck,
                widthDp = (58 * scale).toInt(),
                heightDp = (60 * scale).toInt(),
                testTag = "btn_duck",
                onPressedChange = { down ->
                    if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveChange(activeMoveX, down)
                }
            )
            DiscretePadButton(
                symbol = stringResource(R.string.ctrl_right),
                active = activeMoveX > 0.5f,
                widthDp = (70 * scale).toInt(),
                heightDp = (74 * scale).toInt(),
                testTag = "btn_right",
                onPressedChange = { down ->
                    if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveChange(if (down) 1f else if (activeMoveX > 0f) 0f else activeMoveX, activeDuck)
                }
            )
        }

        // Right ergonomic action arc: utility row (EX + ESC w/ live bar) & main row (DASH, TIRO, SALTO)
        Column(
            modifier = Modifier.align(Alignment.BottomEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy((10 * scale).dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((10 * scale).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (superReady) {
                    TouchActionCircle(
                        label = stringResource(R.string.ctrl_ex),
                        color = ParryPink,
                        sizeDp = (60 * scale).toInt(),
                        testTag = "btn_ex",
                        onPressedChange = { down ->
                            if (down) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onExChange(down)
                        }
                    )
                }
                ShieldActionButton(
                    energy = shieldEnergy,
                    broken = shieldBroken,
                    sizeDp = (64 * scale).toInt(),
                    onPressedChange = { down ->
                        if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onShieldChange(down)
                    }
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy((12 * scale).dp)
            ) {
                TouchActionCircle(
                    label = stringResource(R.string.ctrl_dash),
                    color = SageMint,
                    sizeDp = (66 * scale).toInt(),
                    testTag = "btn_dash",
                    onPressedChange = { down ->
                        if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDashChange(down)
                    }
                )
                TouchActionCircle(
                    label = stringResource(R.string.ctrl_shoot),
                    color = MustardBright,
                    sizeDp = (78 * scale).toInt(),
                    testTag = "btn_shoot",
                    onPressedChange = { down ->
                        if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onShootChange(down)
                    }
                )
                TouchActionCircle(
                    label = stringResource(R.string.ctrl_jump),
                    color = VintageCrimson,
                    textColor = ParchmentCream,
                    sizeDp = (84 * scale).toInt(),
                    testTag = "btn_jump",
                    onPressedChange = { down ->
                        if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onJumpChange(down)
                    }
                )
            }
        }
    }
}

@Composable
private fun DiscretePadButton(
    symbol: String,
    active: Boolean,
    widthDp: Int,
    heightDp: Int,
    testTag: String,
    onPressedChange: (Boolean) -> Unit
) {
    val currentOnChange by rememberUpdatedState(onPressedChange)
    var pressed by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (pressed) currentOnChange(false)
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (active || pressed) MustardBright else ParchmentCream.copy(alpha = 0.86f),
        border = BorderStroke(if (active || pressed) 3.5.dp else 2.8.dp, InkEspresso),
        shadowElevation = if (active || pressed) 1.dp else 6.dp,
        modifier = Modifier
            .width(widthDp.dp)
            .height(heightDp.dp)
            .graphicsLayer {
                scaleX = if (active || pressed) 0.93f else 1f
                scaleY = if (active || pressed) 0.93f else 1f
            }
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val isDown = event.changes.any { it.pressed }
                        if (isDown != pressed) {
                            pressed = isDown
                            currentOnChange(isDown)
                        }
                        if (!isDown) break
                    }
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = if (symbol == "▼") 22.sp else 26.sp),
                color = if (active || pressed) VintageCrimson else InkEspresso
            )
        }
    }
}

@Composable
private fun ShieldActionButton(
    energy: Float,
    broken: Boolean,
    sizeDp: Int,
    onPressedChange: (Boolean) -> Unit
) {
    val currentOnChange by rememberUpdatedState(onPressedChange)
    var pressed by remember { mutableStateOf(false) }
    val fill = (energy / 100f).coerceIn(0f, 1f)

    DisposableEffect(Unit) {
        onDispose {
            if (pressed) currentOnChange(false)
        }
    }

    Surface(
        shape = CircleShape,
        color = (if (broken) Color(0xFF94A3B8) else RetroTeal).copy(alpha = if (pressed) 1f else 0.92f),
        border = BorderStroke(3.dp, if (pressed) MustardBright else InkEspresso),
        shadowElevation = if (pressed) 1.dp else 6.dp,
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = if (pressed) 0.92f else 1f
                scaleY = if (pressed) 0.92f else 1f
            }
            .testTag("btn_shield")
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val isDown = event.changes.any { it.pressed }
                        if (isDown != pressed) {
                            pressed = isDown
                            currentOnChange(isDown)
                        }
                        if (!isDown) break
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (broken) "..." else stringResource(R.string.ctrl_shield),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = ParchmentCream
            )
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width((sizeDp * 0.56f).dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(InkEspresso.copy(alpha = 0.7f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fill)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (broken) Color(0xFFFF4D6D) else MustardBright)
                )
            }
        }
    }
}

@Composable
private fun TouchActionCircle(
    label: String,
    color: Color,
    sizeDp: Int,
    testTag: String,
    textColor: Color = InkEspresso,
    onPressedChange: (Boolean) -> Unit
) {
    val currentOnChange by rememberUpdatedState(onPressedChange)
    var pressed by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (pressed) currentOnChange(false)
        }
    }

    Surface(
        shape = CircleShape,
        color = color.copy(alpha = if (pressed) 1f else 0.92f),
        border = BorderStroke(3.dp, if (pressed) Color.White else InkEspresso),
        shadowElevation = if (pressed) 1.dp else 7.dp,
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = if (pressed) 0.92f else 1f
                scaleY = if (pressed) 0.92f else 1f
            }
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val isDown = event.changes.any { it.pressed }
                        if (isDown != pressed) {
                            pressed = isDown
                            currentOnChange(isDown)
                        }
                        if (!isDown) break
                    }
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                color = textColor
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onSettings: () -> Unit,
    onRetry: () -> Unit,
    onWorld: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x991F2A44)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ParchmentCream,
            border = BorderStroke(3.5.dp, InkEspresso),
            shadowElevation = 12.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = VintageCrimson
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionPill(stringResource(R.string.btn_resume), MustardBright, "resume_button", onResume)
                    ActionPill(stringResource(R.string.btn_settings), ParchmentWarm, "pause_settings_button", onSettings)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionPill(stringResource(R.string.btn_retry), SageMint, "pause_retry_button", onRetry)
                    ActionPill(stringResource(R.string.btn_map), ParchmentWarm, "pause_map_button", onWorld)
                }
            }
        }
    }
}

@Composable
private fun ResultOverlay(
    snapshot: GameSnapshot,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    onWorld: () -> Unit
) {
    val won = snapshot.phase == GamePhase.VICTORY
    val defeatSub = when (snapshot.level) {
        LevelId.TAQUEROS -> stringResource(R.string.defeat_sub_taqueros)
        LevelId.MAMA_TOPE -> stringResource(R.string.defeat_sub_mama)
        LevelId.CHATALIXIS -> stringResource(R.string.defeat_sub_dog)
        LevelId.PIROTECNIA -> stringResource(R.string.defeat_sub_pirotecnia)
        LevelId.TIENDITA -> stringResource(R.string.defeat_sub_tiendita)
        LevelId.HORMIGAS -> stringResource(R.string.defeat_sub_hormigas)
        LevelId.ABUELITA_MALICE -> stringResource(R.string.defeat_sub_malice)
        LevelId.CLUB_MAMITAS -> stringResource(R.string.defeat_sub_club)
        LevelId.LA_LLORONA -> stringResource(R.string.defeat_sub_llorona)
        LevelId.CHARRO_NEGRO -> stringResource(R.string.defeat_sub_charro)
        LevelId.DUELO_SEPTIEMBRE -> stringResource(R.string.defeat_sub_septiembre)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA61F2A44)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ParchmentCream,
            border = BorderStroke(3.5.dp, InkEspresso),
            shadowElevation = 14.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 18.dp)
            ) {
                Text(
                    text = when {
                        won && snapshot.level.isChase -> stringResource(R.string.victory_escaped)
                        won -> stringResource(R.string.victory_ko)
                        else -> stringResource(R.string.defeat_title)
                    },
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                    color = if (won) VintageCrimson else InkEspresso
                )

                if (!won) {
                    Text(
                        text = defeatSub,
                        style = MaterialTheme.typography.titleMedium,
                        color = VintageCrimson
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatBadge(stringResource(R.string.stat_time), "${snapshot.elapsedSec.toInt()}s")
                        StatBadge(stringResource(R.string.stat_hp), "${snapshot.hp}/${snapshot.maxHp}")
                        StatBadge(stringResource(R.string.stat_parries), "${snapshot.parries}")
                        Surface(
                            shape = CircleShape,
                            color = MustardBright,
                            border = BorderStroke(3.dp, InkEspresso),
                            modifier = Modifier.size(58.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = snapshot.rank.label,
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                                    color = InkEspresso
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionPill(stringResource(R.string.btn_retry), ParchmentWarm, "result_retry_button", onRetry)
                    if (won && snapshot.level.next() != null) {
                        ActionPill(stringResource(R.string.btn_next_level), MustardBright, "result_next_button", onNext)
                    }
                    ActionPill(stringResource(R.string.btn_map), SageMint, "result_map_button", onWorld)
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkEspresso.copy(alpha = 0.7f))
        Text(text = value, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp), color = InkEspresso)
    }
}

@Composable
private fun ActionPill(
    text: String,
    color: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color,
        border = BorderStroke(3.dp, InkEspresso),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = InkEspresso)
        }
    }
}
