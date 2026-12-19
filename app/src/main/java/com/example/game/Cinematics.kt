package com.example.game

/**
 * Story beats used by the animated letterbox cinematics (opening intros,
 * mid-level tiendita Coca-Cola purchase, and victory finale lines).
 */
data class CinematicBeat(
    val speaker: String,
    val line: String,
    val badge: String,
    val accentArgb: Long
)

object Cinematics {

    fun introBeats(level: LevelId): List<CinematicBeat> = when (level) {
        LevelId.TAQUEROS -> listOf(
            CinematicBeat(
                speaker = "TOCINO",
                line = "Don Chuy, ¡te dijimos que dorados ya no!",
                badge = "TO",
                accentArgb = 0xFFF04E45
            ),
            CinematicBeat(
                speaker = "DON CHUY",
                line = "¡Aquí todos salen bien doraditos o nada!",
                badge = "DC",
                accentArgb = 0xFFFFC13B
            )
        )
        LevelId.MAMA_TOPE -> listOf(
            CinematicBeat(
                speaker = "OLGA",
                line = "¡Tocino y Pingüino! ¿Quién dejó todos los trastes sucios?",
                badge = "OL",
                accentArgb = 0xFF289F9A
            ),
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "¡Corre, ya sacó el tope con tapa verde!",
                badge = "PI",
                accentArgb = 0xFF4F46E5
            )
        )
        LevelId.CHATALIXIS -> listOf(
            CinematicBeat(
                speaker = "CHATA",
                line = "¡GUAU! ¡Ese hueso parece de juguete!",
                badge = "CH",
                accentArgb = 0xFFA66B3F
            ),
            CinematicBeat(
                speaker = "TOCINO",
                line = "¡Corre por la banqueta antes de que nos alcance!",
                badge = "TO",
                accentArgb = 0xFFF04E45
            )
        )
        LevelId.PIROTECNIA -> listOf(
            CinematicBeat(
                speaker = "NIÑOS",
                line = "¡Ahí van unas chispitas para la fiesta de la plaza!",
                badge = "NI",
                accentArgb = 0xFFFF4D94
            ),
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "¡Usa ESC para rebotarlas y aviéntales chispas tú también!",
                badge = "PI",
                accentArgb = 0xFF4BD1B4
            )
        )
        LevelId.TIENDITA -> listOf(
            CinematicBeat(
                speaker = "TOCINO",
                line = "Traemos los $50 para ir por una Coca-Cola bien fría a la tienda.",
                badge = "TO",
                accentArgb = 0xFFF04E45
            ),
            CinematicBeat(
                speaker = "LOS DE LAS MOTOS",
                line = "¡BRUUM! ¡Suelten ese dinero, chamacos!",
                badge = "MT",
                accentArgb = 0xFFDC2626
            ),
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "¡Defiende el dinero, llega a la tiendita y regresa a casa!",
                badge = "PI",
                accentArgb = 0xFF39C5BB
            )
        )
        LevelId.HORMIGAS -> listOf(
            CinematicBeat(
                speaker = "REINA HORMIGA",
                line = "¡BZZZ! ¡Nadie pasa por el hormiguero gigante con azúcar!",
                badge = "RH",
                accentArgb = 0xFFD97706
            ),
            CinematicBeat(
                speaker = "TOCINO",
                line = "¡Agarra los cuetes y las chispitas! ¡Vamos a darles guerra!",
                badge = "TO",
                accentArgb = 0xFFF97316
            ),
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "¡Cubre el ácido con ESC y haz parry en los cubitos rosas!",
                badge = "PI",
                accentArgb = 0xFF4BD1B4
            )
        )
        LevelId.ABUELITA_MALICE -> listOf(
            CinematicBeat(
                speaker = "ABUELITA MALICE",
                line = "¡Tocino y Pingüino! ¡Dejaron todo el polvo abajo de la mesa!",
                badge = "AM",
                accentArgb = 0xFFBE185D
            ),
            CinematicBeat(
                speaker = "TOCINO",
                line = "¡Ay mamá! ¡Ya agarró la escoba turbo! ¡A correr!",
                badge = "TO",
                accentArgb = 0xFFF04E45
            )
        )
        LevelId.CLUB_MAMITAS -> listOf(
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "Llegamos en la bici al callejón. ¡La reja está cerrada!",
                badge = "PI",
                accentArgb = 0xFF22D3EE
            ),
            CinematicBeat(
                speaker = "TOCINO",
                line = "Baja por la rejilla (▼) al túnel y escóndete en cajas o entre la gente.",
                badge = "TO",
                accentArgb = 0xFFEC4899
            ),
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "Si los guardias te ven te avientan botellas. ¡Activa la Palanca y busca el Pase VIP!",
                badge = "PI",
                accentArgb = 0xFFFACC15
            )
        )
        LevelId.LA_LLORONA -> listOf(
            CinematicBeat(
                speaker = "LA LLORONA",
                line = "¡Ayyy mis hijos...! ¿Qué hacen despiertos a medianoche?",
                badge = "LL",
                accentArgb = 0xFF0D9488
            ),
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "¡Solo veníamos por tacos de madrugada! ¡Usa ESC contra el lamento!",
                badge = "PI",
                accentArgb = 0xFF38BDF8
            )
        )
        LevelId.CHARRO_NEGRO -> listOf(
            CinematicBeat(
                speaker = "CHARRO NEGRO",
                line = "En este camino nadie cruza de noche sin pagar su deuda...",
                badge = "CN",
                accentArgb = 0xFFF97316
            ),
            CinematicBeat(
                speaker = "TOCINO",
                line = "¡Haz parry en las monedas rosas y esquiva ese sombrero!",
                badge = "TO",
                accentArgb = 0xFFFBBF24
            )
        )
        LevelId.DUELO_SEPTIEMBRE -> listOf(
            CinematicBeat(
                speaker = "PINGÜINO",
                line = "¡Tocino! ¡Perdimos la partida de Free Fire por tu culpa! ¡No me reviviste!",
                badge = "PI",
                accentArgb = 0xFF16A34A
            ),
            CinematicBeat(
                speaker = "TOCINO",
                line = "¡Oye, tranquilo! ¡No era para que me soltaras ese golpe en pleno 15 de Septiembre!",
                badge = "TO",
                accentArgb = 0xFFDC2626
            ),
            CinematicBeat(
                speaker = "EL BARRIO",
                line = "¡Ayy papá! ¡Se armó la revancha con sartenes y guantes de broma en el kiosco!",
                badge = "MX",
                accentArgb = 0xFFFFC13B
            )
        )
    }

    fun storeBeats(): List<CinematicBeat> = listOf(
        CinematicBeat(
            speaker = "PINGÜINO",
            line = "¡Llegamos a la tiendita! ¡Una Coca-Cola helada, por favor!",
            badge = "PI",
            accentArgb = 0xFF39C5BB
        ),
        CinematicBeat(
            speaker = "TIENDITA",
            line = "¡Listo! Aquí tienen su Coca-Cola bien fría y su cambio.",
            badge = "🥤",
            accentArgb = 0xFFE63946
        ),
        CinematicBeat(
            speaker = "TOCINO",
            line = "¡Ya se escuchan las motos otra vez! ¡A toda velocidad a casa!",
            badge = "TO",
            accentArgb = 0xFFFFC13B
        )
    )

    fun victoryCaption(level: LevelId): String = when (level) {
        LevelId.TAQUEROS -> "¡Don Chuy sacó bandera blanca! Ya no habrá tacos dorados hoy."
        LevelId.MAMA_TOPE -> "¡Olga resbaló en una burbuja! ¡A lavar los trastes después!"
        LevelId.CHATALIXIS -> "¡Chata se sentó feliz a mover la colita! ¡Escaparon!"
        LevelId.PIROTECNIA -> "¡Gran final de fuegos artificiales en la plaza!"
        LevelId.TIENDITA -> "¡Llegaron a salvo a casa con la Coca-Cola helada!"
        LevelId.HORMIGAS -> "¡La Reina Hormiga se metió corriendo a su hormiguero!"
        LevelId.ABUELITA_MALICE -> "¡Por fin barrieron todo! Abuelita Malice guardó la escoba."
        LevelId.CLUB_MAMITAS -> "¡Infiltración completada! Entraron sin que ningún guardia los atrapara."
        LevelId.LA_LLORONA -> "¡La Llorona regresó entre la niebla hasta la próxima noche!"
        LevelId.CHARRO_NEGRO -> "¡El Charro Negro se quitó el sombrero ante su valentía!"
        LevelId.DUELO_SEPTIEMBRE -> "¡Hicieron las paces y fueron por elotes y pozole! ¡Viva México!"
    }
}

data class StoryChapter(
    val number: Int,
    val title: String,
    val place: String,
    val speaker: String,
    val badge: String,
    val dialogue: String,
    val subLine: String,
    val accentArgb: Long,
    val level: LevelId? = null,
    val bgRes: Int
)

object StoryChapters {
    val all: List<StoryChapter> = listOf(
        StoryChapter(
            number = 1,
            title = "El encargo de la Abuela",
            place = "Casa de la Abuela Rosita",
            speaker = "ABUELA ROSITA",
            badge = "AR",
            dialogue = "Mijos, aquí tienen $30. Vayan a la tortillería de la esquina, que está cerquita.",
            subLine = "Tocino y Pingüino vieron un letrero que decía «Tortillería El Fin del Mundo — 15 km»... y decidieron ir allá.",
            accentArgb = 0xFFEC4899,
            level = null,
            bgRes = com.example.R.drawable.img_mod_kitchen
        ),
        StoryChapter(
            number = 2,
            title = "Atajo por la Taquería",
            place = "La Taquería de Sol",
            speaker = "TOCINO",
            badge = "TO",
            dialogue = "¡Es que las tortillas de allá son más calientitas! Nomás pasamos rápido frente a Don Chuy...",
            subLine = "Don Chuy insistió en regalarles tacos dorados para el camino. ¡Defiéndanse!",
            accentArgb = 0xFFF04E45,
            level = LevelId.TAQUEROS,
            bgRes = com.example.R.drawable.img_mod_taqueria
        ),
        StoryChapter(
            number = 3,
            title = "Olga descubrió el plan",
            place = "Casa de Olga",
            speaker = "OLGA",
            badge = "OL",
            dialogue = "¿A dónde van si la tortillería está aquí enfrente? ¡Y encima no lavaron los trastes!",
            subLine = "Esquiven los topazos para seguir hacia la tortillería lejana.",
            accentArgb = 0xFF289F9A,
            level = LevelId.MAMA_TOPE,
            bgRes = com.example.R.drawable.img_mod_kitchen
        ),
        StoryChapter(
            number = 4,
            title = "La banqueta de Chata",
            place = "La Banqueta",
            speaker = "PINGÜINO",
            badge = "PI",
            dialogue = "¡Aguanta la servilleta! Chata olió el chicharrón que traíamos de antojo.",
            subLine = "Corran por la banqueta antes de que Chata les arrugue el dinero.",
            accentArgb = 0xFFA66B3F,
            level = LevelId.CHATALIXIS,
            bgRes = com.example.R.drawable.img_mod_street
        ),
        StoryChapter(
            number = 5,
            title = "Fiesta en el camino",
            place = "Plaza de la Pirotecnia",
            speaker = "NIÑOS",
            badge = "NI",
            dialogue = "¡Si quieren cruzar la plaza hacia la tortillería, entren a la batalla de chispitas!",
            subLine = "Reboten las chispas con su escudo y consigan cohetes para el tramo final.",
            accentArgb = 0xFFD946EF,
            level = LevelId.PIROTECNIA,
            bgRes = com.example.R.drawable.img_mod_pirotecnia
        ),
        StoryChapter(
            number = 6,
            title = "¡Emboscada gigante!",
            place = "El Hormiguero",
            speaker = "REINA HORMIGA",
            badge = "RH",
            dialogue = "¡Esos chavos van por tortillas recién hechas! ¡Que no crucen nuestro terreno!",
            subLine = "Usen la pirotecnia que consiguieron en la plaza contra las hormigas gigantes.",
            accentArgb = 0xFFD97706,
            level = LevelId.HORMIGAS,
            bgRes = com.example.R.drawable.img_hormigas
        ),
        StoryChapter(
            number = 7,
            title = "¡Tortillas y una Coca!",
            place = "Tortillería El Fin del Mundo",
            speaker = "TOCINO",
            badge = "TO",
            dialogue = "¡Lo logramos! Ya traemos el kilo de tortillas... ¡y de paso una Coca-Cola bien fría!",
            subLine = "Solo falta regresar a salvo esquivando a los de las motos. ¡Ya casi llegamos con la Abuela!",
            accentArgb = 0xFFE63946,
            level = LevelId.TIENDITA,
            bgRes = com.example.R.drawable.img_mod_tiendita
        ),
        StoryChapter(
            number = 8,
            title = "¡Llegaron las tortillas!",
            place = "Casa de la Abuela Rosita",
            speaker = "ABUELA ROSITA",
            badge = "AR",
            dialogue = "¿Tres horas para un kilo de tortillas? Bueno, al menos siguen calientitas... ¡y qué ricas!",
            subLine = "¡FIN DE LA HISTORIA! Tocino y Pingüino se sentaron a comer taquitos de sal con su abuela.",
            accentArgb = 0xFF16A34A,
            level = null,
            bgRes = com.example.R.drawable.img_mod_kitchen
        )
    )
}
