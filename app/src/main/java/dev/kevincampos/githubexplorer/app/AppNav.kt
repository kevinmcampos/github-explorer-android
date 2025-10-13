package dev.kevincampos.githubexplorer.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.kevincampos.githubexplorer.core.ui.helper.openCustomTab
import dev.kevincampos.githubexplorer.repodetail.RepoDetailsScreen
import dev.kevincampos.githubexplorer.repos.ReposScreen

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "repos") {
        composable("repos") {
            ReposScreen(
                onRepoClick = { id -> nav.navigate("details/$id") },
            )
        }

        composable(
            route = "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { backStackEntry ->
            val context = LocalContext.current
            val id = requireNotNull(backStackEntry.arguments?.getString("id"))

            RepoDetailsScreen(
                repoId = id,
                onBack = { nav.popBackStack() },
                onOpenGithub = { url ->
                    openCustomTab(context, url)
                },
            )
        }
    }
}
