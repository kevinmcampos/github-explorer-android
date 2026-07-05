package dev.kevincampos.githubexplorer.app.nav

sealed interface Destination {
    val route: String

    data object RepoList : Destination {
        override val route = "repos"
    }

    data object RepoDetail : Destination {
        const val ARG_REPO_ID = "repoId"
        override val route = "repos/{$ARG_REPO_ID}"

        fun routeFor(repoId: String) = "repos/$repoId"
    }
}
