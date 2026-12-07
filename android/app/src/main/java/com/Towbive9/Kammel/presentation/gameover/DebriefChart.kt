package com.Towbive9.Kammel.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.domain.model.LandingResult
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DebriefChart(
    result: LandingResult,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(result) {
        revealed = true
    }
    val grow by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "chartGrow"
    )

    val touchdownDelta = (result.touchdownM - result.targetM).roundToInt()
    val stopDelta = (result.stopM - result.corridorCentreM).roundToInt()
    val touchdownColor = deltaColor(abs(touchdownDelta).toFloat(), GameConfig.ON_TARGET_M)
    val stopColor = if (result.stopPass) AppPalette.SignalOk else AppPalette.SignalDanger

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ChartRowLabel(
            captionRes = R.string.chart_touchdown,
            value = stringResource(R.string.fmt_delta, touchdownDelta),
            valueColor = touchdownColor
        )
        ChartTrack(
            corridorStartM = result.corridorStartM,
            corridorEndM = result.corridorEndM,
            targetM = result.targetM,
            actualM = result.touchdownM,
            tickM = null,
            actualColor = touchdownColor,
            grow = grow
        )
        Spacer(modifier = Modifier.height(2.dp))
        ChartRowLabel(
            captionRes = R.string.chart_braking,
            value = stringResource(R.string.fmt_delta, stopDelta),
            valueColor = stopColor
        )
        ChartTrack(
            corridorStartM = result.corridorStartM,
            corridorEndM = result.corridorEndM,
            targetM = result.corridorCentreM,
            actualM = result.stopM,
            tickM = result.brakingStartM,
            actualColor = stopColor,
            grow = grow
        )
        ScaleRow()
    }
}

private fun deltaColor(error: Float, onTarget: Float): Color = when {
    error <= onTarget -> AppPalette.SignalOk
    error <= GameConfig.TOUCHDOWN_TOLERANCE_M -> AppPalette.SignalCaution
    else -> AppPalette.SignalDanger
}

@Composable
private fun ChartRowLabel(captionRes: Int, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(captionRes),
            style = MaterialTheme.typography.labelSmall,
            color = AppPalette.TextTertiary,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            color = valueColor,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ChartTrack(
    corridorStartM: Float,
    corridorEndM: Float,
    targetM: Float,
    actualM: Float,
    tickM: Float?,
    actualColor: Color,
    grow: Float
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
    ) {
        val pad = 6f
        val usable = size.width - pad * 2f
        val mid = size.height / 2f
        val xOf = { metres: Float ->
            pad + usable * (metres / GameConfig.RUNWAY_LENGTH_M).coerceIn(0f, 1f)
        }

        drawRoundRect(
            color = AppPalette.BackgroundRaised,
            topLeft = Offset(pad, mid - 7f),
            size = Size(usable, 14f),
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawRect(
            color = AppPalette.SignalOk.copy(alpha = 0.22f),
            topLeft = Offset(xOf(corridorStartM), mid - 7f),
            size = Size(xOf(corridorEndM) - xOf(corridorStartM), 14f)
        )

        if (tickM != null) {
            drawLine(
                color = AppPalette.SignalCaution.copy(alpha = 0.9f),
                start = Offset(xOf(tickM), mid - 12f),
                end = Offset(xOf(tickM), mid + 12f),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
            )
        }

        drawLine(
            color = AppPalette.TextTertiary,
            start = Offset(xOf(targetM), mid),
            end = Offset(xOf(targetM) + (xOf(actualM) - xOf(targetM)) * grow, mid),
            strokeWidth = 2f
        )

        drawCircle(
            color = AppPalette.SecondaryAccent,
            radius = 9f,
            center = Offset(xOf(targetM), mid),
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = actualColor,
            radius = 9f * grow,
            center = Offset(xOf(actualM), mid)
        )
    }
}

@Composable
private fun ScaleRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ScaleLabel(value = 0)
        ScaleLabel(value = 800)
        ScaleLabel(value = 1600)
        ScaleLabel(value = 2400)
    }
}

@Composable
private fun ScaleLabel(value: Int) {
    Text(
        text = stringResource(R.string.fmt_scale, value),
        color = AppPalette.TextTertiary,
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp
    )
}
