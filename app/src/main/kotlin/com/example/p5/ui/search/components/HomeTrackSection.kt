package com.example.p5.ui.search.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.p5.R
import com.example.p5.domain.model.HomeSection
import com.example.p5.domain.model.HomeSectionStyle
import com.example.p5.domain.model.Song
import com.example.p5.ui.common.sharedBoundsIfAvailable
import com.example.p5.ui.components.ArtworkImage
import com.example.p5.ui.components.glass.MiniEqualizer
import com.example.p5.ui.components.glass.glassBorder
import com.example.p5.ui.components.glass.pressedScale
import com.example.p5.ui.theme.ActionButtonSizeXs
import com.example.p5.ui.theme.AppTheme
import com.example.p5.ui.theme.ArtworkCardHeight
import com.example.p5.ui.theme.ArtworkCardWidth
import com.example.p5.ui.theme.CornerRadiusCardLg
import com.example.p5.ui.theme.IconSizeSm
import com.example.p5.ui.theme.ScalePressedButton
import com.example.p5.ui.theme.ScalePressedCard
import com.example.p5.ui.theme.StrokeWidthBorder

@Composable
fun HomeTrackSection(
    section: HomeSection,
    isPlaying: Boolean,
    currentSongId: String?,
    onPlayQueue: (List<Song>, Int) -> Unit,
    onSeeAllClick: (HomeSection) -> Unit,
    onMoreOptionsClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    if (section.tracks.isEmpty()) return

    val appColors = AppTheme.colors
    val isRankedSection = section.style == HomeSectionStyle.RANKED_CHARTS

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = section.title,
                    color = appColors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.sharedBoundsIfAvailable(key = "section_title_${section.id}")
                )
                if (!section.subtitle.isNullOrBlank()) {
                    Text(
                        text = section.subtitle,
                        color = appColors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            if (section.tracks.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.section_see_all),
                    color = appColors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onSeeAllClick(section) }
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            itemsIndexed(
                items = section.tracks,
                key = { _, item -> item.id }
            ) { index, song ->
                TrendingTrackCard(
                    song = song,
                    isPlaying = isPlaying,
                    isSelected = currentSongId == song.id,
                    onSongClick = { onPlayQueue(section.tracks, index) },
                    onMoreOptionsClick = onMoreOptionsClick,
                    rankNumber = if (isRankedSection) index + 1 else null
                )
            }
        }
    }
}

@Composable
fun TrendingTrackCard(
    song: Song,
    isPlaying: Boolean,
    isSelected: Boolean,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
    onMoreOptionsClick: ((Song) -> Unit)? = null,
    rankNumber: Int? = null
) {
    val appColors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val artworkShape = remember { RoundedCornerShape(10.dp) }

    Column(
        modifier = modifier
            .width(ArtworkCardWidth)
            .pressedScale(targetScale = ScalePressedCard, interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onSongClick(song) }
    ) {
        Box(
            modifier = Modifier
                .size(ArtworkCardWidth)
                .clip(artworkShape)
                .background(appColors.card)
        ) {
            ArtworkImage(
                imageUrl = song.thumbnailUrl,
                contentDescription = song.title,
                modifier = Modifier.fillMaxSize()
            )

            if (rankNumber != null) {
                val isTopThree = rankNumber in 1..3
                val badgeBg = if (isTopThree) appColors.accent else Color.Black.copy(alpha = 0.72f)
                val badgeTextColor = if (isTopThree) appColors.onAccent else Color.White

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "#$rankNumber",
                        color = badgeTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (isSelected && isPlaying) {
                        MiniEqualizer(
                            barColor = badgeTextColor,
                            isPlaying = true
                        )
                    }
                }
            } else if (isSelected && isPlaying) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(appColors.accent.copy(alpha = 0.9f))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    MiniEqualizer(
                        barColor = appColors.onAccent,
                        isPlaying = true
                    )
                }
            }

            if (onMoreOptionsClick != null) {
                val moreSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(ActionButtonSizeXs)
                        .pressedScale(targetScale = ScalePressedButton, interactionSource = moreSource)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(
                            interactionSource = moreSource,
                            indication = null
                        ) { onMoreOptionsClick(song) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(IconSizeSm)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = song.title,
            color = if (isSelected) appColors.accent else appColors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = song.artist,
            color = appColors.textSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
