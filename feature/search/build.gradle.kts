plugins {
    alias(libs.plugins.asos.android.feature)
}

android {
    namespace = "uz.asos.feature.search"
}

dependencies {
    implementation(project(":core:data"))
}
