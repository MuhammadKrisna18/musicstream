package com.example.p5.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.p5.data.remote.innertube.ThumbnailUrlResolver
import com.example.p5.ui.theme.AppTheme

@Composable
fun ArtworkImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    preserveWideAspect: Boolean = true,
    useBlurBackground: Boolean = false
) {
    val appColors = AppTheme.colors
    val resolvedUrl = remember(imageUrl) { ThumbnailUrlResolver.upgradeUrl(imageUrl) }
    val isWideVideo = remember(resolvedUrl, preserveWideAspect) {
        preserveWideAspect && ThumbnailUrlResolver.isWideVideoThumbnail(resolvedUrl)
    }

    Box(
        modifier = modifier.background(appColors.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (isWideVideo) {
            if (useBlurBackground) {
                AsyncImage(
                    model = resolvedUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(18.dp)
                        .alpha(0.45f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f))
                )
            }
            AsyncImage(
                model = resolvedUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = resolvedUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
