package com.cinemo.app

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

private val PlayerBackground = Color(0xFF080A12)
private val PlayerAccent = Color(0xFF8B5CF6)

class PlayerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
        val initialUrl = intent.getStringExtra(EXTRA_STREAM_URL).orEmpty()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = PlayerAccent, background = PlayerBackground, surface = Color(0xFF171A2B))) {
                CinemoPlayerScreen(initialUrl = initialUrl, onBack = { finish() })
            }
        }
    }

    companion object {
        const val EXTRA_STREAM_URL = "com.cinemo.app.EXTRA_STREAM_URL"
    }
}

@Composable
private fun CinemoPlayerScreen(initialUrl: String, onBack: () -> Unit) {
    val context = LocalContext.current
    var url by remember { mutableStateOf(initialUrl) }
    var message by remember { mutableStateOf("Paste a stream URL to start playback.") }
    var isPlaying by remember { mutableStateOf(false) }
    val player = remember(context) { ExoPlayer.Builder(context).build() }
    val exoPlayer = player

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) message = "Playing"
            }
            override fun onPlayerError(error: PlaybackException) {
                message = error.localizedMessage ?: "Playback failed. Check the URL or stream availability."
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    fun startPlayback() {
        val trimmed = url.trim()
        val parsed = Uri.parse(trimmed)
        if ((parsed.scheme != "https" && parsed.scheme != "http") || parsed.host.isNullOrBlank()) {
            message = "Enter a valid HTTP or HTTPS video URL."
            return
        }
        val path = parsed.path.orEmpty().lowercase()
        val mimeType = when {
            path.endsWith(".m3u8") -> MimeTypes.APPLICATION_M3U8
            path.endsWith(".mpd") -> MimeTypes.APPLICATION_MPD
            path.endsWith(".mp4") -> MimeTypes.VIDEO_MP4
            else -> null
        }
        val itemBuilder = MediaItem.Builder().setUri(parsed)
        if (mimeType != null) itemBuilder.setMimeType(mimeType)
        message = "Loading stream…"
        player.setMediaItem(itemBuilder.build())
        player.prepare()
        player.playWhenReady = true
    }

    Column(
        Modifier.fillMaxSize().background(PlayerBackground).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("CINEMO PLAYER", color = Color.White, fontSize = 17.sp)
            Spacer(Modifier.weight(1f))
            Text(if (isPlaying) "PLAYING" else "READY", color = PlayerAccent, fontSize = 10.sp)
        }

        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f).background(Color.Black, RoundedCornerShape(12.dp)),
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    this.player = exoPlayer
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            update = { it.player = exoPlayer }
        )

        Text(message, color = Color(0xFFB9BED0), fontSize = 11.sp)
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("https://example.com/video.m3u8") },
            label = { Text("Video URL") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PlayerAccent,
                unfocusedBorderColor = Color(0xFF41465D),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = PlayerAccent,
                unfocusedLabelColor = Color(0xFFB9BED0),
                cursorColor = PlayerAccent
            ),
            shape = RoundedCornerShape(13.dp)
        )
        Button(
            onClick = { startPlayback() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Play stream")
        }
        Text("Supports HLS (.m3u8), MPEG-DASH (.mpd) and MP4 over HTTP(S).", color = Color(0xFF858BA4), fontSize = 10.sp)
    }
}
