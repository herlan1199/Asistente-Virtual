# --- Reglas mínimas: R8 recorta y ofusca todo lo demás. ---
# Room, Compose y AndroidX ya traen sus propias reglas (consumer rules); no hace falta conservar clases enteras.

# Mejor compresión del dex: mueve todas las clases a un solo paquete y permite ampliar visibilidad.
-repackageclasses ''
-allowaccessmodification

# EncryptedSharedPreferences (Tink + protobuf lite): evita que R8 quite campos que se leen por reflexión en release.
-keep class androidx.security.crypto.** { *; }
-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite {
    <fields>;
}

# Anotaciones de compilación que algunas bibliotecas (Tink) referencian pero no se empaquetan.
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.jetbrains.annotations.**
