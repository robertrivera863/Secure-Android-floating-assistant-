# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the proguardFiles setting
# in the gradle-app module build.gradle file.

# Room
-keep @androidx.room.ProvidedAutoStateTracker class *
-keep class androidx.room.Room
-keep class androidx.room.RoomDatabase
-keep @androidx.room.Database class * { *; }
-keep @androidx.room.Dao interface * { *; }

# ML Kit
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Security
-keep class androidx.security.** { *; }

# Compose
-dontwarn androidx.compose.foundation.text.selection.SelectionDefaults
-dontwarn androidx.compose.runtime.Composable
-dontwarn androidx.compose.runtime.**

# Kotlin
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**

# General
-dontobfuscate
-optimizations !code/simplification/arithmetic