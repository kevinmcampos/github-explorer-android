package dev.kevincampos.githubexplorer.repodetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kevincampos.githubexplorer.domain.error.FetchError
import dev.kevincampos.githubexplorer.domain.error.FetchResult
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.repository.RepoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class RepoDetailsViewModel(
    private val repoId: String,
    private val repository: RepoRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<RepoDetailsUiState>(RepoDetailsUiState.Loading())
    val state: StateFlow<RepoDetailsUiState> = _state.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            val headerSummary = repository.repoSummaryById(repoId)
            _state.value = RepoDetailsUiState.Loading(headerSummary)
            _state.value =
                when (val result = repository.repoDetailById(repoId)) {
                    is FetchResult.Success -> RepoDetailsUiState.Content(result.data, headerSummary)
                    is FetchResult.Failure -> RepoDetailsUiState.Error(result.error, headerSummary)
                }
        }
    }
}

sealed interface RepoDetailsUiState {
    /** Cached repo name for the app bar, shown in every state while details load or fail. */
    val headerSummary: RepoSummary?

    data class Loading(override val headerSummary: RepoSummary? = null) : RepoDetailsUiState

    data class Content(
        val details: RepoDetails,
        override val headerSummary: RepoSummary? = null,
    ) : RepoDetailsUiState

    data class Error(
        val error: FetchError,
        override val headerSummary: RepoSummary? = null,
    ) : RepoDetailsUiState
}
