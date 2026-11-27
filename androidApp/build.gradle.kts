plugins {
    alias(libs.plugins.cse.android.application)
}

android {
    namespace = "pro.jayeshseth.shaderengine.sample"

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(projects.sample)
}
