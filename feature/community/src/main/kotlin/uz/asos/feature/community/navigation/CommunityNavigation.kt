/*
 * CommunityNavigation.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Public entry point of the feature: the only file the app module uses.
 *  - CommunityRoute(articleNumber) → Hamjamiyat (tab; articleNumber > 0 filters by article)
 *  - PostRoute(postId)             → Muhokama
 */
package uz.asos.feature.community.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import uz.asos.core.navigation.ArticleRoute
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.BookmarksRoute
import uz.asos.core.navigation.LegalHelpRoute
import uz.asos.core.navigation.LoginRoute
import uz.asos.feature.community.feed.CommunityFeedRoute
import uz.asos.feature.community.post.PostDetailRoute
import uz.asos.core.navigation.CommunityRoute as CommunityDestination
import uz.asos.core.navigation.PostRoute as PostDestination

fun NavController.navigateToPost(postId: Int) {
    navigate(PostDestination(postId))
}

/**
 * @param onNavigate opens screens of other features (article, login, saved items, legal help).
 */
fun NavGraphBuilder.communityScreens(
    navController: NavController,
    onNavigate: (AsosRoute) -> Unit,
) {
    composable<CommunityDestination> {
        CommunityFeedRoute(
            onOpenPost = { navController.navigateToPost(it) },
            onOpenBookmarks = { onNavigate(BookmarksRoute(kind = "post")) },
            onSignIn = { onNavigate(LoginRoute) },
        )
    }
    composable<PostDestination> {
        PostDetailRoute(
            onBack = { navController.popBackStack() },
            onOpenArticle = { onNavigate(ArticleRoute(it)) },
            onOpenLegalHelp = { onNavigate(LegalHelpRoute) },
            onSignIn = { onNavigate(LoginRoute) },
        )
    }
}
