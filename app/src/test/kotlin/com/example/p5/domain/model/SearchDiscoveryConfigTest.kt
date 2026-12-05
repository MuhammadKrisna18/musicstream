package com.example.p5.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchDiscoveryConfigTest {

    @Test
    fun allSearchCategories_containsHomeGenresPlusExtraGenres() {
        assertEquals(16, SearchDiscoveryConfig.ALL_SEARCH_CATEGORIES.size)
        assertTrue(SearchDiscoveryConfig.ALL_SEARCH_CATEGORIES.any { it.id == "pop" })
        assertTrue(SearchDiscoveryConfig.ALL_SEARCH_CATEGORIES.any { it.id == "rock" })
        assertTrue(SearchDiscoveryConfig.ALL_SEARCH_CATEGORIES.any { it.id == "anime_ost" })
    }

    @Test
    fun homeGenres_haveDistinctIconsAssigned() {
        val icons = HomeGenreConfig.ALL.map { it.icon }.distinct()
        assertEquals(8, icons.size)
    }
}
