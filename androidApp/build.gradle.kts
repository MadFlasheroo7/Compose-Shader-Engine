import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.cse.android.application)
}

val localPropertiesFile = rootProject.file("local.properties")
val localProperties = Properties().apply {
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

fun signingValue(key: String, envKey: String): String? =
    localProperties.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envKey)?.takeIf { it.isNotBlank() }

android {
    namespace = "pro.jayeshseth.shaderengine"

    signingConfigs {
        val storeFilePath = signingValue("RELEASE_STORE_FILE", "STORE_FILE")
        if (storeFilePath != null) {
            create("release") {
                val rawStoreFile = File(storeFilePath)
                storeFile = if (rawStoreFile.isAbsolute) rawStoreFile else rootProject.file(storeFilePath)
                storePassword = signingValue("RELEASE_STORE_PASSWORD", "STORE_PASSWORD")
                keyAlias = signingValue("RELEASE_KEY_ALIAS", "KEY_ALIAS")
                keyPassword = signingValue("RELEASE_KEY_PASSWORD", "KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(projects.sample)
}
