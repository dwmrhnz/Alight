package io.github.dwmrhnz.alight.domain

enum class AlertStage {
    IDLE,
    TRACKING,
    STAGE_1_EARLY_WARNING,
    STAGE_2_FINAL_ALARM,
}

data class AlertEvaluationState(
    val stage: AlertStage = AlertStage.IDLE,
    val isAlertActive: Boolean = false,
    val mutedStage: AlertStage? = null,
    val consecutiveStage1Hits: Int = 0,
    val consecutiveStage2Hits: Int = 0,
)

class AlertStageEvaluator(
    private val stage1RadiusMeters: Int,
    private val stage2RadiusMeters: Int,
    private val maxAcceptableAccuracyMeters: Float = 150f,
    private val requiredConsecutiveFixes: Int = 2,
) {
    init {
        require(stage2RadiusMeters > 0) { "stage2RadiusMeters must be > 0" }
        require(stage1RadiusMeters > stage2RadiusMeters) { "stage1RadiusMeters must be > stage2RadiusMeters" }
        require(requiredConsecutiveFixes >= 1) { "requiredConsecutiveFixes must be >= 1" }
        require(maxAcceptableAccuracyMeters > 0f && maxAcceptableAccuracyMeters.isFinite()) {
            "maxAcceptableAccuracyMeters must be finite and > 0"
        }
    }

    var state: AlertEvaluationState = AlertEvaluationState()
        private set

    fun start(): AlertEvaluationState {
        state = AlertEvaluationState(stage = AlertStage.TRACKING)
        return state
    }

    fun reset(): AlertEvaluationState {
        state = AlertEvaluationState()
        return state
    }

    fun muteCurrentAlert(): AlertEvaluationState {
        if (!state.isAlertActive) return state
        state = state.copy(
            isAlertActive = false,
            mutedStage = state.stage,
        )
        return state
    }

    fun evaluate(distanceMeters: Double, accuracyMeters: Float): AlertEvaluationState {
        if (state.stage == AlertStage.IDLE) return state

        val isValidFix = accuracyMeters.isFinite() &&
            accuracyMeters > 0f &&
            accuracyMeters <= maxAcceptableAccuracyMeters &&
            distanceMeters.isFinite() &&
            distanceMeters >= 0.0

        if (!isValidFix) return state

        val nextStage1Hits = if (distanceMeters <= stage1RadiusMeters) {
            state.consecutiveStage1Hits + 1
        } else {
            0
        }

        val nextStage2Hits = if (distanceMeters <= stage2RadiusMeters) {
            state.consecutiveStage2Hits + 1
        } else {
            0
        }

        var nextStage = state.stage
        var nextAlertActive = state.isAlertActive

        if (nextStage != AlertStage.STAGE_2_FINAL_ALARM && nextStage2Hits >= requiredConsecutiveFixes) {
            nextStage = AlertStage.STAGE_2_FINAL_ALARM
            nextAlertActive = state.mutedStage != AlertStage.STAGE_2_FINAL_ALARM
        } else if (nextStage == AlertStage.TRACKING && nextStage1Hits >= requiredConsecutiveFixes) {
            nextStage = AlertStage.STAGE_1_EARLY_WARNING
            nextAlertActive = state.mutedStage != AlertStage.STAGE_1_EARLY_WARNING
        }

        state = state.copy(
            stage = nextStage,
            isAlertActive = nextAlertActive,
            consecutiveStage1Hits = nextStage1Hits,
            consecutiveStage2Hits = nextStage2Hits,
        )
        return state
    }
}
