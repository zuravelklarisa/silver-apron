package com.Towbive9.Kammel.presentation.menu

import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.domain.model.GripClass

data class MenuUiState(
    val stageNumber: Int = 1,
    val stageCount: Int = 5,
    val airfieldNameRes: Int = R.string.airfield_1,
    val grip: GripClass = GripClass.DRY,
    val headwindKt: Int = 0,
    val slopePct: Float = 0f,
    val bestScore: Int = 0,
    val landings: Int = 0,
    val onTargetPercent: Int = 0
) {
    val hasHistory: Boolean
        get() = landings > 0 && bestScore > 0
}
