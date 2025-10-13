package dev.kevincampos.githubexplorer.repos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import dev.kevincampos.githubexplorer.core.ui.components.ErrorContent
import dev.kevincampos.githubexplorer.core.ui.components.LoadingContent
import dev.kevincampos.githubexplorer.core.ui.ext.forksFormattedCount
import dev.kevincampos.githubexplorer.core.ui.ext.shouldUseDarkText
import dev.kevincampos.githubexplorer.core.ui.ext.starsFormattedCount
import dev.kevincampos.githubexplorer.core.ui.ext.timeElapsedSinceLastUpdateText
import dev.kevincampos.githubexplorer.domain.error.FetchError
import dev.kevincampos.githubexplorer.domain.error.toFetchError
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.domain.model.SortOption
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReposScreen(onRepoClick: (String) -> Unit) {
    val viewModel: ReposViewModel = koinViewModel()
    val pagingItems = viewModel.repos.collectAsLazyPagingItems()
    val filterState by viewModel.filterState.collectAsState()
    var showSortFilterDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.app_name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = { showSortFilterDialog = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.Sort,
                            contentDescription = stringResource(R.string.sort_and_filter_content_description),
                        )
                    }
                    if (showSortFilterDialog) {
                        SortFilterDialog(
                            initial = filterState,
                            onDismiss = { showSortFilterDialog = false },
                            onApply = {
                                viewModel.setFilterState(it)
                                showSortFilterDialog = false
                            },
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            RepoGrid(
                items = pagingItems,
                sortOption = filterState.sortOption,
                onRepoClick = onRepoClick,
            )
        }
    }
}

@Composable
private fun RepoGrid(
    items: LazyPagingItems<RepoSummary>,
    sortOption: SortOption,
    onRepoClick: (String) -> Unit,
) {
    when (val refreshState = items.loadState.refresh) {
        is LoadState.Loading -> LoadingContent()
        is LoadState.Error ->
            RefreshError(
                error = refreshState.error.toFetchError(),
                onRetry = { items.retry() },
            )

        else -> Spacer(Modifier.height(0.dp))
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            count = items.itemCount,
            key = items.itemKey { it.id + sortOption },
        ) { index ->
            items[index]?.let { repo ->
                RepoCard(repoSummary = repo, onClick = { onRepoClick(repo.id) })
            }
        }

        item(span = { GridItemSpan(2) }) {
            when (items.loadState.append) {
                is LoadState.Loading -> LoadingRow(onRetry = { items.retry() })
                is LoadState.Error -> ErrorRow(onRetry = { items.retry() })
                else -> Spacer(Modifier.height(0.dp))
            }
        }
    }
}

@Composable
private fun RefreshError(
    error: FetchError,
    onRetry: () -> Unit,
) {
    when (error) {
        FetchError.RateLimited ->
            ErrorContent(
                onRetry = onRetry,
                title = stringResource(R.string.rate_limited_title),
                message = stringResource(R.string.rate_limited_message),
            )

        FetchError.Network, FetchError.Unknown -> ErrorContent(onRetry = onRetry)
    }
}

@Composable
internal fun RepoCard(
    repoSummary: RepoSummary,
    onClick: () -> Unit,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth()) {
                AsyncImage(
                    model =
                        ImageRequest.Builder(LocalContext.current)
                            .data(repoSummary.ownerAvatar)
                            .crossfade(true)
                            .build(),
                    contentDescription =
                        stringResource(
                            R.string.repo_owner_avatar_content_description,
                            repoSummary.ownerName,
                        ),
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        repoSummary.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        repoSummary.ownerName,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                repoSummary.description.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            val containerColor =
                repoSummary.primaryLanguageColorHex?.let { Color(it.toColorInt()) }
                    ?: MaterialTheme.colorScheme.primaryContainer

            Box(
                modifier =
                    Modifier
                        .background(
                            color = containerColor,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = repoSummary.primaryLanguage ?: stringResource(R.string.repo_no_language),
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            color =
                                if (containerColor.shouldUseDarkText()) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                        ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatPill(
                    Icons.Outlined.Star,
                    repoSummary.starsFormattedCount(),
                )
                StatPill(
                    Icons.AutoMirrored.Outlined.CallSplit,
                    repoSummary.forksFormattedCount(),
                )
            }

            Text(
                repoSummary.timeElapsedSinceLastUpdateText(),
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            )
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Text(
            text,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Clip,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun LoadingRow(onRetry: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(R.string.loading_more), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onRetry) { Text(stringResource(R.string.loading_more_retry)) }
    }
}

@Composable
private fun ErrorRow(onRetry: (() -> Unit)?) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(R.string.loading_more_failed), color = MaterialTheme.colorScheme.error)
        if (onRetry != null) {
            TextButton(onClick = onRetry) { Text(stringResource(R.string.no_internet_connection_retry)) }
        }
    }
}
