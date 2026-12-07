package com.Towbive9.Kammel.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.model.PlayerProgress
import com.Towbive9.Kammel.domain.repository.ProgressRepository
import com.Towbive9.Kammel.domain.usecase.GenerateApproachUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    repository: ProgressRepository,
    private val generateApproach: GenerateApproachUseCase
) : ViewModel() {

    val state: StateFlow<MenuUiState> = repository.progress
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = toUiState(repository.progress.value)
        )

    private fun toUiState(progress: PlayerProgress): MenuUiState {
        val preview = generateApproach(progress.stageIndex, progress.attempt + 1)
        return MenuUiState(
            stageNumber = (progress.stageIndex % GameConfig.STAGE_COUNT) + 1,
            stageCount = GameConfig.STAGE_COUNT,
            airfieldNameRes = preview.airfieldNameRes,
            grip = preview.grip,
            headwindKt = preview.headwindKt,
            slopePct = preview.slopePct,
            bestScore = progress.bestScore,
            landings = progress.landings,
            onTargetPercent = progress.onTargetPercent
        )
    }
}
