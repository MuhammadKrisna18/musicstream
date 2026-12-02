package com.example.p5.ui.search

import com.example.p5.domain.model.Category
import com.example.p5.domain.model.HomeSection
import com.example.p5.domain.model.HomeSectionStyle
import com.example.p5.domain.model.Song

data class FavoriteArtistItem(
    val name: String,
    val imageUrl: String,
    val songs: List<Song>
)

object HomeFeedBuilder {

    fun combineHomeSections(
        artistSections: List<HomeSection>,
        rawSections: List<HomeSection>,
        selectedGenre: Category?,
        genreSections: List<HomeSection>
    ): List<HomeSection> {
        if (selectedGenre != null) {
            return genreSections
        }

        val validArtists = artistSections.filter { it.tracks.isNotEmpty() }
        val validRaw = rawSections.filter { it.tracks.isNotEmpty() }
        return (validRaw + validArtists).shuffled()
    }

    fun curateHeroSpotlightTracks(
        sections: List<HomeSection>,
        maxCount: Int = 5
    ): List<Song> {
        if (sections.isEmpty() || maxCount <= 0) return emptyList()

        val spotlight = mutableListOf<Song>()
        val seenIds = mutableSetOf<String>()
        val seenArtists = mutableSetOf<String>()

        val candidateSections = sections.filter {
            !it.id.startsWith("personalized_") && it.tracks.isNotEmpty()
        }.ifEmpty { sections.filter { it.tracks.isNotEmpty() } }

        for (section in candidateSections) {
            if (spotlight.size >= maxCount) break
            val topSong = section.tracks.firstOrNull { song ->
                seenIds.add(song.id) && seenArtists.add(song.artist.lowercase())
            } ?: section.tracks.firstOrNull { seenIds.add(it.id) }

            if (topSong != null) {
                spotlight.add(topSong)
            }
        }

        if (spotlight.size < maxCount) {
            for (section in candidateSections) {
                for (song in section.tracks) {
                    if (spotlight.size >= maxCount) break
                    if (seenIds.add(song.id)) {
                        spotlight.add(song)
                    }
                }
            }
        }

        return spotlight
    }

    fun buildArtistRecommendationSection(artist: String, songs: List<Song>): HomeSection? {
        if (songs.isEmpty()) return null
        return HomeSection(
            id = "recommended_${artist.hashCode()}",
            title = "Serupa dengan $artist",
            subtitle = "Berdasarkan lagu yang sering kamu dengarkan",
            query = "$artist hits",
            tracks = songs.take(12),
            style = HomeSectionStyle.STANDARD_CARDS
        )
    }

    fun buildQuickAccessSongs(
        topSongs: List<Song>,
        recentSongs: List<Song>,
        fallbackSections: List<HomeSection>,
        maxCount: Int = 8
    ): List<Song> {
        if (maxCount <= 0) return emptyList()
        val result = mutableListOf<Song>()
        val seenIds = mutableSetOf<String>()

        fun appendFrom(source: List<Song>) {
            for (song in source) {
                if (result.size >= maxCount) return
                if (seenIds.add(song.id)) {
                    result.add(song)
                }
            }
        }

        appendFrom(topSongs)
        appendFrom(recentSongs)
        for (section in fallbackSections) {
            if (result.size >= maxCount) break
            appendFrom(section.tracks)
        }
        return result
    }

    fun buildFavoriteArtists(
        artistSections: List<HomeSection>,
        recentSongs: List<Song>,
        fallbackSections: List<HomeSection>,
        maxCount: Int = 8
    ): List<FavoriteArtistItem> {
        if (maxCount <= 0) return emptyList()
        val allCandidateSongs = artistSections.flatMap { it.tracks } +
            recentSongs +
            fallbackSections.flatMap { it.tracks }

        val grouped = linkedMapOf<String, MutableList<Song>>()
        for (song in allCandidateSongs) {
            val artistName = song.artist.trim()
            if (artistName.isBlank() || artistName.equals("YouTube Music", ignoreCase = true)) {
                continue
            }
            val key = artistName.lowercase()
            grouped.getOrPut(key) { mutableListOf() }.add(song)
        }

        return grouped.values.take(maxCount).map { songs ->
            val primary = songs.first()
            FavoriteArtistItem(
                name = primary.artist.trim(),
                imageUrl = primary.thumbnailUrl,
                songs = songs.distinctBy { it.id }
            )
        }
    }

    fun buildTrendingFallbackSections(songs: List<Song>): List<HomeSection> {
        if (songs.isEmpty()) return emptyList()
        return listOf(
            HomeSection(
                id = "trending",
                title = "Trending Now",
                subtitle = "Lagu paling populer dan viral saat ini",
                query = "trending music hits 2026",
                tracks = songs,
                style = HomeSectionStyle.RANKED_CHARTS
            )
        )
    }
}
