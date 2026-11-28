package uz.asos.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import uz.asos.core.navigation.AsosRoute
import uz.asos.core.navigation.HomeRoute
import uz.asos.feature.auth.navigation.authScreens
import uz.asos.feature.cases.navigation.casesScreens
import uz.asos.feature.community.navigation.communityScreens
import uz.asos.feature.constitution.navigation.constitutionScreens
import uz.asos.feature.dictionary.navigation.dictionaryScreens
import uz.asos.feature.home.navigation.homeScreens
import uz.asos.feature.learn.navigation.learnScreens
import uz.asos.feature.legalhelp.navigation.legalHelpScreens
import uz.asos.feature.profile.navigation.profileScreens
import uz.asos.feature.search.navigation.searchScreens

@Composable
fun AsosNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val onNavigate: (AsosRoute) -> Unit = { route -> navController.navigate(route) }

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        authScreens(navController = navController)
        homeScreens(onNavigate = onNavigate)
        constitutionScreens(navController = navController, onNavigate = onNavigate)
        dictionaryScreens(navController = navController, onNavigate = onNavigate)
        learnScreens(navController = navController, onNavigate = onNavigate)
        casesScreens(navController = navController, onNavigate = onNavigate)
        communityScreens(navController = navController, onNavigate = onNavigate)
        legalHelpScreens(navController = navController, onNavigate = onNavigate)
        profileScreens(navController = navController, onNavigate = onNavigate)
        searchScreens(navController = navController, onNavigate = onNavigate)

    }
}
