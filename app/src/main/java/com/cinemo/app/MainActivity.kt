package com.cinemo.app

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import kotlinx.coroutines.delay
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemo.app.data.tmdb.TmdbClient
import com.cinemo.app.data.tmdb.TmdbMedia
import com.cinemo.app.data.tmdb.TmdbRepository
import com.cinemo.app.data.sources.SourceRegistry
import com.cinemo.app.data.sources.SourceState

private val Ink = Color(0xFF090B16)
private val Violet = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9BA1B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CinemoApp() }
    }
}

@Composable
fun CinemoApp() {
    var selected by remember { mutableStateOf("Home") }
    var movies by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var series by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var anime by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var categoryItems by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var searchLoading by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    val repository = remember { TmdbRepository() }
    val context = LocalContext.current

    LaunchedEffect(selected) {
        if (!TmdbClient.isConfigured()) {
            loadError = "TMDB token সেট করা হয়নি। TMDB_SETUP.md দেখো।"
            return@LaunchedEffect
        }
        loading = true
        loadError = null
        try {
            when (selected) {
                "Home" -> {
                    movies = repository.homeMovies().results
                    series = repository.homeSeries().results
                    anime = repository.homeAnime()
                }
                "Movies" -> categoryItems = repository.movies().results
                "Series" -> categoryItems = repository.series().results
                "Anime" -> categoryItems = repository.animeSeries().results + repository.animeMovies().results
            }
        } catch (error: Exception) {
            loadError = error.localizedMessage ?: "TMDB থেকে তথ্য আনা যায়নি।"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(selected, searchQuery) {
        if (selected == "Search" && searchQuery.trim().length >= 2 && TmdbClient.isConfigured()) {
            delay(400)
            searchLoading = true
            try {
                val query = searchQuery.trim()
                val movieResults = repository.searchMovies(query).results
                val seriesResults = repository.searchSeries(query).results
                searchResults = (movieResults + seriesResults).distinctBy { it.id to it.media_type }
            } catch (error: Exception) {
                loadError = error.localizedMessage ?: "Search failed."
            } finally { searchLoading = false }
        } else if (selected == "Search") { searchResults = emptyList() }
    }

    val tabs = listOf("Home", "Movies", "Series", "Anime", "Profile")
    val icons = listOf(Icons.Default.Home, Icons.Default.Movie, Icons.Default.Tv, Icons.Default.AutoAwesome, Icons.Default.Person)

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Color(0xFF171A2B), primary = Violet, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111426)) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Icon(icons[index], contentDescription = tab) },
                            label = { Text(tab, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Violet,
                                selectedTextColor = Color.White,
                                indicatorColor = Color(0xFF292344),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().background(Ink).padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CINEMO", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("YOUR ENTERTAINMENT UNIVERSE", color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
                    }
                    IconButton(onClick = { selected = "Search" }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    }
                }

                when (selected) {
                    "Home" -> {
                        Text("Welcome back", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        FeaturedBanner(onPlayClick = { context.startActivity(Intent(context, PlayerActivity::class.java)) })
                        Spacer(Modifier.height(24.dp))
                        if (loading && movies.isEmpty()) CircularProgressIndicator(color = Violet)
                        loadError?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 12.sp) }
                        ContentRail("Trending Movies", movies)
                        ContentRail("Popular Series", series)
                        ContentRail("Popular Anime", anime)
                    }
                    "Movies", "Series", "Anime" -> {
                        Text(selected, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Discover your next favourite.", color = Muted)
                        Spacer(Modifier.height(12.dp))
                        if (loading) CircularProgressIndicator(color = Violet)
                        loadError?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 12.sp) }
                        ContentRail("Popular $selected", categoryItems)
                    }
                    "Profile" -> {
                        Text("About Cinemo", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Text("Cinemo · Your Entertainment Universe", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(16.dp))
                        Text("Credits", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("This product uses the TMDB API but is not endorsed or certified by TMDB.", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("TMDB logo attribution asset will be placed here before public release.", color = Muted, fontSize = 10.sp)
                        Spacer(Modifier.height(24.dp))
                        Text("CONTENT SOURCE STATUS", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Only verified services are enabled. Other providers remain disabled until their API format and usage permission are confirmed.", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(12.dp))
                        SourceRegistry.sources.forEach { source ->
                            val status = when (source.state) {
                                SourceState.METADATA_ONLY -> "Metadata ready"
                                SourceState.READY_FOR_ADAPTER -> "Ready"
                                SourceState.NEEDS_ENDPOINT_SCHEMA -> "Needs verification"
                                SourceState.SUBTITLE_ONLY -> "Subtitle only"
                            }
                            val statusColor = when (source.state) {
                                SourceState.METADATA_ONLY, SourceState.READY_FOR_ADAPTER -> Color(0xFF7DD3A7)
                                SourceState.SUBTITLE_ONLY -> Color(0xFFF4C879)
                                SourceState.NEEDS_ENDPOINT_SCHEMA -> Color(0xFFFFA0A0)
                            }
                            Column(
                                Modifier.fillMaxWidth().padding(vertical = 5.dp)
                                    .background(Color(0xFF171A2B), RoundedCornerShape(14.dp))
                                    .padding(13.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(source.label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(source.notes, color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                    "Search" -> {
                        Text("Search", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Movies or series name…", color = Muted) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF343A55),
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Violet
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        if (!TmdbClient.isConfigured()) Text("TMDB token সেট করা হয়নি।", color = Color(0xFFFF9A9A))
                        if (searchLoading) CircularProgressIndicator(color = Violet)
                        if (searchQuery.trim().length < 2) Text("কমপক্ষে ২টি অক্ষর লিখে সার্চ করো।", color = Muted)
                        if (searchResults.isNotEmpty()) ContentRail("Search results", searchResults)
                        if (searchQuery.trim().length >= 2 && !searchLoading && searchResults.isEmpty()) Text("কোনো ফলাফল পাওয়া যায়নি।", color = Muted)
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun FeaturedBanner(onPlayClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(205.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF433078), Color(0xFF171A2B), Color(0xFF222B4B))), RoundedCornerShape(24.dp))
            .padding(20.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Column {
            Text("CINEMO ORIGINAL", color = Color(0xFFC4B5FD), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Stories that stay\nwith you.", color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.background(Violet, RoundedCornerShape(30.dp)).clickable { onPlayClick() }.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Text("Open Player", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ContentRail(title: String, items: List<TmdbMedia>) {
    Column(Modifier.padding(bottom = 20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("See all", color = Violet, fontSize = 11.sp)
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            items(items) { media ->
                Column(Modifier.width(112.dp)) {
                    Box(
                        Modifier.fillMaxWidth().height(145.dp)
                            .background(Color(0xFF1B2035), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = media.posterUrl,
                            contentDescription = media.displayTitle,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (media.posterUrl == null) Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFF777F9F))
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(media.displayTitle, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(media.year.ifBlank { " " }, color = Muted, fontSize = 9.sp)
                }
            }
        }
    }
}
