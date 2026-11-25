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


# =========================================================
# 1. Strip Debug Logs in Release Builds (Hides internal flow)
# =========================================================
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# =========================================================
# 2. Room Database Entities, DAOs & AppDatabase
# =========================================================
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.ColumnInfo <fields>;
    @androidx.room.PrimaryKey <fields>;
    @androidx.room.Ignore <fields>;
}
-keep class com.skm.multipdfviewer.**.*Dao { *; }
-keep class com.skm.multipdfviewer.**.*Dao_Impl { *; }
-dontwarn androidx.room.paging.**

# =========================================================
# 3. Android PDF Viewer (io.github.oothp / PdfiumAndroid)
# =========================================================
-keep class com.github.barteksc.pdfviewer.** { *; }
-keep class com.shockwave.pdfium.** { *; }
-keepclassmembers class com.shockwave.pdfium.** { *; }
-dontwarn com.github.barteksc.pdfviewer.**

# =========================================================
# 4. FileProvider & ContentResolver Safety
# =========================================================
-keep class androidx.core.content.FileProvider { *; }

# =========================================================
# 5. Google Mobile Ads & UMP Consent SDK
# =========================================================
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.ads.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.android.ump.**

# =========================================================
# 6. Keep Line Numbers Only for Play Console Crash Reports
# =========================================================
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
