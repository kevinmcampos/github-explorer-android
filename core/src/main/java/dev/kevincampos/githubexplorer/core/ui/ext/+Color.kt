package dev.kevincampos.githubexplorer.core.ui.ext

import androidx.compose.ui.graphics.Color

fun Color.shouldUseDarkText(): Boolean {
    val red = this.red * 255
    val green = this.green * 255
    val blue = this.blue * 255

    val brightness = (red * 0.299 + green * 0.587 + blue * 0.114)
    return brightness > 186
}
