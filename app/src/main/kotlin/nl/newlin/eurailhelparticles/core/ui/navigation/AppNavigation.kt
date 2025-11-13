package nl.newlin.eurailhelparticles.core.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import nl.newlin.eurailhelparticles.feature.detail.HelpArticleListScreen
import nl.newlin.eurailhelparticles.feature.list.HelpArticleDetailScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val isDetails = navBackStackEntry?.destination?.route?.contains("Detail") == true

    Scaffold(modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    val currentRoute = navBackStackEntry
                   if (isDetails && currentRoute != null) {
                       val routeInfo = currentRoute.toRoute<MainRoutes.Detail>()
                       Text(routeInfo.title)
                   } else {
                       Text("Help Articles")
                   }
                },
                navigationIcon = {
                    if(isDetails) {
                        IconButton(onClick = {
                            navController.navigateUp()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                })
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainRoutes.List,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<MainRoutes.List> {
                HelpArticleListScreen(onArticleClick = { article ->
                    navController.navigate(MainRoutes.Detail(articleId = article.id, title = article.title))
                })
            }

            composable<MainRoutes.Detail> {
                HelpArticleDetailScreen()
            }
        }
    }
}