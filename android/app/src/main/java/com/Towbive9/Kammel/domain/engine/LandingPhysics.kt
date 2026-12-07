package com.Towbive9.Kammel.domain.engine

import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.model.GripClass
import com.Towbive9.Kammel.domain.model.PayloadClass

object LandingPhysics {

    const val KNOT_TO_MS = 0.5144f
    const val GRAVITY = 9.81f

    fun descentRateMs(speedKt: Float, vrefKt: Float, altitudeM: Float): Float {
        val ideal = vrefKt + GameConfig.IDEAL_SPEED_OFFSET_KT
        val raw = GameConfig.BASE_DESCENT_MS - GameConfig.DESCENT_PER_KNOT * (speedKt - ideal)
        val clamped = raw.coerceIn(GameConfig.MIN_DESCENT_MS, GameConfig.MAX_DESCENT_MS)
        if (altitudeM > GameConfig.FLARE_ALTITUDE_M) {
            return clamped
        }
        val energy = ((speedKt - (vrefKt - GameConfig.FLARE_ENERGY_BAND_KT)) /
            GameConfig.FLARE_ENERGY_RANGE_KT).coerceIn(0f, 1f)
        return clamped * (1f - 0.5f * energy)
    }

    fun groundSpeedMs(speedKt: Float, headwindKt: Int): Float {
        val relative = speedKt - headwindKt
        return (relative * KNOT_TO_MS).coerceAtLeast(10f)
    }

    fun projectedTouchdownM(
        distanceM: Float,
        altitudeM: Float,
        speedKt: Float,
        vrefKt: Float,
        headwindKt: Int
    ): Float {
        val aboveFlare = (altitudeM - GameConfig.FLARE_ALTITUDE_M).coerceAtLeast(0f)
        val insideFlare = altitudeM.coerceAtMost(GameConfig.FLARE_ALTITUDE_M)
        val cruiseRate = descentRateMs(
            speedKt,
            vrefKt,
            GameConfig.FLARE_ALTITUDE_M + 1f
        ).coerceAtLeast(0.4f)
        val flareRate = descentRateMs(speedKt, vrefKt, 0f).coerceAtLeast(0.4f)
        val seconds = aboveFlare / cruiseRate + insideFlare / flareRate
        return distanceM + groundSpeedMs(speedKt, headwindKt) * seconds
    }

    fun decelerationMs2(
        brakeInput: Float,
        grip: GripClass,
        gripFactor: Float,
        spoilersDeployed: Boolean,
        payload: PayloadClass,
        slopePct: Float
    ): Float {
        val spoiler = if (spoilersDeployed) GameConfig.SPOILER_FACTOR else 1.0f
        val braking = brakeInput * GameConfig.BRAKE_AUTHORITY * grip.mu * gripFactor *
            GRAVITY * spoiler * payload.weightFactor
        val slope = (slopePct / 100f) * GRAVITY
        return (braking + GameConfig.ROLL_FRICTION + slope).coerceAtLeast(0.15f)
    }

    fun projectedStopM(distanceM: Float, groundSpeedMs: Float, decelerationMs2: Float): Float {
        val safe = decelerationMs2.coerceAtLeast(0.15f)
        return distanceM + (groundSpeedMs * groundSpeedMs) / (2f * safe)
    }

    fun referenceStopM(
        touchdownM: Float,
        speedKt: Float,
        headwindKt: Int,
        grip: GripClass,
        payload: PayloadClass,
        slopePct: Float,
        brakeInput: Float
    ): Float {
        val gs = groundSpeedMs(speedKt, headwindKt)
        val decel = decelerationMs2(brakeInput, grip, 1.0f, true, payload, slopePct)
        return projectedStopM(touchdownM, gs, decel)
    }
}
