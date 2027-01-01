plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vglstudio.tuthanh.core.api"
}

dependencies {
    implementation(project(":core:assets"))
    implementation(project(":core:logging"))

    implementation(libs.kotlinx.serialization.json)
}
