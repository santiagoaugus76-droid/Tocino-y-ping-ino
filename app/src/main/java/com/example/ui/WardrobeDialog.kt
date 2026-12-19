package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CostumeKind
import com.example.game.GROUND_Y
import com.example.game.GraphicsQuality
import com.example.game.HeroKind
import com.example.game.drawHero
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson

@Composable
fun WardrobeDialog(
    tocinoCostume: CostumeKind,
    pinguinoCostume: CostumeKind,
    graphicsQuality: GraphicsQuality,
    onSelectCostume: (HeroKind, CostumeKind) -> Unit,
    onDismiss: () -> Unit
) {
    var editingHero by remember { mutableStateOf(HeroKind.TOCINO) }
    var animTime by remember { mutableFloatStateOf(0f) }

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

    val currentCostume = if (editingHero == HeroKind.TOCINO) tocinoCostume else pinguinoCostume

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA61F2A44))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ParchmentCream,
            border = BorderStroke(3.dp, InkEspresso),
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(0.92f)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = VintageCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.wardrobe_title),
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = InkEspresso
                            )
                            Text(
                                text = stringResource(R.string.wardrobe_hint),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RetroTeal
                            )
                        }
                    }

                    // Hero selector tabs
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroTabPill(
                            text = stringResource(R.string.hero_tocino),
                            selected = editingHero == HeroKind.TOCINO,
                            accent = VintageCrimson,
                            testTag = "wardrobe_tab_tocino",
                            onClick = { editingHero = HeroKind.TOCINO }
                        )
                        HeroTabPill(
                            text = stringResource(R.string.hero_pinguino),
                            selected = editingHero == HeroKind.PINGUINO,
                            accent = RetroTeal,
                            testTag = "wardrobe_tab_pinguino",
                            onClick = { editingHero = HeroKind.PINGUINO }
                        )
                    }
                }

                // Live animated dressing stage showing BOTH heroes side by side!
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.5.dp, InkEspresso),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFE0F7FA), Color(0xFFFFF8E8))
                            )
                        )
                        // Spotlights under each hero
                        drawCircle(Color(0x44FFCE4B), 86f, Offset(size.width * 0.34f, size.height * 0.72f))
                        drawCircle(Color(0x4439C5BB), 86f, Offset(size.width * 0.66f, size.height * 0.72f))

                        val scaleX = size.width / 640f
                        val scaleY = size.height / 210f
                        withTransform({
                            scale(scaleX, scaleY, Offset.Zero)
                            translate(0f, 184f - GROUND_Y)
                        }) {
                            drawHero(
                                kind = HeroKind.TOCINO,
                                x = 216f,
                                y = GROUND_Y,
                                facing = 1f,
                                animTime = animTime * 0.75f,
                                ducking = false,
                                onGround = true,
                                scale = if (editingHero == HeroKind.TOCINO) 1.32f else 1.08f,
                                quality = graphicsQuality,
                                costume = tocinoCostume
                            )
                            drawHero(
                                kind = HeroKind.PINGUINO,
                                x = 424f,
                                y = GROUND_Y,
                                facing = -1f,
                                animTime = animTime * 0.75f + 0.5f,
                                ducking = false,
                                onGround = true,
                                scale = if (editingHero == HeroKind.PINGUINO) 1.32f else 1.08f,
                                quality = graphicsQuality,
                                costume = pinguinoCostume
                            )
                        }
                    }
                }

                // Scrollable costume pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CostumeKind.entries.forEach { costume ->
                        val selected = currentCostume == costume
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) Color(costume.accentArgb) else ParchmentWarm,
                            border = BorderStroke(if (selected) 3.dp else 2.dp, InkEspresso),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("costume_${costume.name.lowercase()}")
                                .clickable { onSelectCostume(editingHero, costume) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) Color.White else Color(costume.accentArgb),
                                    border = BorderStroke(1.5.dp, InkEspresso),
                                    modifier = Modifier.size(14.dp)
                                ) {}
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = costume.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    color = if (selected && costume != CostumeKind.PUG) Color.White else InkEspresso
                                )
                            }
                        }
                    }
                }

                // Special effect perk badge for the selected costume!
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(currentCostume.accentArgb).copy(alpha = 0.16f),
                    border = BorderStroke(1.8.dp, Color(currentCostume.accentArgb))
                ) {
                    Text(
                        text = "✨ Efecto de ${currentCostume.label}: ${currentCostume.effectLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
                        color = InkEspresso,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MustardBright,
                    border = BorderStroke(3.dp, InkEspresso),
                    modifier = Modifier
                        .height(48.dp)
                        .widthIn(min = 160.dp)
                        .testTag("wardrobe_close_button")
                        .clickable(onClick = onDismiss)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text(
                            text = stringResource(R.string.btn_close),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkEspresso
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTabPill(
    text: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else ParchmentWarm,
        border = BorderStroke(2.dp, InkEspresso),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = if (selected) ParchmentCream else InkEspresso
            )
        }
    }
}
