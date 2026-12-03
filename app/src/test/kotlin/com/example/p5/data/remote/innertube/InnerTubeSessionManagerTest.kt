package com.example.p5.data.remote.innertube

import com.example.p5.data.config.MusicConfig
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerTubeSessionManagerTest {

    @Test
    fun buildSearchPayload_omitsParamsWhenNull() {
        val manager = InnerTubeSessionManager(OkHttpClient())
        val payload = manager.buildSearchPayload("tulus")
        assertEquals("tulus", payload.getString("query"))
        assertFalse(payload.has("params"))
    }

    @Test
    fun buildSearchPayload_includesParamsWhenProvided() {
        val manager = InnerTubeSessionManager(OkHttpClient())
        val payload = manager.buildSearchPayload("pop indonesia", MusicConfig.YOUTUBE_MUSIC_SONGS_PARAMS)
        assertEquals("pop indonesia", payload.getString("query"))
        assertTrue(payload.has("params"))
        assertEquals(MusicConfig.YOUTUBE_MUSIC_SONGS_PARAMS, payload.getString("params"))
    }
}
