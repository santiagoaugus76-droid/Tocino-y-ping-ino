package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.ScreenRoute
import com.example.ui.GameViewModel
import com.example.ui.GameplayScreen
import com.example.ui.SplashScreen
import com.example.ui.StoryModeScreen
import com.example.ui.TitleScreen
import com.example.ui.WorldScreen
import com.example.ui.theme.TocinoPinguinoTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            TocinoPinguinoTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val lanState by viewModel.lanState.collectAsStateWithLifecycle()
                when (state.route) {
                    ScreenRoute.SPLASH -> SplashScreen(
                        onFinished = viewModel::finishSplash
                    )
                    ScreenRoute.TITLE -> TitleScreen(
                        selectedHero = state.selectedHero,
                        tocinoCostume = state.tocinoCostume,
                        pinguinoCostume = state.pinguinoCostume,
                        playerName = state.playerName,
                        player2Name = state.player2Name,
                        localMultiplayer = state.localMultiplayer,
                        lanState = lanState,
                        coins = state.coins,
                        soundEnabled = state.soundEnabled,
                        musicEnabled = state.musicEnabled,
                        largeControls = state.largeControls,
                        graphicsQuality = state.graphicsQuality,
                        records = state.records,
                        onSelectHero = viewModel::selectHero,
                        onSelectCostume = viewModel::setCostume,
                        onSaveNames = viewModel::savePlayerNames,
                        onToggleLocalMultiplayer = viewModel::setLocalMultiplayer,
                        onHostLan = viewModel::hostLanRoom,
                        onJoinLan = viewModel::joinLanRoom,
                        onDisconnectLan = viewModel::disconnectLan,
                        onToggleSound = viewModel::toggleSound,
                        onToggleMusic = viewModel::toggleMusic,
                        onSetLargeControls = viewModel::setLargeControls,
                        onSelectGraphics = viewModel::setGraphicsQuality,
                        onStoryClick = viewModel::openStory,
                        onPlayClick = { viewModel.openWorld(broadcast = true) }
                    )
                    ScreenRoute.WORLD -> WorldScreen(
                        selectedHero = state.selectedHero,
                        tocinoCostume = state.tocinoCostume,
                        pinguinoCostume = state.pinguinoCostume,
                        playerName = state.playerName,
                        player2Name = state.player2Name,
                        localMultiplayer = state.localMultiplayer,
                        lanState = lanState,
                        coins = state.coins,
                        ownedPowers = state.ownedPowers,
                        equippedPowers = state.equippedPowers,
                        snackInventory = state.snackInventory,
                        claimedNpcGifts = state.claimedNpcGifts,
                        soundEnabled = state.soundEnabled,
                        musicEnabled = state.musicEnabled,
                        largeControls = state.largeControls,
                        graphicsQuality = state.graphicsQuality,
                        records = state.records,
                        gameHour = state.gameHour,
                        autoClock = state.autoClock,
                        onSetGameHour = viewModel::setGameHour,
                        onToggleAutoClock = viewModel::toggleAutoClock,
                        onAdvanceClock = viewModel::advanceClock,
                        onSelectHero = viewModel::selectHero,
                        onSelectCostume = viewModel::setCostume,
                        onSaveNames = viewModel::savePlayerNames,
                        onToggleLocalMultiplayer = viewModel::setLocalMultiplayer,
                        onHostLan = viewModel::hostLanRoom,
                        onJoinLan = viewModel::joinLanRoom,
                        onDisconnectLan = viewModel::disconnectLan,
                        onWorldPosition = viewModel::broadcastWorldPosition,
                        onBuyPower = viewModel::buyPower,
                        onToggleEquipPower = viewModel::toggleEquipPower,
                        onBuySnack = viewModel::buySnack,
                        onClaimNpcGift = viewModel::claimNpcGift,
                        onToggleSound = viewModel::toggleSound,
                        onToggleMusic = viewModel::toggleMusic,
                        onSetLargeControls = viewModel::setLargeControls,
                        onSelectGraphics = viewModel::setGraphicsQuality,
                        onBack = viewModel::goTitle,
                        onOpenStory = viewModel::openStory,
                        onEnterLevel = { viewModel.startLevel(it, broadcast = true) }
                    )
                    ScreenRoute.STORY -> StoryModeScreen(
                        chapterIndex = state.storyChapterIndex,
                        storyCompleted = state.storyCompleted,
                        coins = state.coins,
                        selectedHero = state.selectedHero,
                        tocinoCostume = state.tocinoCostume,
                        pinguinoCostume = state.pinguinoCostume,
                        graphicsQuality = state.graphicsQuality,
                        onSelectChapter = viewModel::selectStoryChapter,
                        onAdvanceNarrative = viewModel::advanceStoryNarrative,
                        onPlayChapter = viewModel::playStoryChapter,
                        onClaimReward = viewModel::claimStoryReward,
                        onReplayStory = viewModel::replayStory,
                        onBack = viewModel::goTitle
                    )
                    ScreenRoute.PLAYING -> GameplayScreen(
                        engine = viewModel.engine,
                        snapshot = state.snapshot,
                        selectedHero = state.selectedHero,
                        tocinoCostume = state.tocinoCostume,
                        pinguinoCostume = state.pinguinoCostume,
                        playerName = state.playerName,
                        player2Name = state.player2Name,
                        localMultiplayer = state.localMultiplayer,
                        lanRemotePlayer = lanState.remotePlayer?.takeIf { !it.inWorld },
                        snackInventory = state.snackInventory,
                        soundEnabled = state.soundEnabled,
                        musicEnabled = state.musicEnabled,
                        largeControls = state.largeControls,
                        graphicsQuality = state.graphicsQuality,
                        onFrameStep = viewModel::stepFrame,
                        onInputChange = viewModel::updateInput,
                        onSwapDuo = viewModel::swapDuo,
                        onUseSnack = viewModel::useSnackInGame,
                        onSkipCinematic = viewModel::skipCinematic,
                        onSelectHero = viewModel::selectHero,
                        onToggleSound = viewModel::toggleSound,
                        onToggleMusic = viewModel::toggleMusic,
                        onSetLargeControls = viewModel::setLargeControls,
                        onSelectGraphics = viewModel::setGraphicsQuality,
                        onPause = viewModel::pauseGame,
                        onResume = viewModel::resumeGame,
                        onRetry = viewModel::retryLevel,
                        onNextLevel = viewModel::nextLevelOrWorld,
                        onExitToWorld = { viewModel.openWorld(broadcast = true) }
                    )
                }
            }
        }
    }
}
