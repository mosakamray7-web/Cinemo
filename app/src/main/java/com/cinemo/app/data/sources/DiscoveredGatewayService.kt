package com.cinemo.app.data.sources

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Routes recovered from the uploaded compiled APK's DEX string table.
 *
 * Important: these are the original app's gateway routes, not public provider APIs.
 * Response bodies are kept as JsonObject until each field is verified against a
 * real response. Do not assume a 200 response means a playable stream exists.
 */
interface DiscoveredGatewayService {
    // MLBD catalogue and playback gateway
    @GET("mlbd/list")
    suspend fun mlbdList(@Query("page") page: Int = 1): Response<JsonObject>

    @GET("mlbd/search")
    suspend fun mlbdSearch(
        @Query("q") query: String,
        @Query("live") live: Int = 1
    ): Response<JsonObject>

    @GET("mlbd/suggest")
    suspend fun mlbdSuggest(@Query("q") query: String): Response<JsonObject>

    @GET("mlbd/category")
    suspend fun mlbdCategory(@Query("slug") slug: String): Response<JsonObject>

    @GET("mlbd/detail")
    suspend fun mlbdDetail(@Query("kind") kind: String): Response<JsonObject>

    @GET("mlbd/match")
    suspend fun mlbdMatch(@Query("tmdb") tmdbId: String): Response<JsonObject>

    @GET("mlbd/playstream")
    suspend fun mlbdPlaystream(@Query("slug") slug: String): Response<JsonObject>

    @GET("mlbd/resolve")
    suspend fun mlbdResolve(@Query("file") file: String): Response<JsonObject>

    @GET("mlbd/stream")
    suspend fun mlbdStream(@Query("s") source: String): Response<JsonObject>

    @GET("mlbd/updates")
    suspend fun mlbdUpdates(): Response<JsonObject>

    // Bioscope catalogue, episodes and provider resolution
    @GET("bioscope/providers")
    suspend fun bioscopeProviders(): Response<JsonObject>

    @GET("bioscope/catalog")
    suspend fun bioscopeCatalog(@Query("provider") provider: String): Response<JsonObject>

    @GET("bioscope/episodes")
    suspend fun bioscopeEpisodes(@Query("slug") slug: String): Response<JsonObject>

    @GET("bioscope/resolve")
    suspend fun bioscopeResolve(@Query("slug") slug: String): Response<JsonObject>

    // MovieBox H5 gateway routes observed in the APK
    @GET("subject-api/search/v2")
    suspend fun movieBoxSearchV2(): Response<JsonObject>

    @GET("subject-api/get")
    suspend fun movieBoxGet(@Query("subjectId") subjectId: String): Response<JsonObject>

    @GET("subject-api/season-info")
    suspend fun movieBoxSeasonInfo(@Query("subjectId") subjectId: String): Response<JsonObject>

    @GET("subject-api/get-ext-captions")
    suspend fun movieBoxExternalCaptions(@Query("subjectId") subjectId: String): Response<JsonObject>

    // TMDB-to-provider resolver routes observed in the APK
    @GET("tmdb/moviebox")
    suspend fun movieBoxByTmdb(@Query("tmdbId") tmdbId: Int): Response<JsonObject>

    @GET("tmdb/moviebox-dash")
    suspend fun movieBoxDashByTmdb(
        @Query("mode") mode: String = "subjects",
        @Query("tmdbId") tmdbId: Int
    ): Response<JsonObject>

    @GET("tmdb/movieboxnoob")
    suspend fun movieBoxNoobByTmdb(@Query("tmdbId") tmdbId: Int): Response<JsonObject>

    @GET("tmdb/flaxfer")
    suspend fun flaxferByTmdb(): Response<JsonObject>

    @GET("tmdb/4khdhub")
    suspend fun fourKHubByTmdb(): Response<JsonObject>

    @GET("tmdb/cinefreak-title")
    suspend fun cinefreakByTitle(
        @Query("solver") solver: Int = 0,
        @Query("title") title: String
    ): Response<JsonObject>

    // Subtitle catalogue. This endpoint does not itself provide video.
    @GET("banglasub/catalog")
    suspend fun banglaSubCatalog(): Response<JsonObject>

    // Stream resolver routes observed in the APK.
    @GET("rtally/resolve")
    suspend fun rtallyResolve(): Response<JsonObject>
}
