package com.example.p5.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MusicDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "music_offline.db"
        const val DATABASE_VERSION = 6

        const val TABLE_NAME = "downloaded_songs"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_ARTIST = "artist"
        const val COLUMN_DURATION = "duration"
        const val COLUMN_DURATION_FORMATTED = "duration_formatted"
        const val COLUMN_THUMBNAIL_URL = "thumbnail_url"
        const val COLUMN_LOCAL_FILE_PATH = "local_file_path"
        const val COLUMN_FILE_SIZE_BYTES = "file_size_bytes"
        const val COLUMN_DOWNLOADED_AT = "downloaded_at"

        const val TABLE_FAVORITES = "favorite_songs"
        const val COLUMN_FAV_ID = "id"
        const val COLUMN_FAV_TITLE = "title"
        const val COLUMN_FAV_ARTIST = "artist"
        const val COLUMN_FAV_DURATION = "duration"
        const val COLUMN_FAV_DURATION_FORMATTED = "duration_formatted"
        const val COLUMN_FAV_THUMBNAIL_URL = "thumbnail_url"
        const val COLUMN_FAV_WEB_URL = "web_url"
        const val COLUMN_FAV_LIKED_AT = "liked_at"

        const val TABLE_SAVED = "saved_songs"
        const val COLUMN_SAVED_ID = "id"
        const val COLUMN_SAVED_TITLE = "title"
        const val COLUMN_SAVED_ARTIST = "artist"
        const val COLUMN_SAVED_DURATION = "duration"
        const val COLUMN_SAVED_DURATION_FORMATTED = "duration_formatted"
        const val COLUMN_SAVED_THUMBNAIL_URL = "thumbnail_url"
        const val COLUMN_SAVED_WEB_URL = "web_url"
        const val COLUMN_SAVED_AT = "saved_at"

        const val TABLE_HISTORY = "history_songs"
        const val COLUMN_HIST_ID = "id"
        const val COLUMN_HIST_TITLE = "title"
        const val COLUMN_HIST_ARTIST = "artist"
        const val COLUMN_HIST_DURATION = "duration"
        const val COLUMN_HIST_DURATION_FORMATTED = "duration_formatted"
        const val COLUMN_HIST_THUMBNAIL_URL = "thumbnail_url"
        const val COLUMN_HIST_PLAYED_AT = "played_at"
        const val COLUMN_HIST_PLAY_COUNT = "play_count"

        const val TABLE_SEARCH_HISTORY = "search_history"
        const val COLUMN_SH_QUERY = "query"
        const val COLUMN_SH_SEARCHED_AT = "searched_at"

        const val TABLE_USER_PLAYLISTS = "user_playlists"
        const val COLUMN_UPL_ID = "id"
        const val COLUMN_UPL_NAME = "name"
        const val COLUMN_UPL_CREATED_AT = "created_at"

        const val TABLE_USER_PLAYLIST_SONGS = "user_playlist_songs"
        const val COLUMN_UPLS_PLAYLIST_ID = "playlist_id"
        const val COLUMN_UPLS_SONG_ID = "song_id"
        const val COLUMN_UPLS_TITLE = "title"
        const val COLUMN_UPLS_ARTIST = "artist"
        const val COLUMN_UPLS_DURATION = "duration"
        const val COLUMN_UPLS_DURATION_FORMATTED = "duration_formatted"
        const val COLUMN_UPLS_THUMBNAIL_URL = "thumbnail_url"
        const val COLUMN_UPLS_WEB_URL = "web_url"
        const val COLUMN_UPLS_ADDED_AT = "added_at"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_NAME (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_ARTIST TEXT NOT NULL,
                $COLUMN_DURATION INTEGER NOT NULL,
                $COLUMN_DURATION_FORMATTED TEXT NOT NULL,
                $COLUMN_THUMBNAIL_URL TEXT NOT NULL,
                $COLUMN_LOCAL_FILE_PATH TEXT NOT NULL,
                $COLUMN_FILE_SIZE_BYTES INTEGER NOT NULL,
                $COLUMN_DOWNLOADED_AT INTEGER NOT NULL
            );
        """.trimIndent()
        db.execSQL(createTableQuery)

        val createFavoritesQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_FAVORITES (
                $COLUMN_FAV_ID TEXT PRIMARY KEY,
                $COLUMN_FAV_TITLE TEXT NOT NULL,
                $COLUMN_FAV_ARTIST TEXT NOT NULL,
                $COLUMN_FAV_DURATION INTEGER NOT NULL,
                $COLUMN_FAV_DURATION_FORMATTED TEXT NOT NULL,
                $COLUMN_FAV_THUMBNAIL_URL TEXT NOT NULL,
                $COLUMN_FAV_WEB_URL TEXT NOT NULL,
                $COLUMN_FAV_LIKED_AT INTEGER NOT NULL
            );
        """.trimIndent()
        db.execSQL(createFavoritesQuery)

        val createSavedQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_SAVED (
                $COLUMN_SAVED_ID TEXT PRIMARY KEY,
                $COLUMN_SAVED_TITLE TEXT NOT NULL,
                $COLUMN_SAVED_ARTIST TEXT NOT NULL,
                $COLUMN_SAVED_DURATION INTEGER NOT NULL,
                $COLUMN_SAVED_DURATION_FORMATTED TEXT NOT NULL,
                $COLUMN_SAVED_THUMBNAIL_URL TEXT NOT NULL,
                $COLUMN_SAVED_WEB_URL TEXT NOT NULL,
                $COLUMN_SAVED_AT INTEGER NOT NULL
            );
        """.trimIndent()
        db.execSQL(createSavedQuery)

        val createHistoryQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_HISTORY (
                $COLUMN_HIST_ID TEXT PRIMARY KEY,
                $COLUMN_HIST_TITLE TEXT NOT NULL,
                $COLUMN_HIST_ARTIST TEXT NOT NULL,
                $COLUMN_HIST_DURATION INTEGER NOT NULL,
                $COLUMN_HIST_DURATION_FORMATTED TEXT NOT NULL,
                $COLUMN_HIST_THUMBNAIL_URL TEXT NOT NULL,
                $COLUMN_HIST_PLAYED_AT INTEGER NOT NULL,
                $COLUMN_HIST_PLAY_COUNT INTEGER NOT NULL DEFAULT 1
            );
        """.trimIndent()
        db.execSQL(createHistoryQuery)

        val createSearchHistoryQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_SEARCH_HISTORY (
                $COLUMN_SH_QUERY TEXT PRIMARY KEY,
                $COLUMN_SH_SEARCHED_AT INTEGER NOT NULL
            );
        """.trimIndent()
        db.execSQL(createSearchHistoryQuery)
        createUserPlaylistTables(db)
    }

    private fun createUserPlaylistTables(db: SQLiteDatabase) {
        val createUserPlaylistsQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_USER_PLAYLISTS (
                $COLUMN_UPL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_UPL_NAME TEXT NOT NULL,
                $COLUMN_UPL_CREATED_AT INTEGER NOT NULL
            );
        """.trimIndent()
        db.execSQL(createUserPlaylistsQuery)

        val createUserPlaylistSongsQuery = """
            CREATE TABLE IF NOT EXISTS $TABLE_USER_PLAYLIST_SONGS (
                $COLUMN_UPLS_PLAYLIST_ID INTEGER NOT NULL,
                $COLUMN_UPLS_SONG_ID TEXT NOT NULL,
                $COLUMN_UPLS_TITLE TEXT NOT NULL,
                $COLUMN_UPLS_ARTIST TEXT NOT NULL,
                $COLUMN_UPLS_DURATION INTEGER NOT NULL,
                $COLUMN_UPLS_DURATION_FORMATTED TEXT NOT NULL,
                $COLUMN_UPLS_THUMBNAIL_URL TEXT NOT NULL,
                $COLUMN_UPLS_WEB_URL TEXT NOT NULL,
                $COLUMN_UPLS_ADDED_AT INTEGER NOT NULL,
                PRIMARY KEY ($COLUMN_UPLS_PLAYLIST_ID, $COLUMN_UPLS_SONG_ID),
                FOREIGN KEY ($COLUMN_UPLS_PLAYLIST_ID) REFERENCES $TABLE_USER_PLAYLISTS($COLUMN_UPL_ID) ON DELETE CASCADE
            );
        """.trimIndent()
        db.execSQL(createUserPlaylistSongsQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            val createFavoritesQuery = """
                CREATE TABLE IF NOT EXISTS $TABLE_FAVORITES (
                    $COLUMN_FAV_ID TEXT PRIMARY KEY,
                    $COLUMN_FAV_TITLE TEXT NOT NULL,
                    $COLUMN_FAV_ARTIST TEXT NOT NULL,
                    $COLUMN_FAV_DURATION INTEGER NOT NULL,
                    $COLUMN_FAV_DURATION_FORMATTED TEXT NOT NULL,
                    $COLUMN_FAV_THUMBNAIL_URL TEXT NOT NULL,
                    $COLUMN_FAV_WEB_URL TEXT NOT NULL,
                    $COLUMN_FAV_LIKED_AT INTEGER NOT NULL
                );
            """.trimIndent()
            db.execSQL(createFavoritesQuery)
        }
        if (oldVersion < 3) {
            val createHistoryQuery = """
                CREATE TABLE IF NOT EXISTS $TABLE_HISTORY (
                    $COLUMN_HIST_ID TEXT PRIMARY KEY,
                    $COLUMN_HIST_TITLE TEXT NOT NULL,
                    $COLUMN_HIST_ARTIST TEXT NOT NULL,
                    $COLUMN_HIST_DURATION INTEGER NOT NULL,
                    $COLUMN_HIST_DURATION_FORMATTED TEXT NOT NULL,
                    $COLUMN_HIST_THUMBNAIL_URL TEXT NOT NULL,
                    $COLUMN_HIST_PLAYED_AT INTEGER NOT NULL,
                    $COLUMN_HIST_PLAY_COUNT INTEGER NOT NULL DEFAULT 1
                );
            """.trimIndent()
            db.execSQL(createHistoryQuery)
        }
        if (oldVersion < 4) {
            val createSearchHistoryQuery = """
                CREATE TABLE IF NOT EXISTS $TABLE_SEARCH_HISTORY (
                    $COLUMN_SH_QUERY TEXT PRIMARY KEY,
                    $COLUMN_SH_SEARCHED_AT INTEGER NOT NULL
                );
            """.trimIndent()
            db.execSQL(createSearchHistoryQuery)
        }
        if (oldVersion < 5) {
            val createSavedQuery = """
                CREATE TABLE IF NOT EXISTS $TABLE_SAVED (
                    $COLUMN_SAVED_ID TEXT PRIMARY KEY,
                    $COLUMN_SAVED_TITLE TEXT NOT NULL,
                    $COLUMN_SAVED_ARTIST TEXT NOT NULL,
                    $COLUMN_SAVED_DURATION INTEGER NOT NULL,
                    $COLUMN_SAVED_DURATION_FORMATTED TEXT NOT NULL,
                    $COLUMN_SAVED_THUMBNAIL_URL TEXT NOT NULL,
                    $COLUMN_SAVED_WEB_URL TEXT NOT NULL,
                    $COLUMN_SAVED_AT INTEGER NOT NULL
                );
            """.trimIndent()
            db.execSQL(createSavedQuery)
        }
        if (oldVersion < 6) {
            createUserPlaylistTables(db)
        }
    }
}
