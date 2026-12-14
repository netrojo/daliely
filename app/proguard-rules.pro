# Keep Geoapify/serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.daliely.touristguide.**$$serializer { *; }
-keepclassmembers class com.daliely.touristguide.** { *** Companion; }
-keepclasseswithmembers class com.daliely.touristguide.** { kotlinx.serialization.KSerializer serializer(...); }
