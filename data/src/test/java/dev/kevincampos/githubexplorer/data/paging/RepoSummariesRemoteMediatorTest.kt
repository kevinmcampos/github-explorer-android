package dev.kevincampos.githubexplorer.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.MediatorResult
import dev.kevincampos.githubexplorer.data.local.RepoLocalDataSource
import dev.kevincampos.githubexplorer.data.remote.RepoRemoteDataSource
import dev.kevincampos.githubexplorer.domain.error.NetworkException
import dev.kevincampos.githubexplorer.domain.error.RateLimitedException
import dev.kevincampos.githubexplorer.domain.model.FeedKey
import dev.kevincampos.githubexplorer.domain.model.RepoFeedEntry
import dev.kevincampos.githubexplorer.domain.model.RepoPageInfo
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalPagingApi::class)
class RepoSummariesRemoteMediatorTest {
    private val feedKey = FeedKey(SortOption.STARS)
    private val local = FakeLocalDataSource()
    private val remote = FakeRemoteDataSource()
    private val mediator = RepoSummariesRemoteMediator(local, remote, feedKey, SortOption.STARS)

    @Test
    fun `refresh upserts repos, feed entries and the end cursor`() =
        runTest {
            remote.behavior = { RepoPageInfo(items = listOf(repo("1"), repo("2")), hasNextPage = true, endCursor = "C1") }

            val result = mediator.load(LoadType.REFRESH, pagingState())

            assertTrue(result is MediatorResult.Success)
            assertFalse((result as MediatorResult.Success).endOfPaginationReached)
            assertEquals(2, local.repos.size)
            assertEquals(listOf<Long>(1, 2), local.feed.map { it.rank })
            assertEquals("C1", local.cursor)
            assertEquals(listOf<String?>(null), remote.requestedCursors)
        }

    @Test
    fun `refresh clears the previous feed before inserting the new page`() =
        runTest {
            local.feed += RepoFeedEntry(feedKey, repoId = "stale", rank = 1)
            remote.behavior = { RepoPageInfo(items = listOf(repo("1")), hasNextPage = false, endCursor = null) }

            mediator.load(LoadType.REFRESH, pagingState())

            assertTrue(local.clearFeedCalled)
            assertEquals(listOf("1"), local.feed.map { it.repoId })
        }

    @Test
    fun `append sends the stored end cursor`() =
        runTest {
            local.cursor = "STORED"
            remote.behavior = { RepoPageInfo(items = listOf(repo("3")), hasNextPage = false, endCursor = null) }

            mediator.load(LoadType.APPEND, pagingState())

            assertEquals("STORED", remote.requestedCursors.last())
        }

    @Test
    fun `append with no stored cursor ends pagination without a network call`() =
        runTest {
            local.cursor = null

            val result = mediator.load(LoadType.APPEND, pagingState())

            assertTrue(result is MediatorResult.Success)
            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
            assertTrue(remote.requestedCursors.isEmpty())
        }

    @Test
    fun `network error with cached data falls back to success (offline-first)`() =
        runTest {
            local.feed += RepoFeedEntry(feedKey, repoId = "cached", rank = 1)
            remote.behavior = { throw NetworkException("offline") }

            val result = mediator.load(LoadType.REFRESH, pagingState())

            assertTrue(result is MediatorResult.Success)
            assertTrue((result as MediatorResult.Success).endOfPaginationReached)
        }

    @Test
    fun `network error with no cached data surfaces an error`() =
        runTest {
            remote.behavior = { throw NetworkException("offline") }

            val result = mediator.load(LoadType.REFRESH, pagingState())

            assertTrue(result is MediatorResult.Error)
            assertTrue((result as MediatorResult.Error).throwable is NetworkException)
        }

    @Test
    fun `rate-limit error is surfaced even with cached data (not an offline fallback)`() =
        runTest {
            local.feed += RepoFeedEntry(feedKey, repoId = "cached", rank = 1)
            remote.behavior = { throw RateLimitedException("rate limited") }

            val result = mediator.load(LoadType.REFRESH, pagingState())

            assertTrue(result is MediatorResult.Error)
            assertTrue((result as MediatorResult.Error).throwable is RateLimitedException)
        }

    private fun pagingState() =
        PagingState<Int, RepoSummary>(
            pages = emptyList(),
            anchorPosition = null,
            config = PagingConfig(pageSize = 20),
            leadingPlaceholderCount = 0,
        )

    private fun repo(id: String) =
        RepoSummary(
            id = id,
            name = "repo-$id",
            description = null,
            stars = 0,
            forks = 0,
            primaryLanguage = null,
            primaryLanguageColorHex = null,
            updatedAtIso = "",
            ownerName = "owner",
            ownerAvatar = "",
        )
}

private class FakeRemoteDataSource : RepoRemoteDataSource {
    var behavior: (String?) -> RepoPageInfo = { RepoPageInfo(emptyList(), hasNextPage = false, endCursor = null) }
    val requestedCursors = mutableListOf<String?>()

    override suspend fun fetchRepos(
        pageSize: Int,
        sortOption: SortOption,
        afterCursor: String?,
    ): RepoPageInfo {
        requestedCursors += afterCursor
        return behavior(afterCursor)
    }

    override suspend fun fetchRepoDetail(id: String) = throw NotImplementedError()
}

private class FakeLocalDataSource : RepoLocalDataSource {
    val repos = mutableListOf<RepoSummary>()
    val feed = mutableListOf<RepoFeedEntry>()
    var cursor: String? = null
    var clearFeedCalled = false

    override suspend fun getEndCursorForFeed(feedKey: FeedKey): String? = cursor

    override suspend fun countInFeed(feedKey: FeedKey): Long = feed.size.toLong()

    override suspend fun upsertRepos(repos: List<RepoSummary>) {
        this.repos += repos
    }

    override suspend fun upsertFeed(feedEntries: List<RepoFeedEntry>) {
        feed += feedEntries
    }

    override suspend fun upsertCursor(
        feedKey: FeedKey,
        endCursor: String?,
    ) {
        cursor = endCursor
    }

    override suspend fun clearFeed(feedKey: FeedKey) {
        clearFeedCalled = true
        feed.clear()
    }

    override suspend fun withTransaction(block: suspend () -> Unit) = block()

    override fun pagingSource(feedKey: FeedKey): PagingSource<Int, RepoSummary> = throw NotImplementedError()

    override suspend fun getRepoSummaryById(id: String): RepoSummary? = throw NotImplementedError()
}
