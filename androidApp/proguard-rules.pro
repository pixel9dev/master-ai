# Master AI ProGuard / R8 Rules
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*
-keepclassmembers class kotlinx.serialization.json.** { *; }

# Strip debug/verbose logging in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
