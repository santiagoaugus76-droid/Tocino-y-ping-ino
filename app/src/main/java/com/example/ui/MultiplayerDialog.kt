package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.LanRole
import com.example.game.LanSessionState
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.VintageCrimson

/**
 * Real Multiplayer dialog:
 * - Player name editing (persisted locally & shown above hero)
 * - Real Local 2-Player Co-op / Relay mode
 * - Real Wi-Fi LAN Rooms (Host TCP Server / Join by Host IP) syncing live characters across two devices!
 */
@Composable
fun MultiplayerDialog(
    playerName: String,
    player2Name: String,
    localMultiplayer: Boolean,
    lanState: LanSessionState,
    onSaveNames: (String, String) -> Unit,
    onToggleLocalMultiplayer: (Boolean) -> Unit,
    onHostLan: () -> Unit,
    onJoinLan: (String) -> Unit,
    onDisconnectLan: () -> Unit,
    onDismiss: () -> Unit
) {
    var p1 by remember(playerName) { mutableStateOf(playerName) }
    var p2 by remember(player2Name) { mutableStateOf(player2Name) }
    var hostIpInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99162038))
            .clickable(onClick = {
                onSaveNames(p1, p2)
                onDismiss()
            }),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ParchmentCream,
            border = BorderStroke(3.dp, InkEspresso),
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth(0.92f)
                .padding(vertical = 10.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 22.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = VintageCrimson,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(R.string.mp_title),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 19.sp),
                        color = InkEspresso
                    )
                }

                // Player names row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = p1,
                        onValueChange = { p1 = it.take(18) },
                        label = { Text(stringResource(R.string.mp_name_label)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RetroTeal,
                            unfocusedBorderColor = InkEspresso,
                            focusedTextColor = InkEspresso,
                            unfocusedTextColor = InkEspresso,
                            focusedLabelColor = RetroTeal
                        ),
                        modifier = Modifier.weight(1f).testTag("player1_name_input")
                    )
                    OutlinedTextField(
                        value = p2,
                        onValueChange = { p2 = it.take(18) },
                        label = { Text(stringResource(R.string.mp_p2_name_label)) },
                        singleLine = true,
                        enabled = localMultiplayer,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VintageCrimson,
                            unfocusedBorderColor = InkEspresso,
                            focusedTextColor = InkEspresso,
                            unfocusedTextColor = InkEspresso,
                            focusedLabelColor = VintageCrimson
                        ),
                        modifier = Modifier.weight(1f).testTag("player2_name_input")
                    )
                }

                // Real Wi-Fi LAN multiplayer section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ParchmentWarm,
                    border = BorderStroke(2.dp, if (lanState.connected) SageMint else InkEspresso),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = if (lanState.connected) Color(0xFF15803D) else RetroTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.mp_lan_title),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkEspresso
                                )
                            }
                            Text(
                                text = "Tu IP: ${lanState.localIp}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RetroTeal
                            )
                        }

                        Text(
                            text = lanState.statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = if (lanState.connected) Color(0xFF15803D) else InkEspresso.copy(alpha = 0.8f)
                        )
                        if (lanState.errorText != null) {
                            Text(
                                text = lanState.errorText,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = VintageCrimson
                            )
                        }

                        if (lanState.role == LanRole.NONE || (!lanState.connected && lanState.role == LanRole.CLIENT)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = hostIpInput,
                                    onValueChange = { hostIpInput = it.take(24) },
                                    placeholder = { Text(stringResource(R.string.mp_ip_hint), fontSize = 11.sp) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RetroTeal,
                                        unfocusedBorderColor = InkEspresso,
                                        focusedTextColor = InkEspresso,
                                        unfocusedTextColor = InkEspresso
                                    ),
                                    modifier = Modifier.weight(1f).testTag("lan_ip_input")
                                )
                                LanActionPill(
                                    text = stringResource(R.string.mp_join_btn),
                                    color = RetroTeal,
                                    textColor = Color.White,
                                    testTag = "lan_join_button",
                                    onClick = {
                                        onSaveNames(p1, p2)
                                        onJoinLan(hostIpInput)
                                    }
                                )
                                LanActionPill(
                                    text = stringResource(R.string.mp_host_btn),
                                    color = MustardBright,
                                    textColor = InkEspresso,
                                    testTag = "lan_host_button",
                                    onClick = {
                                        onSaveNames(p1, p2)
                                        onHostLan()
                                    }
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lanState.connected) {
                                        "En vivo con: ${lanState.remotePlayer?.name ?: "Amigo"}"
                                    } else {
                                        "Pídele a tu amigo escribir: ${lanState.localIp}"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkEspresso
                                )
                                LanActionPill(
                                    text = stringResource(R.string.mp_disconnect_btn),
                                    color = VintageCrimson,
                                    textColor = Color.White,
                                    testTag = "lan_disconnect_button",
                                    onClick = onDisconnectLan
                                )
                            }
                        }
                    }
                }

                // Local 2P Co-op / Relay switch
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ParchmentWarm,
                    border = BorderStroke(2.dp, InkEspresso),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = stringResource(R.string.mp_local_mode),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkEspresso
                            )
                            Text(
                                text = stringResource(R.string.mp_local_desc),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = InkEspresso.copy(alpha = 0.8f)
                            )
                        }
                        Switch(
                            checked = localMultiplayer,
                            onCheckedChange = onToggleLocalMultiplayer,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SageMint
                            ),
                            modifier = Modifier.testTag("local_multiplayer_switch")
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MustardBright,
                    border = BorderStroke(3.dp, InkEspresso),
                    modifier = Modifier
                        .height(48.dp)
                        .widthIn(min = 180.dp)
                        .testTag("multiplayer_save_button")
                        .clickable {
                            onSaveNames(p1, p2)
                            onDismiss()
                        }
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
private fun LanActionPill(
    text: String,
    color: Color,
    textColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color,
        border = BorderStroke(2.5.dp, InkEspresso),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
                color = textColor
            )
        }
    }
}
