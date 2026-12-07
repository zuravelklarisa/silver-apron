package com.Towbive9.Kammel.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.model.Airfield
import com.Towbive9.Kammel.domain.model.PlayerProgress
import com.Towbive9.Kammel.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val stageNumber: Int = 1,
    val airfieldNameRes: Int = R.string.airfield_1,
    val bestScore: Int = 0,
    val landings: Int = 0
)

class GameOverViewModel(
    repository: ProgressRepository,
    private val airfields: List<Airfield>
) : ViewModel() {

    val state: StateFlow<GameOverUiState> = repository.progress
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = toUiState(repository.progress.value)
        )

    private fun toUiState(progress: PlayerProgress): GameOverUiState = GameOverUiState(
        stageNumber = (progress.stageIndex % GameConfig.STAGE_COUNT) + 1,
        airfieldNameRes = airfields[progress.stageIndex % airfields.size].nameRes,
        bestScore = progress.bestScore,
        landings = progress.landings
    )
}
