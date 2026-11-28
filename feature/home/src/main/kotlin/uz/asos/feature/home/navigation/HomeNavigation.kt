/*
 * HomeNavigation.kt
 * Module: :feature:home   ·   Work package: WP-11
 *
 * Public entry point of the feature: the only file the app module uses.
 * HomeRoute (tab) → Bosh sahifa. Other screens are opened through core:navigation routes.
 */
package uz.asos.feature.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import uz.asos.core.navigation.ArticleRoute
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.CaseRoute
import uz.asos.core.navigation.CommunityRoute
import uz.asos.core.navigation.ConstitutionRoute
import uz.asos.core.navigation.DictionaryRoute
import uz.asos.core.navigation.LearnRoute
import uz.asos.core.navigation.LegalHelpRoute
import uz.asos.core.navigation.LoginRoute
import uz.asos.core.navigation.PostRoute
import uz.asos.core.navigation.ProfileRoute
import uz.asos.core.navigation.SearchRoute
import uz.asos.feature.home.HomeNavigator
import uz.asos.feature.home.HomeRoute
import uz.asos.core.navigation.HomeRoute as HomeDestination

fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    navigate(HomeDestination, navOptions)
}

/**
 * @param onNavigate opens screens of other features.
 * @param onOpenTab switches bottom-bar tabs (Konstitutsiya, O‘rganish, Hamjamiyat, Profil) the
 *   same way the bottom bar does, so the back stack stays tidy.
 */
fun NavGraphBuilder.homeScreens(
    onNavigate: (AsosRoute) -> Unit,
    onOpenTab: (AsosRoute) -> Unit,
) {
    composable<HomeDestination> {
        HomeRoute(
            navigator = object : HomeNavigator {
                override fun openProfile() = onOpenTab(ProfileRoute)
                override fun openConstitution() = onOpenTab(ConstitutionRoute)
                override fun openSearch() = onNavigate(SearchRoute)
                override fun openArticle(number: Int) = onNavigate(ArticleRoute(number))
                override fun openLearn() = onOpenTab(LearnRoute)
                override fun openCase(key: String) = onNavigate(CaseRoute(key))
                override fun openLegalHelp() = onNavigate(LegalHelpRoute)
                override fun openDictionary(termSlug: String) = onNavigate(DictionaryRoute(termSlug))
                override fun openCommunity() = onOpenTab(CommunityRoute())
                override fun openPost(postId: Int) = onNavigate(PostRoute(postId))
                override fun openSignIn() = onNavigate(LoginRoute)
            },
        )
    }
}
