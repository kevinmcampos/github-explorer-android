package dev.kevincampos.githubexplorer.app.nav

import kotlinx.coroutines.flow.Flow

sealed interface NavCommand {
    data class ToRepoDetail(val repoId: String) : NavCommand

    data class ToExternalUrl(val url: String) : NavCommand

    data object Back : NavCommand
}

interface Coordinator {
    val commands: Flow<NavCommand>

    fun openRepoDetail(repoId: String)

    fun openExternalUrl(url: String)

    fun back()
}
