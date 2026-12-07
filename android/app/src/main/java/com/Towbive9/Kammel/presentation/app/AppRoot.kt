package com.Towbive9.Kammel.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Towbive9.Kammel.core.di.AppViewModelFactory
import com.Towbive9.Kammel.core.navigation.Screen
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.presentation.game.GameScreen
import com.Towbive9.Kammel.presentation.gameover.GameOverScreen
import com.Towbive9.Kammel.presentation.menu.MenuScreen
import com.Towbive9.Kammel.presentation.splash.SplashScreen
import com.Towbive9.Kammel.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val factory = remember { AppViewModelFactory() }
    val appViewModel: AppViewModel = viewModel(factory = factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val backStack by appViewModel.backStack.collectAsStateWithLifecycle()

    BackHandler(enabled = backStack.isNotEmpty()) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppPalette.BackgroundBase)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val enter = when (targetState) {
                    is Screen.Game -> fadeIn(tween(240)) + scaleIn(tween(240), initialScale = 0.96f)
                    else -> fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 12 }
                }
                enter togetherWith fadeOut(tween(200))
            },
            label = "appScreen",
            modifier = Modifier.fillMaxSize()
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashScreen(
                    factory = factory,
                    onFinished = appViewModel::showMenu
                )

                is Screen.Menu -> MenuScreen(
                    factory = factory,
                    onPlay = appViewModel::openGame,
                    onRules = appViewModel::openRules
                )

                is Screen.Rules -> TutorialPanel(
                    factory = factory,
                    onBack = appViewModel::back
                )

                is Screen.Game -> GameScreen(
                    factory = factory,
                    roundId = target.roundId,
                    onExit = appViewModel::back,
                    onGameOver = appViewModel::showResult
                )

                is Screen.GameOver -> GameOverScreen(
                    factory = factory,
                    result = target.result,
                    onPlayAgain = appViewModel::openGame,
                    onMenu = appViewModel::showMenu
                )
            }
        }
    }
}
