# ---------------------------------------------------------------------------
# LineupBoard Football — R8 / ProGuard rules
# These keep kotlinx.serialization, Retrofit and the app data models working
# in minified/shrunk release builds so the app does not crash on launch.
# ---------------------------------------------------------------------------

# --- Kotlin metadata ---
-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations
-dontnote kotlinx.serialization.**

# --- kotlinx.serialization ---
-keepclassmembers class ** {
    *** Companion;
}
-keepclasseswithmembers class ** {
    kotlinx.serialization.KSerializer serializer(...);
}
# Keep generated serializers for every serializable class in this app.
-keep,includedescriptorclasses class com.lineupboard.football.**$$serializer { *; }
-keepclassmembers class com.lineupboard.football.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.lineupboard.football.** { *; }

# --- Enums used in serialization ---
-keepclassmembers enum com.lineupboard.football.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# --- Retrofit / OkHttp ---
-keepattributes Exceptions
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn javax.annotation.**
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Keep API DTOs (they are deserialized reflectively via the converter).
-keep class com.lineupboard.football.data.remote.dto.** { *; }

# Compose (BOM ships consumer rules, this is a safety net).
-dontwarn androidx.compose.**
