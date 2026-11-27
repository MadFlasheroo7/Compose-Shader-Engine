import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import pro.jayeshseth.shaderengine.convention.libs

/**
 * A Gradle convention plugin for setting up Compose Shader Engine library modules.
 *
 * Provides pure Compose UI and Foundation dependencies across the multiplatform hierarchy.
 */
class ShaderEngineCoreConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply {
                apply("org.jetbrains.compose")
                apply("shaderEngine.kmp.library")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("com.vanniktech.maven.publish")
            }

            dependencies {
                "androidMainImplementation"(libs.findLibrary("core-ktx").get())
                "skiaMainImplementation"(libs.findLibrary("compose-ui").get())
                "commonMainImplementation"(libs.findLibrary("compose-ui").get())
                "commonMainImplementation"(libs.findLibrary("compose-foundation").get())
            }
        }
    }
}
