# Catalog models are read from assets/content/catalog.json with kotlinx.serialization.
-keep class com.crochetacademy.crochet_academy.data.** { *; }
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
# ViewModels are created by the default factory.
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }
