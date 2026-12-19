package com.music.bitchord.data.sources

import com.music.bitchord.data.TrackLog
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.soundcloud.SoundCloudService

private const val TAG = "BitChord"

/**
 * SoundCloud as a stream source (ZenMusic addition).
 *
 * Modelled on [JioSaavnSource]: one catalogue, no tiers, no server to
 * configure. SoundCloud only serves lossy MP3 here (128kbps), and its
 * catalogue is full of remixes and bootlegs, so it is opt-in and tried after
 * the sources the user added on purpose.
 */
class SoundCloudSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = SourceKind.SOUNDCLOUD
    override val displayName: String get() = config.label.ifBlank { SourceKind.SOUNDCLOUD.label }

    override suspend fun health(): SourceHealth =
        if (SoundCloudService.isReachable()) SourceHealth.Ok()
        else SourceHealth.Unreachable("Could not get a SoundCloud client id — the site may have changed")

    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
        target: TrackMatcher.Target?,
    ): List<Song> {
        TrackLog.d(TAG, "▶ SoundCloud search query=\"$query\" limit=$limit")
        return SoundCloudService.searchTracks(query, limit)
            .filter { it.streamable && it.progressiveUrl != null }
            .map { t ->
                Song(
                    videoId = SourceRegistry.trackKey(config.id, t.id),
                    title = t.title,
                    artist = t.artist.ifBlank { "Unknown Artist" },
                    thumbnailUrl = t.artworkUrl,
                    durationText = (t.durationMs / 1000).toInt().let { "%d:%02d".format(it / 60, it % 60) },
                    sourceQuality = "STANDARD",
                )
            }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? {
        // Lossless was asked for; SoundCloud has nothing bit-exact to offer.
        if (request is StreamRequest.Lossless) return null
        val url = SoundCloudService.streamUrl(trackId)
        if (url.isNullOrBlank()) {
            TrackLog.w(TAG, "  ✗ SoundCloud had no stream URL for $trackId")
            return null
        }
        return SourceStream(url = url, format = StreamFormat(codec = "mp3", kbps = 128))
    }
}
