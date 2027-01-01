plugins {
    alias(libs.plugins.template.android.feature)
}

android {
    namespace = "com.vglstudio.tuthanh.feature.sample"
}

dependencies {
    implementation(project(":core:data"))
}
