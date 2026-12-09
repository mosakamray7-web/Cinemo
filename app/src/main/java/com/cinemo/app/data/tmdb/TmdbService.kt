package com.cinemo.app.data.tmdb

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbService {
    @GET("trending/{mediaType}/{window}")
    suspend fun trending(
        @Path("mediaType") mediaType: String,
        @Path("window") window: String = "week",
        @Query("language") language: String = "en-US"
    ): TmdbPage<TmdbMedia>

    @GET("movie/now_playing")
    suspend fun nowPlayingMovies(@Query("region") region: String = "BD"): TmdbPage<TmdbMedia>

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPage<TmdbMedia>

    @GET("discover/tv")
    suspend fun discoverSeries(
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPage<TmdbMedia>

    @GET("discover/movie")
    suspend fun discoverAnimeMovies(
        @Query("with_genres") genres: String = "16",
        @Query("with_original_language") originalLanguage: String = "ja",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPage<TmdbMedia>

    @GET("discover/tv")
    suspend fun discoverAnimeSeries(
        @Query("with_genres") genres: String = "16",
        @Query("with_original_language") originalLanguage: String = "ja",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPage<TmdbMedia>

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("page") page: Int = 1
    ): TmdbPage<TmdbMedia>

    @GET("search/tv")
    suspend fun searchSeries(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("page") page: Int = 1
    ): TmdbPage<TmdbMedia>

    @GET("movie/{id}")
    suspend fun movieDetails(@Path("id") id: Int): TmdbMovieDetails

    @GET("tv/{id}")
    suspend fun seriesDetails(@Path("id") id: Int): TmdbTvDetails

    @GET("tv/{id}/season/{seasonNumber}")
    suspend fun seasonEpisodes(
        @Path("id") id: Int,
        @Path("seasonNumber") seasonNumber: Int
    ): TmdbSeasonPage
}
