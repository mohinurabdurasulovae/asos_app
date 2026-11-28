plugins {
    alias(libs.plugins.asos.android.feature)
}

android {
    namespace = "uz.asos.feature.cases"
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:network"))
}
