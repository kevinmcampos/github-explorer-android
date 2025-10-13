package dev.kevincampos.githubexplorer.domain.error

/**
 * Fetch exceptions never reach the UI: [toFetchError] maps them to this closed vocabulary.
 */
sealed interface FetchError {
    /** No connectivity, timeout, or other transport failure. */
    data object Network : FetchError

    /** GitHub's GraphQL API rate limit is exhausted. */
    data object RateLimited : FetchError

    /** Server-side GraphQL errors, unexpected nulls or anything else not explicitly modelled */
    data object Unknown : FetchError
}

fun Throwable.toFetchError(): FetchError =
    when (this) {
        is RateLimitedException -> FetchError.RateLimited
        is NetworkException -> FetchError.Network
        else -> FetchError.Unknown
    }
