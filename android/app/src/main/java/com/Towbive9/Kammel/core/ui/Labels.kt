package com.Towbive9.Kammel.core.ui

import androidx.compose.ui.graphics.Color
import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.core.theme.AppPalette
import com.Towbive9.Kammel.domain.model.GripClass
import com.Towbive9.Kammel.domain.model.LandingOutcome
import com.Towbive9.Kammel.domain.model.PayloadClass

fun gripLabelRes(grip: GripClass): Int = when (grip) {
    GripClass.DRY -> R.string.grip_dry
    GripClass.DAMP -> R.string.grip_damp
    GripClass.WET -> R.string.grip_wet
    GripClass.ICY -> R.string.grip_icy
}

fun gripColor(grip: GripClass): Color = when (grip) {
    GripClass.DRY -> AppPalette.SignalOk
    GripClass.DAMP -> AppPalette.SecondaryAccent
    GripClass.WET -> AppPalette.SignalCaution
    GripClass.ICY -> AppPalette.SignalDanger
}

fun payloadLabelRes(payload: PayloadClass): Int = when (payload) {
    PayloadClass.LIGHT -> R.string.payload_light
    PayloadClass.MEDIUM -> R.string.payload_medium
    PayloadClass.HEAVY -> R.string.payload_heavy
}

fun markerLabelRes(index: Int): Int = when (index) {
    0 -> R.string.marker_a
    1 -> R.string.marker_b
    else -> R.string.marker_c
}

fun outcomeLabelRes(outcome: LandingOutcome): Int = when (outcome) {
    LandingOutcome.TOUCHDOWN_LOGGED -> R.string.verdict_logged
    LandingOutcome.LONG_LANDING -> R.string.verdict_long
    LandingOutcome.SHORT_OF_MARKER -> R.string.verdict_short
    LandingOutcome.RUNWAY_OVERRUN -> R.string.verdict_overrun
    LandingOutcome.STOPPED_SHORT -> R.string.verdict_stopped_short
    LandingOutcome.HARD_TOUCHDOWN -> R.string.verdict_hard
    LandingOutcome.GO_AROUND -> R.string.verdict_go_around
}

fun outcomeColor(outcome: LandingOutcome): Color = when (outcome) {
    LandingOutcome.TOUCHDOWN_LOGGED -> AppPalette.SignalOk
    LandingOutcome.GO_AROUND -> AppPalette.SignalCaution
    else -> AppPalette.SignalDanger
}
