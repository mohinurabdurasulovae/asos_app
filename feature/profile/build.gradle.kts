// :feature:profile  ·  WP-11
// Profil (GET /v1/me/profile, settings, sign-out) + Saqlanganlar (GET /v1/me/bookmarks).
// NEVER depend on another :feature:* module. Navigate through core:navigation routes.
plugins {
    alias(libs.plugins.asos.android.feature)
}

android {
    namespace = "uz.asos.feature.profile"
}

dependencies {
    implementation(project(":core:data"))
}
