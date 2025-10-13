package dev.kevincampos.githubexplorer.domain.error

/**
 * Outcome of a one-shot remote fetch.
 */
sealed interface FetchResult<out T> {
    data class Success<out T>(val data: T) : FetchResult<T>

    data class Failure(val error: FetchError) : FetchResult<Nothing>
}
