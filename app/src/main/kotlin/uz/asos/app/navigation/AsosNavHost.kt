/*
 * AsosNavHost.kt
 * Module: :app   ·   Work package: WP-00
 *
 * NavHost that calls each feature's <feature>Screens() from its navigation/ file.
 *
 * Implemented features: home (Bosh sahifa), constitution (Konstitutsiya, Modda), learn
 * (O‘rganish, Test savoli), profile (Profil, Saqlanganlar), auth (Kirish), legalhelp
 * (Huquqiy yordam, Chat). Every other route shows ComingSoonScreen so navigation from the
 * finished screens never crashes. When a feature lands, replace its comingSoon(...) lines.
 *
 * Start destination: Bosh sahifa (HomeRoute). Guests can browse; screens that need an account
 * open Kirish (LoginRoute), which closes itself after signing in.
 */
package uz.asos.app.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import uz.asos.app.R
import uz.asos.app.ui.ComingSoonScreen
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.CaseRoute
import uz.asos.core.navigation.CasesRoute
import uz.asos.core.navigation.CommunityRoute
import uz.asos.core.navigation.DictionaryRoute
import uz.asos.core.navigation.HomeRoute
import uz.asos.core.navigation.PostRoute
import uz.asos.core.navigation.SearchRoute
import uz.asos.core.navigation.TopLevelDestination
import uz.asos.feature.auth.navigation.authScreens
import uz.asos.feature.constitution.navigation.constitutionScreens
import uz.asos.feature.home.navigation.homeScreens
import uz.asos.feature.learn.navigation.learnScreens
import uz.asos.feature.legalhelp.navigation.legalHelpScreens
import uz.asos.feature.profile.navigation.profileScreens

@Composable
fun AsosNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val onNavigate: (AsosRoute) -> Unit = { route -> navController.navigate(route) }
    val onBack: () -> Unit = { navController.navigateUp() }
    // Tab screens opened from inside a screen (e.g. Bosh sahifa → Profil) behave like the bottom bar.
    val onOpenTab: (AsosRoute) -> Unit = { route ->
        val tab = TopLevelDestination.entries.firstOrNull { it.routeClass == route::class }
        if (tab != null) navigateToTab(navController, tab) else navController.navigate(route)
    }

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        homeScreens(onNavigate = onNavigate, onOpenTab = onOpenTab)
        constitutionScreens(navController = navController, onNavigate = onNavigate)
        learnScreens(navController = navController, onNavigate = onNavigate)
        profileScreens(navController = navController, onNavigate = onNavigate)
        authScreens(navController = navController, onNavigate = onNavigate)
        legalHelpScreens(navController = navController, onNavigate = onNavigate)

        // Not built yet ------------------------------------------------------------------
        comingSoon<DictionaryRoute>(R.string.app_screen_dictionary, onBack)
        comingSoon<CasesRoute>(R.string.app_screen_cases, onBack)
        comingSoon<CaseRoute>(R.string.app_screen_case, onBack)
        comingSoon<CommunityRoute>(R.string.app_screen_community, onBack = null)
        comingSoon<PostRoute>(R.string.app_screen_post, onBack)
        comingSoon<SearchRoute>(R.string.app_screen_search, onBack)
    }
}

/** Placeholder destination. [onBack] = null on tab screens (they have no back button). */
private inline fun <reified T : Any> NavGraphBuilder.comingSoon(
    @StringRes titleRes: Int,
    noinline onBack: (() -> Unit)?,
) {
    composable<T> {
        ComingSoonScreen(titleRes = titleRes, onBack = onBack)
    }
}
