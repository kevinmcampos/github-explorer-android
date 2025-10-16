package dev.kevincampos.githubexplorer.repos

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import dev.kevincampos.githubexplorer.core.ui.ext.LocalClock
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class RepoCardSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    // Fixed 5 days after updatedAt for a stable "5d ago".
    private val fixedClock = Clock.fixed(Instant.parse("2024-01-06T00:00:00Z"), ZoneOffset.UTC)

    private val sample =
        RepoSummary(
            id = "1",
            name = "compose-samples",
            description = "A collection of sample apps built with Jetpack Compose, following current best practices.",
            stars = 20_400,
            forks = 5_100,
            primaryLanguage = "Kotlin",
            primaryLanguageColorHex = "#A97BFF",
            updatedAtIso = "2024-01-01T00:00:00Z",
            ownerName = "android",
            ownerAvatar = "",
        )

    @Test
    fun repoCardLight() = snapshot(lightColorScheme())

    @Test
    fun repoCardDark() = snapshot(darkColorScheme())

    private fun snapshot(colorScheme: androidx.compose.material3.ColorScheme) {
        paparazzi.snapshot {
            CompositionLocalProvider(LocalClock provides fixedClock) {
                MaterialTheme(colorScheme = colorScheme) {
                    Surface {
                        Box(Modifier.padding(12.dp)) {
                            RepoCard(repoSummary = sample, onClick = {})
                        }
                    }
                }
            }
        }
    }
}
