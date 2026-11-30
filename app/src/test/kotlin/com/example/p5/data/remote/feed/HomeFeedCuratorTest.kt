package com.example.p5.data.remote.feed

import com.example.p5.data.remote.YouTubeNativeDataSource
import com.example.p5.domain.model.HomeGenreConfig
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class HomeFeedCuratorTest {

    private lateinit var curator: HomeFeedCurator

    @Before
    fun setUp() {
        val client = OkHttpClient()
        val dataSource = YouTubeNativeDataSource(okHttpClient = client)
        curator = HomeFeedCurator(dataSource)
    }

    @Test
    fun getCategories_returnsConfiguredEightGenres() {
        val categories = curator.getCategories().categories
        assertEquals(8, categories.size)
        assertEquals(HomeGenreConfig.CATEGORIES.map { it.id }, categories.map { it.id })
        assertEquals(HomeGenreConfig.CATEGORIES.map { it.title }, categories.map { it.title })
    }

    @Test
    fun getCategories_containsAllExpectedGenreTitles() {
        val titles = curator.getCategories().categories.map { it.title }
        val expected = listOf(
            "Pop",
            "Indie Pop",
            "Koplo",
            "Dangdut",
            "R&B",
            "Jazz",
            "Acoustic",
            "Keroncong"
        )
        assertEquals(expected, titles)
    }

    @Test
    fun genreCategories_canBeResolvedByHomeGenreConfig() {
        val categories = curator.getCategories().categories
        for (category in categories) {
            val genre = HomeGenreConfig.findById(category.id)
            assertNotNull(genre)
            assertEquals(category.title, genre?.title)
        }
    }
}
