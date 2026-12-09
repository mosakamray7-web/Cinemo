package com.cinemo.app.data.sources

/**
 * Source inventory recovered from the previously inspected compiled APK.
 * A listed host is not proof that its undocumented resolver contract is stable.
 * Adapters are enabled only after their response schema and permission are verified.
 */
enum class SourceState { READY_FOR_ADAPTER, NEEDS_ENDPOINT_SCHEMA, METADATA_ONLY, SUBTITLE_ONLY }

data class ContentSource(
    val id: String,
    val label: String,
    val baseUrls: List<String>,
    val capabilities: Set<String>,
    val state: SourceState,
    val notes: String
)

object SourceRegistry {
    val sources = listOf(
        ContentSource(
            "tmdb", "TMDB", listOf("https://api.themoviedb.org/3"),
            setOf("movie-catalog", "series-catalog", "anime-discovery", "search", "details"),
            SourceState.METADATA_ONLY, "Catalog metadata and artwork; it does not provide video streams."
        ),
        ContentSource(
            "moviebox", "MovieBox", listOf(
                "https://api.inmoviebox.com/wefeed-mobile-bff",
                "https://api6.aoneroom.com",
                "https://h5-api.aoneroom.com/wefeed-h5api-bff",
                "https://themoviebox.xyz/wefeed-h5api-bff"
            ),
            setOf("catalog", "search", "details", "episodes", "playback-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "APK modules include MovieBoxApi, MovieBoxCatalogApi, MovieBoxDashApi, MovieBoxDirectApi and MovieBoxNoobApi. Known route fragments include /subject/filter, /subject/search, /subject/search-suggest, /subject/detail-rec, /subject/play, /ranking-list/content and /detail."
        ),
        ContentSource(
            "mlbd", "MLBD Catalog", emptyList(),
            setOf("catalog", "filter", "details", "playback-resolution", "download-options"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Class and method names were found, but a reliable base URL was not recovered."
        ),
        ContentSource(
            "bioscope", "Bioscope", listOf("https://www.bioscopeplus.com"),
            setOf("catalog", "rails", "episodes", "provider-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Website host identified; exact API routes still need to be confirmed."
        ),
        ContentSource(
            "vidnest", "Vidnest", listOf("https://vidnest.fun", "https://new.vidnest.fun"),
            setOf("movie-source-resolution", "series-source-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Host strings found; resolver request and response format require validation."
        ),
        ContentSource(
            "vixsrc", "Vixsrc", listOf("https://vixsrc.to"),
            setOf("movie-source-resolution", "series-source-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Observed route families: /api/movie/ and /api/tv/; exact parameters require validation."
        ),
        ContentSource(
            "flaxfer", "Flaxfer", listOf("https://flaxfer.lol"),
            setOf("source-resolution", "subtitle-matching"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Resolver class found; exact route contract needs validation."
        ),
        ContentSource(
            "cinefreak", "Cinefreak", emptyList(),
            setOf("title-lookup", "source-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "A by-title lookup method was found; reliable base URL was not identified."
        ),
        ContentSource(
            "fourkhdhub", "4KHDHub", emptyList(),
            setOf("catalog", "source-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Class found; base URL and response schema were not recovered."
        ),
        ContentSource(
            "moviesources", "Movie Sources", emptyList(),
            setOf("multi-source-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Aggregator class found; provider endpoints and schema need validation."
        ),
        ContentSource(
            "tmdb-stream", "TMDB Stream Resolver", emptyList(),
            setOf("stream-resolution", "track-metadata"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Resolver class found; no reliable resolver host was recovered."
        ),
        ContentSource(
            "rtally", "Rtally", emptyList(),
            setOf("source-resolution"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Resolver class found in the APK; a reliable base URL and request schema were not recovered."
        ),
        ContentSource(
            "ai-recommend", "AI Recommendations", emptyList(),
            setOf("recommendations"),
            SourceState.NEEDS_ENDPOINT_SCHEMA, "Recommendation API class found; no reliable host was recovered."
        ),
        ContentSource(
            "banglasub", "BanglaSub", listOf("https://px.talkoraai.com"),
            setOf("subtitle-search", "subtitle-vtt"),
            SourceState.SUBTITLE_ONLY, "Subtitle endpoints only; not a video stream provider."
        )
    )

    fun enabledCatalogSources(): List<ContentSource> =
        sources.filter { it.state == SourceState.METADATA_ONLY }

    fun pendingStreamSources(): List<ContentSource> =
        sources.filter { it.state == SourceState.NEEDS_ENDPOINT_SCHEMA }
}
