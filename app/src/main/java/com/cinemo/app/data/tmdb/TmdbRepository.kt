package com.cinemo.app.data.tmdb

class TmdbRepository(private val api: TmdbService = TmdbClient.service) {
    suspend fun homeMovies() = api.trending("movie", "week")
    suspend fun homeSeries() = api.trending("tv", "week")
    suspend fun homeAnime(): List<TmdbMedia> {
        val tv = api.discoverAnimeSeries().results.map { it.copy(media_type = "tv") }
        val movies = api.discoverAnimeMovies().results.map { it.copy(media_type = "movie") }
        return tv + movies
    }
    suspend fun movies(page: Int = 1) = api.discoverMovies(page = page)
    suspend fun series(page: Int = 1) = api.discoverSeries(page = page)
    suspend fun animeMovies(page: Int = 1) = api.discoverAnimeMovies(page = page)
    suspend fun animeSeries(page: Int = 1) = api.discoverAnimeSeries(page = page)
    suspend fun searchMovies(query: String) = api.searchMovies(query)
    suspend fun searchSeries(query: String) = api.searchSeries(query)
    suspend fun movieDetails(id: Int) = api.movieDetails(id)
    suspend fun seriesDetails(id: Int) = api.seriesDetails(id)
    suspend fun seasons(id: Int): List<TmdbSeason> = api.seriesDetails(id).seasons
    suspend fun seasonEpisodes(id: Int, seasonNumber: Int) = api.seasonEpisodes(id, seasonNumber)
}
