package io.github.dwmrhnz.alight.audio

enum class AlertToneProfile(val isLooping: Boolean) {
    /** Early warning: two soft notes followed by a calm pause. Loops until stopped. */
    STAGE_1_GENTLE(isLooping = true),

    /** Final alarm: three faster, brighter notes meant to wake the passenger. Loops until stopped. */
    STAGE_2_URGENT(isLooping = true),

    /** Short one-shot chime for the in-app test button. */
    TEST_CHIME(isLooping = false),
}
