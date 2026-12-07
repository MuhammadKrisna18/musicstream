package com.example.p5.domain.model

data class UserPlaylist(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val songs: List<Song> = emptyList()
) {
    val songCount: Int get() = songs.size
    val coverUrl: String? get() = songs.firstOrNull()?.thumbnailUrl
}
