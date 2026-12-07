package com.Towbive9.Kammel.presentation.tutorial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Towbive9.Kammel.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class TutorialViewModel(
    private val repository: ProgressRepository
) : ViewModel() {

    val coachMarksSeen: StateFlow<Boolean> = repository.progress
        .map { it.tutorialSeen }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = repository.progress.value.tutorialSeen
        )

    fun replayCoachMarks() {
        repository.setTutorialSeen(false)
    }
}
