package com.example.game

import android.content.Context

class GameRepository(context: Context) {
    private val prefs = context.getSharedPreferences("tocino_pinguino_prefs", Context.MODE_PRIVATE)

    init {
        if (!prefs.getBoolean("manual_fire_default_v2", false)) {
            prefs.edit()
                .putBoolean("auto_fire", false)
                .putBoolean("manual_fire_default_v2", true)
                .apply()
        }
    }

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var musicEnabled: Boolean
        get() = prefs.getBoolean("music_enabled", true)
        set(value) = prefs.edit().putBoolean("music_enabled", value).apply()

    var autoFireEnabled: Boolean
        get() = prefs.getBoolean("auto_fire", false)
        set(value) = prefs.edit().putBoolean("auto_fire", value).apply()

    var largeControls: Boolean
        get() = prefs.getBoolean("large_controls", true)
        set(value) = prefs.edit().putBoolean("large_controls", value).apply()

    var graphicsQuality: GraphicsQuality
        get() = runCatching {
            GraphicsQuality.valueOf(prefs.getString("graphics_quality", "HIGH") ?: "HIGH")
        }.getOrDefault(GraphicsQuality.HIGH)
        set(value) = prefs.edit().putString("graphics_quality", value.name).apply()

    var preferredHero: HeroKind
        get() = if (prefs.getString("hero", "TOCINO") == "PINGUINO") HeroKind.PINGUINO else HeroKind.TOCINO
        set(value) = prefs.edit().putString("hero", value.name).apply()

    var tocinoCostume: CostumeKind
        get() = runCatching {
            CostumeKind.valueOf(prefs.getString("costume_tocino", "CLASSIC") ?: "CLASSIC")
        }.getOrDefault(CostumeKind.CLASSIC)
        set(value) = prefs.edit().putString("costume_tocino", value.name).apply()

    var pinguinoCostume: CostumeKind
        get() = runCatching {
            CostumeKind.valueOf(prefs.getString("costume_pinguino", "CLASSIC") ?: "CLASSIC")
        }.getOrDefault(CostumeKind.CLASSIC)
        set(value) = prefs.edit().putString("costume_pinguino", value.name).apply()

    var playerName: String
        get() = (prefs.getString("player_name", "Tocino") ?: "Tocino").ifBlank { "Tocino" }
        set(value) = prefs.edit().putString("player_name", value.trim().take(18).ifBlank { "Tocino" }).apply()

    var player2Name: String
        get() = (prefs.getString("player2_name", "Pingüino") ?: "Pingüino").ifBlank { "Pingüino" }
        set(value) = prefs.edit().putString("player2_name", value.trim().take(18).ifBlank { "Pingüino" }).apply()

    var localMultiplayer: Boolean
        get() = prefs.getBoolean("local_multiplayer", false)
        set(value) = prefs.edit().putBoolean("local_multiplayer", value).apply()

    var coins: Int
        get() = prefs.getInt("coins", 60)
        set(value) = prefs.edit().putInt("coins", value.coerceAtLeast(0)).apply()

    var ownedPowers: Set<PowerUpKind>
        get() = (prefs.getStringSet("owned_powers", emptySet()) ?: emptySet())
            .mapNotNull { name -> runCatching { PowerUpKind.valueOf(name) }.getOrNull() }
            .toSet()
        set(value) = prefs.edit().putStringSet("owned_powers", value.map { it.name }.toSet()).apply()

    var equippedPowers: Set<PowerUpKind>
        get() = (prefs.getStringSet("equipped_powers", emptySet()) ?: emptySet())
            .mapNotNull { name -> runCatching { PowerUpKind.valueOf(name) }.getOrNull() }
            .toSet()
        set(value) = prefs.edit().putStringSet("equipped_powers", value.map { it.name }.toSet()).apply()

    var storyChapterIndex: Int
        get() = prefs.getInt("story_chapter_index", 0)
        set(value) = prefs.edit().putInt("story_chapter_index", value.coerceAtLeast(0)).apply()

    var storyCompleted: Boolean
        get() = prefs.getBoolean("story_completed", false)
        set(value) = prefs.edit().putBoolean("story_completed", value).apply()

    var gameHour: Float
        get() = prefs.getFloat("game_hour", 16.5f).coerceIn(0f, 23.95f)
        set(value) = prefs.edit().putFloat("game_hour", ((value % 24f) + 24f) % 24f).apply()

    var autoClock: Boolean
        get() = prefs.getBoolean("auto_clock", true)
        set(value) = prefs.edit().putBoolean("auto_clock", value).apply()

    fun getSnackInventory(): Map<SnackKind, Int> =
        SnackKind.entries.associateWith { prefs.getInt("snack_${it.name}", 0).coerceAtLeast(0) }

    fun setSnackCount(snack: SnackKind, count: Int) {
        prefs.edit().putInt("snack_${snack.name}", count.coerceAtLeast(0)).apply()
    }

    var claimedNpcGifts: Set<String>
        get() = prefs.getStringSet("claimed_npc_gifts", emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet("claimed_npc_gifts", value).apply()

    fun completeStoryReward(): Int {
        val reward = if (storyCompleted) 40 else 120
        storyCompleted = true
        coins += reward
        return reward
    }

    fun getRecord(level: LevelId): LevelRecord {
        val prefix = "lvl_${level.name}"
        val cleared = prefs.getBoolean("${prefix}_cleared", false)
        val rank = prefs.getString("${prefix}_rank", null)
        val time = prefs.getFloat("${prefix}_time", 0f)
        return LevelRecord(cleared = cleared, bestRank = rank, bestTimeSec = time)
    }

    fun getAllRecords(): Map<LevelId, LevelRecord> =
        LevelId.entries.associateWith { getRecord(it) }

    fun saveVictory(level: LevelId, rank: RankGrade, timeSec: Float): Int {
        val prev = getRecord(level)
        val prefix = "lvl_${level.name}"
        val betterRank = prev.bestRank == null || rankValue(rank.label) >= rankValue(prev.bestRank)
        val betterTime = prev.bestTimeSec <= 0f || timeSec < prev.bestTimeSec
        val reward = 40 + when (rank) {
            RankGrade.S -> 30
            RankGrade.A_PLUS -> 20
            RankGrade.A -> 10
            else -> 0
        }
        coins += reward
        prefs.edit()
            .putBoolean("${prefix}_cleared", true)
            .putString("${prefix}_rank", if (betterRank) rank.label else prev.bestRank)
            .putFloat("${prefix}_time", if (betterTime) timeSec else prev.bestTimeSec)
            .apply()
        return reward
    }

    private fun rankValue(label: String): Int = when (label) {
        "S" -> 5
        "A+" -> 4
        "A" -> 3
        "B" -> 2
        "C" -> 1
        else -> 0
    }
}
