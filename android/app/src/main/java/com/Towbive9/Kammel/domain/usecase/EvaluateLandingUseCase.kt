package com.Towbive9.Kammel.domain.usecase

import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.model.ApproachConditions
import com.Towbive9.Kammel.domain.model.LandingOutcome
import com.Towbive9.Kammel.domain.model.LandingResult
import com.Towbive9.Kammel.domain.model.PayloadClass
import kotlin.math.abs
import kotlin.math.roundToInt

data class LandingInput(
    val conditions: ApproachConditions,
    val payload: PayloadClass,
    val targetM: Float,
    val touchdownM: Float,
    val touchdownSpeedKt: Float,
    val verticalSpeedMs: Float,
    val brakingStartM: Float,
    val stopM: Float,
    val spoilersInWindow: Boolean,
    val skidOccurred: Boolean,
    val goAround: Boolean,
    val demo: Boolean,
    val previousBest: Int
)

class EvaluateLandingUseCase {

    operator fun invoke(input: LandingInput): LandingResult {
        val vref = input.payload.vrefKt
        val ideal = vref + GameConfig.IDEAL_SPEED_OFFSET_KT
        val errorM = input.touchdownM - input.targetM
        val corridor = input.conditions

        val speedPass = !input.goAround &&
            input.touchdownSpeedKt >= vref - GameConfig.SPEED_BAND_LOW_KT &&
            input.touchdownSpeedKt <= vref + GameConfig.SPEED_BAND_HIGH_KT
        val touchdownPass = !input.goAround &&
            abs(errorM) <= GameConfig.TOUCHDOWN_TOLERANCE_M &&
            input.verticalSpeedMs <= GameConfig.HARD_TOUCHDOWN_MS
        val stopPass = !input.goAround &&
            input.stopM >= corridor.corridorStartM &&
            input.stopM <= corridor.corridorEndM &&
            input.stopM < GameConfig.RUNWAY_LENGTH_M

        val outcome = when {
            input.goAround -> LandingOutcome.GO_AROUND
            input.verticalSpeedMs > GameConfig.HARD_TOUCHDOWN_MS -> LandingOutcome.HARD_TOUCHDOWN
            errorM > GameConfig.TOUCHDOWN_TOLERANCE_M ||
                input.touchdownM > GameConfig.LONG_TOUCHDOWN_M -> LandingOutcome.LONG_LANDING
            errorM < -GameConfig.TOUCHDOWN_TOLERANCE_M ||
                input.touchdownM < GameConfig.SHORT_TOUCHDOWN_M -> LandingOutcome.SHORT_OF_MARKER
            input.stopM > corridor.corridorEndM -> LandingOutcome.RUNWAY_OVERRUN
            input.stopM < corridor.corridorStartM -> LandingOutcome.STOPPED_SHORT
            else -> LandingOutcome.TOUCHDOWN_LOGGED
        }

        val touchdownScore = (500f - 3f * abs(errorM)).coerceAtLeast(0f)
        val speedScore = (300f - 12f * abs(input.touchdownSpeedKt - ideal)).coerceAtLeast(0f)
        val stopScore = (400f - abs(input.stopM - corridor.corridorCentreM)).coerceAtLeast(0f)
        val spoilerBonus = if (input.spoilersInWindow) GameConfig.SPOILER_BONUS else 0
        val smoothBonus = if (!input.skidOccurred) GameConfig.SMOOTH_BRAKE_BONUS else 0

        val rawScore = when {
            input.demo -> 0f
            input.goAround -> speedScore * GameConfig.GO_AROUND_SCORE_SHARE
            else -> (touchdownScore + speedScore + stopScore + spoilerBonus + smoothBonus) *
                input.payload.scoreMultiplier
        }
        val score = rawScore.roundToInt().coerceAtLeast(0)

        val stagePassed = !input.demo && speedPass && touchdownPass && stopPass
        val onTarget = !input.demo && !input.goAround &&
            abs(errorM) <= GameConfig.ON_TARGET_M

        return LandingResult(
            outcome = outcome,
            stageIndex = corridor.stageIndex,
            airfieldNameRes = corridor.airfieldNameRes,
            payload = input.payload,
            vrefKt = vref,
            targetM = input.targetM,
            touchdownM = input.touchdownM,
            touchdownErrorM = errorM,
            touchdownSpeedKt = input.touchdownSpeedKt,
            verticalSpeedMs = input.verticalSpeedMs,
            brakingStartM = input.brakingStartM,
            stopM = input.stopM,
            corridorStartM = corridor.corridorStartM,
            corridorEndM = corridor.corridorEndM,
            speedPass = speedPass,
            touchdownPass = touchdownPass,
            stopPass = stopPass,
            onTarget = onTarget,
            spoilerBonus = spoilerBonus,
            smoothBrakeBonus = smoothBonus,
            score = score,
            demo = input.demo,
            stagePassed = stagePassed,
            unlockedStageIndex = if (stagePassed) corridor.stageIndex + 1 else corridor.stageIndex,
            newBest = !input.demo && score > input.previousBest,
            seed = corridor.seed
        )
    }
}
