/*
 * AuthNavigation.kt
 * Module: :feature:auth   ·   Work package: WP-11
 *
 * Public entry point of the feature: the only file the app module uses.
 * LoginRoute → Kirish / Ro‘yxatdan o‘tish. After signing in (or "Mehmon sifatida davom etish")
 * the screen closes and the user is back where they tapped "Kirish".
 */
package uz.asos.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.HomeRoute
import uz.asos.feature.auth.login.LoginRoute
import uz.asos.core.navigation.LoginRoute as LoginDestination

fun NavController.navigateToLogin(navOptions: NavOptions? = null) {
    navigate(LoginDestination, navOptions)
}

/**
 * @param navController closes the screen.
 * @param onNavigate used when there is nothing to go back to (opens Home).
 */
fun NavGraphBuilder.authScreens(
    navController: NavController,
    onNavigate: (AsosRoute) -> Unit,
) {
    composable<LoginDestination> {
        val close: () -> Unit = {
            if (!navController.popBackStack()) onNavigate(HomeRoute)
        }
        LoginRoute(onDone = close, onClose = close)
    }
}
