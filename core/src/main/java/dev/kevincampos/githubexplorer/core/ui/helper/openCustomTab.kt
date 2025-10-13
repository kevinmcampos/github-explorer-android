package dev.kevincampos.githubexplorer.core.ui.helper

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri

fun openCustomTab(
    context: Context,
    url: String,
) {
    val uri: Uri = url.toUri()
    val customTabs =
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_ON)
            .build()

    try {
        customTabs.launchUrl(context, uri)
    } catch (_: ActivityNotFoundException) {
        // fallback to browser if no Custom Tabs provider is available
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
    }
}
