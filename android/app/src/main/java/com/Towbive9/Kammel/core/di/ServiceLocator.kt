package com.Towbive9.Kammel.core.di

import android.content.Context
import com.Towbive9.Kammel.data.local.ProgressPreferences
import com.Towbive9.Kammel.data.repository.ProgressRepositoryImpl
import com.Towbive9.Kammel.data.sample.SampleData
import com.Towbive9.Kammel.domain.model.Airfield
import com.Towbive9.Kammel.domain.repository.ProgressRepository
import com.Towbive9.Kammel.domain.usecase.EvaluateLandingUseCase
import com.Towbive9.Kammel.domain.usecase.GenerateApproachUseCase

object ServiceLocator {

    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    val airfields: List<Airfield> by lazy { SampleData.airfields }

    val generateApproach: GenerateApproachUseCase by lazy { GenerateApproachUseCase(airfields) }

    val evaluateLanding: EvaluateLandingUseCase by lazy { EvaluateLandingUseCase() }

    val progressRepository: ProgressRepository by lazy {
        ProgressRepositoryImpl(ProgressPreferences(checkNotNull(appContext)))
    }
}
