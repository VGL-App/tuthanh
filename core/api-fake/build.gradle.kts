plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.hilt)
}

android {
    namespace = "com.vglstudio.tuthanh.core.api.fake"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:assets"))
    implementation(project(":core:network"))

    testImplementation(project(":core:logging"))
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
}
