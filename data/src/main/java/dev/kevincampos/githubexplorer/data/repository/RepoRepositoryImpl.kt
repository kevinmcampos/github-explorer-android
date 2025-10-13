package dev.kevincampos.githubexplorer.data.repository

import android.database.SQLException
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import dev.kevincampos.githubexplorer.data.local.RepoLocalDataSource
import dev.kevincampos.githubexplorer.data.paging.RepoSummariesRemoteMediator
import dev.kevincampos.githubexplorer.data.remote.RepoRemoteDataSource
import dev.kevincampos.githubexplorer.domain.error.FetchError
import dev.kevincampos.githubexplorer.domain.error.FetchResult
import dev.kevincampos.githubexplorer.domain.error.toFetchError
import dev.kevincampos.githubexplorer.domain.model.FeedKey
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import dev.kevincampos.githubexplorer.domain.repository.RepoRepository
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException

class RepoRepositoryImpl(
    private val local: RepoLocalDataSource,
    private val remote: RepoRemoteDataSource,
) : RepoRepository {
    @OptIn(ExperimentalPagingApi::class)
    override fun repoSummariesPage(
        pageSize: Int,
        sortOption: SortOption,
    ): Flow<PagingData<RepoSummary>> {
        val feedKey = FeedKey(sortOption)
        val mediator = RepoSummariesRemoteMediator(local, remote, feedKey, sortOption)
        return Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            remoteMediator = mediator,
            pagingSourceFactory = {
                local.pagingSource(feedKey)
            },
        ).flow
    }

    override suspend fun repoSummaryById(id: String): RepoSummary? =
        try {
            local.getRepoSummaryById(id)
        } catch (e: SQLException) {
            // A DB read failure degrades to no title, not a crash.
            null
        }

    override suspend fun repoDetailById(id: String): FetchResult<RepoDetails> =
        try {
            when (val details = remote.fetchRepoDetail(id)) {
                null -> FetchResult.Failure(FetchError.Unknown)
                else -> FetchResult.Success(details)
            }
        } catch (cancellation: CancellationException) {
            // Propagate cancellations
            throw cancellation
        } catch (t: Throwable) {
            FetchResult.Failure(t.toFetchError())
        }
}
