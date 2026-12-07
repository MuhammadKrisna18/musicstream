package com.example.p5.domain.repository

import com.example.p5.domain.model.Song
import com.example.p5.domain.model.UserPlaylist
import kotlinx.coroutines.flow.Flow

interface UserPlaylistRepository {
    fun getAllPlaylists(): Flow<List<UserPlaylist>>
    suspend fun createPlaylist(name: String): Result<Long>
    suspend fun renamePlaylist(playlistId: Long, newName: String): Result<Unit>
    suspend fun deletePlaylist(playlistId: Long): Result<Unit>
    suspend fun addSongToPlaylist(playlistId: Long, song: Song): Result<Boolean>
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String): Result<Unit>
}
