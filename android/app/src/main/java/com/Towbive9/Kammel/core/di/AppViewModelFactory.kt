package com.Towbive9.Kammel.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Towbive9.Kammel.presentation.app.AppViewModel
import com.Towbive9.Kammel.presentation.game.GameViewModel
import com.Towbive9.Kammel.presentation.gameover.GameOverViewModel
import com.Towbive9.Kammel.presentation.menu.MenuViewModel
import com.Towbive9.Kammel.presentation.splash.SplashViewModel
import com.Towbive9.Kammel.presentation.tutorial.TutorialViewModel

class AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(
                ServiceLocator.progressRepository,
                ServiceLocator.generateApproach
            )
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                ServiceLocator.progressRepository,
                ServiceLocator.generateApproach,
                ServiceLocator.evaluateLanding
            )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(
                ServiceLocator.progressRepository,
                ServiceLocator.airfields
            )
            modelClass.isAssignableFrom(TutorialViewModel::class.java) -> TutorialViewModel(
                ServiceLocator.progressRepository
            )
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
