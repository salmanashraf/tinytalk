import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidFeatureConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    pluginManager.apply {
      apply("com.android.library")
      apply("org.jetbrains.kotlin.android")
    }

    val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

    dependencies {
      // Project deps
      add("implementation", project(":core:designsystem"))
      add("implementation", project(":core:navigation"))
      add("implementation", project(":core:data"))

      // Coroutines
      add("implementation", libs.findLibrary("kotlinx.coroutines.android").get())

      // 👇 Enforce Compose BOM + safe tooling for feature UI modules
      add("implementation", platform(libs.findLibrary("androidx-compose-bom").get()))
      add("implementation", libs.findLibrary("androidx-compose-ui").get())
      add("implementation", libs.findLibrary("androidx-compose-foundation").get())
      add("implementation", libs.findLibrary("androidx-compose-material3").get())
      add("implementation", libs.findLibrary("androidx-compose-ui-tooling-preview").get())
      add("debugImplementation", libs.findLibrary("androidx-compose-ui-tooling").get())
    }
  }
}
