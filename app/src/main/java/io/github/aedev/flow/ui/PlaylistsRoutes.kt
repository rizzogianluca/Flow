package io.github.aedev.flow.ui

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import io.github.aedev.flow.ui.components.layout.navigation.MediaNavigator
import io.github.aedev.flow.ui.components.layout.navigation.PLAYLISTS_TAB_ROUTE
import io.github.aedev.flow.ui.components.shared.MediaKind
import io.github.aedev.flow.ui.screens.playlists.PlaylistsScreen

/** The playlists page, opened from Library with a back arrow, and as the Playlists tab without one. */
internal fun NavGraphBuilder.playlistsRoutes(
    navController: NavHostController,
    mediaNavigator: MediaNavigator,
) {
    page(
        route = "playlists?kind={kind}",
        arguments =
            listOf(
                navArgument("kind") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        val fixedKind = backStackEntry.arguments?.getString("kind")?.let { name -> MediaKind.entries.firstOrNull { it.name == name } }
        PlaylistsScreen(
            fixedKind = fixedKind,
            onBackClick = { navController.popBackStack() },
            onVideoPlaylistClick = { playlist -> navController.navigate("playlist/${playlist.id}") },
            onMusicPlaylistClick = { playlist -> mediaNavigator.openMusicPlaylist(playlist.id) },
        )
    }

    page(PLAYLISTS_TAB_ROUTE) {
        PlaylistsScreen(
            onBackClick = null,
            onVideoPlaylistClick = { playlist -> navController.navigate("playlist/${playlist.id}") },
            onMusicPlaylistClick = { playlist -> mediaNavigator.openMusicPlaylist(playlist.id) },
        )
    }
}
