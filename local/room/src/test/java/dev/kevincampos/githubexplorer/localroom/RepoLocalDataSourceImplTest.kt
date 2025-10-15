package dev.kevincampos.githubexplorer.localroom

import android.content.Context
import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.kevincampos.githubexplorer.domain.model.FeedKey
import dev.kevincampos.githubexplorer.domain.model.RepoFeedEntry
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Exercises the real Room DAOs against an in-memory SQLite database (Robolectric provides the
 * Android runtime the driver needs). Pinned to a stable SDK because none of this is SDK-specific,
 * it just needs an Android context. Covers the feed-rank JOIN that the in-JVM mediator test
 * fakes away, so the actual SQL is verified here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepoLocalDataSourceImplTest {
    private lateinit var db: AppDatabase
    private lateinit var local: RepoLocalDataSourceImpl
    private val feedKey = FeedKey(SortOption.STARS)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        local = RepoLocalDataSourceImpl(db)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `feed is joined to summaries and returned in rank order`() =
        runTest {
            local.upsertRepos(listOf(repo("a"), repo("b"), repo("c")))
            local.upsertFeed(
                listOf(
                    RepoFeedEntry(feedKey, repoId = "b", rank = 1),
                    RepoFeedEntry(feedKey, repoId = "a", rank = 2),
                    RepoFeedEntry(feedKey, repoId = "c", rank = 3),
                ),
            )

            assertEquals(listOf("b", "a", "c"), loadFeed().map { it.id })
        }

    @Test
    fun `countInFeed and getRepoSummaryById round-trip through SQLite`() =
        runTest {
            local.upsertRepos(listOf(repo("a")))
            local.upsertFeed(listOf(RepoFeedEntry(feedKey, repoId = "a", rank = 1)))

            assertEquals(1L, local.countInFeed(feedKey))
            assertEquals("repo-a", local.getRepoSummaryById("a")?.name)
        }

    @Test
    fun `getRepoSummaryById returns null for an unknown id`() =
        runTest {
            assertNull(local.getRepoSummaryById("missing"))
        }

    @Test
    fun `clearFeed removes the feed entries and the stored cursor`() =
        runTest {
            local.upsertRepos(listOf(repo("a")))
            local.upsertFeed(listOf(RepoFeedEntry(feedKey, repoId = "a", rank = 1)))
            local.upsertCursor(feedKey, "CURSOR")
            assertEquals("CURSOR", local.getEndCursorForFeed(feedKey))

            local.clearFeed(feedKey)

            assertEquals(0L, local.countInFeed(feedKey))
            assertNull(local.getEndCursorForFeed(feedKey))
        }

    @Test
    fun `a summary shared by two feeds is stored once but ranked per feed`() =
        runTest {
            val forksFeed = FeedKey(SortOption.FORKS)
            local.upsertRepos(listOf(repo("a")))
            local.upsertFeed(listOf(RepoFeedEntry(feedKey, repoId = "a", rank = 1)))
            local.upsertFeed(listOf(RepoFeedEntry(forksFeed, repoId = "a", rank = 7)))

            assertEquals(1L, local.countInFeed(feedKey))
            assertEquals(1L, local.countInFeed(forksFeed))
            assertEquals("repo-a", local.getRepoSummaryById("a")?.name)
        }

    private suspend fun loadFeed(): List<RepoSummary> {
        val result =
            local.pagingSource(feedKey).load(
                PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
            )
        return (result as PagingSource.LoadResult.Page).data
    }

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
