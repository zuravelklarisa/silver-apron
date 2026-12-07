package com.Towbive9.Kammel.presentation.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.core.di.AppViewModelFactory
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.core.ui.GaugeBar
import com.Towbive9.Kammel.core.ui.HeaderDivider
import com.Towbive9.Kammel.core.ui.InstrumentTile
import com.Towbive9.Kammel.core.ui.PrimaryButton
import com.Towbive9.Kammel.core.ui.ScreenBackground
import com.Towbive9.Kammel.core.ui.ScreenHeader
import com.Towbive9.Kammel.core.ui.SecondaryButton
import com.Towbive9.Kammel.domain.model.LandingResult
import com.Towbive9.Kammel.domain.model.PayloadClass
import com.Towbive9.Kammel.presentation.dialog.PauseDialog
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    factory: AppViewModelFactory,
    roundId: Int,
    onExit: () -> Unit,
    onGameOver: (LandingResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val gameViewModel: GameViewModel = viewModel(factory = factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(roundId) {
        gameViewModel.newRound(roundId)
    }
    LaunchedEffect(Unit) {
        gameViewModel.results.collect { landing ->
            onGameOver(landing)
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        GameContent(
            state = state,
            onBack = onExit,
            onPause = { gameViewModel.setPaused(true) },
            onSelectMarker = gameViewModel::selectMarker,
            onSelectPayload = gameViewModel::selectPayload,
            onStartApproach = gameViewModel::startApproach,
            onThrottle = gameViewModel::toggleThrottle,
            onGoAround = gameViewModel::goAround,
            onSpoilers = gameViewModel::deploySpoilers,
            onBrake = gameViewModel::toggleBrake
        )
        if (state.coachStep >= 0) {
            CoachOverlay(
                step = state.coachStep,
                onAdvance = gameViewModel::advanceCoach
            )
        }
        if (state.paused) {
            PauseDialog(
                onResume = { gameViewModel.setPaused(false) },
                onMenu = {
                    gameViewModel.setPaused(false)
                    onExit()
                }
            )
        }
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onBack: () -> Unit,
    onPause: () -> Unit,
    onSelectMarker: (Int) -> Unit,
    onSelectPayload: (PayloadClass) -> Unit,
    onStartApproach: () -> Unit,
    onThrottle: () -> Unit,
    onGoAround: () -> Unit,
    onSpoilers: () -> Unit,
    onBrake: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            Color(0xCC111114),
            Color(0x99141418),
            Color(0xF2111114)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.fmt_approach, state.approachNumber),
                subtitle = stringResource(state.airfieldNameRes),
                onBack = onBack,
                backDescription = stringResource(R.string.cd_back_menu),
                onPause = onPause,
                pauseDescription = stringResource(R.string.cd_pause)
            )
            HeaderDivider()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(20.dp),
                    color = AppPalette.Surface.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, AppPalette.GlassBorder)
                ) {
                    RunwayBoard(state = state, modifier = Modifier.fillMaxSize())
                }
            }
            InstrumentStrip(state = state)
            Spacer(modifier = Modifier.height(10.dp))
            ControlsBlock(
                state = state,
                onSelectMarker = onSelectMarker,
                onSelectPayload = onSelectPayload,
                onStartApproach = onStartApproach,
                onThrottle = onThrottle,
                onGoAround = onGoAround,
                onSpoilers = onSpoilers,
                onBrake = onBrake
            )
        }
    }
}

@Composable
private fun InstrumentStrip(state: GameUiState) {
    val ideal = state.vrefKt + GameConfig.IDEAL_SPEED_OFFSET_KT
    val drift = abs(state.speedKt - ideal)
    val speedColor = when {
        drift <= 8f -> AppPalette.SignalOk
        drift <= 20f -> AppPalette.SignalCaution
        else -> AppPalette.SignalDanger
    }
    val distanceM = if (state.phase == GamePhase.ROLLOUT) {
        state.aircraftM
    } else {
        state.distanceToTargetM
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InstrumentTile(
            caption = stringResource(R.string.tile_speed),
            value = stringResource(R.string.fmt_speed, state.speedKt.roundToInt()),
            valueColor = speedColor,
            modifier = Modifier
                .weight(1f)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        InstrumentTile(
            caption = stringResource(R.string.tile_alt),
            value = stringResource(R.string.fmt_alt, state.altitudeM.roundToInt()),
            valueColor = AppPalette.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        InstrumentTile(
            caption = stringResource(R.string.tile_vs),
            value = stringResource(R.string.fmt_vs, state.verticalSpeedMs),
            valueColor = if (state.verticalSpeedMs > GameConfig.HARD_TOUCHDOWN_MS) {
                AppPalette.SignalDanger
            } else {
                AppPalette.TextPrimary
            },
            modifier = Modifier.weight(1f)
        )
        InstrumentTile(
            caption = stringResource(R.string.tile_dist),
            value = stringResource(R.string.fmt_dist, distanceM.roundToInt()),
            valueColor = AppPalette.SecondaryAccent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ControlsBlock(
    state: GameUiState,
    onSelectMarker: (Int) -> Unit,
    onSelectPayload: (PayloadClass) -> Unit,
    onStartApproach: () -> Unit,
    onThrottle: () -> Unit,
    onGoAround: () -> Unit,
    onSpoilers: () -> Unit,
    onBrake: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = AppPalette.Surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Color(0x1AFFFFFF))
    ) {
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
            },
            label = "controlsPhase"
        ) { phase ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 206.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (phase) {
                    GamePhase.BRIEF -> {
                        HintLine(textRes = R.string.hint_brief)
                        MarkerSelector(state = state, onSelect = onSelectMarker)
                        WeightSelector(
                            selected = state.payload,
                            onSelect = onSelectPayload
                        )
                        PrimaryButton(
                            text = stringResource(R.string.btn_start_approach),
                            onClick = onStartApproach
                        )
                    }

                    GamePhase.APPROACH -> {
                        if (state.demo) {
                            Badge(
                                textRes = R.string.badge_demo,
                                accent = AppPalette.SecondaryAccent
                            )
                        } else {
                            HintLine(textRes = R.string.hint_approach)
                        }
                        GaugeBar(
                            fraction = state.throttleFraction,
                            gradient = listOf(
                                AppPalette.PrimaryAccent,
                                AppPalette.SecondaryAccent
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ThrottleButton(
                                on = state.throttleOn,
                                onClick = onThrottle,
                                modifier = Modifier.weight(2f)
                            )
                            SecondaryButton(
                                text = stringResource(R.string.btn_go_around),
                                onClick = onGoAround,
                                accent = AppPalette.SignalCaution,
                                borderColor = AppPalette.SignalCaution.copy(alpha = 0.6f),
                                height = 64,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    GamePhase.ROLLOUT -> {
                        if (state.skidActive) {
                            Badge(
                                textRes = R.string.badge_skid,
                                accent = AppPalette.SignalDanger
                            )
                        } else {
                            HintLine(textRes = R.string.hint_rollout)
                        }
                        GaugeBar(
                            fraction = state.brakeFraction,
                            gradient = listOf(
                                AppPalette.SignalCaution,
                                AppPalette.SignalDanger
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SpoilerButton(
                                enabled = state.spoilerAvailable,
                                deployed = state.spoilersDeployed,
                                onClick = onSpoilers,
                                modifier = Modifier.weight(1f)
                            )
                            BrakeButton(
                                on = state.brakeOn,
                                onClick = onBrake,
                                modifier = Modifier.weight(2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HintLine(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.bodyLarge,
        color = AppPalette.TextSecondary,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Badge(textRes: Int, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(textRes),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ThrottleButton(
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onLabel = stringResource(R.string.state_throttle_on)
    val offLabel = stringResource(R.string.state_throttle_off)
    PrimaryButton(
        text = stringResource(R.string.btn_throttle),
        onClick = onClick,
        height = 64,
        gradient = if (on) {
            listOf(AppPalette.SecondaryAccent, AppPalette.PrimaryAccent)
        } else {
            listOf(AppPalette.PrimaryAccent, AppPalette.SecondaryAccent)
        },
        modifier = modifier.semantics {
            stateDescription = if (on) onLabel else offLabel
        }
    )
}

@Composable
private fun BrakeButton(
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onLabel = stringResource(R.string.state_brake_on)
    val offLabel = stringResource(R.string.state_brake_off)
    PrimaryButton(
        text = stringResource(R.string.btn_brake),
        onClick = onClick,
        height = 64,
        gradient = listOf(AppPalette.SignalCaution, AppPalette.SignalDanger),
        glow = AppPalette.SignalDanger,
        modifier = modifier.semantics {
            stateDescription = if (on) onLabel else offLabel
        }
    )
}

@Composable
private fun SpoilerButton(
    enabled: Boolean,
    deployed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deployedLabel = stringResource(R.string.state_spoilers_deployed)
    val readyLabel = stringResource(R.string.state_spoilers_ready)
    SecondaryButton(
        text = stringResource(R.string.btn_spoilers),
        onClick = onClick,
        enabled = enabled,
        height = 64,
        accent = AppPalette.TextPrimary,
        borderColor = AppPalette.SecondaryAccent.copy(alpha = 0.6f),
        leadingPainter = painterResource(R.drawable.sprite_4),
        leadingDescription = stringResource(R.string.cd_spoiler),
        modifier = modifier.semantics {
            stateDescription = if (deployed) deployedLabel else readyLabel
        }
    )
}
