package com.music.bitchord

import com.music.bitchord.data.sources.SourceConfig
import com.music.bitchord.data.sources.SourceKind
import com.music.bitchord.data.sources.SourceRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundCloudSourceTest {

    @Test
    fun soundCloudIsOptIn() {
        assertFalse(SourceConfig(kind = SourceKind.SOUNDCLOUD).enabled)
    }

    @Test
    fun soundCloudIsSeededOnFreshInstallButOff() {
        val sources = SourceRegistry.sourcesForInit(emptyList(), forceJioSaavnOff = false)
        val sc = sources.single { it.kind == SourceKind.SOUNDCLOUD }
        assertFalse(sc.enabled)
        assertTrue(sources.single { it.kind == SourceKind.YOUTUBE }.enabled)
    }

    @Test
    fun soundCloudIsTriedAfterUserAddedSourcesAndBeforeYouTube() {
        assertTrue(SourceKind.SOUNDCLOUD.rank > SourceKind.ADDON.rank)
        assertTrue(SourceKind.SOUNDCLOUD.rank < SourceKind.YOUTUBE.rank)
    }
}
