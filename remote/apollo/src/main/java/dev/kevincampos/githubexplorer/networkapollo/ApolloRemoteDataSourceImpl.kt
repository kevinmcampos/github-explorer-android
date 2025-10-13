package dev.kevincampos.githubexplorer.networkapollo

import android.util.Log
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloNetworkException
import dev.kevincampos.githubexplorer.data.remote.RepoRemoteDataSource
import dev.kevincampos.githubexplorer.domain.error.NetworkException
import dev.kevincampos.githubexplorer.domain.error.RateLimitedException
import dev.kevincampos.githubexplorer.domain.error.RemoteDataException
import dev.kevincampos.githubexplorer.domain.model.Commit
import dev.kevincampos.githubexplorer.domain.model.Contributor
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoPageInfo
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import dev.kevincampos.githubexplorer.graphql.RepoDetailQuery
import dev.kevincampos.githubexplorer.graphql.ReposQuery
import dev.kevincampos.githubexplorer.graphql.fragment.RepoSummaryFields

// GitHub's search endpoint rejects an empty query, so we pair the sort with a qualifier
// that every public repository satisfies (nothing on GitHub predates its 2008 launch).
private const val ALL_REPOSITORIES_QUALIFIER = "created:>=2008-01-01"

class ApolloRemoteDataSourceImpl(private val apolloClient: ApolloClient) : RepoRemoteDataSource {
    override suspend fun fetchRepos(
        pageSize: Int,
        sortOption: SortOption,
        afterCursor: String?,
    ): RepoPageInfo {
        val query = "$ALL_REPOSITORIES_QUALIFIER sort:${sortOption.apiSortOption}-desc"

        val result =
            apolloClient.query(
                ReposQuery(
                    q = query,
                    first = Optional.Present(pageSize),
                    after = Optional.presentIfNotNull(afterCursor),
                ),
            ).execute()

        val data = result.dataOrFail()
        data.rateLimit?.let {
            Log.d("GraphQLCost", "Repos cost=${it.cost} remaining=${it.remaining} resetAt=${it.resetAt}")
        }

        val repoSummaries =
            data.search.nodes.orEmpty()
                .mapNotNull { it?.onRepository?.repoSummaryFields?.toDomain() }

        return RepoPageInfo(
            items = repoSummaries,
            hasNextPage = data.search.pageInfo.hasNextPage,
            endCursor = data.search.pageInfo.endCursor,
        )
    }

    override suspend fun fetchRepoDetail(id: String): RepoDetails? {
        val result = apolloClient.query(RepoDetailQuery(id = id)).execute()

        val data = result.dataOrFail()
        data.rateLimit?.let {
            Log.d("GraphQLCost", "RepoDetail cost=${it.cost} remaining=${it.remaining} resetAt=${it.resetAt}")
        }

        val node = data.node?.onRepository ?: return null
        val summary = node.repoSummaryFields

        val contributors =
            node.mentionableUsers.nodes?.mapNotNull {
                if (it == null) return@mapNotNull null
                Contributor(it.login, it.avatarUrl.toString())
            } ?: emptyList()

        val commits =
            node.defaultBranchRef?.target?.onCommit?.history?.nodes?.mapNotNull {
                if (it == null) return@mapNotNull null
                Commit(
                    title = it.messageHeadline,
                    author = it.author?.user?.login ?: "",
                    date = it.committedDate.toString(),
                    avatarUrl = it.author?.user?.avatarUrl.toString(),
                    commitUrl = it.url.toString(),
                )
            } ?: emptyList()

        return RepoDetails(
            id = summary.id,
            name = summary.name,
            ownerName = summary.owner.login,
            ownerAvatarUrl = summary.owner.avatarUrl.toString(),
            description = summary.description,
            primaryLanguage = summary.primaryLanguage?.name,
            primaryLanguageColorHex = summary.primaryLanguage?.color,
            stars = summary.stargazerCount.toLong(),
            forks = summary.forkCount.toLong(),
            issues = node.issues.totalCount.toLong(),
            updatedAtIso = summary.updatedAt.toString(),
            contributors = contributors,
            commits = commits,
            url = node.url.toString(),
            contributorsCount = node.mentionableUsers.totalCount.toLong(),
        )
    }
}

private fun RepoSummaryFields.toDomain(): RepoSummary =
    RepoSummary(
        id = id,
        name = name,
        ownerName = owner.login,
        ownerAvatar = owner.avatarUrl.toString(),
        description = description,
        primaryLanguage = primaryLanguage?.name,
        primaryLanguageColorHex = primaryLanguage?.color,
        stars = stargazerCount.toLong(),
        forks = forkCount.toLong(),
        updatedAtIso = updatedAt.toString(),
    )

/**
 * Unwraps an Apollo failure response into the domain exceptions the upper layers key on:
 * - [ApolloNetworkException] becomes [NetworkException] (the feed's RemoteMediator falls back to Room),
 * - GitHub's RATE_LIMITED error becomes [RateLimitedException],
 * - other GraphQL errors become [RemoteDataException].
 */
private fun <D : Operation.Data> ApolloResponse<D>.dataOrFail(): D {
    data?.let { return it }

    when (val cause = exception) {
        null -> Unit
        is ApolloNetworkException ->
            throw NetworkException("Network error executing ${operation.name()}", cause)
        else -> throw RemoteDataException(cause.message)
    }

    val gqlErrors = errors.orEmpty()
    gqlErrors.firstOrNull { it.isRateLimited() }?.let { throw RateLimitedException(it.message) }
    throw RemoteDataException(gqlErrors.firstOrNull()?.message)
}

// GitHub reports the error as non-standard fields but other GraphQL servers may place their codes under extensions
private fun Error.isRateLimited(): Boolean = nonStandardFields?.get("type") == "RATE_LIMITED" || extensions?.get("type") == "RATE_LIMITED"

val SortOption.apiSortOption: String
    get() =
        when (this) {
            SortOption.STARS -> "stars"
            SortOption.UPDATED -> "updated"
            SortOption.FORKS -> "forks"
        }
