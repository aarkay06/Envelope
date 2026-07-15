// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.dagger.hilt) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.detekt)
}

val detektVersion = libs.versions.detekt.get()

detekt {
    toolVersion = detektVersion
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}

subprojects {
    if (name != "detekt-rules") {
        apply(plugin = "io.gitlab.arturbosch.detekt")
        
        configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
            toolVersion = detektVersion
            config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
            buildUponDefaultConfig = true
        }
        
        dependencies {
            add("detektPlugins", project(":detekt-rules"))
            add("detektPlugins", "io.gitlab.arturbosch.detekt:detekt-formatting:$detektVersion")
        }

        tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
            jvmTarget = "17"
        }
    }
}


