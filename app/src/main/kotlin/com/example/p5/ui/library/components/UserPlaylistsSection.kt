package com.example.p5.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.p5.domain.model.Song
import com.example.p5.domain.model.UserPlaylist
import com.example.p5.ui.components.SongItem
import com.example.p5.ui.theme.AppTheme
import com.example.p5.ui.theme.ArtworkTrackSize
import com.example.p5.ui.theme.CornerRadiusMd
import com.example.p5.ui.theme.CornerRadiusPill
import com.example.p5.ui.theme.SpacingMd
import com.example.p5.ui.theme.SpacingSm
import com.example.p5.ui.theme.bottomScrollPaddingWithInsets

@Composable
fun UserPlaylistsSection(
    playlists: List<UserPlaylist>,
    selectedPlaylist: UserPlaylist?,
    currentSongId: String?,
    isPlaying: Boolean,
    onSelectPlaylist: (UserPlaylist?) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onPlayQueue: (List<Song>, Int) -> Unit,
    onRemoveSongFromPlaylist: (Long, String) -> Unit,
    onMoreOptionsClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistToRename by remember { mutableStateOf<UserPlaylist?>(null) }

    if (selectedPlaylist != null) {
        UserPlaylistDetailView(
            playlist = selectedPlaylist,
            currentSongId = currentSongId,
            isPlaying = isPlaying,
            onBack = { onSelectPlaylist(null) },
            onPlayQueue = onPlayQueue,
            onRemoveSong = { songId -> onRemoveSongFromPlaylist(selectedPlaylist.id, songId) },
            onMoreOptionsClick = onMoreOptionsClick,
            modifier = modifier
        )
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            CreatePlaylistHeaderButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (playlists.isEmpty()) {
                LibraryEmptyState(
                    icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    title = "Belum Ada Playlist Pribadi",
                    description = "Buat playlist sendiri untuk mengelompokkan lagu-lagu favorit Anda."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomScrollPaddingWithInsets),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = playlists,
                        key = { it.id }
                    ) { playlist ->
                        UserPlaylistCard(
                            playlist = playlist,
                            onClick = { onSelectPlaylist(playlist) },
                            onRenameClick = { playlistToRename = playlist },
                            onDeleteClick = { onDeletePlaylist(playlist.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PlaylistNameDialog(
            title = "Buat Playlist Baru",
            confirmLabel = "Buat",
            initialName = "",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreatePlaylist(name)
                showCreateDialog = false
            }
        )
    }

    playlistToRename?.let { target ->
        PlaylistNameDialog(
            title = "Ubah Nama Playlist",
            confirmLabel = "Simpan",
            initialName = target.name,
            onDismiss = { playlistToRename = null },
            onConfirm = { newName ->
                onRenamePlaylist(target.id, newName)
                playlistToRename = null
            }
        )
    }
}

@Composable
private fun CreatePlaylistHeaderButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CornerRadiusMd))
            .background(appColors.accent.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingMd, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(appColors.accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = appColors.onAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(SpacingMd))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Buat Playlist Baru",
                color = appColors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Kelompokkan lagu favorit sesuai suasana hati",
                color = appColors.textSecondary,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
private fun UserPlaylistCard(
    playlist: UserPlaylist,
    onClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val appColors = AppTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CornerRadiusMd))
            .background(appColors.card)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingMd, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(ArtworkTrackSize)
                .clip(RoundedCornerShape(CornerRadiusMd))
                .background(appColors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (!playlist.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = playlist.coverUrl,
                    contentDescription = playlist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = null,
                    tint = appColors.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(SpacingMd))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                color = appColors.textPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${playlist.songCount} lagu",
                color = appColors.textSecondary,
                fontSize = 12.sp
            )
        }

        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Opsi playlist",
                    tint = appColors.textSecondary
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = appColors.cardHigh
            ) {
                DropdownMenuItem(
                    text = { Text("Ubah Nama", color = appColors.textPrimary) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = appColors.textPrimary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onRenameClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hapus Playlist", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDeleteClick()
                    }
                )
            }
        }
    }
}

@Composable
private fun UserPlaylistDetailView(
    playlist: UserPlaylist,
    currentSongId: String?,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlayQueue: (List<Song>, Int) -> Unit,
    onRemoveSong: (String) -> Unit,
    onMoreOptionsClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = AppTheme.colors

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = appColors.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    color = appColors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.songCount} lagu",
                    color = appColors.textSecondary,
                    fontSize = 12.sp
                )
            }
            if (playlist.songs.isNotEmpty()) {
                Button(
                    onClick = { onPlayQueue(playlist.songs, 0) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = appColors.accent,
                        contentColor = appColors.onAccent
                    ),
                    shape = RoundedCornerShape(CornerRadiusPill),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Putar",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (playlist.songs.isEmpty()) {
            LibraryEmptyState(
                icon = Icons.Rounded.MusicNote,
                title = "Playlist Masih Kosong",
                description = "Tekan ikon titik tiga pada lagu mana saja lalu pilih Tambahkan ke Playlist."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomScrollPaddingWithInsets),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(
                    items = playlist.songs,
                    key = { _, song -> song.id }
                ) { index, song ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SongItem(
                                song = song,
                                isSelected = currentSongId == song.id,
                                isPlaying = isPlaying,
                                onClick = { onPlayQueue(playlist.songs, index) },
                                onMoreOptionsClick = onMoreOptionsClick
                            )
                        }
                        IconButton(onClick = { onRemoveSong(song.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus dari playlist",
                                tint = appColors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val appColors = AppTheme.colors
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appColors.cardHigh,
        title = {
            Text(
                text = title,
                color = appColors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Contoh: Santai Malam",
                        color = appColors.textMuted
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = appColors.accent,
                    unfocusedBorderColor = appColors.glassBorderSubtle,
                    focusedTextColor = appColors.textPrimary,
                    unfocusedTextColor = appColors.textPrimary,
                    cursorColor = appColors.accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = appColors.accent,
                    contentColor = appColors.onAccent
                )
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = appColors.textSecondary)
            }
        }
    )
}
