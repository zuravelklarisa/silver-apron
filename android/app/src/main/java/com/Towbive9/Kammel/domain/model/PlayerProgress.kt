package com.Towbive9.Kammel.domain.model

data class LandingRecord(
    val stageIndex: Int,
    val score: Int,
    val touchdownErrorM: Int,
    val onTarget: Boolean,
    val seed: Long
)

data class PlayerProgress(
    val stageIndex: Int = 0,
    val attempt: Int = 0,
    val bestScore: Int = 0,
    val landings: Int = 0,
    val onTargetLandings: Int = 0,
    val tutorialSeen: Boolean = false,
    val records: List<LandingRecord> = emptyList()
) {
    val onTargetPercent: Int
        get() = if (landings == 0) 0 else (onTargetLandings * 100) / landings
}
