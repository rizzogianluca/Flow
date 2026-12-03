package io.github.aedev.flow.ui.screens.library

import android.content.Context
import android.net.Uri
import io.github.aedev.flow.data.localmedia.LocalMediaItem
import io.github.aedev.flow.ui.components.shared.shareMediaFiles

/** Shares [items] as files, typed as videos, songs or both, so the share sheet offers apps that take them. */
internal fun Context.shareLocalFiles(items: List<LocalMediaItem>) {
    val mime =
        when {
            items.all { it.isVideo } -> "video/*"
            items.none { it.isVideo } -> "audio/*"
            else -> "*/*"
        }
    shareMediaFiles(items.map { Uri.parse(it.contentUri) }, mime)
}
