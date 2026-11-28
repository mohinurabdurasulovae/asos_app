/*
 * ProfileNavigation.kt
 * Module: :feature:profile   ·   Work package: WP-11
 *
 * Public entry point of the feature: the only file the app module uses.
 *  - ProfileRoute (tab)          → Profil
 *  - BookmarksRoute(kind)        → Saqlanganlar
 */
package uz.asos.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.navigation.ArticleRoute
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.BookmarksRoute
import uz.asos.core.navigation.CaseRoute
import uz.asos.core.navigation.DictionaryRoute
import uz.asos.core.navigation.LoginRoute
import uz.asos.core.navigation.PostRoute
import uz.asos.feature.profile.ProfileRoute
import uz.asos.feature.profile.saved.SavedItemUi
import uz.asos.feature.profile.saved.SavedRoute
import uz.asos.core.navigation.ProfileRoute as ProfileDestination

fun NavController.navigateToProfile(navOptions: NavOptions? = null) {
    navigate(ProfileDestination, navOptions)
}

/**
 * @param navController closes Saqlanganlar.
 * @param onNavigate opens screens of other features through AsosRoutes.
 */
fun NavGraphBuilder.profileScreens(
    navController: NavController,
    onNavigate: (AsosRoute) -> Unit,
) {
    composable<ProfileDestination> {
        ProfileRoute(
            onSignIn = { onNavigate(LoginRoute) },
            onOpenSaved = { type -> onNavigate(BookmarksRoute(kind = type.apiValue)) },
        )
    }

    composable<BookmarksRoute> {
        SavedRoute(
            onBack = { navController.navigateUp() },
            onOpenItem = { item -> item.route()?.let(onNavigate) },
            onSignIn = { onNavigate(LoginRoute) },
        )
    }
}

/** Where a saved item opens. */
private fun SavedItemUi.route(): AsosRoute? = when (type) {
    BookmarkType.ARTICLE -> number?.let { ArticleRoute(it) } ?: slug?.let { ArticleRoute(it) }
    BookmarkType.TERM -> slug?.let { DictionaryRoute(it) }
    BookmarkType.POST -> PostRoute(id)
    BookmarkType.CASE -> (slug ?: number?.toString())?.let { CaseRoute(it) }
}
