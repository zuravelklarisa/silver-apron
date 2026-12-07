package com.Towbive9.Kammel.presentation.gameover

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.di.AppViewModelFactory
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.core.ui.GlassPanel
import com.Towbive9.Kammel.core.ui.PrimaryButton
import com.Towbive9.Kammel.core.ui.ScreenBackground
import com.Towbive9.Kammel.core.ui.SecondaryButton
import com.Towbive9.Kammel.core.ui.outcomeColor
import com.Towbive9.Kammel.core.ui.outcomeLabelRes
import com.Towbive9.Kammel.domain.model.LandingResult

@Composable
fun GameOverScreen(
    factory: AppViewModelFactory,
    result: LandingResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(result) {
        revealed = true
    }
    val score by animateIntAsState(
        targetValue = if (revealed) result.score else 0,
        animationSpec = tween(durationMillis = 700, easing = LinearOutSlowInEasing),
        label = "scoreCountUp"
    )
    val stampScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.6f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
        label = "stampScale"
    )

    val verdictColor = outcomeColor(result.outcome)

    ScreenBackground(
        modifier = modifier,
        overlay = listOf(
            Color(0xE6111114),
            Color(0xF21F1F24),
            Color(0xF2111114)
        ),
        glow = Brush.radialGradient(
            colors = listOf(verdictColor.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(540f, 280f),
            radius = 760f
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_stamp),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(56.dp)
                    .scale(stampScale)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(outcomeLabelRes(result.outcome)),
                style = MaterialTheme.typography.headlineMedium,
                color = verdictColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (result.demo) {
                Text(
                    text = stringResource(R.string.demo_no_score),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppPalette.SecondaryAccent,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stringResource(R.string.fmt_score, score),
                        color = AppPalette.TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            R.string.fmt_multiplier,
                            result.payload.scoreMultiplier
                        ),
                        color = AppPalette.SecondaryAccent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                DebriefChart(result = result)
            }
            Spacer(modifier = Modifier.height(12.dp))
            VerdictChipRow(result = result)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (result.stagePassed) {
                    stringResource(
                        R.string.fmt_progress_unlocked,
                        state.stageNumber,
                        stringResource(state.airfieldNameRes)
                    )
                } else {
                    stringResource(R.string.fmt_progress_retry, state.stageNumber)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = AppPalette.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = stringResource(R.string.fly_again),
                onClick = onPlayAgain
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = stringResource(R.string.cd_back_menu)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
