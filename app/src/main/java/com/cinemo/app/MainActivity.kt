package com.cinemo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Violet, selectedTextColor = Color.White, indicatorColor = Color(0xFF292344), unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().background(Ink).padding(padding).padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CINEMO", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("YOUR ENTERTAINMENT UNIVERSE", color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
                    }
                    IconButton(onClick = { selected = "Search" }) { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White) }
                }
                if (selected == "Home") {
                    Text("Welcome back", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    FeaturedBanner()
                    Spacer(Modifier.height(24.dp))
                    ContentRail("Trending Movies", listOf("The Last Horizon", "Midnight Run", "Beyond Earth", "Silent City"))
                    ContentRail("Popular Series", listOf("The Hidden Code", "Dark Avenue", "North Star", "The Crowned"))
                    ContentRail("Popular Anime", listOf("Sky Warriors", "Spirit Realm", "Neon Legends", "Moon Blade"))
                } else {
                    Text(selected, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Discover your next favourite.", color = Muted)
                    Spacer(Modifier.height(20.dp))
                    ContentRail("Popular in $selected", listOf("Featured title", "New release", "Editor's pick", "Top rated"))
                }
            }
        }
    }
}

@Composable
private fun FeaturedBanner() {
    Box(Modifier.fillMaxWidth().height(205.dp).background(Brush.linearGradient(listOf(Color(0xFF433078), Color(0xFF171A2B), Color(0xFF222B4B))), RoundedCornerShape(24.dp)).padding(20.dp), contentAlignment = Alignment.BottomStart) {
        Column {
            Text("CINEMO ORIGINAL", color = Color(0xFFC4B5FD), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Stories that stay\nwith you.", color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.background(Violet, RoundedCornerShape(30.dp)).clickable { }.padding(horizontal = 16.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Text("Explore now", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ContentRail(title: String, titles: List<String>) {
    Column(Modifier.padding(bottom = 20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("See all", color = Violet, fontSize = 11.sp)
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            items(titles) { name ->
                Column(Modifier.width(112.dp)) {
                    Box(Modifier.fillMaxWidth().height(145.dp).background(Brush.linearGradient(listOf(Color(0xFF343957), Color(0xFF1B2035))), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFF777F9F), modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("Featured", color = Muted, fontSize = 9.sp)
                }
            }
        }
    }
}
