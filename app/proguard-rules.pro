-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }

-keep,includedescriptorclasses class com.numbergame.**$$serializer { *; }
-keepclassmembers class com.numbergame.** { *** Companion; }
-keepclasseswithmembers class com.numbergame.** { kotlinx.serialization.KSerializer serializer(...); }
