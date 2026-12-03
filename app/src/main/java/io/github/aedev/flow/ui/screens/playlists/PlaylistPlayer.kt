package io.github.aedev.flow.ui.screens.playlists

import io.github.aedev.flow.data.model.Video

/** Which player a playlist opens in. */
internal enum class PlaylistPlayer { MUSIC, VIDEO }

/**
 * A playlist of songs only, from YouTube Music, downloads or song files on the device, plays in the
 * music player. One that holds any video plays everything in the video player, in order, so a mixed
 * playlist is never cut down to one kind.
 */
internal fun playerForPlaylist(videos: List<Video>): PlaylistPlayer =
    if (videos.isNotEmpty() && videos.all(Video::isMusic)) PlaylistPlayer.MUSIC else PlaylistPlayer.VIDEO
