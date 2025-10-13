package dev.kevincampos.githubexplorer.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import dev.kevincampos.githubexplorer.data.local.RepoLocalDataSource
import dev.kevincampos.githubexplorer.data.remote.RepoRemoteDataSource
import dev.kevincampos.githubexplorer.domain.error.NetworkException
import dev.kevincampos.githubexplorer.domain.model.FeedKey
import dev.kevincampos.githubexplorer.domain.model.RepoFeedEntry
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption

@OptIn(ExperimentalPagingApi::class)
class RepoSummariesRemoteMediator(
    private val local: RepoLocalDataSource,
    private val remote: RepoRemoteDataSource,
    private val feedKey: FeedKey,
    private val sortOption: SortOption,
) : RemoteMediator<Int, RepoSummary>() {
    override suspend fun initialize(): InitializeAction {
        val hasLocalData = local.countInFeed(feedKey) > 0
        return if (hasLocalData) InitializeAction.SKIP_INITIAL_REFRESH else InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RepoSummary>,
    ): MediatorResult {
        return try {
            val after =
                when (loadType) {
                    LoadType.REFRESH -> null
                    LoadType.PREPEND -> return MediatorResult.Success(true)
                    LoadType.APPEND -> local.getEndCursorForFeed(feedKey)
                }
            if (loadType == LoadType.APPEND && after == null) {
                return MediatorResult.Success(true)
            }

            val page =
                remote.fetchRepos(
                    pageSize = state.config.pageSize,
                    sortOption = sortOption,
                    afterCursor = after,
                )

            local.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    local.clearFeed(feedKey)
                }

                local.upsertRepos(page.items)

                val currentCount = local.countInFeed(feedKey)
                val feedEntries =
                    page.items.mapIndexed { index, item ->
                        RepoFeedEntry(
                            feedKey = feedKey,
                            rank = currentCount + index + 1,
                            repoId = item.id,
                        )
                    }
                local.upsertFeed(feedEntries)
                local.upsertCursor(feedKey = feedKey, endCursor = page.endCursor)
            }

            MediatorResult.Success(endOfPaginationReached = !page.hasNextPage)
        } catch (e: NetworkException) {
            val hasLocal = local.countInFeed(feedKey) > 0
            if (hasLocal) MediatorResult.Success(true) else MediatorResult.Error(e)
        } catch (t: Throwable) {
            MediatorResult.Error(t)
        }
    }
}
