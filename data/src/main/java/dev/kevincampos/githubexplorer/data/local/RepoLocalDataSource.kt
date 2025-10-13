package dev.kevincampos.githubexplorer.data.local

import androidx.paging.PagingSource
import dev.kevincampos.githubexplorer.domain.model.FeedKey
import dev.kevincampos.githubexplorer.domain.model.RepoFeedEntry
import dev.kevincampos.githubexplorer.domain.model.RepoSummary

interface RepoLocalDataSource {
    fun pagingSource(feedKey: FeedKey): PagingSource<Int, RepoSummary>

    suspend fun getEndCursorForFeed(feedKey: FeedKey): String?

    suspend fun countInFeed(feedKey: FeedKey): Long

    suspend fun upsertRepos(repos: List<RepoSummary>)

    suspend fun upsertFeed(feedEntries: List<RepoFeedEntry>)

    suspend fun upsertCursor(
        feedKey: FeedKey,
        endCursor: String?,
    )

    suspend fun clearFeed(feedKey: FeedKey)

    suspend fun getRepoSummaryById(id: String): RepoSummary?

    suspend fun withTransaction(block: suspend () -> Unit)
}
