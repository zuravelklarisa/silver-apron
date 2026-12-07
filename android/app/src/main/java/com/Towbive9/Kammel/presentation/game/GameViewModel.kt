package com.Towbive9.Kammel.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.engine.LandingPhysics
import com.Towbive9.Kammel.domain.model.ApproachConditions
import com.Towbive9.Kammel.domain.model.GripClass
import com.Towbive9.Kammel.domain.model.LandingResult
import com.Towbive9.Kammel.domain.model.PayloadClass
import com.Towbive9.Kammel.domain.repository.ProgressRepository
import com.Towbive9.Kammel.domain.usecase.EvaluateLandingUseCase
import com.Towbive9.Kammel.domain.usecase.GenerateApproachUseCase
import com.Towbive9.Kammel.domain.usecase.LandingInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

class GameViewModel(
    private val repository: ProgressRepository,
    private val generateApproach: GenerateApproachUseCase,
    private val evaluateLanding: EvaluateLandingUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val resultChannel = Channel<LandingResult>(Channel.BUFFERED)
    val results: Flow<LandingResult> = resultChannel.receiveAsFlow()

    private var conditions: ApproachConditions? = null
    private var loop: Job? = null
    private var roundId: Int = -1
    private var roundOver = false

    private var idleMs = 0L
    private var coachElapsedMs = 0L
    private var sinceTouchdownMs = 0L
    private var skidRemainingMs = 0L
    private var demoEngaged = false
    private var spoilersInWindow = false
    private var skidOccurred = false
    private var brakingStartM = Float.NaN
    private var touchdownM = 0f
    private var touchdownSpeedKt = 0f
    private var touchdownVerticalMs = 0f
    private var groundSpeedMs = 0f

    fun newRound(id: Int) {
        if (roundId == id) {
            if (!roundOver && !_state.value.paused) {
                startLoop()
            }
            return
        }
        roundId = id
        loop?.cancel()
        roundOver = false
        idleMs = 0L
        coachElapsedMs = 0L
        sinceTouchdownMs = 0L
        skidRemainingMs = 0L
        demoEngaged = false
        spoilersInWindow = false
        skidOccurred = false
        brakingStartM = Float.NaN
        touchdownM = 0f
        touchdownSpeedKt = 0f
        touchdownVerticalMs = 0f
        groundSpeedMs = 0f

        val progress = repository.progress.value
        val attempt = repository.beginAttempt()
        val generated = generateApproach(progress.stageIndex, attempt)
        conditions = generated

        _state.value = GameUiState(
            phase = GamePhase.BRIEF,
            airfieldNameRes = generated.airfieldNameRes,
            approachNumber = (generated.stageIndex % GameConfig.STAGE_COUNT) + 1,
            grip = generated.grip,
            headwindKt = generated.headwindKt,
            slopePct = generated.slopePct,
            corridorStartM = generated.corridorStartM,
            corridorEndM = generated.corridorEndM,
            markers = generated.markers,
            selectedMarker = 1,
            payload = PayloadClass.MEDIUM,
            aircraftM = GameConfig.START_DISTANCE_M,
            altitudeM = GameConfig.START_ALTITUDE_M,
            speedKt = PayloadClass.MEDIUM.vrefKt + GameConfig.IDEAL_SPEED_OFFSET_KT,
            coachStep = if (progress.tutorialSeen) -1 else 0
        )
        startLoop()
    }

    fun pause() {
        loop?.cancel()
        loop = null
    }

    fun setPaused(paused: Boolean) {
        _state.value = _state.value.copy(paused = paused)
        if (paused) {
            pause()
        } else if (!roundOver) {
            startLoop()
        }
    }

    fun advanceCoach() {
        val current = _state.value
        if (current.coachStep < 0) {
            return
        }
        coachElapsedMs = 0L
        val next = current.coachStep + 1
        if (next >= GameConfig.COACH_STEPS) {
            repository.setTutorialSeen(true)
            _state.value = current.copy(coachStep = -1)
        } else {
            _state.value = current.copy(coachStep = next)
        }
    }

    fun selectMarker(index: Int) {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.BRIEF) {
            return
        }
        _state.value = current.copy(selectedMarker = index)
    }

    fun selectPayload(payload: PayloadClass) {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.BRIEF) {
            return
        }
        _state.value = current.copy(
            payload = payload,
            speedKt = payload.vrefKt + GameConfig.IDEAL_SPEED_OFFSET_KT
        )
    }

    fun startApproach() {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.BRIEF) {
            return
        }
        _state.value = current.copy(phase = GamePhase.APPROACH, coachStep = -1)
        if (current.coachStep >= 0) {
            repository.setTutorialSeen(true)
        }
    }

    fun toggleThrottle() {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.APPROACH) {
            return
        }
        _state.value = current.copy(throttleOn = !current.throttleOn)
    }

    fun toggleBrake() {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.ROLLOUT) {
            return
        }
        _state.value = current.copy(brakeOn = !current.brakeOn)
    }

    fun deploySpoilers() {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.ROLLOUT || current.spoilersDeployed) {
            return
        }
        if (!current.spoilerAvailable) {
            return
        }
        spoilersInWindow = true
        _state.value = current.copy(spoilersDeployed = true, spoilerAvailable = false)
    }

    fun goAround() {
        registerInput()
        val current = _state.value
        if (current.phase != GamePhase.APPROACH) {
            return
        }
        touchdownM = current.aircraftM
        touchdownSpeedKt = current.speedKt
        touchdownVerticalMs = current.verticalSpeedMs
        finishRound(goAround = true, stopM = current.aircraftM)
    }

    private fun registerInput() {
        idleMs = 0L
        if (demoEngaged) {
            demoEngaged = false
            _state.value = _state.value.copy(demo = false, throttleOn = false)
        }
    }

    private fun startLoop() {
        loop?.cancel()
        loop = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                tick(GameConfig.TICK_MS)
            }
        }
    }

    private fun tick(deltaMs: Long) {
        if (roundOver) {
            return
        }
        val current = _state.value
        if (current.paused) {
            return
        }
        when (current.phase) {
            GamePhase.BRIEF -> briefTick(current, deltaMs)
            GamePhase.APPROACH -> approachTick(current, deltaMs)
            GamePhase.ROLLOUT -> rolloutTick(current, deltaMs)
        }
    }

    private fun briefTick(current: GameUiState, deltaMs: Long) {
        if (current.coachStep >= 0) {
            coachElapsedMs += deltaMs
            if (coachElapsedMs >= GameConfig.COACH_STEP_MS) {
                advanceCoach()
            }
            return
        }
        idleMs += deltaMs
        if (idleMs >= GameConfig.BRIEF_AUTO_COMMIT_MS) {
            idleMs = 0L
            _state.value = current.copy(phase = GamePhase.APPROACH)
        }
    }

    private fun approachTick(current: GameUiState, deltaMs: Long) {
        idleMs += deltaMs
        var throttleOn = current.throttleOn
        var demo = current.demo
        if (!demoEngaged && idleMs >= GameConfig.DEMO_ENGAGE_MS) {
            demoEngaged = true
            demo = true
        }
        if (demoEngaged) {
            val projectedTouchdown = LandingPhysics.projectedTouchdownM(
                distanceM = current.aircraftM,
                altitudeM = current.altitudeM,
                speedKt = current.speedKt,
                vrefKt = current.vrefKt,
                headwindKt = current.headwindKt
            )
            throttleOn = projectedTouchdown < current.targetM ||
                current.speedKt < current.vrefKt - GameConfig.DEMO_SPEED_FLOOR_KT
        }

        val dtReal = deltaMs / 1000f
        val dtSim = dtReal * GameConfig.APPROACH_TIME_SCALE
        val accel = if (throttleOn) GameConfig.THROTTLE_ACCEL_KT else -GameConfig.IDLE_DECEL_KT
        val speed = (current.speedKt + accel * dtSim)
            .coerceIn(GameConfig.MIN_SPEED_KT, GameConfig.MAX_SPEED_KT)
        val sink = LandingPhysics.descentRateMs(speed, current.vrefKt, current.altitudeM)
        val altitude = current.altitudeM - sink * dtSim
        val gs = LandingPhysics.groundSpeedMs(speed, current.headwindKt)
        val distance = current.aircraftM + gs * dtSim
        val throttleFraction = (current.throttleFraction +
            (if (throttleOn) 1f else -1f) * 3f * dtReal).coerceIn(0f, 1f)
        val projection = LandingPhysics.projectedTouchdownM(
            distanceM = distance,
            altitudeM = altitude.coerceAtLeast(0f),
            speedKt = speed,
            vrefKt = current.vrefKt,
            headwindKt = current.headwindKt
        )
        val pitch = (-2f + (GameConfig.BASE_DESCENT_MS - sink) * 1.6f).coerceIn(-2f, 8f)

        if (altitude <= 0f || distance >= GameConfig.BALKED_DISTANCE_M) {
            touchdownM = distance.coerceAtLeast(0f)
            touchdownSpeedKt = speed
            touchdownVerticalMs = sink
            groundSpeedMs = gs
            if (sink > GameConfig.HARD_TOUCHDOWN_MS) {
                _state.value = current.copy(
                    aircraftM = touchdownM,
                    altitudeM = 0f,
                    speedKt = speed,
                    verticalSpeedMs = sink,
                    demo = demo,
                    throttleOn = throttleOn,
                    touchdownPulse = 1f
                )
                finishRound(goAround = false, stopM = touchdownM)
                return
            }
            sinceTouchdownMs = 0L
            _state.value = current.copy(
                phase = GamePhase.ROLLOUT,
                aircraftM = touchdownM,
                altitudeM = 0f,
                speedKt = speed,
                verticalSpeedMs = sink,
                pitchDeg = 0f,
                throttleOn = false,
                throttleFraction = 0f,
                demo = demo,
                spoilerAvailable = true,
                projectionM = touchdownM,
                touchdownPulse = 1f
            )
            return
        }

        _state.value = current.copy(
            aircraftM = distance,
            altitudeM = altitude,
            speedKt = speed,
            verticalSpeedMs = sink,
            pitchDeg = pitch,
            throttleOn = throttleOn,
            throttleFraction = throttleFraction,
            projectionM = projection,
            projectionInside = abs(projection - current.targetM) <=
                GameConfig.TOUCHDOWN_TOLERANCE_M,
            demo = demo
        )
    }

    private fun rolloutTick(current: GameUiState, deltaMs: Long) {
        idleMs += deltaMs
        sinceTouchdownMs += deltaMs
        val windowOpen = sinceTouchdownMs <= GameConfig.SPOILER_WINDOW_MS
        var spoilersDeployed = current.spoilersDeployed
        var brakeOn = current.brakeOn

        val slipperyRunway = current.grip == GripClass.WET || current.grip == GripClass.ICY
        if (demoEngaged) {
            if (!spoilersDeployed && windowOpen) {
                spoilersDeployed = true
                spoilersInWindow = true
            }
            val cap = if (slipperyRunway && groundSpeedMs > GameConfig.SKID_SPEED_MS) {
                GameConfig.SKID_BRAKE_LEVEL - 0.05f
            } else {
                1f
            }
            val cappedDecel = LandingPhysics.decelerationMs2(
                brakeInput = cap,
                grip = current.grip,
                gripFactor = 1f,
                spoilersDeployed = spoilersDeployed,
                payload = current.payload,
                slopePct = current.slopePct
            )
            val projectedFullStop = LandingPhysics.projectedStopM(
                current.aircraftM,
                groundSpeedMs,
                cappedDecel
            )
            brakeOn = projectedFullStop > current.corridorCentreM &&
                (cap >= 1f || current.brakeFraction < cap)
        }

        val dtReal = deltaMs / 1000f
        val dtSim = dtReal * GameConfig.ROLLOUT_TIME_SCALE
        val brakeTarget = if (brakeOn) 1f else 0f
        val step = GameConfig.BRAKE_RAMP_PER_S * dtReal
        val brakeFraction = if (brakeTarget > current.brakeFraction) {
            min(current.brakeFraction + step, brakeTarget)
        } else {
            (current.brakeFraction - step).coerceAtLeast(brakeTarget)
        }

        if (slipperyRunway && brakeFraction > GameConfig.SKID_BRAKE_LEVEL &&
            groundSpeedMs > GameConfig.SKID_SPEED_MS
        ) {
            skidRemainingMs = GameConfig.SKID_DURATION_MS
            skidOccurred = true
        }
        if (skidRemainingMs > 0L) {
            skidRemainingMs -= deltaMs
        }
        val gripFactor = if (skidRemainingMs > 0L) GameConfig.SKID_GRIP_FACTOR else 1f

        val decel = LandingPhysics.decelerationMs2(
            brakeInput = brakeFraction,
            grip = current.grip,
            gripFactor = gripFactor,
            spoilersDeployed = spoilersDeployed,
            payload = current.payload,
            slopePct = current.slopePct
        )
        groundSpeedMs = (groundSpeedMs - decel * dtSim).coerceAtLeast(0f)
        val distance = current.aircraftM + groundSpeedMs * dtSim
        if (brakingStartM.isNaN() && brakeFraction > 0.05f) {
            brakingStartM = distance
        }
        val projection = LandingPhysics.projectedStopM(distance, groundSpeedMs, decel)
        val pulse = (current.touchdownPulse - dtReal * 3.8f).coerceAtLeast(0f)

        if (groundSpeedMs <= 0.1f || distance >= GameConfig.RUNWAY_LENGTH_M) {
            val stop = min(distance, GameConfig.RUNWAY_LENGTH_M)
            _state.value = current.copy(
                aircraftM = stop,
                brakeOn = brakeOn,
                brakeFraction = brakeFraction,
                spoilersDeployed = spoilersDeployed,
                spoilerAvailable = false,
                projectionM = stop,
                skidActive = false,
                touchdownPulse = 0f
            )
            finishRound(goAround = false, stopM = stop)
            return
        }

        _state.value = current.copy(
            aircraftM = distance,
            brakeOn = brakeOn,
            brakeFraction = brakeFraction,
            spoilersDeployed = spoilersDeployed,
            spoilerAvailable = !spoilersDeployed && windowOpen,
            projectionM = projection,
            projectionInside = projection >= current.corridorStartM &&
                projection <= current.corridorEndM,
            skidActive = skidRemainingMs > 0L,
            touchdownPulse = pulse
        )
    }

    private fun finishRound(goAround: Boolean, stopM: Float) {
        if (roundOver) {
            return
        }
        roundOver = true
        loop?.cancel()
        loop = null
        val active = conditions ?: return
        val current = _state.value
        val previousBest = repository.progress.value.bestScore
        val result = evaluateLanding(
            LandingInput(
                conditions = active,
                payload = current.payload,
                targetM = current.targetM,
                touchdownM = touchdownM,
                touchdownSpeedKt = touchdownSpeedKt,
                verticalSpeedMs = touchdownVerticalMs,
                brakingStartM = if (brakingStartM.isNaN()) touchdownM else brakingStartM,
                stopM = stopM,
                spoilersInWindow = spoilersInWindow,
                skidOccurred = skidOccurred,
                goAround = goAround,
                demo = demoEngaged,
                previousBest = previousBest
            )
        )
        repository.recordLanding(result)
        viewModelScope.launch {
            resultChannel.send(result)
        }
    }
}
