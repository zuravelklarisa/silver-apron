package com.Towbive9.Kammel.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.core.ui.GlassPanel
import com.Towbive9.Kammel.core.ui.SecondaryButton

@Composable
fun CoachOverlay(
    step: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleRes = when (step) {
        0 -> R.string.coach_title_1
        1 -> R.string.coach_title_2
        else -> R.string.coach_title_3
    }
    val bodyRes = when (step) {
        0 -> R.string.coach_body_1
        1 -> R.string.coach_body_2
        else -> R.string.coach_body_3
    }
    val alignment = if (step == 0) Alignment.TopCenter else Alignment.BottomCenter
    val lastStep = step >= GameConfig.COACH_STEPS - 1

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x9E000000))
            .clickable { onAdvance() },
        contentAlignment = alignment
    ) {
        GlassPanel(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 96.dp)
                .fillMaxWidth(),
            cornerRadius = 22.dp
        ) {
            Text(
                text = stringResource(
                    R.string.fmt_coach_step,
                    step + 1,
                    GameConfig.COACH_STEPS
                ),
                color = AppPalette.SecondaryAccent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = AppPalette.TextPrimary
                )
                Text(
                    text = stringResource(bodyRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppPalette.TextSecondary,
                    fontSize = 14.sp
                )
                SecondaryButton(
                    text = if (lastStep) {
                        stringResource(R.string.got_it)
                    } else {
                        stringResource(R.string.next)
                    },
                    onClick = onAdvance,
                    accent = AppPalette.TextPrimary
                )
            }
        }
    }
}
