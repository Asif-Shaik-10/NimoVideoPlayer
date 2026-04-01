# Nemo Video Player ProGuard Rules

# Keep ExoPlayer
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep Room entities
-keep class com.nemo.videoplayer.data.local.db.** { *; }

# Keep Hilt
-keep class dagger.hilt.** { *; }
-dontwarn dagger.hilt.**

# Keep Billing
-keep class com.android.vending.billing.** { *; }

# Keep data classes for serialization
-keepclassmembers class com.nemo.videoplayer.domain.model.** {
    <fields>;
    <init>(...);
}

# General Android rules
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
