package com.Towbive9.Kammel.domain.model

data class Airfield(
    val nameRes: Int,
    val grip: GripClass,
    val headwindKt: Int,
    val slopePct: Float,
    val corridorStartM: Float,
    val corridorEndM: Float
)
