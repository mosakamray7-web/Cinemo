package com.cinemo.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemo.app.data.LibraryStore
import com.cinemo.app.data.tmdb.*
import kotlinx.coroutines.launch

private val DetailBg = Color(0xFF090B16)
private val DetailAccent = Color(0xFF8B5CF6)

class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(EXTRA_ID, 0)
        val type = intent.getStringExtra(EXTRA_TYPE) ?: "movie"
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val poster = intent.getStringExtra(EXTRA_POSTER)
        val backdrop = intent.getStringExtra(EXTRA_BACKDROP)
        val year = intent.getStringExtra(EXTRA_YEAR).orEmpty()
        val overview = intent.getStringExtra(EXTRA_OVERVIEW).orEmpty()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = DetailAccent, background = DetailBg, surface = Color(0xFF171A2B))) {
                TitleDetailsScreen(id, type, title, poster, backdrop, year, overview, onBack = { finish() })
            }
        }
    }

    companion object {
        const val EXTRA_ID = "com.cinemo.app.DETAIL_ID"
        const val EXTRA_TYPE = "com.cinemo.app.DETAIL_TYPE"
        const val EXTRA_TITLE = "com.cinemo.app.DETAIL_TITLE"
        const val EXTRA_POSTER = "com.cinemo.app.DETAIL_POSTER"
        const val EXTRA_BACKDROP = "com.cinemo.app.DETAIL_BACKDROP"
        const val EXTRA_YEAR = "com.cinemo.app.DETAIL_YEAR"
        const val EXTRA_OVERVIEW = "com.cinemo.app.DETAIL_OVERVIEW"
    }
}

@Composable
private fun TitleDetailsScreen(
    id: Int, type: String, title: String, poster: String?, backdrop: String?,
    year: String, fallbackOverview: String, onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { TmdbRepository() }
    var movie by remember { mutableStateOf<TmdbMovieDetails?>(null) }
    var tv by remember { mutableStateOf<TmdbTvDetails?>(null) }
    var seasons by remember { mutableStateOf<List<TmdbSeason>>(emptyList()) }
    var selectedSeason by remember { mutableIntStateOf(1) }
    var episodes by remember { mutableStateOf<List<TmdbEpisode>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saved by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val media = remember(id, type, title, poster, backdrop, year, fallbackOverview) {
        TmdbMedia(
            id = id,
            title = if (type == "movie") title else null,
            name = if (type != "movie") title else null,
            poster_path = poster?.removePrefix("https://image.tmdb.org/t/p/w500"),
            backdrop_path = backdrop?.removePrefix("https://image.tmdb.org/t/p/w1280"),
            release_date = if (type == "movie") year else null,
            first_air_date = if (type != "movie") year else null,
            media_type = type
        )
    }

    LaunchedEffect(id, type) {
        saved = LibraryStore.isSaved(context, media)
        try {
            if (type == "movie") movie = repository.movieDetails(id)
            else {
                tv = repository.seriesDetails(id)
                seasons = repository.seasons(id)
                if (seasons.isNotEmpty()) {
                    selectedSeason = seasons.firstOrNull { it.season_number > 0 }?.season_number ?: seasons.first().season_number
                    episodes = repository.seasonEpisodes(id, selectedSeason).episodes
                }
            }
        } catch (e: Exception) { error = e.localizedMessage ?: "Details could not be loaded." }
        finally { loading = false }
    }

    Column(Modifier.fillMaxSize().background(DetailBg)) {
        Box(Modifier.fillMaxWidth().height(245.dp)) {
            if (backdrop != null) AsyncImage(backdrop, null, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, DetailBg))))
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).background(Color(0x77000000), RoundedCornerShape(50))) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
            }
        }
        LazyColumn(Modifier.fillMaxSize().offset(y = (-36).dp).padding(horizontal = 18.dp)) {
            item {
                Row(verticalAlignment = Alignment.Bottom) {
                    if (poster != null) AsyncImage(poster, title, Modifier.width(112.dp).height(165.dp).background(Color(0xFF1B2035), RoundedCornerShape(13.dp)))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f).padding(bottom = 8.dp)) {
                        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        val rating = if (type == "movie") movie?.vote_average ?: 0.0 else tv?.vote_average ?: 0.0
                        Text((year + "  •  " + type.uppercase() + "  •  ★ " + String.format("%.1f", rating)), color = Color(0xFFB7BBD0), fontSize = 10.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                LibraryStore.addHistory(context, media)
                                context.startActivity(Intent(context, VixsrcPlayerActivity::class.java).apply {\n                                    putExtra(VixsrcPlayerActivity.EXTRA_ID, id)\n                                    putExtra(VixsrcPlayerActivity.EXTRA_TYPE, type)\n                                    putExtra(VixsrcPlayerActivity.EXTRA_SEASON, selectedSeason)\n                                    putExtra(VixsrcPlayerActivity.EXTRA_EPISODE, episodes.firstOrNull()?.episode_number ?: 1)\n                                })
                            }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)) {
                                Icon(Icons.Default.PlayArrow, null); Text("Play", modifier = Modifier.padding(start = 4.dp))
                            }
                            OutlinedButton(onClick = { saved = LibraryStore.toggleWatchlist(context, media) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
                                Icon(if (saved) Icons.Default.BookmarkAdded else Icons.Default.Bookmark, null)
                                Text(if (saved) "Saved" else "Watchlist", modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Overview", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(7.dp))
                Text(movie?.overview ?: tv?.overview ?: fallbackOverview.ifBlank { "No description available." }, color = Color(0xFFB7BBD0), fontSize = 13.sp, lineHeight = 20.sp)
                val genres = (movie?.genres ?: tv?.genres).orEmpty().joinToString("  •  ") { it.name }
                if (genres.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(genres, color = Color(0xFFC4B5FD), fontSize = 11.sp)
                }
                if (loading) {
                    Spacer(Modifier.height(20.dp)); LinearProgressIndicator(Modifier.fillMaxWidth(), color = DetailAccent)
                }
                error?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 11.sp) }
                if (type != "movie" && seasons.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    Text("Seasons & Episodes", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        seasons.forEach { season ->
                            val chipName = season.name.ifBlank { "Season " + season.season_number }
                            FilterChip(
                                selected = selectedSeason == season.season_number,
                                onClick = {
                                    selectedSeason = season.season_number
                                    scope.launch {
                                        try { episodes = repository.seasonEpisodes(id, season.season_number).episodes }
                                        catch (e: Exception) { error = e.localizedMessage }
                                    }
                                },
                                label = { Text(chipName) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            if (type != "movie") {
                items(episodes) { episode ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp).background(Color(0xFF171A2B), RoundedCornerShape(13.dp)).clickable {
                            LibraryStore.addHistory(context, media)
                            context.startActivity(Intent(context, VixsrcPlayerActivity::class.java).apply {\n                                putExtra(VixsrcPlayerActivity.EXTRA_ID, id)\n                                putExtra(VixsrcPlayerActivity.EXTRA_TYPE, type)\n                                putExtra(VixsrcPlayerActivity.EXTRA_SEASON, selectedSeason)\n                                putExtra(VixsrcPlayerActivity.EXTRA_EPISODE, episode.episode_number)\n                            })
                        }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (episode.still_path != null) AsyncImage("https://image.tmdb.org/t/p/w300" + episode.still_path, null, Modifier.width(112.dp).height(66.dp).background(Color.DarkGray, RoundedCornerShape(8.dp)))
                        else Box(Modifier.width(112.dp).height(66.dp).background(Color(0xFF252A40), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, null, tint = Color.White) }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("E" + episode.episode_number + " · " + episode.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                            Text(episode.air_date.orEmpty(), color = Color(0xFF9BA1B8), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
