package dev.kevincampos.githubexplorer.core.ui.ext

import java.time.Duration
import java.time.Instant

/**
 * How long ago a timestamp was, bucketed to the largest whole unit. Pure and
 * framework-free so the bucketing can be unit-tested without Compose or Android;
 * the string mapping lives in the composable that renders it, one branch per case.
 */
internal sealed interface RelativeAge {
    data object JustNow : RelativeAge

    data class Minutes(val value: Long) : RelativeAge

    data class Hours(val value: Long) : RelativeAge

    data class Days(val value: Long) : RelativeAge

    data class Months(val value: Long) : RelativeAge

    data class Years(val value: Long) : RelativeAge
}

internal fun relativeAgeOf(
    updatedAtIso: String,
    now: Instant = Instant.now(),
): RelativeAge {
    val duration = Duration.between(Instant.parse(updatedAtIso), now).abs()
    val minutes = duration.toMinutes()
    val hours = duration.toHours()
    val days = duration.toDays()
    return when {
        minutes < 1 -> RelativeAge.JustNow
        minutes < 60 -> RelativeAge.Minutes(minutes)
        hours < 24 -> RelativeAge.Hours(hours)
        days < 30 -> RelativeAge.Days(days)
        days < 365 -> RelativeAge.Months(days / 30)
        else -> RelativeAge.Years(days / 365)
    }
}
