package com.example.game

/**
 * Authentic Mexican neighborhood snacks sold at **La Tiendita Mexicana**.
 * Players buy them with coins and eat them inside levels (or from the shop) for real powers!
 */
enum class SnackKind(
    val title: String,
    val badge: String,
    val price: Int,
    val buffLabel: String,
    val description: String,
    val accentArgb: Long,
    val durationSec: Float
) {
    CHETOS(
        title = "Chetos Flamin'",
        badge = "CH",
        price = 18,
        buffLabel = "+Vel y Fuego",
        description = "Más velocidad y disparo picante por 14s",
        accentArgb = 0xFFF97316,
        durationSec = 14f
    ),
    COCA_COLA(
        title = "Coca-Cola Fría",
        badge = "CC",
        price = 22,
        buffLabel = "+Escudo +EX",
        description = "Escudo al 100% y +35% barra EX al instante",
        accentArgb = 0xFFDC2626,
        durationSec = 0f
    ),
    GOMITAS(
        title = "Gomitas Enchiladas",
        badge = "GM",
        price = 15,
        buffLabel = "+Salto Turbo",
        description = "Saltos súper altos y ligeros por 14s",
        accentArgb = 0xFFEC4899,
        durationSec = 14f
    ),
    CHOCOLATE(
        title = "Chocolate",
        badge = "CB",
        price = 20,
        buffLabel = "+1 Vida Dúo",
        description = "Recupera 1 corazón a Tocino y Pingüino",
        accentArgb = 0xFF78350F,
        durationSec = 0f
    ),
    TAKIS(
        title = "Takis Fuego",
        badge = "TK",
        price = 24,
        buffLabel = "+Daño x1.8",
        description = "Disparos súper fuertes por 12s",
        accentArgb = 0xFF9333EA,
        durationSec = 12f
    ),
    MAZAPAN(
        title = "Mazapán",
        badge = "MZ",
        price = 14,
        buffLabel = "+Invulnerable",
        description = "Escudo mágico invulnerable por 4.5s",
        accentArgb = 0xFFD97706,
        durationSec = 4.5f
    ),
    ELOTE(
        title = "Elote con Chile",
        badge = "EL",
        price = 26,
        buffLabel = "+Vida +45% EX",
        description = "Cura 1 corazón y recarga +45% EX",
        accentArgb = 0xFFEAB308,
        durationSec = 0f
    ),
    PALETA_PAYASO(
        title = "Paleta Payaso",
        badge = "PP",
        price = 16,
        buffLabel = "+Revive Dúo",
        description = "Revive al compañero si cayó K.O.",
        accentArgb = 0xFF2563EB,
        durationSec = 0f
    ),
    GANSITO(
        title = "Gansito Frío",
        badge = "GS",
        price = 19,
        buffLabel = "+Vida +Escudo",
        description = "Cura 1 corazón y llena el escudo",
        accentArgb = 0xFF0EA5E9,
        durationSec = 0f
    ),
    JARRITOS(
        title = "Jarritos Mandarina",
        badge = "JR",
        price = 17,
        buffLabel = "+60% EX",
        description = "Energía dulce: +60% barra EX al instante",
        accentArgb = 0xFFEA580C,
        durationSec = 0f
    )
}
