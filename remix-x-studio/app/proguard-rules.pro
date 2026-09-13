# X Studio Universal Content OS - ProGuard & R8 Optimization Rules

# Jetpack Compose Rules
-keep class androidx.compose.ui.platform.** { *; }
-keepclassmembers class * extends androidx.compose.ui.Modifier { *; }

# Kotlin Serialization & Coroutines
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# JSONObject & Gson Reflection rules for CMS Data Packages
-keep class org.json.** { *; }
-keep class com.example.remixstudio.data.model.** { *; }

# Firebase Rules
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Android Architecture Components / ViewModel
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Suppress harmless warnings during optimization
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
