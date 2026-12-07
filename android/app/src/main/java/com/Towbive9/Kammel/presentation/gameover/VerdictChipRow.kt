package com.Towbive9.Kammel.presentation.gameover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.domain.model.LandingResult
import kotlin.math.roundToInt

@Composable
fun VerdictChipRow(
    result: LandingResult,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        VerdictChip(
            captionRes = R.string.chip_speed,
            passed = result.speedPass,
            value = stringResource(R.string.fmt_speed, result.touchdownSpeedKt.roundToInt()),
            modifier = Modifier.weight(1f)
        )
        VerdictChip(
            captionRes = R.string.chip_touchdown,
            passed = result.touchdownPass,
            value = stringResource(
                R.string.fmt_delta,
                result.touchdownErrorM.roundToInt()
            ),
            modifier = Modifier.weight(1f)
        )
        VerdictChip(
            captionRes = R.string.chip_stopping,
            passed = result.stopPass,
            value = stringResource(R.string.fmt_dist, result.stopM.roundToInt()),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VerdictChip(
    captionRes: Int,
    passed: Boolean,
    value: String,
    modifier: Modifier = Modifier
) {
    val accent: Color = if (passed) AppPalette.SignalOk else AppPalette.SignalDanger
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(captionRes),
                style = MaterialTheme.typography.labelSmall,
                color = AppPalette.TextTertiary,
                fontSize = 9.sp,
                letterSpacing = 1.0.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (passed) {
                    stringResource(R.string.chip_pass)
                } else {
                    stringResource(R.string.chip_miss)
                },
                color = accent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                color = AppPalette.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
