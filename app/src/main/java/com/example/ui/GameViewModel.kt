package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.game.CostumeKind
import com.example.game.GameEngine
import com.example.game.GameRepository
import com.example.game.GameSnapshot
import com.example.game.GraphicsQuality
import com.example.game.HeroKind
import com.example.game.InputState
import com.example.game.LanMultiplayerManager
import com.example.game.LanSessionState
import com.example.game.LevelId
import com.example.game.LevelRecord
import com.example.game.MusicPlayer
import com.example.game.MusicTrack
import com.example.game.PowerUpKind
import com.example.game.RemotePlayerState
import com.example.game.RetroAudio
import com.example.game.ScreenRoute
import com.example.game.SnackKind
import com.example.game.StoryChapters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppUiState(
    val route: ScreenRoute = ScreenRoute.SPLASH,
    val selectedHero: HeroKind = HeroKind.TOCINO,
    val tocinoCostume: CostumeKind = CostumeKind.CLASSIC,
    val pinguinoCostume: CostumeKind = CostumeKind.CLASSIC,
    val playerName: String = "Tocino",
    val player2Name: String = "Pingüino",
    val localMultiplayer: Boolean = false,
    val coins: Int = 60,
    val ownedPowers: Set<PowerUpKind> = emptySet(),
    val equippedPowers: Set<PowerUpKind> = emptySet(),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val largeControls: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val records: Map<LevelId, LevelRecord> = emptyMap(),
    val storyChapterIndex: Int = 0,
    val storyCompleted: Boolean = false,
    val inStoryMode: Boolean = false,
    val gameHour: Float = 16.5f,
    val autoClock: Boolean = true,
    val snackInventory: Map<SnackKind, Int> = emptyMap(),
    val claimedNpcGifts: Set<String> = emptySet(),
    val snapshot: GameSnapshot = GameSnapshot()
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = GameRepository(application)
    val audio = RetroAudio().apply { enabled = repo.soundEnabled }
    val music = MusicPlayer().apply {
        enabled = repo.musicEnabled
    }

    private val _uiState = MutableStateFlow(
        AppUiState(
            selectedHero = repo.preferredHero,
            tocinoCostume = repo.tocinoCostume,
            pinguinoCostume = repo.pinguinoCostume,
            playerName = repo.playerName,
            player2Name = repo.player2Name,
            localMultiplayer = repo.localMultiplayer,
            coins = repo.coins,
            ownedPowers = repo.ownedPowers,
            equippedPowers = repo.equippedPowers,
            soundEnabled = repo.soundEnabled,
            musicEnabled = repo.musicEnabled,
            largeControls = repo.largeControls,
            graphicsQuality = repo.graphicsQuality,
            records = repo.getAllRecords(),
            storyChapterIndex = repo.storyChapterIndex,
            storyCompleted = repo.storyCompleted,
            gameHour = repo.gameHour,
            autoClock = repo.autoClock,
            snackInventory = repo.getSnackInventory(),
            claimedNpcGifts = repo.claimedNpcGifts
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    val lanManager = LanMultiplayerManager(
        onRemoteStartLevel = { lvl ->
            if (_uiState.value.route != ScreenRoute.PLAYING || engine.level != lvl) {
                startLevel(lvl, broadcast = false)
            }
        },
        onRemoteReturnWorld = {
            music.stop()
            _uiState.update { it.copy(route = ScreenRoute.WORLD) }
        }
    )
    val lanState: StateFlow<LanSessionState> = lanManager.state

    val engine: GameEngine = GameEngine(audio = audio) { level, won, rank, timeSec, _ ->
        if (won) {
            repo.saveVictory(level, rank, timeSec)
            val s = _uiState.value
            var nextChapter = s.storyChapterIndex
            if (s.inStoryMode) {
                val matchedIdx = StoryChapters.all.indexOfFirst { it.level == level }
                if (matchedIdx >= 0 && matchedIdx + 1 <= StoryChapters.all.lastIndex) {
                    nextChapter = maxOf(nextChapter, matchedIdx + 1)
                    repo.storyChapterIndex = nextChapter
                }
            }
            _uiState.update {
                it.copy(
                    records = repo.getAllRecords(),
                    coins = repo.coins,
                    storyChapterIndex = nextChapter
                )
            }
        }
    }

    @Volatile
    var currentInput: InputState = InputState()

    @Volatile
    private var latchedJumpPress = false
    @Volatile
    private var latchedDashPress = false
    @Volatile
    private var latchedExPress = false

    fun updateInput(input: InputState) {
        if (input.jumpPressed && !currentInput.jumpPressed) latchedJumpPress = true
        if (input.dashPressed && !currentInput.dashPressed) latchedDashPress = true
        if (input.exPressed && !currentInput.exPressed) latchedExPress = true
        currentInput = input
    }

    fun finishSplash() {
        if (_uiState.value.route == ScreenRoute.SPLASH) {
            music.stop()
            _uiState.update { it.copy(route = ScreenRoute.TITLE) }
        }
    }

    fun openWorld(broadcast: Boolean = true) {
        music.stop()
        _uiState.update { it.copy(route = ScreenRoute.WORLD, inStoryMode = false) }
        if (broadcast) lanManager.sendReturnWorld()
    }

    fun setGameHour(hour: Float) {
        val wrapped = ((hour % 24f) + 24f) % 24f
        repo.gameHour = wrapped
        _uiState.update { it.copy(gameHour = wrapped) }
    }

    fun toggleAutoClock() {
        val next = !_uiState.value.autoClock
        repo.autoClock = next
        _uiState.update { it.copy(autoClock = next) }
        audio.playSwap()
    }

    private var clockSaveAccum = 0f
    fun advanceClock(dt: Float) {
        if (!_uiState.value.autoClock) return
        // Smooth lively pace: 1 full in-game hour every ~14 real seconds!
        val nextHour = (((_uiState.value.gameHour + dt / 14f) % 24f) + 24f) % 24f
        _uiState.update { it.copy(gameHour = nextHour) }
        clockSaveAccum += dt
        if (clockSaveAccum > 5f) {
            repo.gameHour = nextHour
            clockSaveAccum = 0f
        }
    }

    fun openStory() {
        music.stop()
        _uiState.update { it.copy(route = ScreenRoute.STORY) }
    }

    fun selectStoryChapter(index: Int) {
        val safe = index.coerceIn(0, StoryChapters.all.lastIndex)
        repo.storyChapterIndex = safe
        _uiState.update { it.copy(storyChapterIndex = safe) }
        audio.playSwap()
    }

    fun advanceStoryNarrative() {
        val next = (_uiState.value.storyChapterIndex + 1).coerceIn(0, StoryChapters.all.lastIndex)
        repo.storyChapterIndex = next
        _uiState.update { it.copy(storyChapterIndex = next) }
        audio.playSwap()
    }

    fun playStoryChapter(level: LevelId) {
        _uiState.update { it.copy(inStoryMode = true) }
        startLevel(level, broadcast = false)
    }

    fun claimStoryReward() {
        repo.completeStoryReward()
        _uiState.update {
            it.copy(
                coins = repo.coins,
                storyCompleted = repo.storyCompleted
            )
        }
        audio.playVictory()
    }

    fun replayStory() {
        repo.storyChapterIndex = 0
        _uiState.update { it.copy(storyChapterIndex = 0) }
        audio.playSwap()
    }

    fun hostLanRoom() = lanManager.hostRoom()
    fun joinLanRoom(ip: String) = lanManager.joinRoom(ip)
    fun disconnectLan() = lanManager.disconnect()

    fun broadcastWorldPosition(x: Float, y: Float, facing: Float, animTime: Float) {
        val s = _uiState.value
        val costume = if (s.selectedHero == HeroKind.TOCINO) s.tocinoCostume else s.pinguinoCostume
        lanManager.sendPlayerState(
            RemotePlayerState(
                name = s.playerName,
                hero = s.selectedHero,
                costume = costume,
                x = x,
                y = y,
                facing = facing,
                animTime = animTime,
                inWorld = true
            )
        )
    }

    fun goTitle() {
        music.stop()
        _uiState.update { it.copy(route = ScreenRoute.TITLE) }
    }

    fun selectHero(hero: HeroKind) {
        repo.preferredHero = hero
        _uiState.update { it.copy(selectedHero = hero) }
        audio.playSwap()
    }

    fun setCostume(hero: HeroKind, costume: CostumeKind) {
        if (hero == HeroKind.TOCINO) {
            repo.tocinoCostume = costume
            _uiState.update { it.copy(tocinoCostume = costume) }
        } else {
            repo.pinguinoCostume = costume
            _uiState.update { it.copy(pinguinoCostume = costume) }
        }
        audio.playSwap()
    }

    fun savePlayerNames(p1: String, p2: String) {
        repo.playerName = p1
        repo.player2Name = p2
        _uiState.update {
            it.copy(
                playerName = repo.playerName,
                player2Name = repo.player2Name
            )
        }
    }

    fun setLocalMultiplayer(enabled: Boolean) {
        repo.localMultiplayer = enabled
        _uiState.update { it.copy(localMultiplayer = enabled) }
        audio.playSwap()
    }

    fun buyPower(power: PowerUpKind) {
        if (power in repo.ownedPowers || repo.coins < power.price) return
        repo.coins -= power.price
        val nextOwned = repo.ownedPowers + power
        val nextEquipped = repo.equippedPowers + power
        repo.ownedPowers = nextOwned
        repo.equippedPowers = nextEquipped
        _uiState.update {
            it.copy(
                coins = repo.coins,
                ownedPowers = nextOwned,
                equippedPowers = nextEquipped
            )
        }
        audio.playVictory()
    }

    fun toggleEquipPower(power: PowerUpKind) {
        if (power !in repo.ownedPowers) return
        val next = if (power in repo.equippedPowers) repo.equippedPowers - power else repo.equippedPowers + power
        repo.equippedPowers = next
        _uiState.update { it.copy(equippedPowers = next) }
        audio.playSwap()
    }

    fun buySnack(snack: SnackKind) {
        if (repo.coins < snack.price) return
        repo.coins -= snack.price
        val current = _uiState.value.snackInventory[snack] ?: 0
        val nextCount = current + 1
        repo.setSnackCount(snack, nextCount)
        _uiState.update {
            it.copy(
                coins = repo.coins,
                snackInventory = repo.getSnackInventory()
            )
        }
        audio.playVictory()
    }

    fun useSnackInGame(snack: SnackKind) {
        val current = _uiState.value.snackInventory[snack] ?: 0
        if (current <= 0) return
        if (engine.consumeSnack(snack)) {
            repo.setSnackCount(snack, current - 1)
            _uiState.update {
                it.copy(
                    snackInventory = repo.getSnackInventory(),
                    snapshot = engine.snapshot()
                )
            }
        }
    }

    fun claimNpcGift(npcId: String, amount: Int) {
        if (amount <= 0 || npcId in repo.claimedNpcGifts) return
        repo.claimedNpcGifts = repo.claimedNpcGifts + npcId
        repo.coins += amount
        _uiState.update {
            it.copy(
                coins = repo.coins,
                claimedNpcGifts = repo.claimedNpcGifts
            )
        }
        audio.playVictory()
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        repo.soundEnabled = next
        audio.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun toggleMusic() {
        val next = !_uiState.value.musicEnabled
        repo.musicEnabled = next
        music.enabled = next
        if (next && _uiState.value.route == ScreenRoute.PLAYING) {
            music.playForLevel(engine.level)
        } else if (!next) {
            music.stop()
        }
        _uiState.update { it.copy(musicEnabled = next) }
    }

    fun setLargeControls(large: Boolean) {
        repo.largeControls = large
        _uiState.update { it.copy(largeControls = large) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        repo.graphicsQuality = quality
        _uiState.update { it.copy(graphicsQuality = quality) }
    }

    fun startLevel(level: LevelId, broadcast: Boolean = true) {
        currentInput = InputState()
        latchedJumpPress = false
        latchedDashPress = false
        latchedExPress = false
        val s = _uiState.value
        engine.startLevel(
            levelId = level,
            initialLeader = s.selectedHero,
            equippedPowers = s.equippedPowers,
            localRelayMode = s.localMultiplayer,
            tocinoCostume = s.tocinoCostume,
            pinguinoCostume = s.pinguinoCostume
        )
        _uiState.update {
            it.copy(
                route = ScreenRoute.PLAYING,
                snapshot = engine.snapshot()
            )
        }
        music.playForLevel(level)
        if (broadcast) lanManager.sendStartLevel(level)
    }

    fun retryLevel() {
        startLevel(engine.level)
    }

    fun nextLevelOrWorld() {
        if (_uiState.value.inStoryMode) {
            openStory()
            return
        }
        val next = engine.level.next()
        if (next != null) startLevel(next) else openWorld()
    }

    fun pauseGame() {
        engine.pause()
        syncSnapshot()
    }

    fun resumeGame() {
        engine.resume()
        syncSnapshot()
    }

    fun swapDuo() {
        engine.swapDuo()
        syncSnapshot()
    }

    fun skipCinematic() {
        engine.skipCinematic()
        syncSnapshot()
    }

    fun stepFrame(dt: Float) {
        val jp = latchedJumpPress || currentInput.jumpPressed
        val dp = latchedDashPress || currentInput.dashPressed
        val ep = latchedExPress || currentInput.exPressed
        latchedJumpPress = false
        latchedDashPress = false
        latchedExPress = false
        val effectiveInput = currentInput.copy(
            shootHeld = currentInput.shootHeld,
            jumpPressed = jp,
            dashPressed = dp,
            exPressed = ep
        )
        engine.step(dt, effectiveInput)
        syncSnapshot()
        if (lanState.value.connected) {
            val s = _uiState.value
            val p = engine.player
            val costume = if (p.leader == HeroKind.TOCINO) s.tocinoCostume else s.pinguinoCostume
            lanManager.sendPlayerState(
                RemotePlayerState(
                    name = s.playerName,
                    hero = p.leader,
                    costume = costume,
                    x = p.x,
                    y = p.y,
                    facing = p.facing,
                    ducking = p.ducking,
                    onGround = p.onGround,
                    shooting = effectiveInput.shootHeld && !p.shieldActive,
                    shieldActive = p.shieldActive,
                    animTime = p.animTime,
                    inWorld = false
                )
            )
        }
    }

    private fun syncSnapshot() {
        _uiState.update { it.copy(snapshot = engine.snapshot()) }
    }

    override fun onCleared() {
        super.onCleared()
        lanManager.release()
        music.release()
        audio.release()
    }
}
