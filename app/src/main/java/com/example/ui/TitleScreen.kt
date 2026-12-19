package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BossState
import com.example.game.CostumeKind
import com.example.game.GROUND_Y
import com.example.game.GraphicsQuality
import com.example.game.HeroKind
import com.example.game.LanSessionState
import com.example.game.LevelId
import com.example.game.LevelRecord
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.game.drawChatalixisDog
import com.example.game.drawHero
import com.example.game.drawModernAtmosphereFx
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParryPink
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.SalsaGreen
import com.example.ui.theme.TupperwareTint
import com.example.ui.theme.VintageCrimson
import kotlin.math.abs
import kotlin.math.sin

/**
 * Unmistakable modern Main Menu ("MENÚ PRINCIPAL") over the live 60 FPS animated chase:
 * - Tocino & Pingüino wear their chosen costumes while fleeing Chata and dodging tacos, topes & sparks!
 * - Clear centered/left hero logo crest + prominent JUGAR, VESTUARIOS, and AJUSTES buttons.
 */
@Composable
fun TitleScreen(
    selectedHero: HeroKind,
    tocinoCostume: CostumeKind,
    pinguinoCostume: CostumeKind,
    playerName: String,
    player2Name: String,
    localMultiplayer: Boolean,
    lanState: LanSessionState,
    coins: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    largeControls: Boolean,
    graphicsQuality: GraphicsQuality,
    records: Map<LevelId, LevelRecord>,
    onSelectHero: (HeroKind) -> Unit,
    onSelectCostume: (HeroKind, CostumeKind) -> Unit,
    onSaveNames: (String, String) -> Unit,
    onToggleLocalMultiplayer: (Boolean) -> Unit,
    onHostLan: () -> Unit,
    onJoinLan: (String) -> Unit,
    onDisconnectLan: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onSetLargeControls: (Boolean) -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onStoryClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    var showSettings by remember { mutableStateOf(false) }
    var showWardrobe by remember { mutableStateOf(false) }
    var showMultiplayer by remember { mutableStateOf(false) }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNs != 0L) {
                    val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                    animTime += dt
                }
                lastNs = now
            }
        }
    }

    val clearedCount = records.values.count { it.cleared }
    val pulse = rememberInfiniteTransition(label = "play_pulse")
    val playScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(780), RepeatMode.Reverse),
        label = "scale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Richly detailed modern neighborhood street scrolling seamlessly behind the chase!
        SeamlessScrollingStreet(
            scrollOffset = animTime * 390f,
            modifier = Modifier.fillMaxSize()
        )

        // LIVE 60 FPS animated chase featuring the duo wearing their actual costumes!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / WORLD_W
            val scaleY = size.height / WORLD_H

            withTransform({ scale(scaleX, scaleY, Offset.Zero) }) {
                drawModernAtmosphereFx(
                    level = LevelId.CHATALIXIS,
                    time = animTime,
                    quality = graphicsQuality
                )

                val tacoX = WORLD_W + 80f - ((animTime * 460f) % (WORLD_W + 240f))
                val topeX = WORLD_W + 520f - ((animTime * 420f + 420f) % (WORLD_W + 460f))
                val sparkX = WORLD_W + 300f - ((animTime * 510f + 220f) % (WORLD_W + 340f))

                val leadX = 820f
                val partnerX = 710f
                val leadJump = if (abs(tacoX - leadX) < 115f) sin(((tacoX - (leadX - 115f)) / 230f) * Math.PI).toFloat().coerceAtLeast(0f) * 145f else 0f
                val partnerJump = if (abs(tacoX - partnerX) < 115f) sin(((tacoX - (partnerX - 115f)) / 230f) * Math.PI).toFloat().coerceAtLeast(0f) * 145f else 0f
                val leadDuck = abs(topeX - leadX) < 105f && leadJump < 12f
                val partnerDuck = abs(topeX - partnerX) < 105f && partnerJump < 12f

                // Chata the brown boxer with white spots chasing enthusiastically!
                val dogBoss = BossState(
                    dogChaseX = 480f + sin(animTime * 2.2f) * 20f,
                    animTime = animTime * 1.15f,
                    dogMouthOpen = 0.7f + 0.3f * abs(sin(animTime * 6f))
                )
                drawChatalixisDog(dogBoss)

                val partnerKind = if (selectedHero == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
                val partnerCostume = if (partnerKind == HeroKind.TOCINO) tocinoCostume else pinguinoCostume
                val leadCostume = if (selectedHero == HeroKind.TOCINO) tocinoCostume else pinguinoCostume

                drawHero(
                    kind = partnerKind,
                    x = partnerX,
                    y = GROUND_Y - partnerJump,
                    facing = 1f,
                    animTime = animTime * 1.35f + 0.5f,
                    ducking = partnerDuck,
                    onGround = partnerJump < 4f,
                    scale = 0.92f,
                    quality = graphicsQuality,
                    costume = partnerCostume
                )
                drawHero(
                    kind = selectedHero,
                    x = leadX,
                    y = GROUND_Y - leadJump,
                    facing = 1f,
                    animTime = animTime * 1.35f,
                    ducking = leadDuck,
                    onGround = leadJump < 4f,
                    scale = 1.04f,
                    quality = graphicsQuality,
                    costume = leadCostume
                )

                // Flying Taco Dorado
                withTransform({
                    translate(tacoX, GROUND_Y - 40f)
                    rotate(sin(animTime * 6f) * 8f)
                }) {
                    val taco = Path().apply {
                        moveTo(-42f, 16f); quadraticTo(0f, -48f, 42f, 16f); close()
                    }
                    drawPath(taco, MustardBright)
                    drawPath(Path().apply {
                        moveTo(-34f, 4f); quadraticTo(0f, -24f, 34f, 4f)
                    }, SalsaGreen, style = Stroke(8f))
                    drawPath(taco, InkEspresso, style = Stroke(3.5f))
                }

                // Flying Tope from Olga
                withTransform({
                    translate(topeX, GROUND_Y - 122f + sin(animTime * 5f) * 14f)
                    rotate(animTime * 190f)
                }) {
                    drawRoundRect(TupperwareTint, Offset(-42f, -28f), Size(84f, 56f), CornerRadius(12f, 12f))
                    drawRoundRect(InkEspresso, Offset(-42f, -28f), Size(84f, 56f), CornerRadius(12f, 12f), style = Stroke(3.5f))
                    drawRoundRect(SageMint, Offset(-48f, -34f), Size(96f, 16f), CornerRadius(6f, 6f))
                    drawRoundRect(InkEspresso, Offset(-48f, -34f), Size(96f, 16f), CornerRadius(6f, 6f), style = Stroke(3.5f))
                }

                // Festive twinkling spark flying across!
                drawCircle(ParryPink.copy(alpha = 0.45f), 26f, Offset(sparkX, GROUND_Y - 185f + sin(animTime * 7f) * 16f))
                drawCircle(MustardBright, 12f, Offset(sparkX, GROUND_Y - 185f + sin(animTime * 7f) * 16f))
                drawCircle(Color.White, 5f, Offset(sparkX, GROUND_Y - 185f + sin(animTime * 7f) * 16f))
            }
        }

        // Crisp subtle gradient scrim on the left side so the Main Menu reads effortlessly!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xB8162038), Color(0x55162038), Color.Transparent),
                        endX = 960f
                    )
                )
        )

        // Unmistakable modern Main Menu layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: MENÚ PRINCIPAL crest + progress badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RetroTeal,
                    border = BorderStroke(2.5.dp, InkEspresso)
                ) {
                    Text(
                        text = stringResource(R.string.menu_badge),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, letterSpacing = 1.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MustardBright,
                        border = BorderStroke(2.5.dp, InkEspresso)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VintageCrimson, modifier = Modifier.size(18.dp))
                            Text(
                                text = "$coins",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = InkEspresso
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ParchmentCream.copy(alpha = 0.94f),
                        border = BorderStroke(2.5.dp, InkEspresso)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = MustardBright, modifier = Modifier.size(18.dp))
                            Text(
                                text = "$clearedCount/${LevelId.entries.size} NIVELES",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = InkEspresso
                            )
                        }
                    }
                }
            }

            // Hero Title + Vertical Main Menu Actions (left-aligned, keeps right chase wide open!)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "TOCINO Y\nPINGÜINO",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp, lineHeight = 40.sp),
                        color = MustardBright
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                        color = ParchmentCream
                    )
                }

                Spacer(Modifier.height(2.dp))

                // Primary JUGAR + HISTORIA buttons
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MustardBright,
                        border = BorderStroke(3.5.dp, InkEspresso),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .scale(playScale)
                            .height(54.dp)
                            .width(196.dp)
                            .testTag("play_button")
                            .clickable(onClick = onPlayClick)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = VintageCrimson, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.btn_play),
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 23.sp),
                                color = InkEspresso
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFFEC4899),
                        border = BorderStroke(3.5.dp, InkEspresso),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("story_button")
                            .clickable(onClick = onStoryClick)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_story),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                        }
                    }
                }

                // Secondary menu buttons: VESTUARIOS + AJUSTES
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RetroTeal,
                        border = BorderStroke(3.dp, InkEspresso),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("wardrobe_button")
                            .clickable { showWardrobe = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_wardrobe),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VintageCrimson,
                        border = BorderStroke(3.dp, InkEspresso),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("multiplayer_button")
                            .clickable { showMultiplayer = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = ParchmentCream, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_multiplayer),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = ParchmentCream
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ParchmentCream.copy(alpha = 0.96f),
                        border = BorderStroke(3.dp, InkEspresso),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_button")
                            .clickable { showSettings = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = RetroTeal, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_settings),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = InkEspresso
                            )
                        }
                    }
                }
            }

            // Compact footer showing active costumes & graphics level
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0x99162038)
            ) {
            Text(
                text = "$playerName${if (localMultiplayer) " & $player2Name (2P)" else ""}  •  Tocino: ${tocinoCostume.label}  •  Pingüino: ${pinguinoCostume.label}  •  Gráficos: ${graphicsQuality.label}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = ParchmentCream,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
            }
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

/**
 * Seamlessly loops the richly detailed neighborhood street (`img_mod_street.jpg`)
 * using two mirrored GPU-translated copies so tree edges match pixel-for-pixel.
 */
@Composable
internal fun SeamlessScrollingStreet(
    scrollOffset: Float,
    modifier: Modifier = Modifier,
    drawableRes: Int = R.drawable.img_mod_street
) {
    val streetPainter = painterResource(drawableRes)
    BoxWithConstraints(modifier = modifier) {
        val tileW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val period = tileW * 2f
        val raw = (scrollOffset * 0.72f) % period
        val offset = if (raw < 0f) raw + period else raw
        val x0 = if (offset <= tileW) -offset else period - offset
        val x1 = tileW - offset

        Image(
            painter = streetPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = x0 }
        )
        Image(
            painter = streetPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = -1f
                    translationX = x1
                }
        )
    }
}
