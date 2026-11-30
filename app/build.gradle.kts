import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.paparazzi)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.isFile) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}
val hasReleaseSigning = keystorePropertiesFile.isFile &&
    !keystoreProperties.getProperty("storeFile").isNullOrBlank() &&
    !keystoreProperties.getProperty("storePassword").isNullOrBlank() &&
    !keystoreProperties.getProperty("keyAlias").isNullOrBlank() &&
    !keystoreProperties.getProperty("keyPassword").isNullOrBlank()

android {
    namespace = "com.gunlukgelisim.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.gunlukgelisim.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "1.3.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}

tasks.register("copyStoreAssets") {
    group = "verification"
    description = "Paparazzi StoreAssetsTest çıktılarını kök store/ klasörüne kopyalar."
    mustRunAfter("recordPaparazziDebug")
    doLast {
        val snapshotsDir = layout.projectDirectory.dir("src/test/snapshots/images").asFile
        val storeDir = rootProject.layout.projectDirectory.dir("store").asFile
        val screenshotsDir = File(storeDir, "screenshots")
        storeDir.mkdirs()
        screenshotsDir.mkdirs()

        val mapping = mapOf(
            "com.gunlukgelisim.app_StoreAssetsTest_icon_512.png" to File(storeDir, "icon-512.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_feature_graphic.png" to File(storeDir, "feature-graphic.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_screenshot_01_today.png" to File(screenshotsDir, "01-bugun.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_screenshot_02_self_note.png" to File(screenshotsDir, "02-kendine-not.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_screenshot_03_routine_custom.png" to File(screenshotsDir, "03-rutin-kendi-gorev.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_screenshot_04_stats_heatmap.png" to File(screenshotsDir, "04-istatistik-isi-haritasi.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_screenshot_05_badges.png" to File(screenshotsDir, "05-rozetler.png"),
            "com.gunlukgelisim.app_StoreAssetsTest_screenshot_06_theme_picker.png" to File(screenshotsDir, "06-tema-secici.png")
        )

        mapping.forEach { (sourceName, targetFile) ->
            val src = File(snapshotsDir, sourceName)
            if (!src.isFile) {
                throw GradleException("Store görseli bulunamadı: ${src.absolutePath}. Önce :app:recordPaparazziDebug çalıştırın.")
            }
            src.copyTo(targetFile, overwrite = true)
        }
    }
}
