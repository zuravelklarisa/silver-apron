package com.Towbive9.Kammel.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.core.ui.markerLabelRes
import kotlin.math.roundToInt

@Composable
fun SelectorChip(
    title: String,
    caption: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    chipHeight: Int = 56
) {
    val selectedState = stringResource(R.string.state_selected)
    val unselectedState = stringResource(R.string.state_not_selected)
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(chipHeight.dp)
            .semantics {
                stateDescription = if (selected) selectedState else unselectedState
            },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            AppPalette.PrimaryAccent.copy(alpha = 0.18f)
        } else {
            AppPalette.SurfaceAlt.copy(alpha = 0.6f)
        },
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) AppPalette.PrimaryAccent else Color(0x1AFFFFFF)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = if (selected) AppPalette.TextPrimary else AppPalette.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) AppPalette.SecondaryAccent else AppPalette.TextTertiary,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MarkerSelector(
    state: GameUiState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        state.markers.forEach { marker ->
            SelectorChip(
                title = stringResource(markerLabelRes(marker.index)),
                caption = stringResource(
                    R.string.fmt_dist,
                    marker.distanceM.roundToInt()
                ),
                selected = marker.index == state.selectedMarker,
                onClick = { onSelect(marker.index) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
