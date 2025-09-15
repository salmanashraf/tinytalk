-keep class com.sa.network.chat.feature.channels.ChannelsViewModel { *; }
-keep class com.sa.network.chat.feature.channels.** { *; }

# Kotlinx serialization (for any model passed via routes)
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * { kotlinx.serialization.KSerializer serializer(...); }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

