# Gary 2.0 – Asistente infantil

Aplicación Android nativa en Kotlin + Jetpack Compose. Esta versión añade una experiencia educativa con modos de conversación, cuentos, matemáticas, inglés, adivinanzas, canciones originales y curiosidades; rostro animado dibujado con Canvas; conversación por texto y voz; historial local; y controles parentales.

## Funciones implementadas

- Cara de Gary en Compose Canvas: parpadeo, mirada, cambios de expresión y boca animada al hablar/escuchar.
- Pantalla principal inmersiva; las barras del sistema se recuperan en el panel parental.
- Conversación por texto y reconocimiento de voz con palabra de activación «Gary».
- Modos educativos: charlar, cuentos, matemáticas, inglés, adivinanzas y curiosidades.
- Modo demo con respuestas educativas locales básicas, sin necesidad de configurar una API.
- Ajuste de edad aproximada para adaptar las instrucciones del asistente.
- Memoria conversacional opcional: solo se envían mensajes recientes como contexto cuando el adulto la activa.
- Historial Room cifrado con AES-GCM usando una clave del Android Keystore.
- PIN parental almacenado como hash PBKDF2 con sal aleatoria; migración del PIN antiguo en texto claro.
- Verificación adicional al crear el primer PIN parental.
- Controles parentales: permiso del micrófono, memoria, horario de descanso 20:00–07:00, límite diario y edad aproximada.
- Historial revisable y opción para borrarlo.
- Detección local básica de algunos datos personales antes de enviar el texto a un proveedor externo.
- Claves de proveedor cifradas con Android Keystore en el almacenamiento privado.
- Release exclusivamente `arm64-v8a`, sin APK universal ni ARM32/x86; R8 y reducción de recursos activados.
- Icono de Gary en PNG para densidades Android; rostro de la interfaz dibujado en Compose, no mediante vectores XML.

## Requisitos y compilación

- JDK 17.
- Android SDK Platform 35 y Build Tools instalados.
- Bootstrap de Gradle 8.11.1 (se descarga una vez y se reutiliza desde la caché local).

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease :app:lintRelease :app:apkSizeReport
```

El APK ARM64 se genera en `app/build/outputs/apk/release/arm64-v8a/`.

## GitHub Actions

`.github/workflows/android.yml` compila, ejecuta Lint y pruebas unitarias, verifica que solo exista la variante ARM64 y sube el APK como artefacto. Al publicar una etiqueta `v*`, adjunta ese APK a un GitHub Release.

## Configuración de IA y seguridad

La app inicia en modo demo. Un adulto puede configurar Gemini u OpenAI desde el panel parental. Las claves guardadas se cifran con Android Keystore, pero una aplicación cliente no puede proteger completamente una clave que utiliza directamente: puede extraerse o abusarse durante la ejecución. **Para distribución pública, el paso obligatorio antes de producción es implementar un backend propio** que mantenga las credenciales fuera del APK y aplique autenticación, límites, moderación y controles parentales.

Los filtros locales son defensas básicas, no una garantía de seguridad. No detectan todos los datos personales ni todos los contenidos de riesgo. El reconocimiento de voz puede depender de servicios del sistema y del fabricante; el uso de IA externa transmite el texto al proveedor configurado. Se recomienda supervisión adulta y pruebas específicas con familias antes de distribuirla a menores.

El historial se cifra en el dispositivo. Si se desinstala la app o se pierde la clave de Android Keystore, los registros cifrados antiguos podrían dejar de ser legibles. La aplicación no almacena grabaciones de audio deliberadamente.

## Firma y publicación

El workflow actual firma el APK con la clave de depuración para facilitar pruebas. **No es una firma de producción ni apta para publicar en Google Play.** Antes de publicar, configura un keystore Release propio mediante GitHub Secrets, un backend seguro y la documentación de privacidad/consentimiento correspondiente.

## Compatibilidad

Esta distribución solo funciona en dispositivos Android con ABI `arm64-v8a`. Los teléfonos que solo admiten `armeabi-v7a`/32 bits no podrán instalarla.
