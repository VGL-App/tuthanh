import io.github.takahirom.roborazzi.RoborazziExtension

plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.android.compose)
    alias(libs.plugins.template.hilt)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.vglstudio.tuthanh.core.exercise"
}

// The question frame and the exercise types are checked by screenshot tests, like feature screens (ADR-0020).
extensions.configure<RoborazziExtension> {
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:assets"))
    implementation(project(":core:audio"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:logging"))

    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
}
