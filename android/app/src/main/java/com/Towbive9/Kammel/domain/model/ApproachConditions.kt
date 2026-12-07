package com.Towbive9.Kammel.domain.model

data class ApproachConditions(
    val stageIndex: Int,
    val airfieldNameRes: Int,
    val grip: GripClass,
    val headwindKt: Int,
    val slopePct: Float,
    val corridorStartM: Float,
    val corridorEndM: Float,
    val markers: List<TouchdownMarker>,
    val seed: Long,
    val fallback: Boolean
) {
    val corridorCentreM: Float
        get() = (corridorStartM + corridorEndM) / 2f
}
