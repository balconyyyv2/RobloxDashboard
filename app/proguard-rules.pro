# Roblox Dashboard ProGuard Rules

# Keep Kotlin serialization
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Keep Room entities
-keep class com.robloxdashboard.data.model.** { *; }

# Keep Repository
-keep class com.robloxdashboard.data.repository.** { *; }

# Keep API interfaces
-keep interface com.robloxdashboard.data.api.** { *; }

# Keep ViewModels
-keep class com.robloxdashboard.ui.screen.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }

# Keep Coil
-keep class coil3.** { *; }

# Keep OkHttp
-keep class okhttp3.** { *; }

# Keep Retrofit
-keep class retrofit2.** { *; }

# Keep Kotlinx serialization
-keep class kotlinx.serialization.** { *; }

# Keep Kotlinx datetime
-keep class kotlinx.datetime.** { *; }

# Keep AndroidX Security Crypto
-keep class androidx.security.crypto.** { *; }

# Keep Biometric
-keep class androidx.biometric.** { *; }

# Keep Room
-keep class androidx.room.** { *; }

# Keep Material3
-keep class androidx.compose.material3.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }

# Don't warn about missing classes
-dontwarn kotlinx.coroutines.**
-dontwarn coil3.**
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn kotlinx.serialization.**
-dontwarn kotlinx.datetime.**
-dontwarn androidx.security.crypto.**
-dontwarn androidx.biometric.**