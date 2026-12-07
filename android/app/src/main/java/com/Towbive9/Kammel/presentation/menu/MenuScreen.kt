package com.Towbive9.Kammel.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.Towbive9.Kammel.core.ui.InstrumentTile
import com.Towbive9.Kammel.core.ui.PrimaryButton
import com.Towbive9.Kammel.core.ui.ScreenBackground
import com.Towbive9.Kammel.core.ui.SecondaryButton
import com.Towbive9.Kammel.core.ui.StatCard
import com.Towbive9.Kammel.core.ui.gripColor
import com.Towbive9.Kammel.core.ui.gripLabelRes

@Composable
fun MenuScreen(
    factory: AppViewModelFactory,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuViewModel: MenuViewModel = viewModel(factory = factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    MenuContent(
        state = state,
        onPlay = onPlay,
        onRules = onRules,
        modifier = modifier
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "menuDecor")
    val windsockAngle by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "windsockAngle"
    )
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }
    val sheetOffset by animateFloatAsState(
        targetValue = if (revealed) 0f else 24f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "menuSheetOffset"
    )
    val sheetAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "menuSheetAlpha"
    )

    ScreenBackground(
        modifier = modifier,
        overlay = listOf(
            Color(0x33111114),
            Color(0x66111114),
            Color(0xF21F1F24)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            TopStrip(
                stageText = stringResource(
                    R.string.fmt_stage_pill,
                    state.stageNumber,
                    state.stageCount
                )
            )
            Box(modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(R.drawable.sprite_3),
                    contentDescription = stringResource(R.string.cd_windsock),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 28.dp, bottom = 12.dp)
                        .size(86.dp)
                        .rotate(windsockAngle)
                )
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = sheetOffset.dp)
                    .alpha(sheetAlpha),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = AppPalette.Surface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, Color(0x1AFFFFFF))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppPalette.TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.menu_tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AppPalette.TextSecondary
                    )
                    AirfieldCard(state = state)
                    StatsBlock(state = state)
                    PrimaryButton(
                        text = stringResource(R.string.play),
                        onClick = onPlay
                    )
                    SecondaryButton(
                        text = stringResource(R.string.game_rules),
                        onClick = onRules
                    )
                }
            }
        }
    }
}

@Composable
private fun TopStrip(stageText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.app_title),
            style = MaterialTheme.typography.labelSmall,
            color = AppPalette.TextSecondary,
            letterSpacing = 2.0.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppPalette.Surface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, AppPalette.GlassBorder),
            modifier = Modifier.height(34.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stageText,
                    color = AppPalette.SecondaryAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun AirfieldCard(state: MenuUiState) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(R.string.menu_next_airfield),
            style = MaterialTheme.typography.labelSmall,
            color = AppPalette.TextTertiary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(state.airfieldNameRes),
            style = MaterialTheme.typography.titleMedium,
            color = AppPalette.TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InstrumentTile(
                caption = stringResource(R.string.tile_wind),
                value = windText(state.headwindKt),
                valueColor = AppPalette.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            InstrumentTile(
                caption = stringResource(R.string.tile_slope),
                value = stringResource(R.string.fmt_slope, state.slopePct),
                valueColor = AppPalette.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            InstrumentTile(
                caption = stringResource(R.string.tile_grip),
                value = stringResource(gripLabelRes(state.grip)),
                valueColor = gripColor(state.grip),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun windText(headwindKt: Int): String = if (headwindKt >= 0) {
    stringResource(R.string.fmt_wind_head, headwindKt)
} else {
    stringResource(R.string.fmt_wind_tail, -headwindKt)
}

private data class StatEntry(val label: String, val value: String, val accent: Color)

@Composable
private fun StatsBlock(state: MenuUiState) {
    val bestLabel = stringResource(R.string.stat_best)
    val bestValue = stringResource(R.string.fmt_score, state.bestScore)
    val landingsLabel = stringResource(R.string.stat_landings)
    val landingsValue = stringResource(R.string.fmt_score, state.landings)
    val targetLabel = stringResource(R.string.stat_on_target)
    val targetValue = stringResource(R.string.fmt_percent, state.onTargetPercent)
    val cards = mutableListOf<StatEntry>()
    if (state.bestScore > 0) {
        cards.add(StatEntry(bestLabel, bestValue, AppPalette.SecondaryAccent))
    }
    if (state.landings > 0) {
        cards.add(StatEntry(landingsLabel, landingsValue, AppPalette.SignalOk))
    }
    if (state.onTargetPercent > 0) {
        cards.add(StatEntry(targetLabel, targetValue, AppPalette.SignalCaution))
    }
    if (cards.size >= 2) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            cards.forEach { card ->
                StatCard(
                    label = card.label,
                    value = card.value,
                    accent = card.accent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        Text(
            text = stringResource(R.string.menu_no_landings),
            style = MaterialTheme.typography.bodyLarge,
            color = AppPalette.TextTertiary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
