package com.Towbive9.Kammel.presentation.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.ui.payloadLabelRes
import com.Towbive9.Kammel.domain.model.PayloadClass
import kotlin.math.roundToInt

@Composable
fun WeightSelector(
    selected: PayloadClass,
    onSelect: (PayloadClass) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PayloadClass.entries.forEach { payload ->
            SelectorChip(
                title = stringResource(payloadLabelRes(payload)),
                caption = stringResource(R.string.fmt_vref, payload.vrefKt.roundToInt()),
                selected = payload == selected,
                onClick = { onSelect(payload) },
                modifier = Modifier.weight(1f),
                chipHeight = 52
            )
        }
    }
}
