package com.example.p5.data.remote.innertube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThumbnailUrlResolverTest {

    @Test
    fun upgradeUrl_upgradesGoogleUserContentDimensionsTo544() {
        val raw = "https://lh3.googleusercontent.com/abc123=w120-h120-l90-rj"
        val upgraded = ThumbnailUrlResolver.upgradeUrl(raw)
        assertEquals("https://lh3.googleusercontent.com/abc123=w544-h544-l90-rj", upgraded)
    }

    @Test
    fun upgradeUrl_upgradesGoogleUserContentSquareParamTo544() {
        val raw = "https://lh3.googleusercontent.com/xyz=s60-c"
        val upgraded = ThumbnailUrlResolver.upgradeUrl(raw)
        assertEquals("https://lh3.googleusercontent.com/xyz=w544-h544-l90-rj", upgraded)
    }

    @Test
    fun upgradeUrl_upgradesYtimgLowResToSdDefault() {
        val raw = "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg"
        val upgraded = ThumbnailUrlResolver.upgradeUrl(raw)
        assertEquals("https://i.ytimg.com/vi/dQw4w9WgXcQ/sddefault.jpg", upgraded)
    }

    @Test
    fun upgradeUrl_preservesQueryParamsOnYtimg() {
        val raw = "https://i.ytimg.com/vi/abc/mqdefault.jpg?sqp=-oaymwEm"
        val upgraded = ThumbnailUrlResolver.upgradeUrl(raw)
        assertEquals("https://i.ytimg.com/vi/abc/sddefault.jpg?sqp=-oaymwEm", upgraded)
    }

    @Test
    fun isWideVideoThumbnail_detectsYtimgUrls() {
        assertTrue(ThumbnailUrlResolver.isWideVideoThumbnail("https://i.ytimg.com/vi/abc/sddefault.jpg"))
        assertFalse(ThumbnailUrlResolver.isWideVideoThumbnail("https://lh3.googleusercontent.com/abc=w544-h544-l90-rj"))
    }
}
