package uz.asos.feature.search.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import uz.asos.core.navigation.ArticleRoute
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.DictionaryRoute
import uz.asos.core.navigation.PostRoute
import uz.asos.feature.search.SearchRoute
import uz.asos.core.navigation.SearchRoute as SearchDestination

fun NavController.navigateToSearch(navOptions: NavOptions? = null) {
    navigate(SearchDestination, navOptions)
}

fun NavGraphBuilder.searchScreens(
    navController: NavController,
    onNavigate: (AsosRoute) -> Unit,
) {
    composable<SearchDestination> {
        SearchRoute(
            onBack = { navController.navigateUp() },
            onOpenArticle = { number -> onNavigate(ArticleRoute(number)) },
            onOpenTerm = { slug -> onNavigate(DictionaryRoute(slug)) },
            onOpenPost = { postId -> onNavigate(PostRoute(postId)) },
        )
    }
}
