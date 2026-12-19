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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.game.StreetNpc
import com.example.game.StreetNpcChoice
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson

/**
 * Interactive branching street NPC conversation modal:
 * players pick replies and the NPC responds dynamically with barrio tips, jokes & small gifts!
 */
@Composable
fun StreetNpcDialog(
    npc: StreetNpc,
    giftClaimed: Boolean,
    onClaimGift: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var npcLine by remember(npc.id) { mutableStateOf(npc.greeting) }
    var currentChoices by remember(npc.id) { mutableStateOf(npc.choices) }
    var giftBanner by remember(npc.id) { mutableStateOf<Int?>(null) }

    val accent = Color(npc.accentArgb)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99162038))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ParchmentCream,
            border = BorderStroke(3.dp, InkEspresso),
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth(0.92f)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                            color = accent,
                            border = BorderStroke(2.5.dp, InkEspresso),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = npc.name,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = InkEspresso
                            )
                            Text(
                                text = npc.role,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RetroTeal
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("npc_chat_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.btn_close), tint = InkEspresso)
                    }
                }

                // NPC Speech bubble
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFF8DC),
                    border = BorderStroke(2.5.dp, InkEspresso),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"$npcLine\"",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = InkEspresso,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                    )
                }

                if (giftBanner != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MustardBright,
                        border = BorderStroke(2.dp, InkEspresso)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = VintageCrimson, modifier = Modifier.size(18.dp))
                            Text(
                                text = "¡Recibiste +$${giftBanner} monedas!",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = InkEspresso
                            )
                        }
                    }
                }

                // Selectable player replies
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (currentChoices.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ReplyButton(
                                text = "Preguntar otra cosa",
                                accent = ParchmentWarm,
                                textColor = InkEspresso,
                                modifier = Modifier.weight(1f),
                                testTag = "npc_chat_restart",
                                onClick = {
                                    npcLine = npc.greeting
                                    currentChoices = npc.choices
                                    giftBanner = null
                                }
                            )
                            ReplyButton(
                                text = "¡Nos vemos!",
                                accent = MustardBright,
                                textColor = InkEspresso,
                                modifier = Modifier.weight(1f),
                                testTag = "npc_chat_bye",
                                onClick = onDismiss
                            )
                        }
                    } else {
                        currentChoices.forEachIndexed { idx, choice: StreetNpcChoice ->
                            ReplyButton(
                                text = choice.label,
                                accent = accent.copy(alpha = 0.14f),
                                textColor = InkEspresso,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "npc_reply_$idx",
                                onClick = {
                                    npcLine = choice.reply
                                    if (choice.coinGift > 0 && !giftClaimed) {
                                        onClaimGift(choice.coinGift)
                                        giftBanner = choice.coinGift
                                    }
                                    currentChoices = choice.followUp
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplyButton(
    text: String,
    accent: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent,
        border = BorderStroke(2.2.dp, InkEspresso),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = "▸ $text",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                color = textColor,
                maxLines = 1
            )
        }
    }
}
