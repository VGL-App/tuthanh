plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.hilt)
}

android {
    namespace = "com.vglstudio.tuthanh.core.analytics"
}

// AppsFlyerSdkUseTest scans these files of the whole repo: without them as inputs, an up-to-date or cached result
// hides a change in another module.
val sdkUseScannedFiles = rootProject.fileTree(rootProject.projectDir) {
    include("**/*.gradle.kts", "gradle/libs.versions.toml", "**/src/main/**/*.kt")
    exclude("**/build/**", "**/.gradle/**", "**/.git/**", "**/.idea/**", "**/node_modules/**")
}
tasks.withType<Test>().configureEach {
    inputs.files(sdkUseScannedFiles)
        .withPropertyName("sdkUseScannedFiles")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    implementation(project(":core:config"))
    implementation(project(":core:logging"))

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
}
