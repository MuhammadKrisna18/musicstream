package com.example.p5.data.repository

import android.content.ContentValues
import com.example.p5.data.local.MusicDatabaseHelper
import com.example.p5.domain.model.Song
import com.example.p5.domain.model.UserPlaylist
import com.example.p5.domain.repository.UserPlaylistRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

class UserPlaylistRepositoryImpl(
    private val dbHelper: MusicDatabaseHelper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserPlaylistRepository {

    private val updatesTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    override fun getAllPlaylists(): Flow<List<UserPlaylist>> {
        return updatesTrigger
            .onStart { emit(Unit) }
            .map { fetchAllPlaylistsInternal() }
            .distinctUntilChanged()
    }

    private fun fetchAllPlaylistsInternal(): List<UserPlaylist> {
        val db = dbHelper.readableDatabase
        val songsByPlaylist = mutableMapOf<Long, MutableList<Song>>()

        val songsCursor = db.query(
            MusicDatabaseHelper.TABLE_USER_PLAYLIST_SONGS,
            null,
            null,
            null,
            null,
            null,
            "${MusicDatabaseHelper.COLUMN_UPLS_ADDED_AT} DESC"
        )
        songsCursor.use { c ->
            val playlistIdIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_PLAYLIST_ID)
            val songIdIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_SONG_ID)
            val titleIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_TITLE)
            val artistIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_ARTIST)
            val durationIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_DURATION)
            val durationFmtIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_DURATION_FORMATTED)
            val thumbIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_THUMBNAIL_URL)
            val webUrlIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPLS_WEB_URL)

            while (c.moveToNext()) {
                val playlistId = c.getLong(playlistIdIdx)
                val song = Song(
                    id = c.getString(songIdIdx),
                    title = c.getString(titleIdx),
                    artist = c.getString(artistIdx),
                    durationSeconds = c.getInt(durationIdx),
                    durationFormatted = c.getString(durationFmtIdx),
                    thumbnailUrl = c.getString(thumbIdx),
                    webUrl = c.getString(webUrlIdx)
                )
                songsByPlaylist.getOrPut(playlistId) { mutableListOf() }.add(song)
            }
        }

        val playlists = mutableListOf<UserPlaylist>()
        val playlistCursor = db.query(
            MusicDatabaseHelper.TABLE_USER_PLAYLISTS,
            null,
            null,
            null,
            null,
            null,
            "${MusicDatabaseHelper.COLUMN_UPL_CREATED_AT} DESC"
        )
        playlistCursor.use { c ->
            val idIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPL_ID)
            val nameIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPL_NAME)
            val createdAtIdx = c.getColumnIndexOrThrow(MusicDatabaseHelper.COLUMN_UPL_CREATED_AT)

            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                playlists.add(
                    UserPlaylist(
                        id = id,
                        name = c.getString(nameIdx),
                        createdAt = c.getLong(createdAtIdx),
                        songs = songsByPlaylist[id].orEmpty()
                    )
                )
            }
        }

        return playlists
    }

    override suspend fun createPlaylist(name: String): Result<Long> = withContext(ioDispatcher) {
        runCatching {
            val cleanName = name.trim()
            require(cleanName.isNotEmpty()) { "Playlist name cannot be empty" }
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(MusicDatabaseHelper.COLUMN_UPL_NAME, cleanName)
                put(MusicDatabaseHelper.COLUMN_UPL_CREATED_AT, System.currentTimeMillis())
            }
            val rowId = db.insertOrThrow(MusicDatabaseHelper.TABLE_USER_PLAYLISTS, null, values)
            updatesTrigger.tryEmit(Unit)
            rowId
        }
    }

    override suspend fun renamePlaylist(playlistId: Long, newName: String): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val cleanName = newName.trim()
            require(cleanName.isNotEmpty()) { "Playlist name cannot be empty" }
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(MusicDatabaseHelper.COLUMN_UPL_NAME, cleanName)
            }
            db.update(
                MusicDatabaseHelper.TABLE_USER_PLAYLISTS,
                values,
                "${MusicDatabaseHelper.COLUMN_UPL_ID} = ?",
                arrayOf(playlistId.toString())
            )
            updatesTrigger.tryEmit(Unit)
            Unit
        }
    }

    override suspend fun deletePlaylist(playlistId: Long): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val db = dbHelper.writableDatabase
            db.delete(
                MusicDatabaseHelper.TABLE_USER_PLAYLIST_SONGS,
                "${MusicDatabaseHelper.COLUMN_UPLS_PLAYLIST_ID} = ?",
                arrayOf(playlistId.toString())
            )
            db.delete(
                MusicDatabaseHelper.TABLE_USER_PLAYLISTS,
                "${MusicDatabaseHelper.COLUMN_UPL_ID} = ?",
                arrayOf(playlistId.toString())
            )
            updatesTrigger.tryEmit(Unit)
            Unit
        }
    }

    override suspend fun addSongToPlaylist(playlistId: Long, song: Song): Result<Boolean> = withContext(ioDispatcher) {
        runCatching {
            val db = dbHelper.writableDatabase
            val existsCursor = db.query(
                MusicDatabaseHelper.TABLE_USER_PLAYLIST_SONGS,
                arrayOf(MusicDatabaseHelper.COLUMN_UPLS_SONG_ID),
                "${MusicDatabaseHelper.COLUMN_UPLS_PLAYLIST_ID} = ? AND ${MusicDatabaseHelper.COLUMN_UPLS_SONG_ID} = ?",
                arrayOf(playlistId.toString(), song.id),
                null,
                null,
                null
            )
            val exists = existsCursor.use { it.count > 0 }
            if (exists) {
                return@runCatching false
            }

            val values = ContentValues().apply {
                put(MusicDatabaseHelper.COLUMN_UPLS_PLAYLIST_ID, playlistId)
                put(MusicDatabaseHelper.COLUMN_UPLS_SONG_ID, song.id)
                put(MusicDatabaseHelper.COLUMN_UPLS_TITLE, song.title)
                put(MusicDatabaseHelper.COLUMN_UPLS_ARTIST, song.artist)
                put(MusicDatabaseHelper.COLUMN_UPLS_DURATION, song.durationSeconds)
                put(MusicDatabaseHelper.COLUMN_UPLS_DURATION_FORMATTED, song.durationFormatted)
                put(MusicDatabaseHelper.COLUMN_UPLS_THUMBNAIL_URL, song.thumbnailUrl)
                put(MusicDatabaseHelper.COLUMN_UPLS_WEB_URL, song.webUrl)
                put(MusicDatabaseHelper.COLUMN_UPLS_ADDED_AT, System.currentTimeMillis())
            }
            db.insertOrThrow(MusicDatabaseHelper.TABLE_USER_PLAYLIST_SONGS, null, values)
            updatesTrigger.tryEmit(Unit)
            true
        }
    }

    override suspend fun removeSongFromPlaylist(playlistId: Long, songId: String): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val db = dbHelper.writableDatabase
            db.delete(
                MusicDatabaseHelper.TABLE_USER_PLAYLIST_SONGS,
                "${MusicDatabaseHelper.COLUMN_UPLS_PLAYLIST_ID} = ? AND ${MusicDatabaseHelper.COLUMN_UPLS_SONG_ID} = ?",
                arrayOf(playlistId.toString(), songId)
            )
            updatesTrigger.tryEmit(Unit)
            Unit
        }
    }
}
