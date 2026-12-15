# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView@HTTP
# you can enable it or use the following to disable:
#
# -keeppublicclass* android.webkit.WebView { <init>(android.webkit.WebViewContext); }
#-dontwarn android.webkit.**;

# If your application generates API calls dynamically via reflection, uncomment the following lines.
#-keepattributes *Annotation*
#-keep class ***.ReflectionHandler { public *; }
#-keep class java.lang.reflect.* { public protected private *; }

# Add any project specific keep rules here:
# -keep class com.example.gymtracker.** { *; }
# -keepclassmembers class com.example.gymtracker.** { *; }
