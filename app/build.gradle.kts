
import java.util.Properties
import org.gradle.testing.jacoco.tasks.JacocoReport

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
    id("jacoco")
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


tasks.register<JacocoReport>("jacocoCoberturaLogica") {

    group = "verification"
    description = "Cobertura combinada de la lógica de Kaiju"

    val clasesKotlin = layout.buildDirectory.dir(
        "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"
    )

    val clasesJava = layout.buildDirectory.dir(
        "intermediates/javac/debug/compileDebugJavaWithJavac/classes"
    )

    val inclusiones = listOf(
        "com/example/kaiju/model/**",
        "com/example/kaiju/viewmodel/**",
        "com/example/kaiju/repository/**",
        "com/example/kaiju/database/**"
    )

    val exclusiones = listOf(
        "**/R.class",
        "**/R\$*.class",
        "**/BuildConfig.class",
        "**/*_Impl.class",
        "**/*_Impl\$*.class",
        "**/*_Factory.class"
    )

    classDirectories.setFrom(
        files(
            fileTree(clasesKotlin) {
                include(inclusiones)
                exclude(exclusiones)
            },
            fileTree(clasesJava) {
                include(inclusiones)
                exclude(exclusiones)
            }
        )
    )

    sourceDirectories.setFrom(
        files("src/main/java")
    )

    val coberturaUnitaria = layout.buildDirectory.file(
        "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"
    )

    val coberturasEmulador = fileTree(
        layout.buildDirectory.dir(
            "outputs/code_coverage/debugAndroidTest/connected"
        )
    ) {
        include("**/*.ec")
    }

    executionData.setFrom(
        files(coberturaUnitaria),
        coberturasEmulador
    )

    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)

        html.outputLocation.set(
            layout.buildDirectory.dir(
                "reports/jacoco/coberturaLogica/html"
            )
        )

        xml.outputLocation.set(
            layout.buildDirectory.file(
                "reports/jacoco/coberturaLogica/report.xml"
            )
        )
    }

    doFirst {
        val datos = executionData.files.filter { it.exists() }

        require(datos.isNotEmpty()) {
            "No se encontraron archivos de cobertura"
        }

        println("Archivos de cobertura utilizados:")
        datos.forEach { println(it.absolutePath) }
    }
}

