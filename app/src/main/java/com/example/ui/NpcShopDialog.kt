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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.PowerUpKind
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.SageMint
import com.example.ui.theme.VintageCrimson

/**
 * Pure, snappy Power-Up shop for El Vagabundo's neighborhood cart.
 * Zero AI tabs — 100% real purchasable & toggleable gameplay powers using earned coins!
 */
@Composable
fun NpcShopDialog(
    coins: Int,
    ownedPowers: Set<PowerUpKind>,
    equippedPowers: Set<PowerUpKind>,
    onBuyPower: (PowerUpKind) -> Unit,
    onToggleEquipPower: (PowerUpKind) -> Unit,
    onDismiss: () -> Unit
) {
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
                .widthIn(max = 600.dp)
                .fillMaxWidth(0.92f)
                .padding(vertical = 12.dp)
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
                            color = Color(0xFF7B5E3B),
                            border = BorderStroke(2.5.dp, InkEspresso),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingCart,
                                    contentDescription = null,
                                    tint = MustardBright,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.npc_name),
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = InkEspresso
                            )
                            Text(
                                text = stringResource(R.string.npc_place_desc),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RetroTeal
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MustardBright,
                            border = BorderStroke(2.5.dp, InkEspresso)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = VintageCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$coins",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                    color = InkEspresso
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("npc_shop_close")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.btn_close), tint = InkEspresso)
                        }
                    }
                }

                // Short cheeky greeting from El Vagabundo
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF3C4),
                    border = BorderStroke(2.dp, InkEspresso),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"¡Pásele, pásele! Pociones chidas del carrito pa' aguantar a Olga, Don Chuy y Chata.\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = InkEspresso,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    PowerUpKind.entries.forEach { power ->
                        val owned = power in ownedPowers
                        val equipped = power in equippedPowers
                        val canAfford = coins >= power.price
                        PowerUpRowCard(
                            power = power,
                            owned = owned,
                            equipped = equipped,
                            canAfford = canAfford,
                            onBuy = { onBuyPower(power) },
                            onToggleEquip = { onToggleEquipPower(power) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerUpRowCard(
    power: PowerUpKind,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit,
    onToggleEquip: () -> Unit
) {
    val accent = Color(power.accentArgb)
    val icon = when (power) {
        PowerUpKind.EXTRA_HEART -> Icons.Rounded.Favorite
        PowerUpKind.TURBO_SHIELD -> Icons.Rounded.Shield
        PowerUpKind.RAPID_FIRE -> Icons.Rounded.Whatshot
        PowerUpKind.SUPER_START -> Icons.Rounded.Bolt
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ParchmentWarm,
        border = BorderStroke(2.5.dp, if (equipped) accent else InkEspresso),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent,
                border = BorderStroke(2.dp, InkEspresso),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = power.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkEspresso
                )
                Text(
                    text = power.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkEspresso.copy(alpha = 0.78f)
                )
            }
            if (owned) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (equipped) SageMint else ParchmentCream,
                    border = BorderStroke(2.5.dp, InkEspresso),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("power_toggle_${power.name.lowercase()}")
                        .clickable(onClick = onToggleEquip)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = if (equipped) stringResource(R.string.npc_btn_equipped) else stringResource(R.string.npc_btn_equip),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = InkEspresso
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (canAfford) MustardBright else Color(0xFFCBD5E1),
                    border = BorderStroke(2.5.dp, InkEspresso),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("power_buy_${power.name.lowercase()}")
                        .clickable(enabled = canAfford, onClick = onBuy)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = if (canAfford) VintageCrimson else InkEspresso.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${power.price}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = InkEspresso.copy(alpha = if (canAfford) 1f else 0.55f)
                        )
                    }
                }
            }
        }
    }
}
