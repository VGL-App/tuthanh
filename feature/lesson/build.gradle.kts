plugins {
    alias(libs.plugins.template.android.feature)
}

android {
    namespace = "com.vglstudio.tuthanh.feature.lesson"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:audio"))
    implementation(project(":core:exercise"))
    implementation(project(":core:network"))

    testImplementation(project(":core:api-fake"))
}
