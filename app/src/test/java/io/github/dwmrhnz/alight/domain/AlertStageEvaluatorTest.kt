package io.github.dwmrhnz.alight.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertStageEvaluatorTest {

    @Test
    fun constructorRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException::class.java) {
            AlertStageEvaluator(stage1RadiusMeters = 500, stage2RadiusMeters = 500)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AlertStageEvaluator(stage1RadiusMeters = 400, stage2RadiusMeters = 500)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AlertStageEvaluator(stage1RadiusMeters = 1500, stage2RadiusMeters = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AlertStageEvaluator(stage1RadiusMeters = 1500, stage2RadiusMeters = -100)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AlertStageEvaluator(
                stage1RadiusMeters = 1500,
                stage2RadiusMeters = 500,
                requiredConsecutiveFixes = 0,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            AlertStageEvaluator(
                stage1RadiusMeters = 1500,
                stage2RadiusMeters = 500,
                maxAcceptableAccuracyMeters = 0f,
            )
        }
    }

    @Test
    fun evaluateDoesNothingWhileIdle() {
        val evaluator = AlertStageEvaluator(1500, 500)
        val result = evaluator.evaluate(distanceMeters = 100.0, accuracyMeters = 10f)
        assertEquals(AlertStage.IDLE, result.stage)
        assertFalse(result.isAlertActive)
    }

    @Test
    fun singleGpsGlitchInsideStage1DoesNotTriggerAlarm() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()

        val first = evaluator.evaluate(distanceMeters = 1200.0, accuracyMeters = 15f)
        assertEquals(AlertStage.TRACKING, first.stage)
        assertFalse(first.isAlertActive)
        assertEquals(1, first.consecutiveStage1Hits)

        val bounce = evaluator.evaluate(distanceMeters = 2500.0, accuracyMeters = 15f)
        assertEquals(AlertStage.TRACKING, bounce.stage)
        assertFalse(bounce.isAlertActive)
        assertEquals(0, bounce.consecutiveStage1Hits)
    }

    @Test
    fun poorAccuracyAndInvalidFixesAreIgnored() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()

        evaluator.evaluate(distanceMeters = 200.0, accuracyMeters = 151f)
        evaluator.evaluate(distanceMeters = 200.0, accuracyMeters = 300f)
        evaluator.evaluate(distanceMeters = 200.0, accuracyMeters = 0f)
        evaluator.evaluate(distanceMeters = -10.0, accuracyMeters = 10f)
        val result = evaluator.evaluate(distanceMeters = Double.NaN, accuracyMeters = 10f)

        assertEquals(AlertStage.TRACKING, result.stage)
        assertFalse(result.isAlertActive)
        assertEquals(0, result.consecutiveStage1Hits)
        assertEquals(0, result.consecutiveStage2Hits)
    }

    @Test
    fun twoConsecutiveValidFixesTriggerStage1() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()

        val first = evaluator.evaluate(distanceMeters = 1500.0, accuracyMeters = 20f)
        assertEquals(AlertStage.TRACKING, first.stage)
        assertFalse(first.isAlertActive)

        val second = evaluator.evaluate(distanceMeters = 1400.0, accuracyMeters = 20f)
        assertEquals(AlertStage.STAGE_1_EARLY_WARNING, second.stage)
        assertTrue(second.isAlertActive)
    }

    @Test
    fun mutedStage1StaysMutedOnSubsequentStage1Fixes() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()
        evaluator.evaluate(1200.0, 15f)
        evaluator.evaluate(1100.0, 15f)

        val muted = evaluator.muteCurrentAlert()
        assertEquals(AlertStage.STAGE_1_EARLY_WARNING, muted.stage)
        assertFalse(muted.isAlertActive)
        assertEquals(AlertStage.STAGE_1_EARLY_WARNING, muted.mutedStage)

        val afterMute = evaluator.evaluate(900.0, 15f)
        assertEquals(AlertStage.STAGE_1_EARLY_WARNING, afterMute.stage)
        assertFalse(afterMute.isAlertActive)
    }

    @Test
    fun gpsBounceOutsideRadiusDoesNotDowngradeStage() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()
        evaluator.evaluate(1200.0, 15f)
        evaluator.evaluate(1100.0, 15f)

        val bounced = evaluator.evaluate(1800.0, 15f)
        assertEquals(AlertStage.STAGE_1_EARLY_WARNING, bounced.stage)
        assertTrue(bounced.isAlertActive)
        assertEquals(0, bounced.consecutiveStage1Hits)
    }

    @Test
    fun mutedStage1StillEscalatesToStage2AndReEnablesAlert() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()
        evaluator.evaluate(1200.0, 15f)
        evaluator.evaluate(1100.0, 15f)
        evaluator.muteCurrentAlert()

        val firstStage2 = evaluator.evaluate(450.0, 15f)
        assertEquals(AlertStage.STAGE_1_EARLY_WARNING, firstStage2.stage)
        assertFalse(firstStage2.isAlertActive)

        val secondStage2 = evaluator.evaluate(350.0, 15f)
        assertEquals(AlertStage.STAGE_2_FINAL_ALARM, secondStage2.stage)
        assertTrue(secondStage2.isAlertActive)

        val mutedStage2 = evaluator.muteCurrentAlert()
        assertFalse(mutedStage2.isAlertActive)
        assertEquals(AlertStage.STAGE_2_FINAL_ALARM, mutedStage2.mutedStage)

        val subsequentStage2 = evaluator.evaluate(200.0, 10f)
        assertEquals(AlertStage.STAGE_2_FINAL_ALARM, subsequentStage2.stage)
        assertFalse(subsequentStage2.isAlertActive)
    }

    @Test
    fun directJumpFromTrackingIntoStage2EscalatesDirectlyToStage2() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()

        val first = evaluator.evaluate(300.0, 12f)
        assertEquals(AlertStage.TRACKING, first.stage)
        assertFalse(first.isAlertActive)

        val second = evaluator.evaluate(250.0, 12f)
        assertEquals(AlertStage.STAGE_2_FINAL_ALARM, second.stage)
        assertTrue(second.isAlertActive)
    }

    @Test
    fun resetClearsAllStateBackToIdle() {
        val evaluator = AlertStageEvaluator(1500, 500)
        evaluator.start()
        evaluator.evaluate(300.0, 12f)
        evaluator.evaluate(250.0, 12f)
        evaluator.muteCurrentAlert()

        val resetState = evaluator.reset()
        assertEquals(AlertStage.IDLE, resetState.stage)
        assertFalse(resetState.isAlertActive)
        assertNull(resetState.mutedStage)
        assertEquals(0, resetState.consecutiveStage1Hits)
        assertEquals(0, resetState.consecutiveStage2Hits)
    }
}
