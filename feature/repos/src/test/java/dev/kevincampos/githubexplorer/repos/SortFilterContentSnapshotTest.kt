package dev.kevincampos.githubexplorer.repos

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import dev.kevincampos.githubexplorer.domain.model.SortOption
import org.junit.Rule
import org.junit.Test

class SortFilterContentSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun sortFilterContentLight() {
        paparazzi.snapshot {
            MaterialTheme(colorScheme = lightColorScheme()) {
                Surface {
                    SortFilterContent(
                        state = FilterState(SortOption.STARS),
                        onStateChange = {},
                        onDismiss = {},
                        onApply = {},
                    )
                }
            }
        }
    }

    @Test
    fun sortFilterContentDark() {
        paparazzi.snapshot {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface {
                    SortFilterContent(
                        state = FilterState(SortOption.UPDATED),
                        onStateChange = {},
                        onDismiss = {},
                        onApply = {},
                    )
                }
            }
        }
    }
}
