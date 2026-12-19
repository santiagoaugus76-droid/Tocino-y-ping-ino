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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalConvenienceStore
import androidx.compose.material.icons.rounded.MonetizationOn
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
import com.example.game.SnackKind
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.VintageCrimson

/**
 * **La Tiendita Mexicana**: buy authentic snacks (Chetos, Coca-Cola, Gomitas, Chocolate,
 * Takis Fuego, Mazapán, Elote, Paleta Payaso, Gansito, Jarritos) with earned coins and
 * eat them right inside gameplay levels for real powers!
 */
@Composable
fun SnackShopDialog(
    coins: Int,
    inventory: Map<SnackKind, Int>,
    onBuySnack: (SnackKind) -> Unit,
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
                .widthIn(max = 640.dp)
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
                            color = VintageCrimson,
                            border = BorderStroke(2.5.dp, InkEspresso),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalConvenienceStore,
                                    contentDescription = null,
                                    tint = MustardBright,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "LA TIENDITA MEXICANA",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = InkEspresso
                            )
                            Text(
                                text = "Compra botanas y cómelas en el nivel para obtener poderes",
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
                            modifier = Modifier.testTag("snack_shop_close")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.btn_close), tint = InkEspresso)
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    SnackKind.entries.forEach { snack ->
                        val owned = inventory[snack] ?: 0
                        val canAfford = coins >= snack.price
                        SnackRowCard(
                            snack = snack,
                            count = owned,
                            canAfford = canAfford,
                            onBuy = { onBuySnack(snack) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnackRowCard(
    snack: SnackKind,
    count: Int,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    val accent = Color(snack.accentArgb)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ParchmentWarm,
        border = BorderStroke(2.5.dp, if (count > 0) accent else InkEspresso),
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
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = snack.badge,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = snack.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkEspresso
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.20f)
                    ) {
                        Text(
                            text = snack.buffLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = InkEspresso,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (count > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RetroTeal
                        ) {
                            Text(
                                text = "x$count",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = snack.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkEspresso.copy(alpha = 0.78f)
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (canAfford) MustardBright else Color(0xFFCBD5E1),
                border = BorderStroke(2.5.dp, InkEspresso),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("snack_buy_${snack.name.lowercase()}")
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
                        text = "${snack.price}",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = InkEspresso.copy(alpha = if (canAfford) 1f else 0.55f)
                    )
                }
            }
        }
    }
}
