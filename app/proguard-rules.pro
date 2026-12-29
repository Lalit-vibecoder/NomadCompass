# Preserve line numbers for Crash/Play Console stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlin reflection / Moshi DTOs & domain models
-keep class com.example.nomadcompass.data.remote.dto.** { *; }
-keep class com.example.nomadcompass.domain.model.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}

# Preserve Retrofit service interfaces
-keep,allowobfuscation,allowshrinking interface com.example.nomadcompass.data.remote.** { *; }

# Keep Google Play Age Signals classes
-keep class com.google.android.play.agesignals.** { *; }

# pdfbox-android optional JPEG2000 decoder
-dontwarn com.gemalto.jp2.JP2Decoder
