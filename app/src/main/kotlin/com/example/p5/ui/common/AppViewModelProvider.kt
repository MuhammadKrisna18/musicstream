package com.example.p5.ui.common

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.p5.MusicApplication
import com.example.p5.ui.artist.ArtistProfileViewModel
import com.example.p5.ui.library.LibraryViewModel
import com.example.p5.ui.player.PlayerViewModel
import com.example.p5.ui.search.SearchViewModel
import com.example.p5.ui.settings.SettingsViewModel
import com.example.p5.ui.update.UpdateViewModel

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            SearchViewModel(
                musicApplication().container.searchMusicUseCase,
                musicApplication().container.getTrendingMusicUseCase,
                musicApplication().container.getHomeCategoriesUseCase,
                musicApplication().container.getHomeFeedUseCase,
                musicApplication().container.getGenreFeedUseCase,
                musicApplication().container.searchHistoryRepository,
                musicApplication().container.historyRepository,
                musicApplication().container.getCuratedPlaylistsUseCase,
                musicApplication().container.getPlaylistTracksUseCase,
                musicApplication().container.searchPlaylistsUseCase,
                musicApplication().container.searchSongsAndPlaylistsUseCase
            )
        }
        initializer {
            PlayerViewModel(
                musicApplication().container.musicPlayerManager
            )
        }
        initializer {
            LibraryViewModel(
                musicApplication().container.favoriteRepository,
                musicApplication().container.historyRepository,
                musicApplication().container.savedSongRepository,
                musicApplication().container.downloadRepository,
                musicApplication().container.userPlaylistRepository
            )
        }
        initializer {
            UpdateViewModel(
                musicApplication().container.updateRepository
            )
        }
        initializer {
            SettingsViewModel(
                musicApplication().container.updateRepository,
                musicApplication().container.themeRepository
            )
        }
        initializer {
            ArtistProfileViewModel(
                musicApplication().container.getArtistProfileUseCase,
                musicApplication().container.getArtistAllSongsUseCase,
                musicApplication().container.musicPlayerManager
            )
        }
    }
}

fun CreationExtras.musicApplication(): MusicApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MusicApplication)
