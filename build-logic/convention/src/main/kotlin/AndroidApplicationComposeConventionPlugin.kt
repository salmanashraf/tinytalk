import com.android.build.gradle.internal.dsl.BaseAppModuleExtension
import com.sa.configureAndroidCompose
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidApplicationComposeConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    // Apply Android app + Compose wiring
    pluginManager.apply("com.android.application")
    val extension = extensions.getByType<BaseAppModuleExtension>()
    configureAndroidCompose(extension)

    // Inject Compose BOM and safe defaults so modules don’t forget
    val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
    dependencies {
      // BOM pins all Compose versions
      add("implementation", platform(libs.findLibrary("androidx-compose-bom").get()))

      // Common Compose libs (versionless under BOM)
      add("implementation", libs.findLibrary("androidx-compose-ui").get())
      add("implementation", libs.findLibrary("androidx-compose-foundation").get())
      add("implementation", libs.findLibrary("androidx-compose-material3").get())
      add("implementation", libs.findLibrary("androidx-compose-ui-tooling-preview").get())

      // DEBUG ONLY: inspector – never ship in release
      add("debugImplementation", libs.findLibrary("androidx-compose-ui-tooling").get())
    }
  }
}
