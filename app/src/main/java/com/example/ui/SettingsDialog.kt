package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GraphicsQuality
import com.example.game.HeroKind
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.VintageCrimson

@Composable
fun SettingsDialog(
    selectedHero: HeroKind,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    largeControls: Boolean,
    graphicsQuality: GraphicsQuality,
    onSelectHero: (HeroKind) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onSetLargeControls: (Boolean) -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x991F2A44))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ParchmentCream,
            border = BorderStroke(3.dp, InkEspresso),
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.88f)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = RetroTeal,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkEspresso
                    )
                }

                // Graphics quality selector (Bajos / Medios / Altos)
                SettingsRow(label = stringResource(R.string.settings_graphics)) {
                    SettingPill(
                        text = stringResource(R.string.settings_graphics_low),
                        selected = graphicsQuality == GraphicsQuality.LOW,
                        accent = SageMint,
                        testTag = "settings_gfx_low",
                        onClick = { onSelectGraphics(GraphicsQuality.LOW) }
                    )
                    SettingPill(
                        text = stringResource(R.string.settings_graphics_med),
                        selected = graphicsQuality == GraphicsQuality.MEDIUM,
                        accent = MustardBright,
                        testTag = "settings_gfx_med",
                        onClick = { onSelectGraphics(GraphicsQuality.MEDIUM) }
                    )
                    SettingPill(
                        text = stringResource(R.string.settings_graphics_high),
                        selected = graphicsQuality == GraphicsQuality.HIGH,
                        accent = RetroTeal,
                        selectedTextColor = ParchmentCream,
                        testTag = "settings_gfx_high",
                        onClick = { onSelectGraphics(GraphicsQuality.HIGH) }
                    )
                }

                // Sound effects row
                SettingsRow(label = stringResource(R.string.settings_sound)) {
                    SettingPill(
                        text = stringResource(R.string.settings_on),
                        selected = soundEnabled,
                        accent = SageMint,
                        testTag = "settings_sound_on",
                        onClick = { if (!soundEnabled) onToggleSound() }
                    )
                    SettingPill(
                        text = stringResource(R.string.settings_off),
                        selected = !soundEnabled,
                        accent = VintageCrimson,
                        selectedTextColor = ParchmentCream,
                        testTag = "settings_sound_off",
                        onClick = { if (soundEnabled) onToggleSound() }
                    )
                }

                // Epic level music row (plays only inside levels!)
                SettingsRow(label = stringResource(R.string.settings_music)) {
                    SettingPill(
                        text = stringResource(R.string.settings_on),
                        selected = musicEnabled,
                        accent = RetroTeal,
                        selectedTextColor = ParchmentCream,
                        testTag = "settings_music_on",
                        onClick = { if (!musicEnabled) onToggleMusic() }
                    )
                    SettingPill(
                        text = stringResource(R.string.settings_off),
                        selected = !musicEnabled,
                        accent = VintageCrimson,
                        selectedTextColor = ParchmentCream,
                        testTag = "settings_music_off",
                        onClick = { if (musicEnabled) onToggleMusic() }
                    )
                }

                // Starting hero row
                SettingsRow(label = stringResource(R.string.settings_hero)) {
                    SettingPill(
                        text = stringResource(R.string.hero_tocino),
                        selected = selectedHero == HeroKind.TOCINO,
                        accent = VintageCrimson,
                        selectedTextColor = ParchmentCream,
                        testTag = "settings_hero_tocino",
                        onClick = { onSelectHero(HeroKind.TOCINO) }
                    )
                    SettingPill(
                        text = stringResource(R.string.hero_pinguino),
                        selected = selectedHero == HeroKind.PINGUINO,
                        accent = RetroTeal,
                        selectedTextColor = ParchmentCream,
                        testTag = "settings_hero_pinguino",
                        onClick = { onSelectHero(HeroKind.PINGUINO) }
                    )
                }

                // Controls size row
                SettingsRow(label = stringResource(R.string.settings_controls_size)) {
                    SettingPill(
                        text = stringResource(R.string.settings_normal),
                        selected = !largeControls,
                        accent = MustardBright,
                        testTag = "settings_controls_normal",
                        onClick = { onSetLargeControls(false) }
                    )
                    SettingPill(
                        text = stringResource(R.string.settings_large),
                        selected = largeControls,
                        accent = MustardBright,
                        testTag = "settings_controls_large",
                        onClick = { onSetLargeControls(true) }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ParchmentWarm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${stringResource(R.string.settings_shoot_mode)}: ${stringResource(R.string.settings_manual)} • ${stringResource(R.string.settings_tip)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = InkEspresso,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MustardBright,
                    border = BorderStroke(3.dp, InkEspresso),
                    modifier = Modifier
                        .height(48.dp)
                        .widthIn(min = 160.dp)
                        .testTag("settings_close_button")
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
private fun SettingsRow(
    label: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkEspresso
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingPill(
    text: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    selectedTextColor: Color = InkEspresso,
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
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = if (selected) selectedTextColor else InkEspresso
            )
        }
    }
}
