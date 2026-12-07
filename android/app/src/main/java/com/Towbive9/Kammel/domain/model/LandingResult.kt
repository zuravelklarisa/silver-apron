package com.Towbive9.Kammel.domain.model

enum class LandingOutcome {
    TOUCHDOWN_LOGGED,
    LONG_LANDING,
    SHORT_OF_MARKER,
    RUNWAY_OVERRUN,
    STOPPED_SHORT,
    HARD_TOUCHDOWN,
    GO_AROUND
}

data class LandingResult(
    val outcome: LandingOutcome,
    val stageIndex: Int,
    val airfieldNameRes: Int,
    val payload: PayloadClass,
    val vrefKt: Float,
    val targetM: Float,
    val touchdownM: Float,
    val touchdownErrorM: Float,
    val touchdownSpeedKt: Float,
    val verticalSpeedMs: Float,
    val brakingStartM: Float,
    val stopM: Float,
    val corridorStartM: Float,
    val corridorEndM: Float,
    val speedPass: Boolean,
    val touchdownPass: Boolean,
    val stopPass: Boolean,
    val onTarget: Boolean,
    val spoilerBonus: Int,
    val smoothBrakeBonus: Int,
    val score: Int,
    val demo: Boolean,
    val stagePassed: Boolean,
    val unlockedStageIndex: Int,
    val newBest: Boolean,
    val seed: Long
) {
    val corridorCentreM: Float
        get() = (corridorStartM + corridorEndM) / 2f
}
