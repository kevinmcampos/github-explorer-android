package dev.kevincampos.githubexplorer.app.nav

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class AppCoordinator : Coordinator {
    private val commandChannel = Channel<NavCommand>(Channel.BUFFERED)
    override val commands: Flow<NavCommand> = commandChannel.receiveAsFlow()

    override fun openRepoDetail(repoId: String) {
        commandChannel.trySend(NavCommand.ToRepoDetail(repoId))
    }

    override fun openExternalUrl(url: String) {
        commandChannel.trySend(NavCommand.ToExternalUrl(url))
    }

    override fun back() {
        commandChannel.trySend(NavCommand.Back)
    }
}
