package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R

const val WORLD_W = 1280f
const val WORLD_H = 720f
const val WORLD_MAP_W = 5804f
const val GROUND_Y = 602f

enum class HeroKind(val label: String) {
    TOCINO("Tocino"),
    PINGUINO("Pingüino")
}

enum class CostumeKind(val label: String, val accentArgb: Long, val effectLabel: String) {
    CLASSIC("Clásico", 0xFFF04E45, "Estilo clásico del barrio"),
    HATSUNE_MIKU("Hatsune Miku", 0xFF39C5BB, "Notas cyan · +12% cadencia"),
    PUG("Pug", 0xFFD4A775, "Estrellitas doradas · +Escudo"),
    DINO_PAJAMA("Pijama Dino", 0xFF4CC97E, "Chispas dino · +Salto alto"),
    KASANE_TETO("Kasane Teto", 0xFFE63946, "Ondas rojas · +12% EX"),
    TANJIRO("Tanjiro", 0xFF16A34A, "Agua y Fuego · +15% daño"),
    TOKITO("Tokito", 0xFF06B6D4, "Respiración Niebla · +14% vel"),
    GOKU("Goku", 0xFFF97316, "Aura Super Saiyajin · +18% poder")
}

enum class GraphicsQuality(val label: String) {
    LOW("Bajos"),
    MEDIUM("Medios"),
    HIGH("Altos")
}

enum class PowerUpKind(
    val title: String,
    val subtitle: String,
    val price: Int,
    val accentArgb: Long
) {
    EXTRA_HEART("+1 Vida Extra", "Empiezas con 5 corazones", 50, 0xFFF04E45),
    TURBO_SHIELD("Escudo Turbo", "Recarga rápida y resiste más", 65, 0xFF1F9D97),
    RAPID_FIRE("Tiro Picante", "Disparas 25% más rápido", 80, 0xFFFFB703),
    SUPER_START("Super Inicial", "Arrancas con 50% de barra EX", 95, 0xFFE85D9C)
}

enum class LevelId(
    val index: Int,
    val title: String,
    val bossName: String,
    val placeName: String,
    val tag: String,
    val stars: Int,
    @DrawableRes val bgRes: Int,
    val isChase: Boolean = false,
    val isErrand: Boolean = false,
    val isNightOnly: Boolean = false,
    val isInfiltration: Boolean = false
) {
    TAQUEROS(
        index = 0,
        title = "Te dije que dorados ya no",
        bossName = "Don Chuy y los Taqueros",
        placeName = "La Taquería",
        tag = "TAQUERÍA",
        stars = 1,
        bgRes = R.drawable.img_mod_taqueria,
        isChase = false
    ),
    MAMA_TOPE(
        index = 1,
        title = "Por no lavar los trastes",
        bossName = "Olga y su Tope",
        placeName = "Casa de Olga",
        tag = "CASA",
        stars = 2,
        bgRes = R.drawable.img_mod_kitchen,
        isChase = false
    ),
    CHATALIXIS(
        index = 2,
        title = "Chatalixis",
        bossName = "Chata el Bóxer",
        placeName = "La Banqueta",
        tag = "CALLE",
        stars = 3,
        bgRes = R.drawable.img_mod_street,
        isChase = true
    ),
    PIROTECNIA(
        index = 3,
        title = "¡Cuidado con las chispas!",
        bossName = "Niños de la Pirotecnia",
        placeName = "Plaza de la Pirotecnia",
        tag = "PLAZA",
        stars = 3,
        bgRes = R.drawable.img_mod_pirotecnia,
        isChase = false
    ),
    TIENDITA(
        index = 4,
        title = "¡Por la Coca-Cola!",
        bossName = "Los de las Motos",
        placeName = "La Tiendita",
        tag = "TIENDITA",
        stars = 3,
        bgRes = R.drawable.img_mod_tiendita,
        isChase = true,
        isErrand = true
    ),
    HORMIGAS(
        index = 5,
        title = "¡Pirotecnia contra hormigas!",
        bossName = "Reina Hormiga Gigante",
        placeName = "El Hormiguero",
        tag = "HORMIGUERO",
        stars = 3,
        bgRes = R.drawable.img_hormigas,
        isChase = false
    ),
    ABUELITA_MALICE(
        index = 6,
        title = "¡A barrer bien!",
        bossName = "Abuelita Malice",
        placeName = "Patio de la Abuela",
        tag = "MALICE",
        stars = 3,
        bgRes = R.drawable.img_abuelita_malice,
        isChase = true
    ),
    CLUB_MAMITAS(
        index = 7,
        title = "Infiltración VIP",
        bossName = "Guardias y Túneles",
        placeName = "Mamitas Puebla",
        tag = "CLUB VIP",
        stars = 3,
        bgRes = R.drawable.img_club_mamitas,
        isChase = false,
        isInfiltration = true
    ),
    LA_LLORONA(
        index = 8,
        title = "¡Ay, mis hijos!",
        bossName = "La Llorona",
        placeName = "Río de las Ánimas",
        tag = "LLORONA",
        stars = 3,
        bgRes = R.drawable.img_llorona,
        isChase = false,
        isNightOnly = true
    ),
    CHARRO_NEGRO(
        index = 9,
        title = "Deuda de medianoche",
        bossName = "El Charro Negro",
        placeName = "Camino del Diablo",
        tag = "CHARRO",
        stars = 3,
        bgRes = R.drawable.img_charro_negro,
        isChase = false,
        isNightOnly = true
    ),
    DUELO_SEPTIEMBRE(
        index = 10,
        title = "¡15 de Septiembre!",
        bossName = "Revancha de Free Fire",
        placeName = "Kiosco Tricolor",
        tag = "15 SEP",
        stars = 3,
        bgRes = R.drawable.img_septiembre_duel,
        isChase = false
    );

    fun next(): LevelId? = entries.getOrNull(index + 1)
}

enum class ErrandStage {
    OUTBOUND,
    BUYING,
    RETURN
}

enum class ScreenRoute {
    SPLASH,
    TITLE,
    WORLD,
    STORY,
    PLAYING
}

enum class GamePhase {
    INTRO,
    ACTIVE,
    STORE_CINEMATIC,
    PAUSED,
    BOSS_DEFEAT_CINEMATIC,
    VICTORY,
    DEFEAT
}

enum class RankGrade(val label: String) {
    S("S"),
    A_PLUS("A+"),
    A("A"),
    B("B"),
    C("C");

    companion object {
        fun from(hpLeft: Int, maxHp: Int, timeSec: Float, parries: Int): RankGrade {
            val score = (if (hpLeft >= maxHp) 3 else hpLeft) +
                (if (timeSec < 78f) 2 else if (timeSec < 115f) 1 else 0) +
                (if (parries >= 3) 2 else if (parries >= 1) 1 else 0)
            return when {
                score >= 6 -> S
                score >= 5 -> A_PLUS
                score >= 4 -> A
                score >= 3 -> B
                else -> C
            }
        }
    }
}

@Immutable
data class LevelRecord(
    val cleared: Boolean = false,
    val bestRank: String? = null,
    val bestTimeSec: Float = 0f
)

data class InputState(
    val moveX: Float = 0f,
    val duck: Boolean = false,
    val jumpHeld: Boolean = false,
    val jumpPressed: Boolean = false,
    val shootHeld: Boolean = false,
    val shieldHeld: Boolean = false,
    val dashPressed: Boolean = false,
    val exPressed: Boolean = false
)

enum class BulletKind {
    PEPPER,
    ICICLE,
    PARTNER_DOT,
    EX_BACON_WAVE,
    EX_SNOWBALL,
    SPARKLER_SHOT,
    EX_FIREWORK
}

data class PlayerBullet(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val damage: Float,
    val kind: BulletKind,
    val life: Float = 2.5f
)

enum class HazardKind {
    // Taqueros
    TACO_DORADO,
    SALSA_DROP_RED,
    SALSA_DROP_GREEN,
    LIME_PINK,
    RADISH_PINK,
    TROMPO_DASH,
    VOLCANO_FLAME,
    CHILE_WAVE,
    SPATULA_BOOMERANG,
    // Olga con Tope
    TOPE_BOOMERANG,
    PLATE_SLIDE,
    SOAP_BUBBLE_PINK,
    SPONGE_BOUNCE,
    TOPE_LID_FALL,
    SHOCKWAVE_FOAM,
    FLYING_CUP,
    SOAP_JET,
    // Chata (Chatalixis)
    CRATE_OBSTACLE,
    FLOWERPOT,
    CLOTHESLINE_LOW,
    BONE_PINK,
    BALL_PINK,
    BARK_RING,
    DROOL_GLOB,
    CHEWED_SLIPPER,
    // Plaza de la Pirotecnia (Niños con chispas)
    SPARK_ARC,
    PINWHEEL_ROLL,
    ROCKET_VOLLEY,
    FIREWORK_PINK,
    FOUNTAIN_BURST,
    CRACKER_RAIN,
    // La Tiendita (¡Por la Coca-Cola! - Los de las Motos)
    TRAFFIC_CONE,
    SPEED_BUMP,
    ROLLING_TIRE,
    EXHAUST_CLOUD,
    GRAB_WRENCH,
    SODA_CAP_PINK,
    MOTO_RUSH,
    // El Hormiguero (Reina Hormiga Gigante)
    ANT_MARCHER,
    ANT_ACID_DROP,
    SUGAR_CUBE_PINK,
    ANT_LEAP,
    ANT_DIRT_WAVE,
    // Abuelita Malice (¡A barrer bien!)
    CHANCLA_SPIN,
    MOP_BUCKET,
    DUST_BUNNY,
    BROOM_SWEEP,
    SOAP_BAR_PINK,
    // La Llorona (Noche)
    GHOST_TEAR,
    LLORONA_WAIL,
    SOUL_LANTERN_PINK,
    MIST_WAVE,
    // El Charro Negro (Noche)
    CURSED_COIN_PINK,
    CHARRO_WHIP,
    FIRE_HOOF_WAVE,
    SOMBRERO_BOOMERANG,
    // Club Nocturno Mamitas Puebla (Infiltración)
    FALLING_BOTTLE,
    STEAM_JET,
    // 15 de Septiembre (Revancha de Free Fire: Tocino vs Pingüino)
    FREEFIRE_PAN,
    CARTOON_PUNCH,
    CONTROLLER_PINK,
    TRICOLOR_CONF_WAVE
}

const val CLUB_MAIN_FLOOR_Y = 516f
const val CLUB_TUNNEL_FLOOR_Y = 674f
const val CLUB_SLAB_BOTTOM_Y = 562f
const val CLUB_TOTAL_LENGTH = 4680f

data class ClubGuard(
    val id: Int,
    var x: Float,
    val floorY: Float = CLUB_MAIN_FLOOR_Y,
    val minX: Float,
    val maxX: Float,
    var speed: Float,
    var facing: Float = -1f,
    val beamRange: Float = 265f,
    var alertTimer: Float = 0f,
    var alertLevel: Float = 0f,
    var throwWindupTimer: Float = 0f,
    var throwCooldown: Float = 0f
)

data class ClubCrowdZone(
    val x: Float,
    val width: Float,
    val seed: Int
)

data class ClubTunnelZone(
    val x: Float,
    val width: Float,
    val label: String
)

data class ClubLadder(
    val x: Float,
    val width: Float = 86f,
    val label: String = "TÚNEL"
)

data class ClubPlatform(
    val x: Float,
    val width: Float,
    val topY: Float,
    val style: String = "WOOD"
)

data class ClubCrate(
    val x: Float,
    val width: Float = 94f,
    val height: Float = 76f
)

data class ClubSteamVent(
    val x: Float,
    val period: Float = 3.6f,
    val phaseOffset: Float = 0f
)

data class ClubRoomDef(
    val startX: Float,
    val endX: Float,
    val title: String
)

data class ClubInfiltrationState(
    var worldX: Float = 175f,
    val totalLength: Float = CLUB_TOTAL_LENGTH,
    var hasVipPass: Boolean = false,
    var vipPassX: Float = 3300f,
    var vipPassY: Float = 418f,
    var hasTunnelLever: Boolean = false,
    var leverX: Float = 2170f,
    var leverY: Float = 394f,
    var hiddenInCrowd: Boolean = false,
    var hiddenBehindCrate: Boolean = false,
    var insideTunnel: Boolean = false,
    var onLadder: Boolean = false,
    var stealthAlert: Float = 0f,
    var hatchOpenProgress: Float = 0f,
    var bottleTimer: Float = 0f,
    var steamTimer: Float = 0f,
    val lockedAlleyGateX: Float = 690f,
    val blastHatchX: Float = 3860f,
    val exitDoorX: Float = 4420f,
    val guards: MutableList<ClubGuard> = mutableListOf(),
    val rooms: List<ClubRoomDef> = listOf(
        ClubRoomDef(0f, 720f, "CALLEJÓN DE ACCESO"),
        ClubRoomDef(720f, 1580f, "GUARDARROPA"),
        ClubRoomDef(1580f, 2720f, "SALÓN VIP"),
        ClubRoomDef(2720f, 3720f, "BODEGA DE CONTROL"),
        ClubRoomDef(3720f, CLUB_TOTAL_LENGTH, "CORREDOR SECRETO")
    ),
    val ladders: List<ClubLadder> = listOf(
        ClubLadder(x = 455f, width = 92f, label = "BAJAR"),
        ClubLadder(x = 800f, width = 92f, label = "SUBIR"),
        ClubLadder(x = 1445f, width = 90f, label = "TÚNEL"),
        ClubLadder(x = 2565f, width = 90f, label = "TÚNEL"),
        ClubLadder(x = 2805f, width = 90f, label = "TÚNEL"),
        ClubLadder(x = 3560f, width = 90f, label = "TÚNEL"),
        ClubLadder(x = 4035f, width = 90f, label = "SUBIR")
    ),
    val crates: List<ClubCrate> = listOf(
        ClubCrate(x = 965f, width = 96f, height = 74f),
        ClubCrate(x = 1280f, width = 104f, height = 82f),
        ClubCrate(x = 1855f, width = 92f, height = 66f),
        ClubCrate(x = 2985f, width = 96f, height = 62f),
        ClubCrate(x = 3420f, width = 92f, height = 78f),
        ClubCrate(x = 4180f, width = 92f, height = 72f)
    ),
    val platforms: List<ClubPlatform> = listOf(
        ClubPlatform(x = 1975f, width = 385f, topY = 394f, style = "CATWALK"),
        ClubPlatform(x = 3125f, width = 345f, topY = 418f, style = "PIPE")
    ),
    val crowdZones: List<ClubCrowdZone> = listOf(
        ClubCrowdZone(x = 1650f, width = 200f, seed = 1),
        ClubCrowdZone(x = 2295f, width = 235f, seed = 2)
    ),
    val tunnelZones: List<ClubTunnelZone> = listOf(
        ClubTunnelZone(x = 390f, width = 4140f, label = "DUCTOS SUBTERRÁNEOS")
    ),
    val steamVents: List<ClubSteamVent> = listOf(
        ClubSteamVent(x = 1150f, period = 3.5f, phaseOffset = 0.0f),
        ClubSteamVent(x = 2080f, period = 3.9f, phaseOffset = 1.2f),
        ClubSteamVent(x = 3210f, period = 3.4f, phaseOffset = 2.1f)
    )
)

data class Hazard(
    val id: Long,
    val kind: HazardKind,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val width: Float,
    val height: Float,
    val parryable: Boolean = false,
    var rotation: Float = 0f,
    var rotSpeed: Float = 0f,
    var age: Float = 0f,
    var maxAge: Float = 8f,
    var returning: Boolean = false,
    var bouncesLeft: Int = 0,
    var telegraphTime: Float = 0f
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var colorArgb: Long,
    var age: Float = 0f,
    var maxAge: Float = 0.45f,
    val gravity: Float = 260f,
    val outline: Boolean = false
)

data class FloatingText(
    val text: String,
    var x: Float,
    var y: Float,
    val colorArgb: Long,
    var age: Float = 0f,
    val maxAge: Float = 0.7f
)

data class PlayerState(
    var x: Float = 250f,
    var y: Float = GROUND_Y,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var onGround: Boolean = true,
    var ducking: Boolean = false,
    var facing: Float = 1f,
    var hp: Int = 4,
    var maxHp: Int = 4,
    var invulnTimer: Float = 0f,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var dashDir: Float = 1f,
    var fireCooldown: Float = 0f,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var parryWindowTimer: Float = 0f,
    var canParryMidAir: Boolean = false,
    var shieldActive: Boolean = false,
    var shieldEnergy: Float = 100f,
    var shieldBreakTimer: Float = 0f,
    var shieldFlashTimer: Float = 0f,
    var landSquashTimer: Float = 0f,
    var superMeter: Float = 0f,
    var animTime: Float = 0f,
    var swapPuffTimer: Float = 0f,
    var partnerX: Float = 185f,
    var partnerY: Float = GROUND_Y,
    var partnerVx: Float = 0f,
    var partnerVy: Float = 0f,
    var partnerOnGround: Boolean = true,
    var partnerFacing: Float = 1f,
    var partnerDucking: Boolean = false,
    var partnerShieldActive: Boolean = false,
    var partnerHp: Int = 4,
    var partnerMaxHp: Int = 4,
    var partnerInvulnTimer: Float = 0f,
    var partnerJumpCooldown: Float = 0f,
    var partnerMoveTargetX: Float = 195f,
    var partnerMoveTimer: Float = 0f,
    var partnerFireTimer: Float = 0f,
    var leader: HeroKind = HeroKind.TOCINO,
    var jumpStretchTimer: Float = 0f,
    var trailX1: Float = 250f,
    var trailY1: Float = GROUND_Y,
    var trailX2: Float = 250f,
    var trailY2: Float = GROUND_Y,
    // Timed snack buffs from La Tiendita Mexicana
    var buffSpeedTimer: Float = 0f,
    var buffJumpTimer: Float = 0f,
    var buffDamageTimer: Float = 0f,
    var buffInvulnTimer: Float = 0f,
    var activeBuffLabel: String = ""
)

data class BossState(
    var x: Float = 1020f,
    var y: Float = GROUND_Y,
    var baseX: Float = 1020f,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var phaseTwo: Boolean = false,
    var phaseNumber: Int = 1,
    var hitFlash: Float = 0f,
    var attackTimer: Float = 1.1f,
    var attackStep: Int = 0,
    var animTime: Float = 0f,
    var telegraphTimer: Float = 0f,
    var telegraphLabel: String = "",
    var slamming: Boolean = false,
    var slamTargetX: Float = 480f,
    var apprenticeX: Float = 1130f,
    var apprenticeVisible: Boolean = false,
    var phaseBurstTimer: Float = 0f,
    var defeatProgress: Float = 0f,
    // Chata boxer chase state
    var dogChaseX: Float = 150f,
    var dogLungeTimer: Float = 0f,
    var dogStunTimer: Float = 0f,
    var dogMouthOpen: Float = 0f,
    var dogLunging: Boolean = false,
    // Tiendita motorcycle chase & errand state
    var errandStage: ErrandStage = ErrandStage.OUTBOUND,
    var money: Int = 50,
    val maxMoney: Int = 50,
    var hasCocaCola: Boolean = false,
    var storeCinematicProgress: Float = 0f,
    var motoWheelie: Float = 0f
)

data class GameSnapshot(
    val level: LevelId = LevelId.TAQUEROS,
    val phase: GamePhase = GamePhase.INTRO,
    val leader: HeroKind = HeroKind.TOCINO,
    val hp: Int = 4,
    val maxHp: Int = 4,
    val superMeter: Float = 0f,
    val shieldEnergy: Float = 100f,
    val shieldBroken: Boolean = false,
    val bossHpRatio: Float = 1f,
    val chaseProgress: Float = 0f,
    val errandStage: ErrandStage = ErrandStage.OUTBOUND,
    val money: Int = 50,
    val hasCocaCola: Boolean = false,
    val storeCinematicProgress: Float = 0f,
    val phaseTwo: Boolean = false,
    val phaseNumber: Int = 1,
    val bossDefeatProgress: Float = 0f,
    val elapsedSec: Float = 0f,
    val parries: Int = 0,
    val rank: RankGrade = RankGrade.A,
    val introProgress: Float = 0f,
    val frameTick: Long = 0L,
    val clubHasVipPass: Boolean = false,
    val clubHasLever: Boolean = false,
    val clubHidden: Boolean = false,
    val clubInTunnel: Boolean = false,
    val clubAlert: Float = 0f,
    val partnerHp: Int = 4,
    val partnerMaxHp: Int = 4,
    val partnerAlive: Boolean = true,
    val activeBuffLabel: String = ""
)
