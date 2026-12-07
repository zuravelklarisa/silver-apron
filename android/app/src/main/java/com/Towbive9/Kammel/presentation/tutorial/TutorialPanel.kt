package com.Towbive9.Kammel.presentation.tutorial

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.di.AppViewModelFactory
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.core.ui.GlassPanel
import com.Towbive9.Kammel.core.ui.ScreenBackground
import com.Towbive9.Kammel.core.ui.SecondaryButton

@Composable
fun TutorialPanel(
    factory: AppViewModelFactory,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tutorialViewModel: TutorialViewModel = viewModel(factory = factory)
    val coachMarksSeen by tutorialViewModel.coachMarksSeen.collectAsStateWithLifecycle()

    ScreenBackground(
        modifier = modifier,
        overlay = listOf(
            Color(0xE6111114),
            Color(0xF2141418),
            Color(0xF21F1F24)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium,
                color = AppPalette.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RuleSection(
                    drawable = R.drawable.sprite_2,
                    titleRes = R.string.rules_brief_title,
                    bodyRes = R.string.rules_brief_body
                )
                RuleSection(
                    drawable = R.drawable.sprite_1,
                    titleRes = R.string.rules_approach_title,
                    bodyRes = R.string.rules_approach_body
                )
                RuleSection(
                    drawable = R.drawable.sprite_4,
                    titleRes = R.string.rules_rollout_title,
                    bodyRes = R.string.rules_rollout_body
                )
                RuleSection(
                    drawable = R.drawable.sprite_3,
                    titleRes = R.string.rules_stage_title,
                    bodyRes = R.string.rules_stage_body
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.replay_coach),
                onClick = tutorialViewModel::replayCoachMarks,
                enabled = coachMarksSeen,
                accent = AppPalette.SecondaryAccent,
                borderColor = AppPalette.SecondaryAccent.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.back),
                onClick = onBack,
                accent = AppPalette.TextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun RuleSection(
    drawable: Int,
    titleRes: Int,
    bodyRes: Int
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(drawable),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = AppPalette.TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(bodyRes),
            style = MaterialTheme.typography.bodyLarge,
            color = AppPalette.TextSecondary,
            fontSize = 14.sp
        )
    }
}
