# ProGuard / R8 rules for FinFlow
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Serializable DTOs and Data classes
-keep class com.finflow.data.model.** { *; }
-keepclassmembers class com.finflow.data.model.** { *; }
-keep class com.finflow.data.local.** { *; }
-keepclassmembers class com.finflow.data.local.** { *; }

# Keep Google AI GenerativeAI, MediaPipe GenAI, ML Kit, Firebase Components, & Ktor/OkHttp internals
-dontwarn com.google.ai.client.generativeai.**
-keep class com.google.ai.client.generativeai.** { *; }
-dontwarn com.google.mediapipe.**
-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.ai.edge.litertlm.**
-keep class com.google.ai.edge.litertlm.** { *; }
-dontwarn com.google.mlkit.**
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.android.gms.internal.mlkit_vision_text_common.**
-keep class com.google.android.gms.internal.mlkit_vision_text_common.** { *; }
-dontwarn com.google.android.gms.internal.mlkit_vision_text_bundled_common.**
-keep class com.google.android.gms.internal.mlkit_vision_text_bundled_common.** { *; }
-dontwarn com.google.android.gms.internal.mlkit_common.**
-keep class com.google.android.gms.internal.mlkit_common.** { *; }
-dontwarn com.google.android.gms.internal.mlkit_vision_common.**
-keep class com.google.android.gms.internal.mlkit_vision_common.** { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    public <init>();
    java.util.List getComponents();
}
-keep class com.google.firebase.components.** { *; }
-dontwarn org.slf4j.**
