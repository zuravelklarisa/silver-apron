package com.Towbive9.Kammel.domain.repository

import com.Towbive9.Kammel.domain.model.LandingResult
import com.Towbive9.Kammel.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {

    val progress: StateFlow<PlayerProgress>

    fun recordLanding(result: LandingResult)

    fun beginAttempt(): Int

    fun setTutorialSeen(seen: Boolean)
}
