package com.example.p5.domain.model

object SearchDiscoveryConfig {

    val EXTRA_SEARCH_CATEGORIES: List<Category> = listOf(
        Category(
            id = "rock",
            title = "Rock",
            query = "rock indonesia hits",
            icon = "electric_bolt",
            startColor = "#EF4444",
            endColor = "#991B1B"
        ),
        Category(
            id = "hiphop",
            title = "Hip-Hop",
            query = "hip hop rap hits",
            icon = "graphic_eq",
            startColor = "#6366F1",
            endColor = "#3730A3"
        ),
        Category(
            id = "kpop",
            title = "K-Pop",
            query = "kpop hits songs",
            icon = "fire",
            startColor = "#EC4899",
            endColor = "#9D174D"
        ),
        Category(
            id = "edm",
            title = "EDM",
            query = "electronic dance music hits",
            icon = "bolt",
            startColor = "#06B6D4",
            endColor = "#155E75"
        ),
        Category(
            id = "anime_ost",
            title = "Anime & OST",
            query = "anime opening ost hits",
            icon = "nightlife",
            startColor = "#8B5CF6",
            endColor = "#5B21B6"
        ),
        Category(
            id = "western_pop",
            title = "Lagu Barat",
            query = "western pop hits songs",
            icon = "headphones",
            startColor = "#0EA5E9",
            endColor = "#0369A1"
        ),
        Category(
            id = "nostalgia",
            title = "Lagu Lawas",
            query = "lagu lawas indonesia populer",
            icon = "library_music",
            startColor = "#D97706",
            endColor = "#92400E"
        ),
        Category(
            id = "metal",
            title = "Metal",
            query = "metal rock hits",
            icon = "electric_bolt",
            startColor = "#64748B",
            endColor = "#334155"
        )
    )

    val ALL_SEARCH_CATEGORIES: List<Category> = HomeGenreConfig.CATEGORIES + EXTRA_SEARCH_CATEGORIES

    val TRENDING_TERMS: List<String> = listOf(
        "Tulus",
        "Bernadya",
        "Denny Caknan",
        "Nadin Amizah",
        "Sheila On 7",
        "Guyon Waton",
        "Hindia",
        "Dewa 19"
    )
}
