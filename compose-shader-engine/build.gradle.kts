plugins {
    alias(libs.plugins.cse.core)
}

mavenPublishing {
    val artifactId = "compose-shader-engine"
    coordinates(
        groupId = "pro.jayeshseth.shaderengine",
        artifactId = artifactId,
        version = libs.versions.shaderengine.get()
    )

    pom {
        name.set(artifactId)
        description.set("High-performance real-time AGSL, SkSL, and Pure Canvas shader engine for Jetpack Compose Multiplatform.")
        inceptionYear.set("2026")
        url.set("https://github.com/MadFlasheroo7/Compose-Shader-Engine")
        licenses {
            license {
                name.set("The Apache Software License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("MadFlasher")
                name.set("Jayesh Seth")
                url.set("https://github.com/MadFlasheroo7")
            }
        }
        scm {
            url.set("https://github.com/MadFlasheroo7/Compose-Shader-Engine")
            connection.set("scm:git:github.com/MadFlasheroo7/Compose-Shader-Engine.git")
            developerConnection.set("scm:git:ssh://github.com/MadFlasheroo7/Compose-Shader-Engine.git")
        }
    }
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.compose.ui)
                implementation(libs.compose.foundation)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.ui.tooling.preview)
            }
        }

        skiaMain {
            dependencies {
                implementation(libs.compose.ui)
            }
        }

        desktopMain {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }

        androidMain {
            dependencies {
                implementation(libs.core.ktx)
            }
        }
    }
}
