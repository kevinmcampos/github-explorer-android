package dev.kevincampos.githubexplorer.domain.repository

import androidx.paging.PagingData
import dev.kevincampos.githubexplorer.domain.error.FetchResult
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import kotlinx.coroutines.flow.Flow

interface RepoRepository {
    fun repoSummariesPage(
        pageSize: Int,
        sortOption: SortOption,
    ): Flow<PagingData<RepoSummary>>

    suspend fun repoSummaryById(id: String): RepoSummary?

    suspend fun repoDetailById(id: String): FetchResult<RepoDetails>
}
