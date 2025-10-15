package dev.kevincampos.githubexplorer.networkapollo

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.testing.QueueTestNetworkTransport
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import dev.kevincampos.githubexplorer.domain.error.NetworkException
import dev.kevincampos.githubexplorer.domain.error.RateLimitedException
import dev.kevincampos.githubexplorer.domain.model.SortOption
import dev.kevincampos.githubexplorer.graphql.RepoDetailQuery
import dev.kevincampos.githubexplorer.graphql.ReposQuery
import dev.kevincampos.githubexplorer.graphql.fragment.RepoSummaryFields
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ApolloExperimental::class)
class ApolloRemoteDataSourceImplTest {
    private val apolloClient =
        ApolloClient.Builder()
            .networkTransport(QueueTestNetworkTransport())
            .build()

    private val dataSource = ApolloRemoteDataSourceImpl(apolloClient)

    @Test
    fun `fetchRepos maps the shared fragment fields to the domain model`() =
        runTest {
            apolloClient.enqueueTestResponse(ReposQuery(q = "ignored"), reposData())

            val page = dataSource.fetchRepos(pageSize = 1, sortOption = SortOption.STARS)

            assertEquals(1, page.items.size)
            val repo = page.items.first()
            assertEquals("apollo-kotlin", repo.name)
            assertEquals("apollographql", repo.ownerName)
            assertEquals(1234L, repo.stars)
            assertEquals(56L, repo.forks)
            assertEquals("Kotlin", repo.primaryLanguage)
            assertTrue(page.hasNextPage)
            assertEquals("CURSOR", page.endCursor)
        }

    @Test(expected = RateLimitedException::class)
    fun `fetchRepos maps a RATE_LIMITED GraphQL error to RateLimitedException`() =
        runTest {
            apolloClient.enqueueTestResponse(
                ReposQuery(q = "ignored"),
                data = null,
                errors =
                    listOf(
                        Error.Builder("API rate limit exceeded")
                            .putExtension("type", "RATE_LIMITED")
                            .build(),
                    ),
            )

            dataSource.fetchRepos(pageSize = 1, sortOption = SortOption.STARS)
        }

    @Test(expected = NetworkException::class)
    fun `fetchRepos maps a transport failure to NetworkException so the mediator can fall back offline`() =
        runTest {
            apolloClient.enqueueTestNetworkError()

            dataSource.fetchRepos(pageSize = 1, sortOption = SortOption.STARS)
        }

    @Test
    fun `fetchRepoDetail returns null when the node is not a repository`() =
        runTest {
            apolloClient.enqueueTestResponse(
                RepoDetailQuery(id = "missing"),
                RepoDetailQuery.Data(node = null, rateLimit = null),
            )

            assertNull(dataSource.fetchRepoDetail("missing"))
        }

    private fun reposData() =
        ReposQuery.Data(
            search =
                ReposQuery.Search(
                    pageInfo = ReposQuery.PageInfo(hasNextPage = true, endCursor = "CURSOR"),
                    nodes =
                        listOf(
                            ReposQuery.Node(
                                __typename = "Repository",
                                onRepository =
                                    ReposQuery.OnRepository(
                                        __typename = "Repository",
                                        repoSummaryFields =
                                            RepoSummaryFields(
                                                id = "R_1",
                                                name = "apollo-kotlin",
                                                owner =
                                                    RepoSummaryFields.Owner(
                                                        login = "apollographql",
                                                        avatarUrl = "https://avatars/apollographql",
                                                    ),
                                                description = "A strongly-typed GraphQL client",
                                                stargazerCount = 1234,
                                                forkCount = 56,
                                                primaryLanguage =
                                                    RepoSummaryFields.PrimaryLanguage(
                                                        name = "Kotlin",
                                                        color = "#A97BFF",
                                                    ),
                                                updatedAt = "2024-01-01T00:00:00Z",
                                            ),
                                    ),
                            ),
                        ),
                ),
            rateLimit = ReposQuery.RateLimit(cost = 1, remaining = 4999, resetAt = "2024-01-01T01:00:00Z"),
        )
}
