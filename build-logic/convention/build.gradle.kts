plugins {
    `kotlin-dsl`
}

group = "com.davrukin.androidkit.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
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
