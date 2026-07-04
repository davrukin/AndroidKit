plugins {
    `kotlin-dsl`
}

group = "com.davrukin.androidkit.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
    implementation(libs.ktlint.gradlePlugin)
    implementation(libs.detekt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "androidkit.library"
            implementationClass = "AndroidKitLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "androidkit.compose"
            implementationClass = "AndroidKitComposeConventionPlugin"
        }
    }
}
