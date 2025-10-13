package dev.kevincampos.githubexplorer.domain.error

/** The GitHub API rate limit has been reached (GraphQL error type RATE_LIMITED). */
class RateLimitedException(message: String?) :
    RuntimeException(message ?: "GitHub API rate limit exceeded")

/** The server answered, but with GraphQL errors and no usable data. */
class RemoteDataException(message: String?) :
    RuntimeException(message ?: "GraphQL request failed")

/** No connectivity or a transport failure reaching the GraphQL API. */
class NetworkException(message: String? = null, cause: Throwable? = null) :
    RuntimeException(message ?: "Network failure", cause)
