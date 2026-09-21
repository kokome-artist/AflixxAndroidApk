# ProGuard / R8 optimization rules for minimal app size and speed

# Strip Android logging in release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# Preserve necessary Media3 / ExoPlayer reflection & components
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.ui.** { *; }
-keep class androidx.media3.common.** { *; }
-keep class androidx.media3.extractor.** { *; }
-keep class androidx.media3.datasource.** { *; }

# Keep JavaScript Interface for WebView
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Repackage classes to root package to shorten class names and save dex bytes
-repackageclasses ""
-allowaccessmodification
-dontusemixedcaseclassnames
