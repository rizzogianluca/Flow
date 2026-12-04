package io.github.aedev.flow.ui.components.shared

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.PlaylistPlay
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.PlaylistRepository
import io.github.aedev.flow.data.localmedia.LocalMediaIds
import io.github.aedev.flow.data.model.PlaylistInfo
import io.github.aedev.flow.data.model.Video

/**
 * Saves [video] to Watch later or your playlists. A file on the device, video or song, can go in any
 * playlist next to YouTube videos, but not in Watch later, which syncs and holds YouTube videos only.
 */
@Composable
fun SaveVideoSheet(
    video: Video,
    onDismiss: () -> Unit,
    viewModel: SaveVideoViewModel = hiltViewModel(),
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val watchLaterVideos by viewModel.watchLaterVideos.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(video.id) { viewModel.loadMembership(video.id) }

    val watchLaterEntry =
        CollectionSheetEntry(
            id = PlaylistRepository.WATCH_LATER_ID,
            name = stringResource(R.string.watch_later),
            supporting =
                pluralStringResource(
                    R.plurals.videos_count_template,
                    watchLaterVideos.size,
                    watchLaterVideos.size,
                ),
            thumbnailUrl = watchLaterVideos.firstOrNull()?.thumbnailUrl.orEmpty(),
            isSaved = PlaylistRepository.WATCH_LATER_ID in savedIds,
        )
    val entries =
        listOfNotNull(watchLaterEntry.takeUnless { LocalMediaIds.isLocal(video.id) }) + playlistEntries(playlists, savedIds)

    SaveToCollectionSheet(
        title = stringResource(R.string.save_to),
        entries = entries,
        placeholderIcon = Icons.AutoMirrored.Outlined.PlaylistPlay,
        createLabel = stringResource(R.string.create_new_playlist),
        emptyLabel = stringResource(R.string.no_playlists_found),
        onToggle = { entry -> viewModel.toggle(video, entry.id) },
        onCreateNew = { showCreateDialog = true },
        onDismiss = onDismiss,
    )

    if (showCreateDialog) {
        CollectionEditDialog(
            title = stringResource(R.string.create_new_playlist),
            confirmLabel = stringResource(R.string.create),
            icon = Icons.Default.PlaylistAdd,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, description ->
                viewModel.createAndAdd(video, name, description)
                showCreateDialog = false
            },
        )
    }
}

/**
 * Adds several videos or files to a playlist at once. Each playlist picked gets them all, once; one
 * that already had some keeps those where they were.
 */
@Composable
fun SaveVideosSheet(
    videos: List<Video>,
    onDismiss: () -> Unit,
    viewModel: SaveVideoViewModel = hiltViewModel(),
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var addedTo by remember { mutableStateOf(emptySet<String>()) }
    var showCreateDialog by remember { mutableStateOf(false) }

    SaveToCollectionSheet(
        title = pluralStringResource(R.plurals.add_items_to_playlist_title, videos.size, videos.size),
        entries = playlistEntries(playlists, addedTo),
        placeholderIcon = Icons.AutoMirrored.Outlined.PlaylistPlay,
        createLabel = stringResource(R.string.create_new_playlist),
        emptyLabel = stringResource(R.string.no_playlists_found),
        onToggle = { entry ->
            if (!entry.isSaved) {
                viewModel.addAll(videos, entry.id)
                addedTo = addedTo + entry.id
            }
        },
        onCreateNew = { showCreateDialog = true },
        onDismiss = onDismiss,
    )

    if (showCreateDialog) {
        CollectionEditDialog(
            title = stringResource(R.string.create_new_playlist),
            confirmLabel = stringResource(R.string.create),
            icon = Icons.Default.PlaylistAdd,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, description ->
                viewModel.createAndAddAll(videos, name, description)
                showCreateDialog = false
                onDismiss()
            },
        )
    }
}

@Composable
private fun playlistEntries(
    playlists: List<PlaylistInfo>,
    savedIds: Set<String>,
): List<CollectionSheetEntry> =
    playlists.map { playlist ->
        CollectionSheetEntry(
            id = playlist.id,
            name = playlist.name,
            supporting = pluralStringResource(R.plurals.videos_count_template, playlist.videoCount, playlist.videoCount),
            thumbnailUrl = playlist.thumbnailUrl,
            isSaved = playlist.id in savedIds,
        )
    }
