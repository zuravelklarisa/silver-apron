package com.Towbive9.Kammel.presentation.game

import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.model.GripClass
import com.Towbive9.Kammel.domain.model.PayloadClass
import com.Towbive9.Kammel.domain.model.TouchdownMarker

enum class GamePhase {
    BRIEF,
    APPROACH,
    ROLLOUT
}

data class GameUiState(
    val phase: GamePhase = GamePhase.BRIEF,
    val airfieldNameRes: Int = R.string.airfield_1,
    val approachNumber: Int = 1,
    val grip: GripClass = GripClass.DRY,
    val headwindKt: Int = 0,
    val slopePct: Float = 0f,
    val corridorStartM: Float = 900f,
    val corridorEndM: Float = 1800f,
    val markers: List<TouchdownMarker> = emptyList(),
    val selectedMarker: Int = 1,
    val payload: PayloadClass = PayloadClass.MEDIUM,
    val aircraftM: Float = GameConfig.START_DISTANCE_M,
    val altitudeM: Float = GameConfig.START_ALTITUDE_M,
    val speedKt: Float = PayloadClass.MEDIUM.vrefKt + GameConfig.IDEAL_SPEED_OFFSET_KT,
    val verticalSpeedMs: Float = 0f,
    val pitchDeg: Float = 0f,
    val throttleOn: Boolean = false,
    val throttleFraction: Float = 0f,
    val brakeOn: Boolean = false,
    val brakeFraction: Float = 0f,
    val spoilersDeployed: Boolean = false,
    val spoilerAvailable: Boolean = false,
    val projectionM: Float = 0f,
    val projectionInside: Boolean = false,
    val skidActive: Boolean = false,
    val demo: Boolean = false,
    val paused: Boolean = false,
    val coachStep: Int = -1,
    val touchdownPulse: Float = 0f
) {
    val vrefKt: Float
        get() = payload.vrefKt

    val targetM: Float
        get() = markers.getOrNull(selectedMarker)?.distanceM ?: 400f

    val corridorCentreM: Float
        get() = (corridorStartM + corridorEndM) / 2f

    val distanceToTargetM: Float
        get() = targetM - aircraftM
}
