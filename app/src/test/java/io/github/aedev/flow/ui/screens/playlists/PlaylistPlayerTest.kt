package io.github.aedev.flow.ui.screens.playlists

import com.google.common.truth.Truth.assertThat
import io.github.aedev.flow.data.model.Video
import org.junit.Test

class PlaylistPlayerTest {
    private fun video(
        id: String,
        isMusic: Boolean = false,
    ) = Video(id, id, "", "", "", 0, 0L, uploadDate = "", isMusic = isMusic)

    @Test
    fun `songs only, from YouTube Music and the device, play in the music player`() {
        val playlist = listOf(video("dQw4w9WgXcQ", isMusic = true), video("local_42", isMusic = true))

        assertThat(playerForPlaylist(playlist)).isEqualTo(PlaylistPlayer.MUSIC)
    }

    @Test
    fun `a playlist mixing songs, YouTube videos and device files plays whole in the video player`() {
        val playlist =
            listOf(
                video("local_7", isMusic = true),
                video("dQw4w9WgXcQ"),
                video("local_8"),
                video("9bZkp7q19f0", isMusic = true),
            )

        assertThat(playerForPlaylist(playlist)).isEqualTo(PlaylistPlayer.VIDEO)
    }

    @Test
    fun `videos only play in the video player`() {
        assertThat(playerForPlaylist(listOf(video("dQw4w9WgXcQ"), video("local_3")))).isEqualTo(PlaylistPlayer.VIDEO)
    }

    @Test
    fun `an empty playlist falls back to the video player`() {
        assertThat(playerForPlaylist(emptyList())).isEqualTo(PlaylistPlayer.VIDEO)
    }
}
