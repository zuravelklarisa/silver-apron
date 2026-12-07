package com.Towbive9.Kammel.domain.model

enum class PayloadClass(
    val vrefKt: Float,
    val weightFactor: Float,
    val scoreMultiplier: Float
) {
    LIGHT(128f, 1.06f, 1.00f),
    MEDIUM(138f, 1.00f, 1.25f),
    HEAVY(148f, 0.88f, 1.60f)
}
