// :feature:auth  ·  WP-11
// Kirish / Ro‘yxatdan o‘tish with a login + password the user chooses (SMS is not delivered).
// NEVER depend on another :feature:* module. Navigate through core:navigation routes.
plugins {
    alias(libs.plugins.asos.android.feature)
}

android {
    namespace = "uz.asos.feature.auth"
}

dependencies {
    implementation(project(":core:data"))
}
