package com.example.p5.data.remote

import com.example.p5.data.config.MusicConfig
import com.example.p5.data.remote.innertube.InnerTubeParser
import com.example.p5.data.remote.innertube.InnerTubeSessionManager
import com.example.p5.data.remote.innertube.MusicFilterHelper
import com.example.p5.data.remote.innertube.SearchPayload
import com.example.p5.domain.model.ArtistProfile
import com.example.p5.domain.model.AudioStream
import com.example.p5.domain.model.Playlist
import com.example.p5.domain.model.Song
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

class YouTubeNativeDataSource(
    private val okHttpClient: OkHttpClient,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val sessionManager: InnerTubeSessionManager = InnerTubeSessionManager(okHttpClient),
    private val parser: InnerTubeParser = InnerTubeParser()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val audioStreamCache = ConcurrentHashMap<String, AudioStream>()

    suspend fun search(query: String, limit: Int = 20): List<Song> = withContext(ioDispatcher) {
        searchWithPlaylists(query, limit).first
    }

    suspend fun searchOfficialSongs(query: String, limit: Int = 20): List<Song> = withContext(ioDispatcher) {
        val payload = sessionManager.buildSearchPayload(query, MusicConfig.YOUTUBE_MUSIC_SONGS_PARAMS)
        val searchPayload = executeSearchRequest(MusicConfig.YOUTUBE_MUSIC_SEARCH_URL, payload, limit)
        searchPayload.songs.filter { MusicFilterHelper.isOfficialHomeTrack(it) }
    }

    suspend fun searchWithPlaylists(query: String, limit: Int = 20): Pair<List<Song>, List<Playlist>> = withContext(ioDispatcher) {
        val payload = sessionManager.buildSearchPayload(query)
        val searchPayload = executeSearchRequest(MusicConfig.YOUTUBE_SEARCH_URL, payload, limit)
        Pair(searchPayload.songs, searchPayload.playlists)
    }

    private fun executeSearchRequest(
        url: String,
        payload: org.json.JSONObject,
        limit: Int
    ): SearchPayload {
        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/127.0.0.0 Safari/537.36")
            .addHeader("Origin", MusicConfig.YOUTUBE_MUSIC_ORIGIN)
            .addHeader("Referer", MusicConfig.YOUTUBE_MUSIC_REFERER)
            .addHeader("X-YouTube-Client-Name", "67")
            .addHeader("X-YouTube-Client-Version", "1.20240801.01.00")
            .build()

        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            throw IOException("Search request failed: ${response.code}")
        }

        val jsonString = response.body?.string() ?: throw IOException("Empty search response")
        return parser.parseSearchPayload(jsonString, limit)
    }

    suspend fun searchPlaylists(query: String, limit: Int = 5): List<Playlist> {
        return searchWithPlaylists(query, limit).second
    }

    suspend fun getPlaylistTracks(playlistId: String): List<Song> = withContext(ioDispatcher) {
        val targetBrowseId = if (playlistId.startsWith("VL")) playlistId else "VL$playlistId"
        try {
            val jsonString = fetchBrowse(targetBrowseId)
            val songs = parser.parsePlaylistTracks(jsonString)
            if (songs.isNotEmpty()) return@withContext songs
        } catch (_: Exception) {
        }
        emptyList()
    }

    suspend fun getArtistProfile(channelId: String): ArtistProfile = withContext(ioDispatcher) {
        val jsonString = fetchBrowse(channelId)
        parser.parseArtistProfile(channelId, jsonString)
    }

    suspend fun getArtistAllSongs(playlistId: String): List<Song> = withContext(ioDispatcher) {
        getPlaylistTracks(playlistId)
    }

    suspend fun getAudioStream(videoId: String): AudioStream = withContext(ioDispatcher) {
        val payload = sessionManager.buildPlayerPayload(videoId)

        val request = Request.Builder()
            .url(MusicConfig.YOUTUBE_PLAYER_URL)
            .addHeader("Content-Type", "application/json")
            .addHeader("X-YouTube-Client-Name", "101")
            .addHeader("X-YouTube-Client-Version", "1.02")
            .addHeader("Origin", MusicConfig.YOUTUBE_BASE_ORIGIN)
            .addHeader("X-Goog-Visitor-Id", sessionManager.getVisitorData())
            .addHeader("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 15_7_3) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/26.0 Safari/605.1.15")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        try {
            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val jsonString = response.body?.string()
                if (!jsonString.isNullOrEmpty()) {
                    val stream = parser.parsePlayerResponse(videoId, jsonString)
                    audioStreamCache[videoId] = stream
                    return@withContext stream
                }
            }
        } catch (_: Exception) {
        }

        try {
            val secondaryPayload = sessionManager.buildSecondaryPlayerPayload(videoId)
            val secondaryRequest = Request.Builder()
                .url(MusicConfig.YOUTUBE_PLAYER_URL)
                .addHeader("Content-Type", "application/json")
                .addHeader("X-YouTube-Client-Name", "5")
                .addHeader("X-YouTube-Client-Version", "20.10.1")
                .addHeader("Origin", MusicConfig.YOUTUBE_BASE_ORIGIN)
                .addHeader("User-Agent", "com.google.ios.youtube/20.10.1 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)")
                .post(secondaryPayload.toString().toRequestBody(jsonMediaType))
                .build()

            val secondaryResponse = okHttpClient.newCall(secondaryRequest).execute()
            if (secondaryResponse.isSuccessful) {
                val jsonString = secondaryResponse.body?.string()
                if (!jsonString.isNullOrEmpty()) {
                    val stream = parser.parsePlayerResponse(videoId, jsonString)
                    audioStreamCache[videoId] = stream
                    return@withContext stream
                }
            }
        } catch (_: Exception) {
        }

        audioStreamCache[videoId]?.let {
            return@withContext it
        }

        throw IOException("Failed to load audio stream and no cached stream available")
    }

    private fun fetchBrowse(browseId: String, params: String? = null): String {
        val payload = sessionManager.buildBrowsePayload(browseId, params)

        val request = Request.Builder()
            .url(MusicConfig.YOUTUBE_BROWSE_URL)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/127.0.0.0 Safari/537.36")
            .addHeader("Origin", MusicConfig.YOUTUBE_MUSIC_ORIGIN)
            .addHeader("Referer", MusicConfig.YOUTUBE_MUSIC_REFERER)
            .addHeader("X-YouTube-Client-Name", "67")
            .addHeader("X-YouTube-Client-Version", "1.20240801.01.00")
            .build()

        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            throw IOException("Browse request failed: ${response.code}")
        }

        return response.body?.string() ?: throw IOException("Empty browse response")
    }
}
