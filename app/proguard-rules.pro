# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class pe.confluencia.dxnbody.**$$serializer { *; }
-keepclassmembers class pe.confluencia.dxnbody.** { *** Companion; }
-keepclasseswithmembers class pe.confluencia.dxnbody.** { kotlinx.serialization.KSerializer serializer(...); }
# Retrofit
-keepattributes Signature, Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep interface pe.confluencia.dxnbody.data.remote.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
