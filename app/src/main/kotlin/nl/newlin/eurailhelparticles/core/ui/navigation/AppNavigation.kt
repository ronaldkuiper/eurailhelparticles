package nl.newlin.eurailhelparticles.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import nl.newlin.eurailhelparticles.feature.detail.HelpArticleListScreen
import nl.newlin.eurailhelparticles.feature.list.HelpArticleDetailScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = MainRoutes.List, modifier = modifier) {
        composable<MainRoutes.List> {
            HelpArticleListScreen(onArticleClick = {
                navController.navigate(MainRoutes.Detail(it.details))
            })
        }

        composable<MainRoutes.Detail> {
            HelpArticleDetailScreen()
        }
    }
}