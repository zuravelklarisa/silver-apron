package com.Towbive9.Kammel.core.navigation

import com.Towbive9.Kammel.domain.model.LandingResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Rules : Screen

    data class Game(val roundId: Int) : Screen

    data class GameOver(val result: LandingResult) : Screen
}
