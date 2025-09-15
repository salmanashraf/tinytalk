-keep class com.sa.network.chat.feature.messages.MessagesViewModel { *; }
-keep class com.sa.network.chat.feature.messages.MessagesViewModel$Factory { *; }
-keep class com.sa.network.chat.feature.messages.** { *; }

# Kotlinx serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * { kotlinx.serialization.KSerializer serializer(...); }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

