package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CinematicBeat
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.VintageCrimson

/**
 * Modern animated-film letterbox cutscene overlay used for opening story intros,
 * the mid-level Tiendita Coca-Cola purchase scene, and dramatic victory finales.
 */
@Composable
fun CinematicOverlay(
    title: String,
    beats: List<CinematicBeat>,
    progress: Float,
    showSkip: Boolean,
    onSkip: () -> Unit
) {
    val safeBeats = beats.ifEmpty { return }
    val idx = (progress * safeBeats.size).toInt().coerceIn(0, safeBeats.lastIndex)
    val current = safeBeats[idx]

    Box(modifier = Modifier.fillMaxSize()) {
        // Top cinematic letterbox bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.TopCenter)
                .background(Color(0xE60B1120))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, letterSpacing = 1.4.sp),
                    color = MustardBright
                )
                if (showSkip) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ParchmentCream.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, InkEspresso),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("skip_cinematic_button")
                            .clickable(onClick = onSkip)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "${stringResource(R.string.btn_skip)} ▶▶",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = InkEspresso
                            )
                        }
                    }
                }
            }
        }

        // Bottom cinematic letterbox bar + expressive cartoon dialogue box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xEC0B1120))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            AnimatedContent(
                targetState = current,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "cinematic_beat"
            ) { beat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(beat.accentArgb),
                        border = BorderStroke(3.dp, ParchmentCream),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = beat.badge,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                color = Color.White
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = beat.speaker,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, letterSpacing = 1.sp),
                            color = Color(beat.accentArgb)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = beat.line,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = ParchmentCream
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        safeBeats.indices.forEach { dotIdx ->
                            Box(
                                modifier = Modifier
                                    .size(if (dotIdx == idx) 10.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (dotIdx == idx) MustardBright else Color.White.copy(alpha = 0.35f))
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Celebratory cinema letterbox overlay used during BOSS_DEFEAT_CINEMATIC.
 */
@Composable
fun VictoryCinematicOverlay(
    bannerText: String,
    caption: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.TopCenter)
                .background(Color(0xD90B1120))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xE00B1120))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = caption,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = ParchmentCream
            )
        }
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MustardBright,
            border = BorderStroke(3.5.dp, InkEspresso),
            shadowElevation = 14.dp,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = bannerText,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                color = VintageCrimson,
                modifier = Modifier.padding(horizontal = 34.dp, vertical = 12.dp)
            )
        }
    }
}
