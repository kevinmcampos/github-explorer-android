package dev.kevincampos.githubexplorer.app.nav

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCoordinatorTest {
    private val coordinator = AppCoordinator()

    @Test
    fun `openRepoDetail emits a ToRepoDetail command carrying the id`() =
        runTest {
            coordinator.commands.test {
                coordinator.openRepoDetail("octocat/Hello-World")
                assertEquals(NavCommand.ToRepoDetail("octocat/Hello-World"), awaitItem())
            }
        }

    @Test
    fun `openExternalUrl emits a ToExternalUrl command carrying the url`() =
        runTest {
            coordinator.commands.test {
                coordinator.openExternalUrl("https://github.com/octocat")
                assertEquals(NavCommand.ToExternalUrl("https://github.com/octocat"), awaitItem())
            }
        }

    @Test
    fun `back emits a Back command`() =
        runTest {
            coordinator.commands.test {
                coordinator.back()
                assertEquals(NavCommand.Back, awaitItem())
            }
        }
}
