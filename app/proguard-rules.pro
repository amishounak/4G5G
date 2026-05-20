# Keep Gson model classes
-keep class com.networkswitcher.app.data.model.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Accessibility Service - keep public methods
-keep class com.networkswitcher.app.service.** { *; }
