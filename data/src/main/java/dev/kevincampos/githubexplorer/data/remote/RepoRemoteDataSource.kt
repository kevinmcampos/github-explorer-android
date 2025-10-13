package dev.kevincampos.githubexplorer.data.remote

import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoPageInfo
import dev.kevincampos.githubexplorer.domain.model.SortOption

interface RepoRemoteDataSource {
    suspend fun fetchRepos(
        pageSize: Int = 20,
        sortOption: SortOption,
        afterCursor: String? = null,
    ): RepoPageInfo

    suspend fun fetchRepoDetail(id: String): RepoDetails?
}
