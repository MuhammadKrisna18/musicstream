package com.example.p5.data.remote.feed

import com.example.p5.data.remote.YouTubeNativeDataSource
import com.example.p5.data.remote.innertube.MusicFilterHelper
import com.example.p5.domain.model.Category
import com.example.p5.domain.model.HomeCategories
import com.example.p5.domain.model.HomeFeed
import com.example.p5.domain.model.HomeGenre
import com.example.p5.domain.model.HomeGenreConfig
import com.example.p5.domain.model.HomeSection
import com.example.p5.domain.model.HomeSectionStyle
import com.example.p5.domain.model.Song
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap

class HomeFeedCurator(
    private val youTubeDataSource: YouTubeNativeDataSource
) {
    private var cachedHomeFeed: HomeFeed? = null
    private val genreFeedCache = ConcurrentHashMap<String, List<HomeSection>>()

    suspend fun getHomeFeed(refresh: Boolean = false): HomeFeed {
        if (!refresh) {
            cachedHomeFeed?.let { return it }
        }

        val (sections, playlists) = coroutineScope {
            val sectionDeferreds = HomeGenreConfig.ALL.map { genre ->
                async { fetchCuratedGenreSection(genre, randomize = refresh) }
            }
            val playlistDeferred = async {
                runCatching {
                    youTubeDataSource.searchPlaylists(HomeGenreConfig.POP.query, limit = 10)
                }.getOrNull().orEmpty()
            }
            Pair(sectionDeferreds.awaitAll().filterNotNull(), playlistDeferred.await())
        }

        val cleanPlaylists = playlists
            .filter { !MusicFilterHelper.isExcludedPlaylist(it.title) }
            .distinctBy { it.id }
            .take(10)

        val feed = HomeFeed(
            sections = sections,
            moodTags = emptyList(),
            categories = HomeGenreConfig.CATEGORIES,
            playlists = cleanPlaylists
        )

        if (sections.isNotEmpty()) {
            cachedHomeFeed = feed
        }
        return feed
    }

    suspend fun getGenreFeed(category: Category): List<HomeSection> {
        val cached = genreFeedCache[category.id]
        if (!cached.isNullOrEmpty()) {
            return cached
        }

        val homeGenre = HomeGenreConfig.findById(category.id) ?: HomeGenreConfig.findByTitle(category.title)
        val query = homeGenre?.query ?: category.query.ifBlank { "Lagu ${category.title}" }
        val songs = fetchOfficialWithFallback(query, limit = 20)
        val cleanSongs = MusicFilterHelper.deduplicateSongs(
            songs.filter { MusicFilterHelper.isOfficialHomeTrack(it) }
        )

        val sections = if (cleanSongs.isNotEmpty()) {
            val subtitle = homeGenre?.subtitle ?: "Pilihan lagu ${category.title}"
            listOf(
                HomeSection(
                    id = "genre_section_${category.id}",
                    title = category.title,
                    subtitle = subtitle,
                    query = query,
                    tracks = cleanSongs,
                    style = HomeSectionStyle.STANDARD_CARDS
                )
            )
        } else {
            emptyList()
        }

        if (sections.isNotEmpty()) {
            genreFeedCache[category.id] = sections
        }
        return sections
    }

    fun getCategories(): HomeCategories {
        return HomeCategories(
            moodTags = emptyList(),
            categories = HomeGenreConfig.CATEGORIES
        )
    }

    suspend fun getTrending(limit: Int = 15): List<Song> {
        val feed = cachedHomeFeed ?: runCatching { getHomeFeed(refresh = false) }.getOrNull()
        val firstSection = feed?.sections?.firstOrNull { it.tracks.isNotEmpty() }
        if (firstSection != null) {
            return firstSection.tracks.take(limit)
        }
        return youTubeDataSource.search(HomeGenreConfig.POP.query, limit)
    }

    private suspend fun fetchCuratedGenreSection(
        genre: HomeGenre,
        randomize: Boolean
    ): HomeSection? {
        val songs = fetchOfficialWithFallback(genre.query, limit = 12)
        val validTracks = MusicFilterHelper.deduplicateSongs(
            songs.filter { MusicFilterHelper.isOfficialHomeTrack(it) }
        )

        if (validTracks.isEmpty()) {
            return null
        }

        val finalTracks = if (randomize) validTracks.shuffled() else validTracks
        return HomeSection(
            id = "home_genre_${genre.id}",
            title = genre.title,
            subtitle = genre.subtitle,
            query = genre.query,
            tracks = finalTracks,
            style = resolveSectionStyle(genre)
        )
    }

    private suspend fun fetchOfficialWithFallback(query: String, limit: Int): List<Song> {
        val officialSongs = runCatching {
            youTubeDataSource.searchOfficialSongs(query, limit)
        }.getOrNull().orEmpty()

        if (officialSongs.isNotEmpty()) {
            return officialSongs
        }

        return runCatching {
            youTubeDataSource.search(query, limit)
        }.getOrNull().orEmpty()
    }

    private fun resolveSectionStyle(genre: HomeGenre): HomeSectionStyle {
        return when (genre.id) {
            HomeGenreConfig.POP.id -> HomeSectionStyle.RANKED_CHARTS
            HomeGenreConfig.INDIE_POP.id,
            HomeGenreConfig.JAZZ.id -> HomeSectionStyle.QUICK_PICKS_GRID
            else -> HomeSectionStyle.STANDARD_CARDS
        }
    }
}
