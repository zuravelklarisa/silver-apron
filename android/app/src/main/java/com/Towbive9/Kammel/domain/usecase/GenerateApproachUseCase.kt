package com.Towbive9.Kammel.domain.usecase

import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.engine.LandingPhysics
import com.Towbive9.Kammel.domain.model.Airfield
import com.Towbive9.Kammel.domain.model.ApproachConditions
import com.Towbive9.Kammel.domain.model.PayloadClass
import com.Towbive9.Kammel.domain.model.TouchdownMarker
import kotlin.math.abs
import kotlin.random.Random

class GenerateApproachUseCase(private val airfields: List<Airfield>) {

    private val baseMarkers = listOf(220f, 400f, 580f)

    operator fun invoke(stageIndex: Int, attempt: Int): ApproachConditions {
        val base = airfields[stageIndex % airfields.size]
        val loop = stageIndex / airfields.size
        val width = (base.corridorEndM - base.corridorStartM -
            GameConfig.CORRIDOR_SHRINK_PER_LOOP_M * loop)
            .coerceAtLeast(GameConfig.CORRIDOR_MIN_WIDTH_M)
        val corridorStart = base.corridorStartM
        val corridorEnd = corridorStart + width

        for (step in 0 until GameConfig.MAX_GENERATION_ATTEMPTS) {
            val seed = (stageIndex.toLong() * 7919L) xor ((attempt + step).toLong() * 104729L)
            val random = Random(seed)
            val windSign = if (base.headwindKt < 0) -1 else 1
            val windMagnitude = abs(base.headwindKt) + GameConfig.WIND_GROWTH_PER_LOOP_KT * loop
            val wind = windSign * windMagnitude +
                random.nextInt(-GameConfig.WIND_JITTER_KT, GameConfig.WIND_JITTER_KT + 1)
            val slope = base.slopePct +
                (random.nextFloat() * 2f - 1f) * GameConfig.SLOPE_JITTER_PCT
            val markers = baseMarkers.mapIndexed { index, metres ->
                val jitter = random.nextInt(
                    -GameConfig.MARKER_JITTER_M,
                    GameConfig.MARKER_JITTER_M + 1
                )
                TouchdownMarker(index, metres + jitter)
            }
            val candidate = ApproachConditions(
                stageIndex = stageIndex,
                airfieldNameRes = base.nameRes,
                grip = base.grip,
                headwindKt = wind,
                slopePct = slope,
                corridorStartM = corridorStart,
                corridorEndM = corridorEnd,
                markers = markers,
                seed = seed,
                fallback = false
            )
            if (isSolvable(candidate)) {
                return candidate
            }
        }

        return ApproachConditions(
            stageIndex = stageIndex,
            airfieldNameRes = base.nameRes,
            grip = base.grip,
            headwindKt = base.headwindKt,
            slopePct = base.slopePct,
            corridorStartM = corridorStart,
            corridorEndM = corridorEnd,
            markers = baseMarkers.mapIndexed { index, metres ->
                TouchdownMarker(index, metres)
            },
            seed = (stageIndex.toLong() * 7919L) xor (attempt.toLong() * 104729L),
            fallback = true
        )
    }

    fun isSolvable(conditions: ApproachConditions): Boolean {
        val low = conditions.corridorStartM + GameConfig.SOLVABILITY_MARGIN_M
        val high = conditions.corridorEndM - GameConfig.SOLVABILITY_MARGIN_M
        if (high <= low) {
            return false
        }
        for (marker in conditions.markers) {
            for (payload in PayloadClass.entries) {
                for (brakeStep in 0..6) {
                    val brake = 0.4f + brakeStep * 0.1f
                    val stop = LandingPhysics.referenceStopM(
                        touchdownM = marker.distanceM,
                        speedKt = payload.vrefKt + GameConfig.IDEAL_SPEED_OFFSET_KT,
                        headwindKt = conditions.headwindKt,
                        grip = conditions.grip,
                        payload = payload,
                        slopePct = conditions.slopePct,
                        brakeInput = brake
                    )
                    if (stop in low..high && stop < GameConfig.RUNWAY_LENGTH_M) {
                        return true
                    }
                }
            }
        }
        return false
    }
}
