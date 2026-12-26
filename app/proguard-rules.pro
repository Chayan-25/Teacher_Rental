# ProGuard rules for TeacherRental
-keepattributes *Annotation*
-keep class com.teacherrental.data.dto.** { *; }
-keep class com.teacherrental.domain.model.** { *; }

# Razorpay Checkout SDK
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface
-keepattributes *Annotation*
-dontwarn com.razorpay.**
-keep class com.razorpay.** { *; }
