package dev.kevincampos.githubexplorer.repos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import dev.kevincampos.githubexplorer.domain.repository.RepoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest

class ReposViewModel(
    private val repository: RepoRepository,
) : ViewModel() {
    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState

    @OptIn(ExperimentalCoroutinesApi::class)
    val repos: Flow<PagingData<RepoSummary>> =
        filterState.flatMapLatest { filterState ->
            repository.repoSummariesPage(
                pageSize = REPO_PAGE_SIZE,
                sortOption = filterState.sortOption,
            )
        }.cachedIn(viewModelScope)

    fun setFilterState(filterState: FilterState) {
        _filterState.value = filterState
    }
}

data class FilterState(
    val sortOption: SortOption = SortOption.STARS,
)

const val REPO_PAGE_SIZE = 50
