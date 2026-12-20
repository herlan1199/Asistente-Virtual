import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use(::load)
}
fun quotedBuildConfig(value: String) = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

android {
    namespace = "com.tuapp.asistenteinfantil"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.tuapp.asistenteinfantil"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "GEMINI_API_KEY", quotedBuildConfig(localProps.getProperty("GEMINI_API_KEY", "")))
        buildConfigField("String", "OPENAI_API_KEY", quotedBuildConfig(localProps.getProperty("OPENAI_API_KEY", "")))
        buildConfigField("String", "AI_PROVIDER", quotedBuildConfig(localProps.getProperty("AI_PROVIDER", "gemini")))
        vectorDrawables { useSupportLibrary = true }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true; buildConfig = true }
    buildTypes {
        debug { isMinifyEnabled = false }
        release {
            // Firma Release con el keystore debug estándar de Android/Gradle.
            // Útil para pruebas y distribución interna; no usar para publicar en Play Store.
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a")
            isUniversalApk = false
        }
    }
    packaging {
        // Libs nativas comprimidas dentro del APK (APK más pequeño; ocupan un poco más al instalar).
        jniLibs { useLegacyPackaging = true }
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}", "META-INF/LICENSE*", "META-INF/NOTICE*", "META-INF/DEPENDENCIES", "META-INF/*.version",
            "META-INF/*.kotlin_module", "kotlin-tooling-metadata.json", "DebugProbesKt.bin",
            "**/*.kotlin_builtins", "**/*.kotlin_metadata", "kotlin/**", "META-INF/com/android/build/gradle/app-metadata.properties"
        )
    }
    // No incrustar el bloque cifrado con la lista de dependencias (ahorra espacio y no es necesario fuera de Google Play).
    dependenciesInfo { includeInApk = false; includeInBundle = false }
    androidResources {
        noCompress += listOf("db")
        localeFilters += listOf("es", "en")
    }
    buildTypes.configureEach { manifestPlaceholders["appName"] = "Asistente Virtual Infantil" }
    lint { abortOnError = false; checkReleaseBuilds = false }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        // Quita las comprobaciones de nulos que Kotlin inserta en cada función: menos bytecode.
        freeCompilerArgs.addAll("-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions")
    }
}

kapt { correctErrorTypes = true }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx) // aporta viewModelScope
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.security.crypto)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

tasks.register("apkSizeReport") {
    group = "reporting"
    description = "Muestra el tamaño de los APK generados."
    dependsOn("assembleRelease")
    doLast {
        val dir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
        val apks = dir.walkTopDown().filter { it.isFile && it.extension == "apk" }.toList()
        if (apks.isEmpty()) println("No se encontraron APK en $dir")
        apks.forEach { println("${it.name}: ${"%.2f".format(it.length() / 1024.0 / 1024.0)} MB") }
    }
}
