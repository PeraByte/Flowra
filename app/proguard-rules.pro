# Flowra ProGuard rules.

# Keep Room entities and generated DAO/database implementations.
-keep class com.koasac.flowra.data.local.** { *; }
-keepclassmembers class com.koasac.flowra.data.local.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Kotlin metadata
-keepclassmembers class kotlin.Metadata { *; }
