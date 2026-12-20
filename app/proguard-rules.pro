# Room: conserva anotaciones y firmas usadas por el procesador/runtime.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Speech/TTS acceden a servicios del sistema por intents; no requieren reglas extra.
# Mantener modelos de datos serializados/reflexivos si se añaden en el futuro.
-keepclassmembers class * { @androidx.room.* <fields>; }

# Kotlin metadata necesaria para bibliotecas Kotlin.
-keep class kotlin.Metadata { *; }
-dontwarn javax.annotation.**
-dontwarn org.jetbrains.annotations.**

# Tink (androidx.security:security-crypto) referencia anotaciones de errorprone que no se empaquetan
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn javax.annotation.concurrent.**
