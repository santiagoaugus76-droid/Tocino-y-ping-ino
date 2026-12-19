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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalConvenienceStore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CostumeKind
import com.example.game.GROUND_Y
import com.example.game.GraphicsQuality
import com.example.game.HeroKind
import com.example.game.LanSessionState
import com.example.game.LevelId
import com.example.game.LevelRecord
import com.example.game.PowerUpKind
import com.example.game.SnackKind
import com.example.game.StreetNpc
import com.example.game.StreetNpcs
import com.example.game.WORLD_H
import com.example.game.WORLD_MAP_W
import com.example.game.WORLD_W
import com.example.game.dayNightAtmosphericShader
import com.example.game.drawCasaDeMalice
import com.example.game.drawHero
import com.example.game.drawMissionBicycle
import com.example.game.drawNightBossMapPresence
import com.example.game.drawSeptiembrePlazaLandmark
import com.example.game.drawStreetNpc
import com.example.game.drawUnifiedDayNightGrade
import com.example.game.drawUnifiedNightEmissives
import com.example.game.drawWorldAtmosphereFx
import com.example.ui.theme.BoxerBrown
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs

// Exact 1:1 horizontal coordinates inside our seamless 5804x720 panorama (4 exact tiles of 1451x720!)
private const val WORLD_TILE_W = 1451f
private const val TAQUERIA_X = 225f
private const val CASA_OLGA_X = 638f
private const val ABUELITA_MALICE_X = 1125f
private const val TIENDITA_X = 1778f
private const val NPC_SHOP_X = 2378f
private const val CLUB_MAMITAS_X = 2765f
private const val PLAZA_PIRO_X = 3346f
private const val SEPTIEMBRE_X = 3735f
private const val BANQUETA_CHATA_X = 4105f
private const val LA_LLORONA_X = 4685f
private const val HORMIGUERO_X = 5240f
private const val CHARRO_NEGRO_X = 5640f

private data class MapStop(
    val label: String,
    val x: Float,
    val signTopFrac: Float,
    val accent: Color,
    val level: LevelId? = null,
    val isNpcShop: Boolean = false
)

private val WORLD_STOPS = listOf(
    MapStop("TAQUERÍA", TAQUERIA_X, 0.14f, VintageCrimson, level = LevelId.TAQUEROS),
    MapStop("CASA OLGA", CASA_OLGA_X, 0.08f, RetroTeal, level = LevelId.MAMA_TOPE),
    MapStop("CASA MALICE", ABUELITA_MALICE_X, 0.10f, Color(0xFFBE185D), level = LevelId.ABUELITA_MALICE),
    MapStop("TIENDITA", TIENDITA_X, 0.15f, Color(0xFFE63946), level = LevelId.TIENDITA),
    MapStop("VAGABUNDO", NPC_SHOP_X, 0.18f, Color(0xFF7B5E3B), isNpcShop = true),
    MapStop("BICI · MAMITAS", CLUB_MAMITAS_X, 0.36f, Color(0xFFEC4899), level = LevelId.CLUB_MAMITAS),
    MapStop("PLAZA", PLAZA_PIRO_X, 0.13f, Color(0xFFD946EF), level = LevelId.PIROTECNIA),
    MapStop("15 SEP", SEPTIEMBRE_X, 0.16f, Color(0xFF16A34A), level = LevelId.DUELO_SEPTIEMBRE),
    MapStop("BANQUETA", BANQUETA_CHATA_X, 0.39f, BoxerBrown, level = LevelId.CHATALIXIS),
    MapStop("LLORONA", LA_LLORONA_X, 0.22f, Color(0xFF0D9488), level = LevelId.LA_LLORONA),
    MapStop("HORMIGUERO", HORMIGUERO_X, 0.14f, Color(0xFFD97706), level = LevelId.HORMIGAS),
    MapStop("CHARRO", CHARRO_NEGRO_X, 0.24f, Color(0xFF1E1B4B), level = LevelId.CHARRO_NEGRO)
)

/**
 * ONE single unbroken seamless neighborhood panorama ("El Barrio", 5804×720), split cleanly
 * into 4 pixel-matched 1451×720 tiles (`world_seg_0..3`) for blazing GPU performance and
 * ZERO visible seam lines between Taquería, Casa Olga, La Tiendita, El Vagabundo, Plaza,
 * La Banqueta, and El Hormiguero!
 */
@Composable
fun WorldScreen(
    selectedHero: HeroKind,
    tocinoCostume: CostumeKind,
    pinguinoCostume: CostumeKind,
    playerName: String,
    player2Name: String,
    localMultiplayer: Boolean,
    lanState: LanSessionState,
    coins: Int,
    ownedPowers: Set<PowerUpKind>,
    equippedPowers: Set<PowerUpKind>,
    snackInventory: Map<SnackKind, Int>,
    claimedNpcGifts: Set<String>,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    largeControls: Boolean,
    graphicsQuality: GraphicsQuality,
    records: Map<LevelId, LevelRecord>,
    gameHour: Float,
    autoClock: Boolean,
    onSetGameHour: (Float) -> Unit,
    onToggleAutoClock: () -> Unit,
    onAdvanceClock: (Float) -> Unit,
    onSelectHero: (HeroKind) -> Unit,
    onSelectCostume: (HeroKind, CostumeKind) -> Unit,
    onSaveNames: (String, String) -> Unit,
    onToggleLocalMultiplayer: (Boolean) -> Unit,
    onHostLan: () -> Unit,
    onJoinLan: (String) -> Unit,
    onDisconnectLan: () -> Unit,
    onWorldPosition: (Float, Float, Float, Float) -> Unit,
    onBuyPower: (PowerUpKind) -> Unit,
    onToggleEquipPower: (PowerUpKind) -> Unit,
    onBuySnack: (SnackKind) -> Unit,
    onClaimNpcGift: (String, Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onSetLargeControls: (Boolean) -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onBack: () -> Unit,
    onOpenStory: () -> Unit,
    onEnterLevel: (LevelId) -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }
    var showWardrobe by remember { mutableStateOf(false) }
    var showMultiplayer by remember { mutableStateOf(false) }
    var showNpcShop by remember { mutableStateOf(false) }
    var showSnackShop by remember { mutableStateOf(false) }
    var activeNpc by remember { mutableStateOf<StreetNpc?>(null) }
    var showClockDialog by remember { mutableStateOf(false) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var heroX by remember { mutableFloatStateOf(CASA_OLGA_X) }
    var cameraX by remember { mutableFloatStateOf((CASA_OLGA_X - WORLD_W * 0.5f).coerceIn(0f, WORLD_MAP_W - WORLD_W)) }
    var visibleWorldW by remember { mutableFloatStateOf(WORLD_W) }
    var facing by remember { mutableFloatStateOf(1f) }
    var moveDir by remember { mutableFloatStateOf(0f) }
    var targetX by remember { mutableStateOf<Float?>(null) }

    val haptics = LocalHapticFeedback.current
    val currentOnWorldPos by rememberUpdatedState(onWorldPosition)
    val currentOnAdvanceClock by rememberUpdatedState(onAdvanceClock)
    val isNight = isNightHour(gameHour)
    // Keep night boss locations visible on the map so players can see their lantern markers by day and full sprites at night!
    val activeStops = WORLD_STOPS

    BackHandler {
        when {
            activeNpc != null -> activeNpc = null
            showSnackShop -> showSnackShop = false
            showClockDialog -> showClockDialog = false
            showNpcShop -> showNpcShop = false
            showMultiplayer -> showMultiplayer = false
            showWardrobe -> showWardrobe = false
            showSettings -> showSettings = false
            else -> onBack()
        }
    }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNs != 0L) {
                    val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                    animTime += dt
                    val speed = 460f
                    if (abs(moveDir) > 0.1f) {
                        targetX = null
                        heroX = (heroX + moveDir * speed * dt).coerceIn(90f, WORLD_MAP_W - 90f)
                        facing = if (moveDir >= 0f) 1f else -1f
                    } else if (targetX != null) {
                        val dx = targetX!! - heroX
                        if (abs(dx) < 12f) {
                            heroX = targetX!!
                            targetX = null
                        } else {
                            facing = if (dx >= 0f) 1f else -1f
                            heroX += facing * speed * dt
                        }
                    }
                    val maxCam = (WORLD_MAP_W - visibleWorldW).coerceAtLeast(0f)
                    val desiredCam = (heroX - visibleWorldW * 0.5f).coerceIn(0f, maxCam)
                    cameraX += (desiredCam - cameraX) * (dt * 7.5f).coerceIn(0f, 1f)
                    currentOnAdvanceClock(dt)
                    currentOnWorldPos(heroX, GROUND_Y, facing, animTime)
                }
                lastNs = now
            }
        }
    }

    val nearStop = activeStops.firstOrNull { abs(heroX - it.x) < 145f }
    val nearNpc = StreetNpcs.all.firstOrNull { abs(heroX - it.x) < 115f }
    val walking = abs(moveDir) > 0.1f || targetX != null

    val seg0 = painterResource(R.drawable.world_seg_0)
    val seg1 = painterResource(R.drawable.world_seg_1)
    val seg2 = painterResource(R.drawable.world_seg_2)
    val seg3 = painterResource(R.drawable.world_seg_3)
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize().clipToBounds()) {
        val screenW = maxWidth
        val screenH = maxHeight
        // Keep EVERY seamless tile at its EXACT native 1451:720 aspect ratio anchored to viewport height!
        val viewportHeightPx = constraints.maxHeight
        val worldScale = viewportHeightPx.toFloat().coerceAtLeast(1f) / WORLD_H
        val tileWidthPx = WORLD_TILE_W * worldScale
        val currentVisibleWorldW = (constraints.maxWidth.toFloat() / worldScale).coerceAtMost(WORLD_MAP_W)
        visibleWorldW = currentVisibleWorldW
        val clampedCamX = cameraX.coerceIn(0f, (WORLD_MAP_W - currentVisibleWorldW).coerceAtLeast(0f))

        // Unified world container graded by our real AGSL Day/Sunset/Night lighting shader on API 33+!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .dayNightAtmosphericShader(hour = gameHour, time = animTime)
        ) {
            // 4 pixel-locked tiles placed at exact integer X coordinates (+2px overlap eliminates hairline gaps!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = -clampedCamX * worldScale }
            ) {
                val tw = tileWidthPx.roundToInt()
                val th = viewportHeightPx
                listOf(seg0, seg1, seg2, seg3).forEachIndexed { i, painter ->
                    Image(
                        painter = painter,
                        contentDescription = if (i == 0) "El Barrio continuo" else null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.layout { measurable, _ ->
                            val placeable = measurable.measure(
                                Constraints.fixed(width = tw + 2, height = th)
                            )
                            layout(0, 0) {
                                placeable.place(x = i * tw, y = 0)
                            }
                        }
                    )
                }
            }

            // World landmarks + heroes + unified Day/Sunset/Night grade (so Malice, Bici & 15 Sep match the panorama!)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(worldScale, clampedCamX) {
                        detectTapGestures { offset ->
                            val worldX = clampedCamX + (offset.x / worldScale)
                            targetX = worldX.coerceIn(90f, WORLD_MAP_W - 90f)
                        }
                    }
            ) {
                withTransform({
                    scale(worldScale, worldScale, Offset.Zero)
                    translate(left = -clampedCamX, top = 0f)
                }) {
                    // 1. Recessed El Barrio structures (behind sidewalk curb, shaded TOGETHER with panorama!)
                    if (ABUELITA_MALICE_X in (clampedCamX - 280f)..(clampedCamX + currentVisibleWorldW + 280f)) {
                        drawCasaDeMalice(
                            centerX = ABUELITA_MALICE_X,
                            time = animTime,
                            highlighted = nearStop?.level == LevelId.ABUELITA_MALICE,
                            baseY = 556f,
                            scale = 0.88f
                        )
                    }
                    if (SEPTIEMBRE_X in (clampedCamX - 260f)..(clampedCamX + currentVisibleWorldW + 260f)) {
                        drawSeptiembrePlazaLandmark(
                            centerX = SEPTIEMBRE_X,
                            time = animTime,
                            highlighted = nearStop?.level == LevelId.DUELO_SEPTIEMBRE,
                            baseY = 556f
                        )
                    }
                    if (CLUB_MAMITAS_X in (clampedCamX - 220f)..(clampedCamX + currentVisibleWorldW + 220f)) {
                        drawMissionBicycle(
                            centerX = CLUB_MAMITAS_X,
                            time = animTime,
                            highlighted = nearStop?.level == LevelId.CLUB_MAMITAS,
                            scale = 0.88f,
                            floorY = 568f
                        )
                    }

                    // 2. Live ambient neighborhood particles & destination rings
                    drawWorldAtmosphereFx(
                        time = animTime,
                        quality = graphicsQuality,
                        taqueriaGlow = nearStop?.level == LevelId.TAQUEROS,
                        tienditaGlow = nearStop?.level == LevelId.TIENDITA,
                        casaGlow = nearStop?.level == LevelId.MAMA_TOPE,
                        npcGlow = nearStop?.isNpcShop == true,
                        plazaGlow = nearStop?.level == LevelId.PIROTECNIA,
                        banquetaGlow = nearStop?.level == LevelId.CHATALIXIS,
                        hormigasGlow = nearStop?.level == LevelId.HORMIGAS
                    )

                    // 3. Real animated Night Bosses on the map at night (or lantern markers by day!)
                    drawNightBossMapPresence(
                        lloronaX = LA_LLORONA_X,
                        charroX = CHARRO_NEGRO_X,
                        time = animTime,
                        isNight = isNight
                    )

                    // 3b. Interactive street NPCs standing on the back sidewalk edge (shaded with Day/Sunset/Night!)
                    StreetNpcs.all.forEach { npc ->
                        if (npc.x in (clampedCamX - 120f)..(clampedCamX + currentVisibleWorldW + 120f)) {
                            drawStreetNpc(
                                npc = npc,
                                time = animTime,
                                highlighted = nearNpc?.id == npc.id,
                                baseY = 566f
                            )
                        }
                    }

                    // 4. Optional live remote LAN friend + partner + lead hero
                    val remote = lanState.remotePlayer?.takeIf { it.inWorld }
                    if (remote != null) {
                        drawOval(
                            color = Color(0x44000000),
                            topLeft = Offset(remote.x - 30f, GROUND_Y - 8f),
                            size = Size(60f, 16f)
                        )
                        drawHero(
                            kind = remote.hero,
                            x = remote.x,
                            y = remote.y,
                            facing = remote.facing,
                            animTime = remote.animTime,
                            ducking = remote.ducking,
                            onGround = remote.onGround,
                            scale = 0.96f,
                            quality = graphicsQuality,
                            costume = remote.costume
                        )
                    }

                    val partnerKind = if (selectedHero == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
                    val partnerX = (heroX - facing * 72f).coerceIn(55f, WORLD_MAP_W - 55f)
                    val partnerCostume = if (partnerKind == HeroKind.TOCINO) tocinoCostume else pinguinoCostume
                    val leadCostume = if (selectedHero == HeroKind.TOCINO) tocinoCostume else pinguinoCostume

                    drawOval(
                        color = Color(0x44000000),
                        topLeft = Offset(partnerX - 28f, GROUND_Y - 7f),
                        size = Size(56f, 14f)
                    )
                    drawHero(
                        kind = partnerKind,
                        x = partnerX,
                        y = GROUND_Y,
                        facing = facing,
                        animTime = if (walking) animTime * 1.28f + 0.4f else animTime * 0.35f,
                        ducking = false,
                        onGround = true,
                        scale = 0.86f,
                        quality = graphicsQuality,
                        costume = partnerCostume
                    )

                    drawOval(
                        color = Color(0x52000000),
                        topLeft = Offset(heroX - 34f, GROUND_Y - 8f),
                        size = Size(68f, 16f)
                    )
                    drawHero(
                        kind = selectedHero,
                        x = heroX,
                        y = GROUND_Y,
                        facing = facing,
                        animTime = if (walking) animTime * 1.28f else animTime * 0.35f,
                        ducking = false,
                        onGround = true,
                        scale = 1.02f,
                        quality = graphicsQuality,
                        costume = leadCostume
                    )

                    // 5. UNIFIED Day / Sunset / Night grade drawn OVER panorama, Casa Malice, Bici, 15 Sep & heroes!
                    drawUnifiedDayNightGrade(
                        hour = gameHour,
                        time = animTime,
                        cameraX = clampedCamX,
                        visibleW = currentVisibleWorldW
                    )
                }
            }
        }

        // Post-grade EMISSIVE LIGHT BLOOM overlay (streetlamps, windows, Bici headlight, fiesta bulbs, fireflies, night boss auras!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            withTransform({
                scale(worldScale, worldScale, Offset.Zero)
                translate(left = -clampedCamX, top = 0f)
            }) {
                drawUnifiedNightEmissives(
                    hour = gameHour,
                    time = animTime,
                    cameraX = clampedCamX,
                    visibleW = currentVisibleWorldW,
                    maliceX = ABUELITA_MALICE_X,
                    bikeX = CLUB_MAMITAS_X,
                    septiembreX = SEPTIEMBRE_X,
                    lloronaX = LA_LLORONA_X,
                    charroX = CHARRO_NEGRO_X
                )
            }
        }

        // Crisp floating landmark chips projected 1:1 with the seamless panorama
        activeStops.forEach { stop ->
            val chipCenterXPx = (stop.x - clampedCamX) * worldScale
            if (chipCenterXPx in -160f..(constraints.maxWidth + 160f)) {
                val chipXDp = with(density) { chipCenterXPx.toDp() } - 52.dp
                val isNightLocked = stop.level?.isNightOnly == true && !isNight
                PlaceTagChip(
                    label = when {
                        isNightLocked -> "🌙 ${stop.label} (NOCHE)"
                        stop.level?.isNightOnly == true -> "🌙 ${stop.label}"
                        else -> stop.label
                    },
                    clearedRank = stop.level?.let { records[it]?.bestRank },
                    accent = if (isNightLocked) stop.accent.copy(alpha = 0.72f) else stop.accent,
                    isShop = stop.isNpcShop,
                    modifier = Modifier
                        .offset(
                            x = chipXDp,
                            y = (screenH * stop.signTopFrac).coerceAtLeast(62.dp)
                        )
                        .clickable {
                            if (stop.isNpcShop && abs(heroX - stop.x) < 150f) {
                                showNpcShop = true
                            } else {
                                targetX = stop.x
                            }
                        }
                )
            }
        }

        // Interactive street NPC name pills (tap to walk or talk!)
        StreetNpcs.all.forEach { npc ->
            val npcXPx = (npc.x - clampedCamX) * worldScale
            if (npcXPx in -100f..(constraints.maxWidth + 100f)) {
                val npcXDp = with(density) { npcXPx.toDp() } - 40.dp
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(npc.accentArgb).copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, InkEspresso),
                    modifier = Modifier
                        .offset(
                            x = npcXDp,
                            y = (screenH * 0.56f).coerceAtLeast(136.dp)
                        )
                        .clickable {
                            if (abs(heroX - npc.x) < 130f) activeNpc = npc else targetX = npc.x
                        }
                ) {
                    Text(
                        text = "💬 ${npc.name}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Floating name badges over BOTH Tocino and Pingüino + optional remote LAN player!
        val partnerKindTag = if (selectedHero == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
        val partnerWorldX = (heroX - facing * 72f).coerceIn(55f, WORLD_MAP_W - 55f)
        val leadLabel = if (localMultiplayer) playerName else selectedHero.label
        val partnerLabel = if (localMultiplayer) player2Name else partnerKindTag.label
        val partnerCenterXPx = (partnerWorldX - clampedCamX) * worldScale
        val partnerXDp = with(density) { partnerCenterXPx.toDp() }
        NameTagPill(
            text = partnerLabel,
            borderColor = if (partnerKindTag == HeroKind.TOCINO) MustardBright else RetroTeal,
            modifier = Modifier.offset(
                x = (partnerXDp - 38.dp).coerceIn(8.dp, (screenW - 88.dp).coerceAtLeast(8.dp)),
                y = (screenH * 0.65f).coerceAtLeast(172.dp)
            )
        )
        val heroCenterXPx = (heroX - clampedCamX) * worldScale
        val heroXDp = with(density) { heroCenterXPx.toDp() }
        NameTagPill(
            text = leadLabel,
            borderColor = if (selectedHero == HeroKind.TOCINO) MustardBright else RetroTeal,
            modifier = Modifier.offset(
                x = (heroXDp - 38.dp).coerceIn(8.dp, (screenW - 88.dp).coerceAtLeast(8.dp)),
                y = (screenH * 0.61f).coerceAtLeast(156.dp)
            )
        )
        lanState.remotePlayer?.takeIf { it.inWorld }?.let { remote ->
            val rXPx = (remote.x - clampedCamX) * worldScale
            if (rXPx in -60f..(constraints.maxWidth + 60f)) {
                val rXDp = with(density) { rXPx.toDp() }
                NameTagPill(
                    text = remote.name,
                    borderColor = Color(0xFF4ADE80),
                    modifier = Modifier.offset(
                        x = (rXDp - 38.dp).coerceIn(8.dp, (screenW - 88.dp).coerceAtLeast(8.dp)),
                        y = (screenH * 0.58f).coerceAtLeast(145.dp)
                    )
                )
            }
        }

        // Top HUD bar: Back + Coins + Interactive Mini-map + Players / Wardrobe / Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = ParchmentCream.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("world_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.btn_back), tint = InkEspresso)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MustardBright,
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VintageCrimson, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "$coins",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = InkEspresso
                        )
                    }
                }
                // Interactive Time-of-Day Clock Chip (tap to change hour manually!)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isNight -> Color(0xFF1E1B4B)
                        isSunsetHour(gameHour) -> Color(0xFFEA580C)
                        else -> Color(0xFF0284C7)
                    },
                    border = BorderStroke(2.5.dp, InkEspresso),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("world_clock_button")
                        .clickable { showClockDialog = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isNight -> Icons.Rounded.DarkMode
                                isSunsetHour(gameHour) -> Icons.Rounded.WbTwilight
                                else -> Icons.Rounded.LightMode
                            },
                            contentDescription = "Cambiar hora",
                            tint = MustardBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${formatClockHour(gameHour)} · ${timeOfDayLabel(gameHour)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
                if (lanState.connected) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF15803D),
                        border = BorderStroke(2.dp, InkEspresso)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "LAN",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Interactive mini-map bar spanning the seamless El Barrio panorama
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ParchmentCream.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, InkEspresso),
                modifier = Modifier.height(40.dp).width(180.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val trackW = maxWidth
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(InkEspresso.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
                    )
                    activeStops.forEach { stop ->
                        val frac = (stop.x / WORLD_MAP_W).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .offset(x = trackW * frac - 6.dp)
                                .size(12.dp)
                                .background(stop.accent, CircleShape)
                                .clickable { targetX = stop.x }
                        )
                    }
                    val heroDotFrac = (heroX / WORLD_MAP_W).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .offset(x = trackW * heroDotFrac - 7.dp)
                            .size(14.dp)
                            .background(MustardBright, CircleShape)
                            .padding(2.dp)
                            .background(InkEspresso, CircleShape)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFDC2626),
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    IconButton(onClick = { showSnackShop = true }, modifier = Modifier.testTag("world_snack_shop_button")) {
                        Icon(Icons.Rounded.LocalConvenienceStore, contentDescription = "La Tiendita Mexicana", tint = MustardBright)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEC4899),
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    IconButton(onClick = onOpenStory, modifier = Modifier.testTag("world_story_button")) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = stringResource(R.string.btn_story), tint = Color.White)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = VintageCrimson,
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    IconButton(onClick = { showMultiplayer = true }, modifier = Modifier.testTag("world_players_button")) {
                        Icon(Icons.Rounded.Group, contentDescription = stringResource(R.string.btn_multiplayer), tint = Color.White)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = RetroTeal,
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    IconButton(onClick = { showWardrobe = true }, modifier = Modifier.testTag("world_wardrobe_button")) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = stringResource(R.string.btn_wardrobe), tint = Color.White)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = ParchmentCream.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    IconButton(onClick = { showSettings = true }, modifier = Modifier.testTag("world_settings_button")) {
                        Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.btn_settings), tint = RetroTeal)
                    }
                }
            }
        }

        // Bottom walking controls (fixed single-fire haptics!) + contextual action card
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WorldWalkButton(
                    symbol = stringResource(R.string.ctrl_left),
                    active = moveDir < -0.5f,
                    testTag = "world_walk_left",
                    onPressedChange = { down ->
                        if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moveDir = if (down) -1f else if (moveDir < 0f) 0f else moveDir
                    }
                )
                WorldWalkButton(
                    symbol = stringResource(R.string.ctrl_right),
                    active = moveDir > 0.5f,
                    testTag = "world_walk_right",
                    onPressedChange = { down ->
                        if (down) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moveDir = if (down) 1f else if (moveDir > 0f) 0f else moveDir
                    }
                )
            }

            AnimatedVisibility(
                visible = nearStop != null,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                nearStop?.let { stop ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ParchmentCream.copy(alpha = 0.97f),
                        border = BorderStroke(3.dp, InkEspresso),
                        shadowElevation = 10.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            val needsNight = stop.level?.isNightOnly == true && !isNight
                            Column {
                                Text(
                                    text = stop.level?.title ?: stringResource(R.string.npc_name),
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = InkEspresso
                                )
                                Text(
                                    text = when {
                                        needsNight -> "Aparece de noche · Toca para cambiar la hora"
                                        stop.level != null -> "${stop.level.placeName} · ${stop.level.bossName}"
                                        else -> stringResource(R.string.npc_place_desc)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        needsNight -> Color(0xFF312E81)
                                        stop.isNpcShop -> Color(0xFF7B5E3B)
                                        else -> RetroTeal
                                    }
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = when {
                                    needsNight -> Color(0xFF1E1B4B)
                                    stop.isNpcShop -> Color(0xFF7B5E3B)
                                    else -> MustardBright
                                },
                                border = BorderStroke(3.dp, InkEspresso),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag(
                                        when {
                                            needsNight -> "world_switch_night"
                                            stop.isNpcShop -> "world_open_npc_shop"
                                            else -> "world_play_${stop.level?.name?.lowercase()}"
                                        }
                                    )
                                    .clickable {
                                        when {
                                            needsNight -> showClockDialog = true
                                            stop.isNpcShop -> showNpcShop = true
                                            else -> stop.level?.let(onEnterLevel)
                                        }
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            needsNight -> Icons.Rounded.DarkMode
                                            stop.isNpcShop -> Icons.Rounded.ShoppingCart
                                            else -> Icons.Rounded.PlayArrow
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            needsNight -> MustardBright
                                            stop.isNpcShop -> MustardBright
                                            else -> VintageCrimson
                                        }
                                    )
                                    Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = when {
                                                needsNight -> "CAMBIAR A NOCHE"
                                                stop.isNpcShop -> stringResource(R.string.npc_open_btn)
                                                stop.level == LevelId.CLUB_MAMITAS -> stringResource(R.string.btn_take_bike)
                                                else -> stringResource(R.string.btn_play)
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (needsNight || stop.isNpcShop) Color.White else InkEspresso
                                        )
                                    }
                                }
                                if (stop.level == LevelId.TIENDITA) {
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = Color(0xFFDC2626),
                                        border = BorderStroke(3.dp, InkEspresso),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("world_tiendita_snacks_btn")
                                            .clickable { showSnackShop = true }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Icon(Icons.Rounded.LocalConvenienceStore, contentDescription = null, tint = MustardBright, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "BOTANAS",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            // Contextual talk card when standing near an interactive street NPC!
            AnimatedVisibility(
                visible = nearStop == null && nearNpc != null,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                nearNpc?.let { npc ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ParchmentCream.copy(alpha = 0.97f),
                        border = BorderStroke(3.dp, InkEspresso),
                        shadowElevation = 10.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(
                                    text = npc.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = InkEspresso
                                )
                                Text(
                                    text = npc.role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(npc.accentArgb)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color(npc.accentArgb),
                                border = BorderStroke(3.dp, InkEspresso),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("world_talk_npc_${npc.id}")
                                    .clickable { activeNpc = npc }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                ) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "HABLAR",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showNpcShop) {
            NpcShopDialog(
                coins = coins,
                ownedPowers = ownedPowers,
                equippedPowers = equippedPowers,
                onBuyPower = onBuyPower,
                onToggleEquipPower = onToggleEquipPower,
                onDismiss = { showNpcShop = false }
            )
        }

        if (showSnackShop) {
            SnackShopDialog(
                coins = coins,
                inventory = snackInventory,
                onBuySnack = onBuySnack,
                onDismiss = { showSnackShop = false }
            )
        }

        activeNpc?.let { npc ->
            StreetNpcDialog(
                npc = npc,
                giftClaimed = npc.id in claimedNpcGifts,
                onClaimGift = { amount -> onClaimNpcGift(npc.id, amount) },
                onDismiss = { activeNpc = null }
            )
        }

        if (showMultiplayer) {
            MultiplayerDialog(
                playerName = playerName,
                player2Name = player2Name,
                localMultiplayer = localMultiplayer,
                lanState = lanState,
                onSaveNames = onSaveNames,
                onToggleLocalMultiplayer = onToggleLocalMultiplayer,
                onHostLan = onHostLan,
                onJoinLan = onJoinLan,
                onDisconnectLan = onDisconnectLan,
                onDismiss = { showMultiplayer = false }
            )
        }

        if (showWardrobe) {
            WardrobeDialog(
                tocinoCostume = tocinoCostume,
                pinguinoCostume = pinguinoCostume,
                graphicsQuality = graphicsQuality,
                onSelectCostume = onSelectCostume,
                onDismiss = { showWardrobe = false }
            )
        }

        if (showClockDialog) {
            TimeClockDialog(
                gameHour = gameHour,
                autoAdvance = autoClock,
                onSetHour = onSetGameHour,
                onToggleAutoAdvance = onToggleAutoClock,
                onDismiss = { showClockDialog = false }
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
    }
}

@Composable
private fun NameTagPill(
    text: String,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xCC162038),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
            color = ParchmentCream,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun WorldWalkButton(
    symbol: String,
    active: Boolean,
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
        shape = RoundedCornerShape(18.dp),
        color = if (active) MustardBright else ParchmentCream.copy(alpha = 0.88f),
        border = BorderStroke(3.dp, InkEspresso),
        shadowElevation = if (active) 2.dp else 6.dp,
        modifier = Modifier
            .size(width = 68.dp, height = 60.dp)
            .graphicsLayer {
                scaleX = if (active) 0.94f else 1f
                scaleY = if (active) 0.94f else 1f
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
                style = MaterialTheme.typography.headlineMedium,
                color = if (active) VintageCrimson else InkEspresso
            )
        }
    }
}

@Composable
private fun PlaceTagChip(
    label: String,
    clearedRank: String?,
    accent: Color,
    isShop: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent,
        border = BorderStroke(2.5.dp, InkEspresso),
        shadowElevation = 5.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (isShop) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingCart,
                    contentDescription = null,
                    tint = MustardBright,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = ParchmentCream
            )
            if (clearedRank != null) {
                Surface(shape = CircleShape, color = MustardBright) {
                    Text(
                        text = clearedRank,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = InkEspresso,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}
