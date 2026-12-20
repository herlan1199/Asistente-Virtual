# AsistenteVirtualInfantil

Aplicación Android nativa para conversar por voz o texto con una asistente infantil. Incluye modo demo sin claves, proveedores Gemini/OpenAI, filtro local posterior, historial Room local y panel para adultos con PIN.

> **Aviso importante para familias:** ningún filtro automático garantiza seguridad infantil total. La IA puede equivocarse, el reconocimiento de voz depende del servicio del dispositivo y las conversaciones con IA en la nube salen del teléfono. Un adulto debe supervisar el uso. El historial local no se envía a la API; el texto de la pregunta y el contexto reciente sí se envían al proveedor elegido cuando se configura una clave.

## Requisitos
- Android Studio Ladybug o posterior con Android SDK Platform 36.
- JDK 17.
- Conexión inicial a Internet para descargar Gradle y dependencias.
- Android 8.0 (API 26) o posterior.

## Clonar, abrir y compilar
```bash
git clone https://github.com/USUARIO/AsistenteVirtualInfantil.git
cd AsistenteVirtualInfantil
```
Abre la carpeta en Android Studio y espera la sincronización. Para compilar desde terminal:
```bash
./gradlew assembleDebug
```
En Windows usa `gradlew.bat assembleDebug`. Los scripts incluidos descargan Gradle 8.13 si no está instalado; requieren conexión en el primer uso. En Android Studio también puedes usar **Build > Make Project**.

## Gemini
1. Crea una clave en Google AI Studio: https://aistudio.google.com/app/apikey
2. Copia `local.properties.example` a `local.properties` en la raíz.
3. Añade `GEMINI_API_KEY=tu_clave` y `AI_PROVIDER=gemini`.
4. No subas `local.properties` a GitHub. La clave se incorpora al BuildConfig del APK; por ello, una clave embebida en una app distribuida puede extraerse. Para publicación real, lo recomendado es un backend propio con autenticación, límites y moderación, no distribuir una clave personal.

Gemini usa el endpoint REST `v1beta/models/gemini-2.5-flash:generateContent` y configura bloqueos `BLOCK_LOW_AND_ABOVE` para categorías de daño admitidas por el endpoint. La categoría cívica también se incluye si el servicio la acepta; revisa la respuesta al actualizar el modelo/API.

## OpenAI
Configura `OPENAI_API_KEY=tu_clave` y `AI_PROVIDER=openai` en `local.properties`. La implementación usa Chat Completions con `gpt-4o-mini`. Para cambiar de proveedor no se modifica la UI. El proveedor OpenAI no ofrece en este proyecto una configuración equivalente de safety settings estrictos de Gemini; el filtro local y el prompt siguen activos, pero no son una garantía.

## Modo demo
Sin claves, la app activa automáticamente `ModoDemoProvider`, con respuestas simuladas y sin llamadas de IA externas. El reconocimiento de voz del sistema puede requerir servicios de Google o conexión según el dispositivo.

## Ejecutar en emulador/dispositivo
Activa la depuración USB o crea un emulador API 26+. Instala el APK debug desde `app/build/outputs/apk/debug/`. Concede permiso de micrófono cuando Android lo solicite; también se puede escribir en el campo de texto. La voz de salida utiliza TextToSpeech del sistema y el idioma es español de España; la voz disponible depende del motor instalado.

## Panel para adultos y proveedores de IA
Abre **Adultos**. En el primer acceso crea un PIN numérico de 4 a 8 dígitos; se almacena cifrado mediante EncryptedSharedPreferences. Desde el panel puedes bloquear el micrófono, borrar el historial y abrir **Configurar inteligencia artificial**.

En esa pantalla puedes:
- Elegir Modo Demo, Google Gemini u OpenAI como proveedor principal.
- Guardar por separado las claves de Gemini y OpenAI.
- Mostrar u ocultar temporalmente cada clave, o borrarla.
- Cambiar el identificador del modelo (debe ser compatible con tu cuenta/API).
- Probar el proveedor seleccionado antes de usarlo.

Las claves añadidas desde la aplicación se guardan en `EncryptedSharedPreferences`, protegidas por una clave de Android Keystore; no se guardan en Room ni se muestran completas por defecto. Si el proveedor seleccionado no tiene clave, la aplicación usa Modo Demo. Al volver desde la pantalla de proveedores se vuelve a mostrar el panel parental y puede ser necesario introducir de nuevo el PIN.

**Advertencia:** el cifrado local protege los datos almacenados, pero no impide que una persona con control avanzado del dispositivo o instrumentación de la app pueda extraer una clave cuando se utiliza. Las llamadas se hacen directamente desde el teléfono a Gemini/OpenAI; para una distribución pública, usa un backend proxy con autenticación y límites. Protege el PIN: no existe recuperación automática. El límite diario no está implementado como restricción activa.

## Privacidad y seguridad
- Room guarda mensajes localmente. No se sube el historial completo.
- Cuando se usa Gemini/OpenAI se envía la pregunta y un contexto reciente limitado para generar la respuesta.
- `allowBackup=false`, reglas de exclusión de backup y tráfico HTTP sin cifrar deshabilitado.
- El filtro post-respuesta bloquea términos/patrones concretos, limita la longitud a 500 caracteres y reemplaza casos sensibles con la frase de derivación a un adulto. Es una defensa básica, no una clasificación semántica ni una garantía frente a respuestas dañinas.
- SpeechRecognizer puede procesar audio mediante servicios del sistema fuera de la app. Consulta la política del proveedor del dispositivo.
- Recomendación: configura un backend proxy antes de publicar, no incrustes claves de producción.

## Optimización de tamaño
- R8 y ProGuard se activan en `release` (`minifyEnabled` y `shrinkResources`); debug no minifica.
- La variante `release` usa `signingConfigs.getByName("debug")`: Gradle genera/usa automáticamente el keystore debug estándar (`~/.android/debug.keystore` en el equipo de compilación). No hay que copiar ni configurar un keystore. Esta firma es únicamente para pruebas y distribución interna; para publicar en Google Play debes crear y proteger una clave de firma propia y cambiar la configuración.
- `resourceConfigurations` limita recursos a `es` y `en`.
- `android.enableR8.fullMode=true`.
- No se usa Material Icons Extended ni imágenes bitmap grandes; la interfaz usa formas, texto y emoji.
- Splits ABI exclusivamente `arm64-v8a`; no se genera APK universal ni paquetes para ARM de 32 bits o x86.
- `extractNativeLibs=false`, backup desactivado y exclusiones META-INF.
- `vectorDrawables.useSupportLibrary=true`; no se usan Material Icons Extended ni imágenes bitmap grandes.
- Se evita incluir SDKs de analítica, anuncios o crash reporting.
- AAB recomendado para Play Store: Play genera APK optimizados por dispositivo.

Verifica tamaños con:
```bash
./gradlew bundleRelease
./gradlew apkSizeReport
```
APK release está sujeto a versiones de AndroidX/Compose, ABI y optimizaciones; una expectativa realista es **aprox. 8–18 MB por APK ABI** y un APK universal mayor. El AAB puede rondar **8–15 MB**. No se puede garantizar <8 MB: Compose, Room y AndroidX tienen un coste base. Confirma los tamaños de los artefactos reales.

## GitHub paso a paso
```bash
git init
git add .
git commit -m "Initial AsistenteVirtualInfantil project"
git branch -M main
git remote add origin https://github.com/USUARIO/AsistenteVirtualInfantil.git
git push -u origin main
```
Crea antes un repositorio vacío en GitHub. No incluyas `local.properties`, claves, keystores ni contraseñas.

## Limitaciones conocidas
- El modo demo es intencionalmente limitado.
- Las respuestas de IA no son infalibles; el filtrado por palabras puede omitir riesgos o bloquear falsos positivos.
- Las claves guardadas desde el panel se cifran localmente, pero pueden extraerse durante su uso en un dispositivo comprometido; usa backend para distribución pública. Las claves definidas en `local.properties` se incorporan a BuildConfig y son extraíbles del APK.
- La app no implementa un límite diario configurable en la UI ni bloqueo parental del sistema; el recuento es informativo.
- EncryptedSharedPreferences pertenece a AndroidX Security Crypto, biblioteca en mantenimiento/deprecada en algunas versiones; evalúa migración a Android Keystore/DataStore cifrado.
- SpeechRecognizer y TTS dependen de los servicios y voces instalados en el dispositivo.
- El proyecto usa compileSdk/targetSdk 36 para una base estable reproducible; actualiza Android Gradle Plugin/SDK conforme Android publique nuevas versiones estables.
- La prueba de conexión envía una solicitud breve al proveedor seleccionado; puede generar consumo/coste de API.

## Licencia
MIT. Consulta `LICENSE`.

## Gary: asistente de voz
Al abrir, la app muestra una carita (ojos y boca) a pantalla completa. Escucha mientras está abierta y solo responde, en voz alta, cuando oye su nombre: «Gary, ¿cómo estás?». Los adultos pueden desactivar el micrófono desde el panel con PIN.

## APK Release (arm64-v8a, firma debug)
```bash
./gradlew assembleRelease
```
El APK queda en `app/build/outputs/apk/release/` (solo arm64-v8a, con R8 y recorte de recursos) y se firma con el keystore debug estándar: sirve para pruebas e instalación directa, **no** para publicar en Google Play. En GitHub, el workflow *Android Build* lo compila en cada push y lo deja como artefacto `Gary-arm64-v8a-release`.
