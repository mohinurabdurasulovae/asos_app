// :feature:home  ·  WP-11
// Bosh sahifa: GET /v1/home in one call, daily question answered in place.
// NEVER depend on another :feature:* module. Navigate through core:navigation routes.
plugins {
    alias(libs.plugins.asos.android.feature)
}

android {
    namespace = "uz.asos.feature.home"
}

dependencies {
    implementation(project(":core:data"))
}
