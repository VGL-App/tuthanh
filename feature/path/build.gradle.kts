plugins {
    alias(libs.plugins.template.android.feature)
}

android {
    namespace = "com.vglstudio.tuthanh.feature.path"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:network"))
}
