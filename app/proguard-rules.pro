# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Retain generic type information for use by reflection
-keepattributes Signature

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class com.weathercompare.** { *; }

# Keep Moshi adapters
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class *
-keepclassmembers class * {
    @com.squareup.moshi.Json *;
}

# Keep Room entities
-keep class com.weathercompare.data.model.** { *; }

# Keep Retrofit interfaces
-keep interface com.weathercompare.data.api.** { *; }

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**

# Coil
-keep class coil3.** { *; }

# Kotlinx Coroutines
-keep class kotlinx.coroutines.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-keep class okio.** { *; }