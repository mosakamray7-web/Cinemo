package com.cinemo.app.data.tmdb

data class TmdbPage<T>(
    val page: Int = 1,
    val results: List<T> = emptyList(),
    val total_pages: Int = 0,
    val total_results: Int = 0
)

data class TmdbMedia(
    val id: Int = 0,
    val title: String? = null,
    val name: String? = null,
    val original_title: String? = null,
    val original_name: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val release_date: String? = null,
    val first_air_date: String? = null,
    val vote_average: Double = 0.0,
    val genre_ids: List<Int> = emptyList(),
    val media_type: String? = null
) {
    val displayTitle: String get() = title ?: name ?: original_title ?: original_name ?: "Untitled"
    val year: String get() = (release_date ?: first_air_date ?: "").take(4)
    val posterUrl: String? get() = poster_path?.let { "https://image.tmdb.org/t/p/w500" + it }
    val backdropUrl: String? get() = backdrop_path?.let { "https://image.tmdb.org/t/p/w1280" + it }
}

data class TmdbMovieDetails(
    val id: Int = 0,
    val title: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val release_date: String? = null,
    val runtime: Int? = null,
    val genres: List<TmdbGenre> = emptyList(),
    val vote_average: Double = 0.0
)

data class TmdbTvDetails(
    val id: Int = 0,
    val name: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val first_air_date: String? = null,
    val number_of_seasons: Int = 0,\n    val seasons: List<TmdbSeason> = emptyList(),
    val genres: List<TmdbGenre> = emptyList(),
    val vote_average: Double = 0.0
)

data class TmdbGenre(val id: Int = 0, val name: String = "")
data class TmdbSeason(val id: Int = 0, val name: String = "", val season_number: Int = 0, val episode_count: Int = 0)
data class TmdbSeasonPage(val id: Int = 0, val name: String = "", val episodes: List<TmdbEpisode> = emptyList())
data class TmdbEpisode(
    val id: Int = 0,
    val name: String = "",
    val overview: String? = null,
    val episode_number: Int = 0,
    val air_date: String? = null,
    val still_path: String? = null,
    val runtime: Int? = null
)
