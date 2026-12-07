package com.Towbive9.Kammel.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Towbive9.Kammel.core.config.GameConfig
import com.Towbive9.Kammel.domain.model.LandingRecord
import com.Towbive9.Kammel.domain.model.PlayerProgress

class ProgressPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun read(): PlayerProgress = PlayerProgress(
        stageIndex = prefs.getInt(KEY_STAGE, 0),
        attempt = prefs.getInt(KEY_ATTEMPT, 0),
        bestScore = prefs.getInt(KEY_BEST, 0),
        landings = prefs.getInt(KEY_LANDINGS, 0),
        onTargetLandings = prefs.getInt(KEY_ON_TARGET, 0),
        tutorialSeen = prefs.getBoolean(KEY_TUTORIAL, false),
        records = decode(prefs.getString(KEY_RECORDS, "").orEmpty())
    )

    fun write(progress: PlayerProgress) {
        prefs.edit()
            .putInt(KEY_STAGE, progress.stageIndex)
            .putInt(KEY_ATTEMPT, progress.attempt)
            .putInt(KEY_BEST, progress.bestScore)
            .putInt(KEY_LANDINGS, progress.landings)
            .putInt(KEY_ON_TARGET, progress.onTargetLandings)
            .putBoolean(KEY_TUTORIAL, progress.tutorialSeen)
            .putString(KEY_RECORDS, encode(progress.records))
            .apply()
    }

    private fun encode(records: List<LandingRecord>): String =
        records.take(GameConfig.RECORD_HISTORY).joinToString(RECORD_SEPARATOR) { record ->
            listOf(
                record.stageIndex.toString(),
                record.score.toString(),
                record.touchdownErrorM.toString(),
                if (record.onTarget) "1" else "0",
                record.seed.toString()
            ).joinToString(FIELD_SEPARATOR)
        }

    private fun decode(raw: String): List<LandingRecord> {
        if (raw.isEmpty()) {
            return emptyList()
        }
        return raw.split(RECORD_SEPARATOR).mapNotNull { chunk ->
            val parts = chunk.split(FIELD_SEPARATOR)
            if (parts.size != 5) {
                null
            } else {
                LandingRecord(
                    stageIndex = parts[0].toIntOrNull() ?: 0,
                    score = parts[1].toIntOrNull() ?: 0,
                    touchdownErrorM = parts[2].toIntOrNull() ?: 0,
                    onTarget = parts[3] == "1",
                    seed = parts[4].toLongOrNull() ?: 0L
                )
            }
        }
    }

    private companion object {
        const val STORE = "silver_apron_progress"
        const val KEY_STAGE = "stage_index"
        const val KEY_ATTEMPT = "attempt"
        const val KEY_BEST = "best_score"
        const val KEY_LANDINGS = "landings"
        const val KEY_ON_TARGET = "on_target_landings"
        const val KEY_TUTORIAL = "tutorial_seen"
        const val KEY_RECORDS = "records"
        const val RECORD_SEPARATOR = ";"
        const val FIELD_SEPARATOR = ","
    }
}
