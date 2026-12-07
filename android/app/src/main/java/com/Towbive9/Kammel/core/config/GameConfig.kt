package com.Towbive9.Kammel.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val TICK_MS = 16L
    const val APPROACH_TIME_SCALE = 1.4f
    const val ROLLOUT_TIME_SCALE = 3.0f

    const val RUNWAY_LENGTH_M = 2400f
    const val START_DISTANCE_M = -600f
    const val START_ALTITUDE_M = 70f

    const val BASE_DESCENT_MS = 4.8f
    const val DESCENT_PER_KNOT = 0.060f
    const val MIN_DESCENT_MS = 1.2f
    const val MAX_DESCENT_MS = 9.0f
    const val FLARE_ALTITUDE_M = 12f
    const val FLARE_ENERGY_BAND_KT = 20f
    const val FLARE_ENERGY_RANGE_KT = 25f
    const val DEMO_SPEED_FLOOR_KT = 4f

    const val THROTTLE_ACCEL_KT = 3.0f
    const val IDLE_DECEL_KT = 2.5f
    const val MIN_SPEED_KT = 100f
    const val MAX_SPEED_KT = 200f

    const val BRAKE_AUTHORITY = 0.55f
    const val ROLL_FRICTION = 0.45f
    const val SPOILER_FACTOR = 1.18f
    const val SPOILER_WINDOW_MS = 1500L
    const val BRAKE_RAMP_PER_S = 2.5f

    const val SKID_SPEED_MS = 45f
    const val SKID_BRAKE_LEVEL = 0.75f
    const val SKID_GRIP_FACTOR = 0.55f
    const val SKID_DURATION_MS = 1500L

    const val IDEAL_SPEED_OFFSET_KT = 3f
    const val SPEED_BAND_LOW_KT = 5f
    const val SPEED_BAND_HIGH_KT = 12f
    const val TOUCHDOWN_TOLERANCE_M = 140f
    const val ON_TARGET_M = 70f

    const val HARD_TOUCHDOWN_MS = 5.0f
    const val SHORT_TOUCHDOWN_M = 120f
    const val LONG_TOUCHDOWN_M = 900f
    const val BALKED_DISTANCE_M = 1200f

    const val SPOILER_BONUS = 120
    const val SMOOTH_BRAKE_BONUS = 100
    const val GO_AROUND_SCORE_SHARE = 0.4f

    const val BRIEF_AUTO_COMMIT_MS = 14000L
    const val DEMO_ENGAGE_MS = 3000L
    const val COACH_STEP_MS = 2200L
    const val COACH_STEPS = 3

    const val MARKER_JITTER_M = 25
    const val WIND_JITTER_KT = 3
    const val SLOPE_JITTER_PCT = 0.3f
    const val CORRIDOR_SHRINK_PER_LOOP_M = 40f
    const val CORRIDOR_MIN_WIDTH_M = 320f
    const val WIND_GROWTH_PER_LOOP_KT = 2

    const val SOLVABILITY_MARGIN_M = 60f
    const val MAX_GENERATION_ATTEMPTS = 20

    const val RECORD_HISTORY = 5
    const val STAGE_COUNT = 5
}
