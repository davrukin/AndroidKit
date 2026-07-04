import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * Adds the Compose compiler plugin and aligns Compose artifact versions via the BOM. Applied on
 * top of `androidkit.library` (or the application plugin) wherever a module uses `@Composable`.
 */
class AndroidKitComposeConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.findByType(LibraryExtension::class.java)?.apply {
                buildFeatures.compose = true
            }

            dependencies {
                add("implementation", platform(libs.findLibrary("androidx-compose-bom").get()))
            }
        }
    }
}
