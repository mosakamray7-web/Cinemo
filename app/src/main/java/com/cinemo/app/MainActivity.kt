package com.cinemo.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cinemo.app.data.LibraryStore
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
    var categoryPage by remember { mutableIntStateOf(1) }
    var categoryTotalPages by remember { mutableIntStateOf(1) }
    var loadingMore by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var watchlist by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var history by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<TmdbMedia>>(emptyList()) }
    var searchLoading by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var accent by remember { mutableStateOf(Violet) }
    val repository = remember { TmdbRepository() }
    val context = LocalContext.current

    fun openDetails(media: TmdbMedia, fallbackType: String) {
        val type = media.media_type ?: fallbackType
        val intent = Intent(context, DetailsActivity::class.java).apply {
            putExtra(DetailsActivity.EXTRA_ID, media.id)
            putExtra(DetailsActivity.EXTRA_TYPE, type)
            putExtra(DetailsActivity.EXTRA_TITLE, media.displayTitle)
            putExtra(DetailsActivity.EXTRA_POSTER, media.posterUrl)
            putExtra(DetailsActivity.EXTRA_BACKDROP, media.backdropUrl)
            putExtra(DetailsActivity.EXTRA_YEAR, media.year)
            putExtra(DetailsActivity.EXTRA_OVERVIEW, media.overview.orEmpty())
        }
        context.startActivity(intent)
    }

    LaunchedEffect(selected) {
        loadError = null
        when (selected) {
            "Watchlist" -> watchlist = LibraryStore.watchlist(context)
            "History" -> history = LibraryStore.history(context)
        }
        if (!TmdbClient.isConfigured()) {
            if (selected in listOf("Home", "Movies", "Series", "Anime")) loadError = "TMDB token সেট করা হয়নি। TMDB_SETUP.md দেখো।"
            return@LaunchedEffect
        }
        if (selected !in listOf("Home", "Movies", "Series", "Anime")) return@LaunchedEffect
        loading = true
        try {
            when (selected) {
                "Home" -> {
                    movies = repository.homeMovies().results
                    series = repository.homeSeries().results
                    anime = repository.homeAnime()
                }
                "Movies" -> { val page = repository.movies(1); categoryItems = page.results; categoryPage = 1; categoryTotalPages = page.total_pages.coerceAtLeast(1) }
                "Series" -> { val page = repository.series(1); categoryItems = page.results; categoryPage = 1; categoryTotalPages = page.total_pages.coerceAtLeast(1) }
                "Anime" -> categoryItems = repository.animeSeries().results + repository.animeMovies().results
            }
        } catch (error: Exception) {
            loadError = error.localizedMessage ?: "TMDB থেকে তথ্য আনা যায়নি।"
        } finally { loading = false }
    }

    LaunchedEffect(selected, searchQuery) {
        if (selected == "Search" && searchQuery.trim().length >= 2 && TmdbClient.isConfigured()) {
            delay(400)
            searchLoading = true
            try {
                val query = searchQuery.trim()
                val movieResults = repository.searchMovies(query).results.map { it.copy(media_type = "movie") }
                val seriesResults = repository.searchSeries(query).results.map { it.copy(media_type = "tv") }
                searchResults = (movieResults + seriesResults).distinctBy { it.id to it.media_type }
            } catch (error: Exception) {
                loadError = error.localizedMessage ?: "Search failed."
            } finally { searchLoading = false }
        } else if (selected == "Search") searchResults = emptyList()
    }

    val tabs = listOf("Home", "Movies", "Series", "Anime", "Watchlist", "History", "Profile")
    val icons = listOf(Icons.Default.Home, Icons.Default.Movie, Icons.Default.Tv, Icons.Default.AutoAwesome, Icons.Default.Bookmark, Icons.Default.History, Icons.Default.Person)

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Color(0xFF171A2B), primary = accent, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111426)) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Icon(icons[index], contentDescription = tab) },
                            label = { Text(tab, fontSize = 9.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent, selectedTextColor = Color.White,
                                indicatorColor = Color(0xFF292344), unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().background(Ink).padding(padding).padding(horizontal = 18.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CINEMO", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("YOUR ENTERTAINMENT UNIVERSE", color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
                    }
                    IconButton(onClick = { selected = "Search" }) { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White) }
                }

                if (selected == "Movies" || selected == "Series") {
                    Text(selected, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Scroll down to discover more.", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    if (loading && categoryItems.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = accent) }
                    } else {
                        loadError?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 12.sp) }
                        MovieSeriesGrid(
                            items = categoryItems,
                            loadingMore = loadingMore,
                            accent = accent,
                            onItemClick = { openDetails(it, if (selected == "Movies") "movie" else "tv") },
                            onLoadMore = {
                                if (!loadingMore && categoryPage < categoryTotalPages) {
                                    scope.launch {
                                        loadingMore = true
                                        try {
                                            val nextPage = categoryPage + 1
                                            val page = if (selected == "Movies") repository.movies(nextPage) else repository.series(nextPage)
                                            categoryItems = (categoryItems + page.results).distinctBy { it.id }
                                            categoryPage = nextPage
                                            categoryTotalPages = page.total_pages.coerceAtLeast(categoryTotalPages)
                                        } catch (error: Exception) {
                                            loadError = error.localizedMessage ?: "আরও কনটেন্ট লোড করা যায়নি।"
                                        } finally { loadingMore = false }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (selected) {
                    "Home" -> {
                        Text("Welcome back", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        FeaturedBanner(accent = accent, onPlayClick = { context.startActivity(Intent(context, PlayerActivity::class.java)) })
                        Spacer(Modifier.height(24.dp))
                        if (loading && movies.isEmpty()) CircularProgressIndicator(color = accent)
                        loadError?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 12.sp) }
                        ContentRail("Trending Movies", movies, accent) { openDetails(it, "movie") }
                        ContentRail("Popular Series", series, accent) { openDetails(it, "tv") }
                        ContentRail("Popular Anime", anime, accent) { openDetails(it, "tv") }
                    }
                    "Anime" -> {
                        Text(selected, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Discover your next favourite.", color = Muted)
                        Spacer(Modifier.height(12.dp))
                        if (loading) CircularProgressIndicator(color = accent)
                        loadError?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 12.sp) }
                        ContentRail("Popular " + selected, categoryItems, accent) { openDetails(it, "tv") }
                    }
                    "Watchlist" -> {
                        Text("My Watchlist", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Saved on this device", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(16.dp))
                        if (watchlist.isEmpty()) EmptyLibrary("Nothing saved yet", "Open a movie or series and tap Watchlist.")
                        else ContentRail("Saved titles", watchlist, accent) { openDetails(it, it.media_type ?: "movie") }
                    }
                    "History" -> {
                        Text("Watch History", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Recently opened titles", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(16.dp))
                        if (history.isEmpty()) EmptyLibrary("No watch history", "Your opened titles will appear here.")
                        else ContentRail("Recently watched", history, accent) { openDetails(it, it.media_type ?: "movie") }
                    }
                    "Profile" -> {
                        Text("Settings & About", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Text("Appearance", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Choose your accent colour", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf(Violet, Color(0xFF22C55E), Color(0xFFEAB308), Color(0xFF06B6D4), Color(0xFFEC4899)).forEach { color ->
                                Box(Modifier.size(34.dp).background(color, RoundedCornerShape(50)).clickable { accent = color })
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("Cinemo · Your Entertainment Universe", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text("This product uses the TMDB API but is not endorsed or certified by TMDB.", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(24.dp))
                        Text("CONTENT SOURCE STATUS", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("TMDB provides catalogue information only. Video sources stay disabled until their API format and usage permission are confirmed.", color = Muted, fontSize = 11.sp)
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
                            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Color(0xFF171A2B), RoundedCornerShape(14.dp)).padding(13.dp)) {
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
                            value = searchQuery, onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Movies or series name…", color = Muted) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }, singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = Color(0xFF343A55), focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = accent),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        if (!TmdbClient.isConfigured()) Text("TMDB token সেট করা হয়নি।", color = Color(0xFFFF9A9A))
                        if (searchLoading) CircularProgressIndicator(color = accent)
                        if (searchQuery.trim().length < 2) Text("কমপক্ষে ২টি অক্ষর লিখে সার্চ করো।", color = Muted)
                        if (searchResults.isNotEmpty()) ContentRail("Search results", searchResults, accent) { openDetails(it, it.media_type ?: "movie") }
                        if (searchQuery.trim().length >= 2 && !searchLoading && searchResults.isEmpty()) Text("কোনো ফলাফল পাওয়া যায়নি।", color = Muted)
                    }
                }
                Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieSeriesGrid(
    items: List<TmdbMedia>,
    loadingMore: Boolean,
    accent: Color,
    onItemClick: (TmdbMedia) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            items.isNotEmpty() && lastVisible >= items.size - 4
        }
    }
    LaunchedEffect(shouldLoadMore, items.size, loadingMore) {
        if (shouldLoadMore && !loadingMore) onLoadMore()
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        gridItems(items, key = { it.id }) { media ->
            Column(Modifier.fillMaxWidth().clickable { onItemClick(media) }) {
                Box(Modifier.fillMaxWidth().aspectRatio(0.68f).background(Color(0xFF1B2035), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    AsyncImage(model = media.posterUrl, contentDescription = media.displayTitle, modifier = Modifier.fillMaxSize())
                    if (media.posterUrl == null) Icon(Icons.Default.Movie, null, tint = Color(0xFF777F9F))
                }
                Spacer(Modifier.height(7.dp))
                Text(media.displayTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, lineHeight = 15.sp)
                Text(media.year.ifBlank { " " }, color = Muted, fontSize = 10.sp)
            }
        }
        if (loadingMore) {
            item(span = { GridItemSpan(2) }) {
                Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accent)
                }
            }
        }
    }
}

@Composable
private fun EmptyLibrary(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 45.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Bookmarks, null, tint = Muted, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(message, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun FeaturedBanner(accent: Color, onPlayClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(205.dp)
            .background(Brush.linearGradient(listOf(Color(0xFF433078), Color(0xFF171A2B), Color(0xFF222B4B))), RoundedCornerShape(24.dp))
            .padding(20.dp), contentAlignment = Alignment.BottomStart
    ) {
        Column {
            Text("CINEMO ORIGINAL", color = Color(0xFFC4B5FD), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Stories that stay\nwith you.", color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.background(accent, RoundedCornerShape(30.dp)).clickable { onPlayClick() }.padding(horizontal = 16.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Text("Open Player", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ContentRail(title: String, items: List<TmdbMedia>, accent: Color, onItemClick: (TmdbMedia) -> Unit) {
    Column(Modifier.padding(bottom = 20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(items.size.toString() + " titles", color = accent, fontSize = 11.sp)
        }
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) Text("No titles to show yet.", color = Muted, fontSize = 11.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            items(items) { media ->
                Column(Modifier.width(116.dp).clickable { onItemClick(media) }) {
                    Box(Modifier.fillMaxWidth().height(152.dp).background(Color(0xFF1B2035), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                        AsyncImage(model = media.posterUrl, contentDescription = media.displayTitle, modifier = Modifier.fillMaxSize())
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
