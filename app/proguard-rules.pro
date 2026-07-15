# Hilt-specific rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Hilt entry points
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity

# Room specific rules
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}

# kotlinx.serialization rules
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
