import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.cse.cmp.application)
}

kotlin {
    @Suppress("OPT_IN_USAGE")
    targets.configureEach {
        if (this is com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget) {
            namespace = "pro.jayeshseth.shaderengine.shared"
        }
    }
    
    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.composeShaderEngine)
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.material.icons.extended)
                implementation(libs.compose.ui)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.ui.tooling.preview)
                implementation(libs.compose.nav3)
            }
        }
        desktopMain {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.compose.ui.tooling)
            }
        }
        androidMain {
            dependencies {
                implementation(libs.compose.ui.tooling)
                implementation(libs.androidx.activity.compose)
            }
        }
        webMain {
            dependencies {
                implementation(libs.kotlinx.browser)
            }
        }
    }
}

compose {
    desktop {
        application {
            mainClass = "pro.jayeshseth.shaderengine.MainKt"

            nativeDistributions {
                targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.Rpm)
                modules("jdk.unsupported")
                packageName = "compose-shader-engine"
                packageVersion = libs.versions.version.name.get().substringBefore("-")
                linux {
                    iconFile.set(project.file("src/desktopMain/resources/icons/icon.png"))
                }
                windows {
                    iconFile.set(project.file("src/desktopMain/resources/icons/icon.ico"))
                }
            }
        }
    }
}
