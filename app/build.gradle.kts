
import java.util.Properties

val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")

    if (archivo.exists()) {
        archivo.inputStream().use { load(it) }
    }
}

val catApiKey = propiedadesLocales
    .getProperty("CAT_API_KEY", "")
    .trim()

val kaijuBackendUrl = propiedadesLocales
    .getProperty("KAIJU_BACKEND_URL", "")
    .trim()

val firmaStorePassword = propiedadesLocales
    .getProperty("KAIJU_STORE_PASSWORD", "")

val firmaKeyAlias = propiedadesLocales
    .getProperty("KAIJU_KEY_ALIAS", "")

val firmaKeyPassword = propiedadesLocales
    .getProperty("KAIJU_KEY_PASSWORD", "")

val archivoFirma = rootProject.file("entrega/kaiju-firma.jks")

val firmaConfigurada =
    archivoFirma.exists() &&
            firmaStorePassword.isNotBlank() &&
            firmaKeyAlias.isNotBlank() &&
            firmaKeyPassword.isNotBlank()

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.kaiju"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.kaiju"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        buildConfigField(
            "String",
            "CAT_API_KEY",
            "\"${catApiKey.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        )

        buildConfigField(
            "String",
            "KAIJU_BACKEND_URL",
            "\"${kaijuBackendUrl.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (firmaConfigurada) {
            create("release") {
                storeFile = archivoFirma
                storePassword = firmaStorePassword
                keyAlias = firmaKeyAlias
                keyPassword = firmaKeyPassword
            }
        }
    }


    buildTypes {
        debug {
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }

        release {
            optimization {
                enable = false
            }

            if (firmaConfigurada) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)

    ksp(libs.androidx.room.compiler)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    testImplementation(libs.junit)
    testImplementation(libs.kotest.runner)
    testImplementation(libs.kotest.assertions)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.vintage)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
