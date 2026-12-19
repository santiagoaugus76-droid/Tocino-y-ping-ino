package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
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
import com.example.game.LevelId
import com.example.game.StoryChapters
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.game.drawHero
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson

/**
 * Interactive 8-chapter Story Mode: "La Misión de las Tortillas".
 * Abuela Rosita sends Tocino & Pingüino for tortillas — and instead of going to the
 * corner shop, they embark all the way to "Tortillería El Fin del Mundo"!
 */
@Composable
fun StoryModeScreen(
    chapterIndex: Int,
    storyCompleted: Boolean,
    coins: Int,
    selectedHero: HeroKind,
    tocinoCostume: CostumeKind,
    pinguinoCostume: CostumeKind,
    graphicsQuality: GraphicsQuality,
    onSelectChapter: (Int) -> Unit,
    onAdvanceNarrative: () -> Unit,
    onPlayChapter: (LevelId) -> Unit,
    onClaimReward: () -> Unit,
    onReplayStory: () -> Unit,
    onBack: () -> Unit
) {
    val chapters = StoryChapters.all
    val safeIndex = chapterIndex.coerceIn(0, chapters.lastIndex)
    val chapter = chapters[safeIndex]
    val isFinalChapter = safeIndex == chapters.lastIndex
    var animTime by remember { mutableFloatStateOf(0f) }

    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNs != 0L) {
                    animTime += ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                }
                lastNs = now
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Real stage backdrop smoothly crossfading between story chapters
        AnimatedContent(
            targetState = chapter.bgRes,
            transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(380)) },
            label = "story_bg"
        ) { res ->
            Image(
                painter = painterResource(res),
                contentDescription = chapter.place,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Dramatic warm gradient scrim for crisp comic legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xA6111827),
                            Color(0x33111827),
                            Color(0xD8111827)
                        )
                    )
                )
        )

        // Animated Tocino & Pingüino duo reacting live on the right edge!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / WORLD_W
            val sy = size.height / WORLD_H
            withTransform({ scale(sx, sy, Offset.Zero) }) {
                val leadCostume = if (selectedHero == HeroKind.TOCINO) tocinoCostume else pinguinoCostume
                val partnerKind = if (selectedHero == HeroKind.TOCINO) HeroKind.PINGUINO else HeroKind.TOCINO
                val partnerCostume = if (partnerKind == HeroKind.TOCINO) tocinoCostume else pinguinoCostume

                drawOval(Color(0x55000000), Offset(1020f - 32f, GROUND_Y - 122f), Size(64f, 16f))
                drawHero(
                    kind = partnerKind,
                    x = 1005f,
                    y = GROUND_Y - 122f,
                    facing = -1f,
                    animTime = animTime * 0.5f + 0.4f,
                    ducking = false,
                    onGround = true,
                    scale = 1.05f,
                    quality = graphicsQuality,
                    costume = partnerCostume
                )
                drawOval(Color(0x66000000), Offset(1122f - 36f, GROUND_Y - 120f), Size(72f, 18f))
                drawHero(
                    kind = selectedHero,
                    x = 1122f,
                    y = GROUND_Y - 120f,
                    facing = -1f,
                    animTime = animTime * 0.55f,
                    ducking = false,
                    onGround = true,
                    scale = 1.18f,
                    quality = graphicsQuality,
                    costume = leadCostume
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back + Story Title + Coins + Chapter progress dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ParchmentCream.copy(alpha = 0.96f),
                        border = BorderStroke(2.5.dp, InkEspresso)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("story_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.btn_back),
                                tint = InkEspresso
                            )
                        }
                    }
                    Column {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEC4899),
                            border = BorderStroke(2.dp, InkEspresso)
                        ) {
                            Text(
                                text = stringResource(R.string.story_title),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.story_subtitle),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = ParchmentCream
                        )
                    }
                }

                // Chapter selector pills (1..8)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chapters.forEachIndexed { idx, ch ->
                        val active = idx == safeIndex
                        val done = idx < safeIndex || (storyCompleted && isFinalChapter)
                        Surface(
                            shape = CircleShape,
                            color = when {
                                active -> MustardBright
                                done -> Color(0xFF16A34A)
                                else -> ParchmentCream.copy(alpha = 0.72f)
                            },
                            border = BorderStroke(2.dp, InkEspresso),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { onSelectChapter(idx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${ch.number}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                                    color = if (done && !active) Color.White else InkEspresso
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MustardBright,
                        border = BorderStroke(2.dp, InkEspresso)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
                }
            }

            // Center/bottom comic dialogue panel
            AnimatedContent(
                targetState = chapter,
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInHorizontally { it / 8 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally { -it / 8 })
                },
                label = "chapter_card"
            ) { ch ->
                val accent = Color(ch.accentArgb)
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(0.76f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accent,
                            border = BorderStroke(2.dp, InkEspresso)
                        ) {
                            Text(
                                text = "CAPÍTULO ${ch.number} DE ${chapters.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = ch.place,
                            style = MaterialTheme.typography.labelMedium,
                            color = MustardBright
                        )
                    }

                    Text(
                        text = ch.title,
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                        color = ParchmentCream
                    )

                    // Expressive speech card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ParchmentCream.copy(alpha = 0.96f),
                        border = BorderStroke(3.dp, InkEspresso),
                        shadowElevation = 10.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent,
                                border = BorderStroke(2.5.dp, InkEspresso),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = ch.badge,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = Color.White
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ch.speaker,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = accent
                                )
                                Text(
                                    text = "“${ch.dialogue}”",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp
                                    ),
                                    color = InkEspresso
                                )
                                Text(
                                    text = ch.subLine,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = Color(0xFF475569)
                                )
                            }
                        }
                    }

                    // Primary Chapter Action row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when {
                            ch.level != null -> {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MustardBright,
                                    border = BorderStroke(3.dp, InkEspresso),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("story_play_chapter_button")
                                        .clickable { onPlayChapter(ch.level) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 22.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = VintageCrimson, modifier = Modifier.size(28.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.story_btn_play_chapter),
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
                                            color = InkEspresso
                                        )
                                    }
                                }
                            }
                            isFinalChapter -> {
                                if (!storyCompleted) {
                                    Surface(
                                        shape = RoundedCornerShape(24.dp),
                                        color = Color(0xFF16A34A),
                                        border = BorderStroke(3.dp, InkEspresso),
                                        shadowElevation = 8.dp,
                                        modifier = Modifier
                                            .height(50.dp)
                                            .testTag("story_claim_reward_button")
                                            .clickable(onClick = onClaimReward)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MustardBright)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.story_btn_finish),
                                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Black),
                                                color = Color.White
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color(0xFF15803D),
                                        border = BorderStroke(2.5.dp, InkEspresso)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MustardBright, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.story_reward_banner),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = RetroTeal,
                                    border = BorderStroke(3.dp, InkEspresso),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("story_replay_button")
                                        .clickable(onClick = onReplayStory)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, tint = Color.White)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.story_btn_replay),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            else -> {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MustardBright,
                                    border = BorderStroke(3.dp, InkEspresso),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("story_continue_button")
                                        .clickable(onClick = onAdvanceNarrative)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 22.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.story_btn_continue),
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
                                            color = InkEspresso
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = VintageCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
