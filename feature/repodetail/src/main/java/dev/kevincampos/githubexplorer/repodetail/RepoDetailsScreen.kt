package dev.kevincampos.githubexplorer.repodetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import dev.kevincampos.githubexplorer.core.ui.components.ErrorContent
import dev.kevincampos.githubexplorer.core.ui.components.LoadingContent
import dev.kevincampos.githubexplorer.core.ui.ext.forksFormattedCount
import dev.kevincampos.githubexplorer.core.ui.ext.issuesFormattedCount
import dev.kevincampos.githubexplorer.core.ui.ext.starsFormattedCount
import dev.kevincampos.githubexplorer.core.ui.ext.timeElapsedSinceCommitText
import dev.kevincampos.githubexplorer.core.ui.ext.timeElapsedSinceLastUpdateText
import dev.kevincampos.githubexplorer.domain.error.FetchError
import dev.kevincampos.githubexplorer.domain.model.Commit
import dev.kevincampos.githubexplorer.domain.model.Contributor
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun RepoDetailsScreen(
    repoId: String,
    onBack: () -> Unit,
    onOpenGithub: (String) -> Unit,
) {
    val viewModel: RepoDetailsViewModel = koinViewModel(parameters = { parametersOf(repoId) })
    val state: RepoDetailsUiState by viewModel.state.collectAsState()

    RepoDetailScreen(
        state = state,
        onRetry = { viewModel.loadDetails() },
        onBack = onBack,
        onOpenGithub = onOpenGithub,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoDetailScreen(
    state: RepoDetailsUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpenGithub: (String) -> Unit,
) {
    val titleText =
        when (state) {
            is RepoDetailsUiState.Content -> state.details.name
            else -> state.headerSummary?.name.orEmpty()
        }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        titleText,
                        maxLines = 1,
                        style = MaterialTheme.typography.titleLarge,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_button_content_description),
                        )
                    }
                },
            )
        },
    ) { padding ->
        when (state) {
            is RepoDetailsUiState.Loading -> LoadingContent()
            is RepoDetailsUiState.Error -> DetailErrorContent(state.error, onRetry)
            is RepoDetailsUiState.Content ->
                RepoDetailContent(
                    repo = state.details,
                    contentPadding = padding,
                    onOpenGithub = onOpenGithub,
                )
        }
    }
}

@Composable
private fun DetailErrorContent(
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
private fun RepoDetailContent(
    repo: RepoDetails,
    contentPadding: PaddingValues,
    onOpenGithub: (String) -> Unit,
) {
    LazyColumn(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = repo.ownerAvatarUrl,
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp)),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "by ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "@${repo.ownerName}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        item {
            HorizontalDivider(
                Modifier.padding(bottom = 16.dp),
                DividerDefaults.Thickness,
                DividerDefaults.color,
            )
            SectionTitle(stringResource(R.string.repo_details_overview))
            repo.description?.let {
                if (it.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            StatsCard(repo)
        }

        item {
            SecondaryInfoRow(repo)
        }

        item {
            OutlinedButton(onClick = { onOpenGithub(repo.url) }) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.repo_details_open_on_github))
            }
            Spacer(Modifier.height(8.dp))
        }

        if (repo.contributors.isNotEmpty()) {
            item {
                SectionTitle(stringResource(R.string.repo_details_contributors))
            }
            item {
                ContributorsRow(
                    contributorsCount = repo.contributorsCount,
                    contributors = repo.contributors,
                )
                Spacer(Modifier.height(16.dp))
            }
        }

        if (repo.commits.isNotEmpty()) {
            item {
                SectionTitle(stringResource(R.string.repo_details_recent_commits))
            }
            items(repo.commits.take(5)) { commit ->
                CommitRow(commit)
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(
                    Modifier,
                    DividerDefaults.Thickness,
                    DividerDefaults.color,
                )
            }
        }
    }
}

@Composable
private fun StatsCard(repo: RepoDetails) {
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatCell(
                Modifier.weight(1f),
                icon = Icons.Outlined.Star,
                label = stringResource(R.string.repo_details_stars),
                value = repo.starsFormattedCount(),
            )
            VerticalDivider(
                modifier = Modifier.height(40.dp),
                thickness = DividerDefaults.Thickness,
                color = MaterialTheme.colorScheme.primary,
            )
            StatCell(
                Modifier.weight(1f),
                label = stringResource(R.string.repo_details_forks),
                value = repo.forksFormattedCount(),
            )
            VerticalDivider(
                modifier = Modifier.height(40.dp),
                thickness = DividerDefaults.Thickness,
                color = MaterialTheme.colorScheme.primary,
            )
            StatCell(
                Modifier.weight(1f),
                label = stringResource(R.string.repo_details_issues),
                value = repo.issuesFormattedCount(),
            )
        }
    }
}

@Composable
private fun StatCell(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    label: String,
    value: String,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = "", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun SecondaryInfoRow(repo: RepoDetails) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        val color =
            repo.primaryLanguageColorHex?.let { Color(it.toColorInt()) }
                ?: MaterialTheme.colorScheme.primaryContainer
        val primaryLanguage = repo.primaryLanguage ?: stringResource(R.string.repo_no_language)
        AssistChip(
            onClick = {},
            label = { Text(primaryLanguage) },
            leadingIcon = {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(color, CircleShape),
                )
            },
        )

        Text(repo.timeElapsedSinceLastUpdateText())
    }
}

@Composable
private fun ContributorsRow(
    contributorsCount: Long,
    contributors: List<Contributor>,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
        items(contributors) { c ->
            AsyncImage(
                model = c.avatarUrl,
                contentDescription = c.name,
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
            )
        }
        if (contributorsCount > 10) {
            item {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+${contributorsCount - 10}")
                }
            }
        }
    }
}

@Composable
private fun CommitRow(commit: Commit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Schedule, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = commit.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = commit.avatarUrl,
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${commit.author} • ${commit.timeElapsedSinceCommitText()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
}

@Preview(showBackground = true)
@Composable
private fun RepoDetailPreview() {
    val repo =
        RepoDetails(
            id = "1",
            name = "tech-interview-handbook",
            description = "Curated coding interview preparation materials for busy software engineers.",
            stars = 131_000,
            forks = 15_900,
            issues = 244,
            primaryLanguage = "TypeScript",
            primaryLanguageColorHex = "#3178C6",
            updatedAtIso = "Oct 10, 2025",
            ownerName = "yangshun",
            ownerAvatarUrl = "https://avatars.githubusercontent.com/u/1315101",
            contributorsCount = 0,
            contributors =
                listOf(
                    Contributor("yangshun", "https://.../1.png"),
                    Contributor("alice", "https://.../2.png"),
                    Contributor("bob", "https://.../3.png"),
                ),
            url = "https://github.com",
            commits =
                listOf(
                    Commit("Update README.md", "Sean McQuillan", "", "Mar 19", "https://github.com"),
                    Commit("Add TypeScript examples", "yangshun", "", "Mar 10", "https://github.com"),
                    Commit("Improve performance tips", "someone", "", "Feb 25", "https://github.com"),
                ),
        )
    MaterialTheme {
        RepoDetailScreen(
            state = RepoDetailsUiState.Content(repo),
            onRetry = {},
            onBack = {},
            onOpenGithub = {},
        )
    }
}
