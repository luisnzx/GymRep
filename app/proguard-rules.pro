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

# --- App data model: Room entities and the classes Firestore maps onto documents.
# Firestore resolves the target class by name/reflection, so renaming these
# breaks syncing; the JSON backup depends on the same serialized shape.
-keep class com.example.gymtracker.entities.** { *; }

# --- Firebase Auth/Firestore SDK entry points used by SyncManager.
# The SDKs ship consumer rules, but keeping these narrow entry points guards
# reflective model/document handling without keeping the entire Firebase surface.
-keep class com.google.firebase.auth.FirebaseAuth { *; }
-keep class com.google.firebase.auth.FirebaseUser { *; }
-keep class com.google.firebase.firestore.FirebaseFirestore { *; }
-keep class com.google.firebase.firestore.DocumentReference { *; }
-keep class com.google.firebase.firestore.Query { *; }

# --- Manifest-declared components: keep names so the rest-timer service and
# home widget continue to resolve after R8.
-keep class com.example.gymtracker.RestTimerService { *; }
-keep class com.example.gymtracker.HomeAppWidgetProvider { *; }

# --- coil-gif: GifDecoder is instantiated reflectively by Coil's decoder factory.
-keep class coil.decode.gif.GifDecoder { *; }
-keep class coil.decode.gif.GifDecoder$* { *; }

# Keep annotation metadata used by Room/Kotlin and Firestore mappings.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions
