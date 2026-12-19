package com.music.bitchord.data.soundcloud

import com.music.bitchord.data.TrackLog
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

private const val TAG = "BitChord"

/** A SoundCloud track, reduced to what ZenMusic needs. */
data class ScTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val artworkUrl: String?,
    /** The progressive (plain MP3) transcoding endpoint, if the track has one. */
    val progressiveUrl: String?,
    /** SoundCloud's own tag for restricted tracks; those can't be streamed. */
    val streamable: Boolean,
)

/**
 * Unofficial SoundCloud web API (api-v2).
 *
 * SoundCloud closed its public API to new registrations, so this does what the
 * website does: it reads a `client_id` out of the site's own JavaScript and uses
 * it on api-v2. That is against SoundCloud's terms and can break whenever the
 * site changes; every failure here returns empty/null so [SoundCloudSource] can
 * simply be skipped and playback falls back to the next source.
 */
object SoundCloudService {

    private const val API = "https://api-v2.soundcloud.com"
    private const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"

    private val json = Json { ignoreUnknownKeys = true }

    private val client by lazy {
        HttpClient(OkHttp) {
            install(HttpTimeout) {
                requestTimeoutMillis = 8_000
                connectTimeoutMillis = 4_000
                socketTimeoutMillis = 8_000
            }
            expectSuccess = false
        }
    }

    private val clientIdLock = Mutex()
    @Volatile private var cachedClientId: String? = null

    // ── client_id ────────────────────────────────────────────────────────

    private val scriptSrc = Regex("""<script[^>]+src="(https://a-v2\.sndcdn\.com/assets/[^"]+\.js)"""")
    private val clientIdRe = Regex("""client_id\s*[:=]\s*"([A-Za-z0-9]{32})"""")

    private suspend fun clientId(forceRefresh: Boolean = false): String? =
        clientIdLock.withLock {
            if (!forceRefresh) cachedClientId?.let { return it }
            val found = runCatching {
                val home = client.get("https://soundcloud.com") { header(HttpHeaders.UserAgent, UA) }.bodyAsText()
                // The id lives in one of the last bundles, so look from the end.
                scriptSrc.findAll(home).map { it.groupValues[1] }.toList().asReversed().firstNotNullOfOrNull { src ->
                    val js = client.get(src) { header(HttpHeaders.UserAgent, UA) }.bodyAsText()
                    clientIdRe.find(js)?.groupValues?.get(1)
                }
            }.onFailure { TrackLog.w(TAG, "SoundCloud client_id lookup failed: ${it.message}") }.getOrNull()
            cachedClientId = found
            found
        }

    /** One api-v2 GET. Retries once with a fresh client_id when the old one is rejected. */
    private suspend fun apiGet(url: String, params: Map<String, String> = emptyMap()): JsonElement? {
        repeat(2) { attempt ->
            val id = clientId(forceRefresh = attempt == 1) ?: return null
            val response = runCatching {
                client.get(url) {
                    header(HttpHeaders.UserAgent, UA)
                    params.forEach { (k, v) -> parameter(k, v) }
                    parameter("client_id", id)
                }
            }.getOrElse {
                TrackLog.w(TAG, "SoundCloud request error: ${it.message}")
                return null
            }
            when (response.status) {
                HttpStatusCode.OK -> return runCatching { json.parseToJsonElement(response.bodyAsText()) }.getOrNull()
                HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> Unit // refresh and retry
                else -> {
                    TrackLog.w(TAG, "SoundCloud HTTP ${response.status.value} for $url")
                    return null
                }
            }
        }
        return null
    }

    // ── Public API ───────────────────────────────────────────────────────

    suspend fun isReachable(): Boolean = clientId() != null

    suspend fun searchTracks(query: String, limit: Int): List<ScTrack> {
        val root = apiGet("$API/search/tracks", mapOf("q" to query, "limit" to limit.toString()))
            ?.jsonObject ?: return emptyList()
        val items: JsonArray = root["collection"]?.jsonArray ?: return emptyList()
        return items.mapNotNull { runCatching { parseTrack(it.jsonObject) }.getOrNull() }
    }

    /** Resolves a track id to a direct, playable MP3 URL, or null. */
    suspend fun streamUrl(trackId: String): String? {
        val track = apiGet("$API/tracks/$trackId")?.jsonObject?.let { runCatching { parseTrack(it) }.getOrNull() }
            ?: return null
        val transcoding = track.progressiveUrl ?: return null
        val resolved = apiGet(transcoding)?.jsonObject ?: return null
        return resolved["url"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
    }

    private fun parseTrack(t: JsonObject): ScTrack {
        val transcodings = t["media"]?.jsonObject?.get("transcodings")?.jsonArray.orEmpty()
        val progressive = transcodings.map { it.jsonObject }.firstOrNull {
            it["format"]?.jsonObject?.get("protocol")?.jsonPrimitive?.content == "progressive"
        }?.get("url")?.jsonPrimitive?.content

        // Large artwork instead of the 100x100 default.
        val art = t["artwork_url"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content?.replace("-large", "-t500x500")

        return ScTrack(
            id = t["id"]!!.jsonPrimitive.content,
            title = t["title"]!!.jsonPrimitive.content,
            artist = t["user"]?.jsonObject?.get("username")?.jsonPrimitive?.content.orEmpty(),
            durationMs = t["duration"]?.jsonPrimitive?.longOrNull ?: 0L,
            artworkUrl = art,
            progressiveUrl = progressive,
            streamable = t["streamable"]?.jsonPrimitive?.content != "false",
        )
    }
}
