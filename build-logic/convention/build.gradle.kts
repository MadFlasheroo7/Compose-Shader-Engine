plugins {
    `kotlin-dsl`
}

group = "pro.jayeshseth.shaderengine.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.android.tools.common)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("cseKmpLibrary") {
            id = "cse.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("cseCmpLibrary") {
            id = "cse.cmp.library"
            implementationClass = "CmpLibraryConventionPlugin"
        }
        register("cseCmpApplication") {
            id = "cse.cmp.application"
            implementationClass = "CmpApplicationConventionPlugin"
        }
        register("cseAndroidApplication") {
            id = "cse.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("cseCore") {
            id = "cse.core"
            implementationClass = "ShaderEngineCoreConventionPlugin"
        }
        // Aliases for compatibility
        register("shaderEngineKmpLibrary") {
            id = "shaderEngine.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("shaderEngineCmpLibrary") {
            id = "shaderEngine.cmp.library"
            implementationClass = "CmpLibraryConventionPlugin"
        }
        register("shaderEngineCmpApplication") {
            id = "shaderEngine.cmp.application"
            implementationClass = "CmpApplicationConventionPlugin"
        }
        register("shaderEngineAndroidApplication") {
            id = "shaderEngine.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("shaderEngineCore") {
            id = "shaderEngine.core"
            implementationClass = "ShaderEngineCoreConventionPlugin"
        }
    }
}
