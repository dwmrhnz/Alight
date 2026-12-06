# ProGuard / R8 rules for Alight

# Keep annotations and inner classes required by kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep @Serializable models and generated serializers in io.github.dwmrhnz.alight.data.model
-keep @kotlinx.serialization.Serializable class io.github.dwmrhnz.alight.data.model.** { *; }
-keep,includedescriptorclasses class io.github.dwmrhnz.alight.data.model.**$$serializer { *; }
-keepclassmembers class io.github.dwmrhnz.alight.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class io.github.dwmrhnz.alight.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep enums used across tracking/audio state and Bundle saveable navigation
-keep enum io.github.dwmrhnz.alight.AlightScreen { *; }
-keep enum io.github.dwmrhnz.alight.domain.AlertStage { *; }
-keep enum io.github.dwmrhnz.alight.domain.PollingTier { *; }
-keep enum io.github.dwmrhnz.alight.audio.AudioOutputRoute { *; }
-keep enum io.github.dwmrhnz.alight.audio.AlertToneProfile { *; }
