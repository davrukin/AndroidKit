import com.android.build.api.dsl.LibraryExtension
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Applied to every AndroidKit library module: shared Android/Kotlin defaults plus the detekt
 * mechanical enforcement gate (formatting + compose-rules + the project's own detekt.yml
 * deviations).
 *
 * Formatting (ktlint-equivalent) is enforced through detekt's `detekt-formatting` ruleset rather
 * than the separate `org.jlleitschuh.gradle.ktlint` plugin: this AGP version wires Kotlin support
 * into `com.android.library` directly, without registering the `org.jetbrains.kotlin.android`
 * plugin ID, and ktlint-gradle's per-source-set task registration depends on that ID being
 * present - it silently skips checking main sources without it. detekt scans source directories
 * directly and isn't affected.
 */
class AndroidKitLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            pluginManager.apply("com.android.library")
            pluginManager.apply("io.gitlab.arturbosch.detekt")

            extensions.configure<LibraryExtension> {
                namespace = "com.davrukin.androidkit.${project.name.replace('-', '.')}"
                compileSdk = 37

                defaultConfig {
                    minSdk = 26
                }

                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }

                testOptions {
                    unitTests.isReturnDefaultValues = true
                }
            }

            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig = true
                config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
            }

            dependencies {
                add("detektPlugins", libs.findLibrary("detekt-formatting").get())
                add("detektPlugins", libs.findLibrary("compose-rules-detekt").get())
            }
        }
    }
}
