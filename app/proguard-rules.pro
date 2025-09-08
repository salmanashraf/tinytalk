# --- Keep Firebase AI / Gemini Local Agents ---
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.ai.edge.localagents.** { *; }
-keep class com.google.ai.** { *; }

# --- Hilt / AssistedInject ---
-keep class dagger.assisted.** { *; }
-keep class dagger.hilt.** { *; }
-keep class androidx.hilt.** { *; }

# --- ViewModels ---
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }

# --- Constructors (no-arg safe keeping) ---
-keepclassmembers class * {
    public <init>();
}
# --- Keep Firebase model classes (Channel, Message, etc.) ---
-keepclassmembers class com.sa.network.chat.core.model.** {
    <fields>;
    <init>(...);
}

# Keep all Firebase SDK
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# If using Firestore
-keepclassmembers class * {
  @com.google.firebase.firestore.PropertyName <fields>;
}

# If using Realtime Database
-keepclassmembers class * {
  @com.google.firebase.database.PropertyName <fields>;
}

# Keep Kotlin data class members
-keepclassmembers class ** {
    public <init>(...);
    public void set*(***);
    public *** get*();
}

