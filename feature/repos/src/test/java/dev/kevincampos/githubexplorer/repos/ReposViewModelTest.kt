package dev.kevincampos.githubexplorer.repos

import androidx.paging.PagingData
import dev.kevincampos.githubexplorer.domain.model.SortOption
import dev.kevincampos.githubexplorer.domain.repository.RepoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReposViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<RepoRepository>()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `changing the sort option re-requests the page for the new sort`() =
        runTest(dispatcher) {
            every { repository.repoSummariesPage(any(), any()) } returns flowOf(PagingData.empty())
            val viewModel = ReposViewModel(repository)

            val collectJob = launch { viewModel.repos.collect {} }

            advanceUntilIdle()
            verify { repository.repoSummariesPage(REPO_PAGE_SIZE, SortOption.STARS) }

            viewModel.setFilterState(FilterState(SortOption.FORKS))
            advanceUntilIdle()
            verify { repository.repoSummariesPage(REPO_PAGE_SIZE, SortOption.FORKS) }

            collectJob.cancel()
        }
}
