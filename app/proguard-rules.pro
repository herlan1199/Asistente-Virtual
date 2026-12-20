# Mantener metadatos usados por Kotlin/Room sin conservar toda la biblioteca.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class kotlin.Metadata { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class * { @androidx.room.* <fields>; }
-dontwarn javax.annotation.**
-dontwarn org.jetbrains.annotations.**
