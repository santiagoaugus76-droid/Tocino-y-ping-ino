package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MustardBright
import kotlin.math.sin

data class StreetNpcChoice(
    val label: String,
    val reply: String,
    val coinGift: Int = 0,
    val followUp: List<StreetNpcChoice> = emptyList()
)

data class StreetNpc(
    val id: String,
    val name: String,
    val role: String,
    val x: Float,
    val accentArgb: Long,
    val skinArgb: Long,
    val shirtArgb: Long,
    val hatStyle: Int, // 0 = apron/bun, 1 = sombrero/cap, 2 = skate beanie, 3 = hair rollers
    val greeting: String,
    val choices: List<StreetNpcChoice>
)

object StreetNpcs {
    val all: List<StreetNpc> = listOf(
        StreetNpc(
            id = "dona_lupita",
            name = "Doña Lupita",
            role = "Tamales del Barrio",
            x = 890f,
            accentArgb = 0xFF16A34A,
            skinArgb = 0xFFE8B794,
            shirtArgb = 0xFFBE185D,
            hatStyle = 0,
            greeting = "¡Hola mijos! ¿Quieren un tamalito de verde o van huyendo de Abuelita Malice?",
            choices = listOf(
                StreetNpcChoice(
                    label = "¡Me das un tip de la calle!",
                    reply = "Pásense por La Tiendita y lleven Chetos o Chocolate. ¡Y si cae tu compa, una Paleta Payaso lo levanta!",
                    followUp = listOf(
                        StreetNpcChoice(
                            label = "¡Gracias, Doña Lupita!",
                            reply = "¡Vayan con cuidado! Aquí les dejo $10 para su Coca-Cola.",
                            coinGift = 10
                        ),
                        StreetNpcChoice(
                            label = "¿Y los tamales de rajas?",
                            reply = "Esos se acabaron desde las 8 AM, ¡Don Chuy se llevó cinco!"
                        )
                    )
                ),
                StreetNpcChoice(
                    label = "Ya barrimos bien, lo juro...",
                    reply = "¡Jaja! A Abuelita Malice no la engaña nadie. Si ven polvo abajo de la mesa, ¡corran!",
                    followUp = listOf(
                        StreetNpcChoice(
                            label = "Sí, ya nos correteó con la escoba",
                            reply = "Con el traje de Tokito corren más rápido. ¡Pruébenlo en Vestuarios!"
                        )
                    )
                ),
                StreetNpcChoice(
                    label = "¿Viste pasar a Olga?",
                    reply = "Salió buscando su tope verde. Si lo encuentran, ¡regresen corriendo!"
                )
            )
        ),
        StreetNpc(
            id = "don_beto",
            name = "Don Beto",
            role = "El Sabio de la Banca",
            x = 1485f,
            accentArgb = 0xFF1D4ED8,
            skinArgb = 0xFFD9A682,
            shirtArgb = 0xFF334155,
            hatStyle = 1,
            greeting = "Muchachos... cuando baja el sol en El Barrio, cosas raras salen entre la neblina.",
            choices = listOf(
                StreetNpcChoice(
                    label = "¿Quién sale de noche?",
                    reply = "Por el camino del fondo aparece La Llorona y más allá El Charro Negro. ¡Cambien el reloj arriba si son valientes!",
                    followUp = listOf(
                        StreetNpcChoice(
                            label = "¿Cómo les ganamos?",
                            reply = "Usen el escudo contra el lamento y hagan parry en las monedas rosas. ¡Y usen el traje de Goku o Tanjiro!"
                        ),
                        StreetNpcChoice(
                            label = "Mejor venimos de día...",
                            reply = "Sabia decisión, mijos. De día solo hay tacos dorados y Chata."
                        )
                    )
                ),
                StreetNpcChoice(
                    label = "¿Le sabe al Free Fire?",
                    reply = "En mis tiempos jugábamos trompo y canicas, ¡pero si no revives al Pingüino mereces sartén!"
                ),
                StreetNpcChoice(
                    label = "Buena tarde, Don Beto",
                    reply = "¡Igualmente! Tomen $10 para unos Takis o unas gomitas.",
                    coinGift = 10
                )
            )
        ),
        StreetNpc(
            id = "el_brayan",
            name = "Leo Skater",
            role = "El de la Patineta",
            x = 2075f,
            accentArgb = 0xFFF97316,
            skinArgb = 0xFFE6B996,
            shirtArgb = 0xFF0F766E,
            hatStyle = 2,
            greeting = "¡Qué onda banda! ¿Ya vieron la bici estacionada para ir al Mamitas Puebla?",
            choices = listOf(
                StreetNpcChoice(
                    label = "¿Cómo entramos al club?",
                    reply = "Bajen por la alcantarilla al túnel subterráneo y escóndanse atrás de las cajas. ¡Si los ven los guardias, avientan botellas!",
                    followUp = listOf(
                        StreetNpcChoice(
                            label = "¡Buen truco, gracias!",
                            reply = "Activen primero la Palanca en la pasarela alta y luego agarren el Pase VIP."
                        )
                    )
                ),
                StreetNpcChoice(
                    label = "¿Qué botana recomiendas?",
                    reply = "Los Takis Fuego dan daño brutal y los Chetos Flamin' te ponen turbo en los pies.",
                    followUp = listOf(
                        StreetNpcChoice(
                            label = "¡Voy a comprar unos!",
                            reply = "Échate un Jarritos también para llenar el EX de volada."
                        )
                    )
                ),
                StreetNpcChoice(
                    label = "¿Qué tal los de las motos?",
                    reply = "Esos solo quieren quitar el dinero de la Coca-Cola. ¡Échenles dash y salto!"
                )
            )
        ),
        StreetNpc(
            id = "vecina_chismosa",
            name = "Doña Petra",
            role = "La Vecina",
            x = 3075f,
            accentArgb = 0xFF9333EA,
            skinArgb = 0xFFEDBF9E,
            shirtArgb = 0xFFD946EF,
            hatStyle = 3,
            greeting = "¡Ay, no me van a creer el chisme del 15 de Septiembre! Dicen que se armó el 1v1 en el kiosco...",
            choices = listOf(
                StreetNpcChoice(
                    label = "¡Fue culpa del Tocino!",
                    reply = "¡Ay sí! Todos escucharon al Pingüino gritando «¡no me reviviste!» antes del primer guantazo.",
                    followUp = listOf(
                        StreetNpcChoice(
                            label = "¡Yo sí lo intenté revivir!",
                            reply = "¡Pues arreglen eso en el kiosco tricolor con sartenes y confeti! Aquí les dejo $10 para unas gomitas.",
                            coinGift = 10
                        )
                    )
                ),
                StreetNpcChoice(
                    label = "¡El Pingüino se adelantó solo!",
                    reply = "¡Uy, eso sí es clásico de escuadra! Al final terminaron haciendo las paces con pozole."
                ),
                StreetNpcChoice(
                    label = "¿Hay más chisme del barrio?",
                    reply = "Dicen que el Vagabundo del carrito trae pociones bien buenas, ¡y la Tiendita ya surtió Gansitos y Mazapán!"
                )
            )
        )
    )
}

/**
 * Draws a charming cel-shaded cartoon street NPC standing cleanly on the back sidewalk edge
 * of El Barrio so they integrate seamlessly with the Day/Sunset/Night lighting shader!
 */
fun DrawScope.drawStreetNpc(
    npc: StreetNpc,
    time: Float,
    highlighted: Boolean,
    baseY: Float = 566f
) {
    val bob = sin(time * 2.8f + npc.x * 0.01f) * 2.5f
    val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round)

    // Soft ground contact shadow
    drawOval(
        color = Color(0x40000000),
        topLeft = Offset(npc.x - 26f, baseY - 7f),
        size = Size(52f, 14f)
    )
    if (highlighted) {
        drawOval(
            color = Color(npc.accentArgb).copy(alpha = 0.36f + 0.14f * sin(time * 5f)),
            topLeft = Offset(npc.x - 36f, baseY - 12f),
            size = Size(72f, 22f)
        )
    }

    withTransform({
        translate(left = npc.x, top = baseY + bob)
    }) {
        // Legs / shoes
        drawRoundRect(Color(0xFF1E293B), Offset(-14f, -22f), Size(11f, 22f), CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF1E293B), Offset(3f, -22f), Size(11f, 22f), CornerRadius(4f, 4f))
        // Torso / shirt
        drawRoundRect(Color(npc.shirtArgb), Offset(-20f, -64f), Size(40f, 44f), CornerRadius(12f, 12f))
        drawRoundRect(InkEspresso, Offset(-20f, -64f), Size(40f, 44f), CornerRadius(12f, 12f), style = stroke)

        if (npc.hatStyle == 0) {
            // Doña Lupita white apron
            drawRoundRect(Color(0xFFFFF8E8), Offset(-12f, -54f), Size(24f, 34f), CornerRadius(5f, 5f))
            drawRoundRect(InkEspresso, Offset(-12f, -54f), Size(24f, 34f), CornerRadius(5f, 5f), style = Stroke(1.8f))
        }

        // Little waving hand
        val wave = sin(time * 4.5f + npc.x) * 4f
        drawCircle(Color(npc.skinArgb), 7f, Offset(23f, -44f + wave))
        drawCircle(InkEspresso, 7f, Offset(23f, -44f + wave), style = Stroke(2f))

        // Head
        drawCircle(Color(npc.skinArgb), 20f, Offset(0f, -82f))
        drawCircle(InkEspresso, 20f, Offset(0f, -82f), style = stroke)
        // Friendly cartoon eyes & smile
        drawCircle(InkEspresso, 3f, Offset(-6f, -84f))
        drawCircle(InkEspresso, 3f, Offset(7f, -84f))
        val smile = Path().apply {
            moveTo(-6f, -75f)
            quadraticTo(0.5f, -69f, 7f, -75f)
        }
        drawPath(smile, InkEspresso, style = Stroke(2.2f, cap = StrokeCap.Round))

        // Distinct hairstyle / hat per NPC
        when (npc.hatStyle) {
            0 -> {
                // Dark bun + pink hairbow
                drawCircle(Color(0xFF1F2937), 11f, Offset(0f, -104f))
                drawCircle(Color(0xFFEC4899), 5f, Offset(9f, -102f))
            }
            1 -> {
                // Classic straw hat & white mustache
                drawOval(Color(0xFFD6CFC2), Offset(-24f, -100f), Size(48f, 10f))
                drawRoundRect(Color(0xFF92400E), Offset(-14f, -112f), Size(28f, 14f), CornerRadius(6f, 6f))
                drawRoundRect(Color.White, Offset(-9f, -78f), Size(18f, 5f), CornerRadius(3f, 3f))
            }
            2 -> {
                // Backward skater cap
                drawRoundRect(Color(0xFFF97316), Offset(-18f, -102f), Size(36f, 14f), CornerRadius(8f, 8f))
                drawLine(Color(0xFFF97316), Offset(-26f, -92f), Offset(-14f, -92f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            else -> {
                // Funny colorful hair rollers
                drawCircle(Color(0xFFF472B6), 6.5f, Offset(-14f, -98f))
                drawCircle(MustardBright, 6.5f, Offset(0f, -102f))
                drawCircle(Color(0xFF38BDF8), 6.5f, Offset(14f, -98f))
            }
        }

        // Tiny floating "..." speech bubble cue above the NPC when player walks close!
        if (highlighted) {
            val bY = -128f + sin(time * 5.2f) * 3.5f
            drawRoundRect(Color.White, Offset(-18f, bY - 14f), Size(36f, 22f), CornerRadius(10f, 10f))
            drawRoundRect(InkEspresso, Offset(-18f, bY - 14f), Size(36f, 22f), CornerRadius(10f, 10f), style = Stroke(2f))
            drawCircle(Color(npc.accentArgb), 3f, Offset(-7f, bY - 3f))
            drawCircle(Color(npc.accentArgb), 3f, Offset(0f, bY - 3f))
            drawCircle(Color(npc.accentArgb), 3f, Offset(7f, bY - 3f))
        }
    }
}
