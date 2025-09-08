# --- Keep Firebase AI / Gemini models ---
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.ai.edge.localagents.** { *; }
-keep class com.google.ai.** { *; }

# --- Keep Dagger / Hilt assisted injection ---
-keep class dagger.assisted.** { *; }
-keep class dagger.hilt.** { *; }
-keep class androidx.hilt.** { *; }

# Keep all generated ViewModel factories
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }

# --- Prevent stripping constructors (important!) ---
-keepclassmembers class * {
    public <init>(...);
}

# Keep only no-arg constructors
-keepclassmembers class * {
    public <init>();
}
