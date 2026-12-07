package com.Towbive9.Kammel.presentation.app

import androidx.lifecycle.ViewModel
import com.Towbive9.Kammel.core.navigation.Screen
import com.Towbive9.Kammel.domain.model.LandingResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _backStack = MutableStateFlow<List<Screen>>(emptyList())
    val backStack: StateFlow<List<Screen>> = _backStack.asStateFlow()

    private var roundId: Int = 0

    fun showMenu() {
        _backStack.value = emptyList()
        _screen.value = Screen.Menu
    }

    fun openRules() {
        _backStack.value = _backStack.value + _screen.value
        _screen.value = Screen.Rules
    }

    fun openGame() {
        roundId += 1
        _backStack.value = listOf(Screen.Menu)
        _screen.value = Screen.Game(roundId)
    }

    fun showResult(result: LandingResult) {
        _backStack.value = listOf(Screen.Menu)
        _screen.value = Screen.GameOver(result)
    }

    fun back() {
        val stack = _backStack.value
        val previous = stack.lastOrNull() ?: return
        _backStack.value = stack.dropLast(1)
        _screen.value = previous
    }
}
