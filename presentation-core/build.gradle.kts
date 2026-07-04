plugins {
    id("androidkit.library")
    id("androidkit.compose")
}

dependencies {
    implementation(libs.androidx.compose.runtime)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.molecule.runtime)
    testImplementation(libs.turbine)
}
