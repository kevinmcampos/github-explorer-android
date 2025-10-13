package dev.kevincampos.githubexplorer.core.ui.ext

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.res.stringResource
import dev.kevincampos.githubexplorer.core.R
import dev.kevincampos.githubexplorer.domain.model.Commit
import dev.kevincampos.githubexplorer.domain.model.RepoDetails
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import java.time.Clock

/**
 * Clock the relative-time composables read "now" from. Defaults to the system clock;
 * previews and snapshot tests provide a fixed clock for deterministic output.
 */
val LocalClock = staticCompositionLocalOf { Clock.systemUTC() }

@Composable
fun RepoSummary.timeElapsedSinceLastUpdateText(): String {
    return timeElapsedSinceText(this.updatedAtIso)
}

@Composable
fun RepoSummary.starsFormattedCount(): String {
    return formatCount(this.stars)
}

@Composable
fun RepoSummary.forksFormattedCount(): String {
    return formatCount(this.forks)
}

@Composable
fun RepoDetails.starsFormattedCount(): String {
    return formatCount(this.stars)
}

@Composable
fun RepoDetails.forksFormattedCount(): String {
    return formatCount(this.forks)
}

@Composable
fun RepoDetails.issuesFormattedCount(): String {
    return formatCount(this.issues)
}

@Composable
fun RepoDetails.timeElapsedSinceLastUpdateText(): String {
    return timeElapsedSinceText(this.updatedAtIso)
}

@Composable
private fun timeElapsedSinceText(updatedAtIso: String): String =
    when (val age = relativeAgeOf(updatedAtIso, LocalClock.current.instant())) {
        RelativeAge.JustNow -> stringResource(R.string.time_just_now)
        is RelativeAge.Minutes -> stringResource(R.string.time_minutes_ago, age.value)
        is RelativeAge.Hours -> stringResource(R.string.time_hours_ago, age.value)
        is RelativeAge.Days -> stringResource(R.string.time_days_ago, age.value)
        is RelativeAge.Months -> stringResource(R.string.time_months_ago, age.value)
        is RelativeAge.Years -> stringResource(R.string.time_years_ago, age.value)
    }

@Composable
fun Commit.timeElapsedSinceCommitText(): String {
    return timeElapsedSinceText(this.date)
}

@Composable
private fun formatCount(count: Long): String {
    return when {
        count >= 1_000_000 -> stringResource(R.string.count_millions, count / 1_000_000)
        count >= 1_000 -> stringResource(R.string.count_thousands, count / 1_000.0)
        else -> count.toString()
    }
}
