package dev.kevincampos.githubexplorer.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.kevincampos.githubexplorer.app.nav.Coordinator
import dev.kevincampos.githubexplorer.app.nav.Destination
import dev.kevincampos.githubexplorer.app.nav.NavCommand
import dev.kevincampos.githubexplorer.core.ui.helper.openCustomTab
import dev.kevincampos.githubexplorer.repodetail.RepoDetailsScreen
import dev.kevincampos.githubexplorer.repos.ReposScreen
import org.koin.compose.koinInject

@Composable
fun AppNav(coordinator: Coordinator = koinInject()) {
    val nav = rememberNavController()
    val context = LocalContext.current

    LaunchedEffect(coordinator, nav) {
        coordinator.commands.collect { command ->
            when (command) {
                is NavCommand.ToRepoDetail -> nav.navigate(Destination.RepoDetail.routeFor(command.repoId))
                is NavCommand.ToExternalUrl -> openCustomTab(context, command.url)
                NavCommand.Back -> nav.popBackStack()
            }
        }
    }

    NavHost(navController = nav, startDestination = Destination.RepoList.route) {
        composable(Destination.RepoList.route) {
            ReposScreen(onRepoClick = coordinator::openRepoDetail)
        }

        composable(
            route = Destination.RepoDetail.route,
            arguments = listOf(navArgument(Destination.RepoDetail.ARG_REPO_ID) { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = requireNotNull(backStackEntry.arguments?.getString(Destination.RepoDetail.ARG_REPO_ID))
            RepoDetailsScreen(
                repoId = id,
                onBack = coordinator::back,
                onOpenGithub = coordinator::openExternalUrl,
            )
        }
    }
}
