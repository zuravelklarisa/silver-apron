package com.Towbive9.Kammel.data.sample

import com.Towbive9.Kammel.R
import com.Towbive9.Kammel.domain.model.Airfield
import com.Towbive9.Kammel.domain.model.GripClass

object SampleData {

    val airfields: List<Airfield> = listOf(
        Airfield(
            nameRes = R.string.airfield_1,
            grip = GripClass.DRY,
            headwindKt = 8,
            slopePct = 0.4f,
            corridorStartM = 900f,
            corridorEndM = 1800f
        ),
        Airfield(
            nameRes = R.string.airfield_2,
            grip = GripClass.DAMP,
            headwindKt = 4,
            slopePct = -0.6f,
            corridorStartM = 950f,
            corridorEndM = 1700f
        ),
        Airfield(
            nameRes = R.string.airfield_3,
            grip = GripClass.WET,
            headwindKt = -6,
            slopePct = 0.2f,
            corridorStartM = 1000f,
            corridorEndM = 1600f
        ),
        Airfield(
            nameRes = R.string.airfield_4,
            grip = GripClass.WET,
            headwindKt = -12,
            slopePct = -1.1f,
            corridorStartM = 1050f,
            corridorEndM = 1550f
        ),
        Airfield(
            nameRes = R.string.airfield_5,
            grip = GripClass.ICY,
            headwindKt = 10,
            slopePct = -0.3f,
            corridorStartM = 1100f,
            corridorEndM = 1500f
        )
    )
}
