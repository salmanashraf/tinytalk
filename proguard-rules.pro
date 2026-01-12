# General keeps for constructors
-keepclassmembers class * { public <init>(...); }

# --- Jetpack Compose (defensive keeps for release stability) ---
-keep class androidx.compose.** { *; }
-keep class androidx.activity.compose.** { *; }
-keep class androidx.navigation.compose.** { *; }
-keep class androidx.lifecycle.compose.** { *; }
-keep class androidx.compose.material3.** { *; }
-keep class androidx.compose.material.** { *; }
-keep class androidx.activity.** { *; }
-keep class androidx.savedstate.** { *; }
-keep class androidx.lifecycle.** { *; }
-keep class androidx.navigation.** { *; }
-keep class androidx.core.view.** { *; }

# Critical Compose platform view
-keep class androidx.compose.ui.platform.AndroidComposeView { *; }
-keep class androidx.compose.ui.platform.Wrapper_androidKt { *; }
-keep class androidx.compose.ui.platform.AbstractComposeView { *; }
# Keep test hook companion used at runtime by AndroidComposeView
-keep class androidx.compose.ui.platform.ViewRootForTest { *; }
-keepclassmembers class androidx.compose.ui.platform.ViewRootForTest {
    public static ** Companion;
}

# Disable aggressive optimizations on Compose platform view layer to avoid NPEs at attach time
-dontoptimize class androidx.compose.ui.platform.**
-dontobfuscate class androidx.compose.ui.platform.**
-dontshrink class androidx.compose.ui.platform.**

# Runtime is heavily inlined/optimized; keep it intact to avoid nulls in platform view init
-keep class androidx.compose.runtime.** { *; }

# ViewTree owners required for Compose to attach to lifecycle/savedstate
-keep class androidx.lifecycle.ViewTreeLifecycleOwner { *; }
-keep class androidx.lifecycle.ViewTreeViewModelStoreOwner { *; }
-keep class androidx.savedstate.ViewTreeSavedStateRegistryOwner { *; }
-keep class androidx.lifecycle.LifecycleOwner { *; }
-keep class androidx.savedstate.SavedStateRegistryOwner { *; }

# Keep generated Composable singletons and lambdas
-keep class **ComposableSingletons* { *; }
-keepclassmembers class * { @androidx.compose.runtime.Composable *; }

# Kotlinx serialization (already in module rules; keep again at app level)
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * { kotlinx.serialization.KSerializer serializer(...); }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Coil 3 (optional warnings)
-dontwarn coil3.**

# Keep our app and libraries to avoid aggressive obfuscation issues in release
-keep class com.tinytalk.world.** { *; }
-keep class com.sa.network.chat.** { *; }
-keep class com.sa.chat.** { *; }
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Firebase
-keepattributes Signature
-keepattributes *Annotation*

# Keep Firebase classes
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Google Play services
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Keep models (if you use Firebase auth user info, Firestore, etc.)
-keepclassmembers class * {
    @com.google.firebase.database.IgnoreExtraProperties <fields>;
}

# Prevent stripping of Parcelable models
-keepclassmembers class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}
