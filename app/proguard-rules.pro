# Keep Firebase Realtime Database & Auth models
-keepclassmembers class com.example.myapplication.model.** { *; }
-keepnames class com.example.myapplication.model.**

# Keep Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Firebase & Google Play Services
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn com.google.firebase.**
-dontwarn com.facebook.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Strip verbose/debug/info logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
