# Room rules
-keep class * extends androidx.room.RoomDatabase
-keep class com.creditcardmanager.app.data.local.** { *; }
-dontwarn androidx.room.paging.**

# Data models & entities (preserve classes and fields for Room reflection)
-keep class com.creditcardmanager.app.domain.model.** { *; }
-keepclassmembers class com.creditcardmanager.app.domain.model.** { *; }
-keep class com.creditcardmanager.app.data.local.entity.** { *; }
-keepclassmembers class com.creditcardmanager.app.data.local.entity.** { *; }

# Backup and Security serialization
-keep class com.creditcardmanager.app.data.backup.** { *; }
-keepclassmembers class com.creditcardmanager.app.data.backup.** { *; }
-keep class com.creditcardmanager.app.data.security.** { *; }
-keep class com.creditcardmanager.app.domain.bank.** { *; }
-keepclassmembers class com.creditcardmanager.app.domain.bank.** { *; }
-keep class com.creditcardmanager.app.data.bank.** { *; }
-keepclassmembers class com.creditcardmanager.app.data.bank.** { *; }

# Google Sign-In & Auth
-keep class com.google.android.gms.auth.** { *; }
-dontwarn com.google.android.gms.**

# Security: Strip verbose and debug logs in production builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

