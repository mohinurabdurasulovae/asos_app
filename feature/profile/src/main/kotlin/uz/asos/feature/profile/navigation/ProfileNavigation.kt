package uz.asos.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.BookmarksRoute
import uz.asos.core.navigation.CommunityRoute
import uz.asos.core.navigation.DictionaryRoute
import uz.asos.core.navigation.LoginRoute
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.navigation.ArticleRoute
import uz.asos.core.navigation.CaseRoute
import uz.asos.feature.profile.ProfileRoute
import uz.asos.feature.profile.saved.SavedRoute
import uz.asos.core.navigation.ProfileRoute as ProfileDestination

fun NavController.navigateToProfile(navOptions: NavOptions? = null) {
    navigate(ProfileDestination, navOptions)
}

fun NavGraphBuilder.profileScreens(
    navController: NavController,
    onNavigate: (AsosRoute) -> Unit,
) {
    composable<ProfileDestination> {
        ProfileRoute(
            onOpenSaved = { type -> onNavigate(type.savedRoute()) },
            onSignIn = { onNavigate(LoginRoute) },
            onLogout = { onNavigate(LoginRoute) },
        )
    }

    composable<BookmarksRoute> {
        SavedRoute(
            onBack = { navController.navigateUp() },
            onOpenArticle = { number -> onNavigate(ArticleRoute(number)) },
            onOpenCase = { id -> onNavigate(CaseRoute(id.toString())) },
        )
    }
}

private fun BookmarkType.savedRoute(): AsosRoute = when (this) {
    BookmarkType.TERM -> DictionaryRoute()
    BookmarkType.POST -> CommunityRoute()
    BookmarkType.ARTICLE, BookmarkType.CASE -> BookmarksRoute
}
