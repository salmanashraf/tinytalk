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

# --- Compose attach-time crash guard ---
# Keep the internal test hook used by AndroidComposeView during attach.
-keep class androidx.compose.ui.platform.ViewRootForTest { *; }
-keepclassmembers class androidx.compose.ui.platform.ViewRootForTest$Companion { *; }

# Keep the host view and its members from being re-written in a way that breaks callbacks.
-keep class androidx.compose.ui.platform.AndroidComposeView { *; }
-keepclassmembers class androidx.compose.ui.platform.AndroidComposeView { *; }

# (Sometimes R8 gets creative with Kotlin function interfaces; keep them intact.)
-keep class kotlin.jvm.functions.** { *; }

# Ensure Kotlin metadata + inner class info survive (helps Compose & R8 interop).
-keepattributes *Annotation*,InnerClasses,EnclosingMethod,Signature,SourceFile,LineNumberTable

# Explicitly keep Google Sign-In APIs
-keep class com.google.android.gms.auth.api.signin.** { *; }
-keep class com.google.android.gms.auth.api.signin.internal.** { *; }
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Firebase Auth with Google
-keep class com.google.firebase.auth.** { *; }
-dontwarn com.google.firebase.auth.**

# Safe parcelable models
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Don’t warn about Play Services internals
-dontwarn com.google.android.gms.**

