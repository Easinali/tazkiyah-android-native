# Tazkiyah Android — ProGuard / R8 rules for release builds
#
# This file is referenced from app/build.gradle (release buildType).
# It was missing from the repository, which breaks/incomplete the release
# build configuration. These are the default keep rules needed for a
# Jetpack Compose + AndroidX app.

# Keep Kotlin metadata for reflection-free Compose / AndroidX libraries.
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep the application entry point.
-keep class app.tazkiyah.prayer.** { *; }

# Keep Compose runtime internals used by the compiler.
-dontwarn androidx.compose.**
-dontwarn androidx.compose.ui.**

# Keep Parcelize / data classes if ever used with Intents.
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# Keep generic type info for AndroidX / Room / DataStore reflection.
-keep class kotlinx.** { *; }
-dontwarn kotlinx.**

# Standard Android platform keep rules.
-dontwarn org.xmlpull.v1.**
-dontwarn org.kxml2.**
-dontwarn android.**
