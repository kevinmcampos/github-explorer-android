package dev.kevincampos.githubexplorer.repodetail

import app.cash.turbine.test
import dev.kevincampos.githubexplorer.domain.error.FetchError
import dev.kevincampos.githubexplorer.domain.error.FetchResult
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.repository.RepoRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RepoDetailsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<RepoRepository>()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `emits loading while details load, then content carrying details and cached summary`() =
        runTest(dispatcher) {
            coEvery { repository.repoSummaryById(REPO_ID) } returns SUMMARY
            val gate = CompletableDeferred<FetchResult<RepoDetails>>()
            coEvery { repository.repoDetailById(REPO_ID) } coAnswers { gate.await() }

            val viewModel = RepoDetailsViewModel(REPO_ID, repository)

            viewModel.state.test {
                assertTrue(awaitItem() is RepoDetailsUiState.Loading)
                gate.complete(FetchResult.Success(DETAILS))
                this@runTest.testScheduler.advanceUntilIdle()
                assertEquals(RepoDetailsUiState.Content(DETAILS, SUMMARY), expectMostRecentItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `settles on error carrying the domain error when the fetch fails`() =
        runTest(dispatcher) {
            coEvery { repository.repoSummaryById(REPO_ID) } returns SUMMARY
            coEvery { repository.repoDetailById(REPO_ID) } returns FetchResult.Failure(FetchError.RateLimited)

            val viewModel = RepoDetailsViewModel(REPO_ID, repository)
            advanceUntilIdle()

            assertEquals(RepoDetailsUiState.Error(FetchError.RateLimited, SUMMARY), viewModel.state.value)
        }

    @Test
    fun `retry recovers from an error to content`() =
        runTest(dispatcher) {
            coEvery { repository.repoSummaryById(REPO_ID) } returns SUMMARY
            coEvery { repository.repoDetailById(REPO_ID) } returnsMany
                listOf(
                    FetchResult.Failure(FetchError.Network),
                    FetchResult.Success(DETAILS),
                )

            val viewModel = RepoDetailsViewModel(REPO_ID, repository)
            advanceUntilIdle()
            assertEquals(RepoDetailsUiState.Error(FetchError.Network, SUMMARY), viewModel.state.value)

            viewModel.loadDetails()
            advanceUntilIdle()
            assertEquals(RepoDetailsUiState.Content(DETAILS, SUMMARY), viewModel.state.value)
        }

    private companion object {
        const val REPO_ID = "R_1"

        val SUMMARY =
            RepoSummary(
                id = REPO_ID,
                name = "apollo-kotlin",
                description = null,
                stars = 1,
                forks = 1,
                primaryLanguage = null,
                primaryLanguageColorHex = null,
                updatedAtIso = "",
                ownerName = "apollographql",
                ownerAvatar = "",
            )

        val DETAILS =
            RepoDetails(
                id = REPO_ID,
                name = "apollo-kotlin",
                description = "A GraphQL client",
                stars = 1,
                forks = 1,
                issues = 0,
                primaryLanguage = null,
                primaryLanguageColorHex = null,
                updatedAtIso = "",
                ownerName = "apollographql",
                ownerAvatarUrl = "",
                url = "https://github.com/apollographql/apollo-kotlin",
                contributorsCount = 0,
            )
    }
}
