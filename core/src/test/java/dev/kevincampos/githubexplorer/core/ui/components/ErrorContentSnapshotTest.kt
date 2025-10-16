package dev.kevincampos.githubexplorer.core.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

class ErrorContentSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun errorContentLight() {
        paparazzi.snapshot {
            MaterialTheme(colorScheme = lightColorScheme()) {
                Surface {
                    ErrorContent(onRetry = {})
                }
            }
        }
    }

    @Test
    fun errorContentDark() {
        paparazzi.snapshot {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface {
                    ErrorContent(onRetry = {})
                }
            }
        }
    }
}
