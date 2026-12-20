package kar.tortube.search.providers

import kar.tortube.search.domain.model.Category
import kar.tortube.search.domain.model.MagnetUri
import kar.tortube.search.domain.model.SearchProviderSafety
import kar.tortube.search.domain.model.Torrent
import kar.tortube.search.extension.asArray
import kar.tortube.search.extension.asObject
import kar.tortube.search.extension.getLong
import kar.tortube.search.extension.getObject
import kar.tortube.search.extension.getString
import kar.tortube.search.extension.getUInt
import kar.tortube.search.network.NetworkClient
import kar.tortube.search.provider.SearchProvider
import kar.tortube.search.util.FileSizeUtils
import kar.tortube.search.util.TorrentDateParser
import kar.tortube.search.util.TorrentUtils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject

/**
 * Provider implementation backed by the public [AniLibria API](https://anilibria.top/api/v1).
 *
 * The search endpoint returns matching releases. The torrents for each release
 * are fetched from a separate endpoint, then mapped to magnet-based [Torrent]s.
 */
class AniLibria(private val networkClient: NetworkClient) : SearchProvider {
    override val id = "anilibria"
    override val name = "AniLibria"
    override val url = "https://www.anilibria.top"
    override val supportedCategories = setOf(Category.Anime)
    override val safety = SearchProviderSafety.Safe
    override val enabledByDefault = false

    override suspend fun search(query: String, category: Category): List<Torrent> {
        val searchUrl = buildString {
            append(API_URL)
            append("/app/search/releases")
            append("?query=$query")
        }
        val responseJson = networkClient.getJson(url = searchUrl) ?: return emptyList()

        val releaseIds = withContext(Dispatchers.Default) {
            responseJson
                .asArray()
                .map { it.asObject() }
                .mapNotNull { it.getLong("id") }
                .take(MAX_RELEASES)
        }

        return coroutineScope {
            releaseIds
                .map { releaseId -> async { fetchReleaseTorrents(releaseId) } }
                .awaitAll()
                .flatten()
        }
    }

    /** Fetches and parses the torrents that belong to a single release. */
    private suspend fun fetchReleaseTorrents(releaseId: Long): List<Torrent> {
        val torrentsUrl = "$API_URL/anime/torrents/release/$releaseId"
        val responseJson = networkClient.getJson(url = torrentsUrl) ?: return emptyList()

        return withContext(Dispatchers.Default) {
            responseJson
                .asArray()
                .map { it.asObject() }
                .mapNotNull { parseTorrentObject(it) }
        }
    }

    /**
     * Parses a single torrent entry into a [Torrent], or returns `null` if a
     * required field is missing.
     *
     * Example structure (only the used fields are shown):
     *
     *     hash:       <string>
     *     label:      <string>
     *     size:       <number>
     *     magnet:     <string>
     *     seeders:    <number>
     *     leechers:   <number>
     *     created_at: <ISO 8601 string>
     *     release:    { name: { english, main }, alias: <string> }
     */
    private fun parseTorrentObject(obj: JsonObject): Torrent? {
        val infoHash = obj.getString("hash") ?: return null

        val torrentRemoteId = obj.getLong("id")?.toString()
        val torrentId = TorrentUtils.createTorrentId(
            providerId = id,
            sourceId = torrentRemoteId ?: infoHash,
        )

        val release = obj.getObject("release")
        val name = obj.getString("label") ?: run {
            release?.getObject("name")?.let {
                it.getString("english") ?: it.getString("main")
            }
        } ?: return null

        val size = obj.getLong("size")?.toFloat()?.let(FileSizeUtils::formatBytes)
        val magnetUri = obj.getString("magnet") ?: TorrentUtils.createMagnetUri(infoHash)
        val seeders = obj.getUInt("seeders")
        val peers = obj.getUInt("leechers")
        val uploadDate = obj.getString("created_at")?.let(TorrentDateParser::parseIso)
        val descriptionPageUrl = release?.getString("alias")?.let {
            "$url/anime/releases/release/$it"
        }

        return Torrent(
            id = torrentId,
            name = name,
            size = size,
            seeders = seeders,
            peers = peers,
            providerName = this.name,
            uploadDate = uploadDate,
            category = Category.Anime,
            detailsPageUrl = descriptionPageUrl,
            magnetUri = MagnetUri.Available(magnetUri),
        )
    }

    private companion object {
        private const val API_URL = "https://anilibria.top/api/v1"

        /** Maximum number of matched releases to fetch torrents for. */
        private const val MAX_RELEASES = 15
    }
}