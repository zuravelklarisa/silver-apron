package com.Towbive9.Kammel.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.core.theme.AppPalette

private const val SPAN_M = GameConfig.RUNWAY_LENGTH_M - GameConfig.START_DISTANCE_M

private fun fraction(metres: Float): Float =
    ((metres - GameConfig.START_DISTANCE_M) / SPAN_M).coerceIn(0f, 1f)

@Composable
fun RunwayBoard(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "boardDecor")
    val corridorPulse by transition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "corridorPulse"
    )

    BoxWithConstraints(modifier = modifier) {
        val frame = 13.dp
        val usable = maxWidth - frame * 2
        val runwayTop = maxHeight * 0.74f
        val aircraftSize = 56.dp
        val markerSize = 24.dp
        val groundY = runwayTop - aircraftSize * 0.72f
        val altitudeFraction = (state.altitudeM / GameConfig.START_ALTITUDE_M).coerceIn(0f, 1f)
        val aircraftX = frame + usable * fraction(state.aircraftM)
        val aircraftY = groundY - (groundY - frame) * altitudeFraction
        val corridorMid = frame + usable * fraction(state.corridorCentreM)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val framePx = frame.toPx()
            val usablePx = size.width - framePx * 2f
            val runwayTopPx = size.height * 0.74f
            val runwayHeight = size.height - runwayTopPx - framePx
            val xOf = { metres: Float -> framePx + usablePx * fraction(metres) }

            drawRect(
                brush = Brush.verticalGradient(
                    listOf(AppPalette.SkyTop, AppPalette.SkyBottom),
                    startY = 0f,
                    endY = runwayTopPx
                ),
                topLeft = Offset(0f, 0f),
                size = Size(size.width, runwayTopPx)
            )

            val cloudColor = Color(0x0FFFFFFF)
            drawRoundRect(
                color = cloudColor,
                topLeft = Offset(size.width * 0.08f, runwayTopPx * 0.22f),
                size = Size(size.width * 0.30f, 10f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = cloudColor,
                topLeft = Offset(size.width * 0.52f, runwayTopPx * 0.36f),
                size = Size(size.width * 0.26f, 8f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = cloudColor,
                topLeft = Offset(size.width * 0.30f, runwayTopPx * 0.54f),
                size = Size(size.width * 0.22f, 7f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            drawLine(
                color = AppPalette.PrimaryAccent.copy(alpha = 0.34f),
                start = Offset(0f, runwayTopPx),
                end = Offset(size.width, runwayTopPx),
                strokeWidth = 2f
            )

            drawRect(
                color = AppPalette.BackgroundRaised,
                topLeft = Offset(0f, runwayTopPx),
                size = Size(size.width, size.height - runwayTopPx)
            )

            val thresholdX = xOf(0f)
            val runwayEndX = xOf(GameConfig.RUNWAY_LENGTH_M)
            drawRect(
                color = AppPalette.SurfaceAlt,
                topLeft = Offset(thresholdX, runwayTopPx),
                size = Size(runwayEndX - thresholdX, runwayHeight)
            )

            val keyHeight = runwayHeight / 9f
            for (key in 0 until 6) {
                drawRect(
                    color = AppPalette.TextSecondary.copy(alpha = 0.45f),
                    topLeft = Offset(
                        thresholdX + 3f,
                        runwayTopPx + keyHeight * (key * 1.5f) + 2f
                    ),
                    size = Size(usablePx * 0.018f, keyHeight)
                )
            }

            val centreY = runwayTopPx + runwayHeight * 0.55f
            drawLine(
                color = AppPalette.TextSecondary.copy(alpha = 0.40f),
                start = Offset(thresholdX + usablePx * 0.03f, centreY),
                end = Offset(runwayEndX, centreY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f),
                cap = StrokeCap.Butt
            )

            val corridorStartX = xOf(state.corridorStartM)
            val corridorEndX = xOf(state.corridorEndM)
            val corridorOk = state.phase != GamePhase.ROLLOUT || state.projectionInside
            val corridorColor = if (corridorOk) AppPalette.SignalOk else AppPalette.SignalDanger
            val corridorAlpha = if (state.phase == GamePhase.ROLLOUT) corridorPulse else 0.16f
            drawRect(
                color = corridorColor.copy(alpha = corridorAlpha),
                topLeft = Offset(corridorStartX, runwayTopPx),
                size = Size(corridorEndX - corridorStartX, runwayHeight)
            )
            drawLine(
                color = corridorColor.copy(alpha = 0.6f),
                start = Offset(corridorStartX, runwayTopPx),
                end = Offset(corridorStartX, runwayTopPx + runwayHeight),
                strokeWidth = 3f
            )
            drawLine(
                color = corridorColor.copy(alpha = 0.6f),
                start = Offset(corridorEndX, runwayTopPx),
                end = Offset(corridorEndX, runwayTopPx + runwayHeight),
                strokeWidth = 3f
            )

            if (state.phase != GamePhase.BRIEF) {
                val projectionX = xOf(state.projectionM)
                drawLine(
                    color = AppPalette.SignalCaution,
                    start = Offset(projectionX, framePx),
                    end = Offset(projectionX, size.height - framePx),
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }

            if (state.touchdownPulse > 0f) {
                val pulse = state.touchdownPulse
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f * pulse),
                    radius = (1f - pulse) * 110f + 10f,
                    center = Offset(xOf(state.aircraftM), runwayTopPx)
                )
            }
        }

        state.markers.forEach { marker ->
            val selected = marker.index == state.selectedMarker
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = if (selected) {
                    stringResource(R.string.cd_marker)
                } else {
                    null
                },
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = frame + usable * fraction(marker.distanceM) - markerSize / 2,
                        y = runwayTop - markerSize - 2.dp
                    )
                    .size(markerSize)
                    .alpha(if (selected) 1f else 0.45f)
            )
        }

        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_aircraft),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = aircraftX - aircraftSize / 2, y = aircraftY)
                .size(aircraftSize)
                .rotate(-state.pitchDeg)
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = corridorMid - 32.dp, y = runwayTop + 6.dp)
                .size(width = 64.dp, height = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.label_stop_box),
                color = AppPalette.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}
