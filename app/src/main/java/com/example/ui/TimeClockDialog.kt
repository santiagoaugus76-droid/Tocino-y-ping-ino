package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson
import kotlin.math.floor

fun isNightHour(hour: Float): Boolean = hour >= 19f || hour < 6f

fun isSunsetHour(hour: Float): Boolean = (hour >= 17f && hour < 19f) || (hour >= 6f && hour < 7.5f)

fun formatClockHour(hour: Float): String {
    val wrapped = ((hour % 24f) + 24f) % 24f
    val hh = floor(wrapped).toInt()
    val mm = floor((wrapped - hh) * 60f).toInt().coerceIn(0, 59)
    return "%02d:%02d".format(hh, mm)
}

fun timeOfDayLabel(hour: Float): String = when {
    isNightHour(hour) -> "NOCHE"
    isSunsetHour(hour) -> "ATARDECER"
    else -> "DÍA"
}

@Composable
fun TimeClockDialog(
    gameHour: Float,
    autoAdvance: Boolean,
    onSetHour: (Float) -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onDismiss: () -> Unit
) {
    val night = isNightHour(gameHour)
    val headerAccent = when {
        night -> Color(0xFF1E1B4B)
        isSunsetHour(gameHour) -> Color(0xFFC2410C)
        else -> RetroTeal
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ParchmentCream,
            border = BorderStroke(3.5.dp, InkEspresso),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .background(headerAccent, CircleShape)
                        ) {
                            Icon(
                                imageVector = when {
                                    night -> Icons.Rounded.DarkMode
                                    isSunsetHour(gameHour) -> Icons.Rounded.WbTwilight
                                    else -> Icons.Rounded.LightMode
                                },
                                contentDescription = null,
                                tint = MustardBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "RELOJ DEL BARRIO",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                                color = InkEspresso
                            )
                            Text(
                                text = "${formatClockHour(gameHour)} · ${timeOfDayLabel(gameHour)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = headerAccent
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_clock_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = InkEspresso)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Quick presets: Día / Atardecer / Noche
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimePresetChip(
                        label = "DÍA\n12:00",
                        icon = Icons.Rounded.LightMode,
                        selected = !night && !isSunsetHour(gameHour),
                        accent = Color(0xFF0284C7),
                        onClick = { onSetHour(12f) },
                        modifier = Modifier.weight(1f).testTag("preset_day")
                    )
                    TimePresetChip(
                        label = "TARDE\n18:15",
                        icon = Icons.Rounded.WbTwilight,
                        selected = isSunsetHour(gameHour),
                        accent = Color(0xFFEA580C),
                        onClick = { onSetHour(18.25f) },
                        modifier = Modifier.weight(1f).testTag("preset_sunset")
                    )
                    TimePresetChip(
                        label = "NOCHE\n22:00",
                        icon = Icons.Rounded.DarkMode,
                        selected = night,
                        accent = Color(0xFF312E81),
                        onClick = { onSetHour(22f) },
                        modifier = Modifier.weight(1f).testTag("preset_night")
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Ajustar hora (00:00 – 23:59)",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkEspresso.copy(alpha = 0.78f)
                )
                Slider(
                    value = ((gameHour % 24f) + 24f) % 24f,
                    onValueChange = { onSetHour(it) },
                    valueRange = 0f..23.9f,
                    colors = SliderDefaults.colors(
                        thumbColor = VintageCrimson,
                        activeTrackColor = headerAccent,
                        inactiveTrackColor = InkEspresso.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("clock_hour_slider")
                )

                // Night bosses info banner!
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (night) Color(0xFF1E1B4B) else Color(0xFFFFF3C4),
                    border = BorderStroke(2.dp, InkEspresso),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (night) {
                            "🌙 ¡Es de noche! Ya aparecieron La Llorona y El Charro Negro en El Barrio."
                        } else {
                            "☀ Cambia a NOCHE (19:00–05:59) para enfrentar a La Llorona y El Charro Negro."
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (night) MustardBright else InkEspresso,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (autoAdvance) RetroTeal else Color(0xFF64748B),
                        border = BorderStroke(2.dp, InkEspresso),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_auto_clock")
                            .clickable(onClick = onToggleAutoAdvance)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = if (autoAdvance) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (autoAdvance) "Reloj automático: SÍ" else "Reloj en pausa",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MustardBright,
                        border = BorderStroke(2.5.dp, InkEspresso),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onDismiss)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                            Text(
                                text = "LISTO",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkEspresso
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimePresetChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent else Color.White,
        border = BorderStroke(if (selected) 3.dp else 2.dp, InkEspresso),
        modifier = modifier
            .height(64.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MustardBright else accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                color = if (selected) Color.White else InkEspresso
            )
        }
    }
}
