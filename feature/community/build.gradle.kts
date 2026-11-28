// :feature:community  ·  WP-12
// Hamjamiyat (feed) + Muhokama (post detail).
// NEVER depend on another :feature:* module. Navigate through core:navigation routes.
plugins {
    alias(libs.plugins.asos.android.feature)
}

android {
    namespace = "uz.asos.feature.community"
}

dependencies {
    implementation(project(":core:data"))
}
