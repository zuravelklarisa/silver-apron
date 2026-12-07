package com.Towbive9.Kammel.data.repository

import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.data.local.ProgressPreferences
import com.Towbive9.Kammel.domain.model.LandingRecord
import com.Towbive9.Kammel.domain.model.LandingResult
import com.Towbive9.Kammel.domain.model.PlayerProgress
import com.Towbive9.Kammel.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max
import kotlin.math.roundToInt

class ProgressRepositoryImpl(
    private val preferences: ProgressPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(preferences.read())

    override val progress: StateFlow<PlayerProgress> = state.asStateFlow()

    override fun recordLanding(result: LandingResult) {
        val current = state.value
        if (result.demo) {
            return
        }
        val record = LandingRecord(
            stageIndex = result.stageIndex,
            score = result.score,
            touchdownErrorM = result.touchdownErrorM.roundToInt(),
            onTarget = result.onTarget,
            seed = result.seed
        )
        val updated = current.copy(
            stageIndex = if (result.stagePassed) result.unlockedStageIndex else current.stageIndex,
            bestScore = max(current.bestScore, result.score),
            landings = current.landings + 1,
            onTargetLandings = current.onTargetLandings + if (result.onTarget) 1 else 0,
            records = (listOf(record) + current.records).take(GameConfig.RECORD_HISTORY)
        )
        persist(updated)
    }

    override fun beginAttempt(): Int {
        val current = state.value
        val attempt = current.attempt + 1
        persist(current.copy(attempt = attempt))
        return attempt
    }

    override fun setTutorialSeen(seen: Boolean) {
        persist(state.value.copy(tutorialSeen = seen))
    }

    private fun persist(progress: PlayerProgress) {
        state.value = progress
        preferences.write(progress)
    }
}
