package com.example.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import com.example.ui.theme.*
import androidx.compose.ui.focus.*
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.*
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerView(
    url: String,
    title: String,
    isLive: Boolean = false,
    userAgent: String = "Mozilla/5.0 (Linux; Android) LoopIPTV/2.4",
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    // Force Landscape orientation and Immersive System Bars
    DisposableEffect(activity) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        try {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } catch (e: Exception) {
            android.util.Log.e("VideoPlayerView", "Failed to request landscape orientation", e)
        }

        val window = activity?.window
        if (window != null) {
            try {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } catch (e: Exception) {
                android.util.Log.e("VideoPlayerView", "Failed to hide system bars", e)
            }
        }

        onDispose {
            try {
                activity?.requestedOrientation = originalOrientation
            } catch (e: Exception) {
                // Ignore orientation restore crash if activity is finishing
            }
            if (window != null) {
                try {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.show(WindowInsetsCompat.Type.systemBars())
                } catch (e: Exception) {
                    // Ignore window/insets controller interaction crash if activity is finishing
                }
            }
        }
    }

    var isPlaying by remember { mutableStateOf(true) }
    val hasTvMode = remember {
        context.getSharedPreferences("loop_live_tv_prefs", android.content.Context.MODE_PRIVATE)
            .getString("device_type", "phone") == "tv"
    }
    var resizeMode by remember {
        mutableStateOf(
            if (hasTvMode) AspectRatioFrameLayout.RESIZE_MODE_FILL
            else AspectRatioFrameLayout.RESIZE_MODE_FIT
        )
    }
    var showControls by remember { mutableStateOf(true) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var isLoading by remember { mutableStateOf(true) }

    // Real dynamic video dimensions resolved from current codec stream
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }

    // Error retry counter for seamless playback
    var retryCount by remember { mutableIntStateOf(0) }
    val maxRetries = 12

    // Advanced controls: Lock Screen and Custom Speed
    var isLocked by remember { mutableStateOf(false) }
    var videoSpeed by remember { mutableFloatStateOf(1.0f) }

    // Custom LoadControl optimized for instant launch (Super Fast Playback Start)
    val loadControl = remember {
        androidx.media3.exoplayer.DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                1000, // minBufferMs
                3000, // maxBufferMs
                400,  // bufferForPlaybackMs
                800   // bufferForPlaybackAfterRebufferMs
            )
            .build()
    }

    // Initialize ExoPlayer with robust dynamic HTTP data sources & options
    val exoPlayer = remember {
        val dataSourceFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
            .setUserAgent(userAgent)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8000)
            .setReadTimeoutMs(12000)

        val mediaSourceFactory = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(context)
            .setDataSourceFactory(dataSourceFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .build().apply {
                playWhenReady = true
            }
    }

    // Effect to update media source
    LaunchedEffect(url, userAgent) {
        isLoading = true
        videoWidth = 0
        videoHeight = 0
        retryCount = 0
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    // Set speed on active exoplayer player
    LaunchedEffect(videoSpeed) {
        exoPlayer.setPlaybackSpeed(videoSpeed)
    }

    // Track Player events
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlayingChanged: Boolean) {
                isPlaying = isPlayingChanged
            }

            override fun onPlaybackStateChanged(state: Int) {
                isLoading = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    duration = exoPlayer.duration
                    retryCount = 0 // Reset error retries on active successful stream
                }
            }

            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                isLoading = true
                android.util.Log.e("VideoPlayerView", "Playback Error: ${error.message}", error)
                
                // Continuous, non-breakable streaming logic: auto-retry with last known properties
                if (retryCount < maxRetries) {
                    retryCount++
                    val currentPos = try { exoPlayer.currentPosition } catch(e: Exception) { 0L }
                    android.util.Log.d("VideoPlayerView", "Automatically reconnecting stream. Attempt ($retryCount/$maxRetries). Target pos: $currentPos")
                    
                    try {
                        exoPlayer.setMediaItem(MediaItem.fromUri(url))
                        exoPlayer.prepare()
                        if (!isLive && currentPos > 0) {
                            exoPlayer.seekTo(currentPos)
                        }
                        exoPlayer.play()
                    } catch (e: Exception) {
                        android.util.Log.e("VideoPlayerView", "Failed to recreate connection on retry", e)
                    }
                } else {
                    isLoading = false
                    android.util.Log.e("VideoPlayerView", "Max connection attempts configuration limits exceeded.")
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            try {
                playerViewRef?.player = null
            } catch (e: Exception) {
                // Ignore
            }
            try {
                exoPlayer.stop()
            } catch (e: Exception) {
                // Ignore stop error
            }
            exoPlayer.release()
        }
    }

    // Coroutine to poll position and auto-hide controls after 4 seconds of inactivity
    LaunchedEffect(showControls, isPlaying) {
        if (showControls) {
            delay(4000)
            if (isPlaying) {
                showControls = false
            }
        }
    }

    // Coroutine to update progress
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            try {
                currentPosition = exoPlayer.currentPosition
            } catch (e: Exception) {
                break
            }
            delay(1000)
        }
    }

    val focusRequester = remember { FocusRequester() }
    val prefs = remember {
        context.getSharedPreferences("loop_live_tv_prefs", android.content.Context.MODE_PRIVATE)
    }
    val mappedPrev = remember { prefs.getInt("key_prev_channel", 19) }
    val mappedNext = remember { prefs.getInt("key_next_channel", 20) }
    val mappedPlay = remember { prefs.getInt("key_play_pause", 23) }
    val mappedInfo = remember { prefs.getInt("key_info_overlay", 82) }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (e: Exception) {
            // Focus requests might fail if layout is not fully attached
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    val keyCode = keyEvent.nativeKeyEvent.keyCode
                    when (keyCode) {
                        mappedPlay -> {
                            if (isPlaying) {
                                exoPlayer.pause()
                            } else {
                                exoPlayer.play()
                            }
                            isPlaying = !isPlaying
                            true
                        }
                        mappedInfo -> {
                            showControls = !showControls
                            true
                        }
                        mappedPrev -> {
                            val target = (exoPlayer.currentPosition - 10000).coerceAtLeast(0)
                            exoPlayer.seekTo(target)
                            currentPosition = target
                            Toast.makeText(context, "الرجوع للخلف 10 ثوانٍ ↩️", Toast.LENGTH_SHORT).show()
                            true
                        }
                        mappedNext -> {
                            val target = (exoPlayer.currentPosition + 10000).coerceAtMost(exoPlayer.duration)
                            exoPlayer.seekTo(target)
                            currentPosition = target
                            Toast.makeText(context, "التقديم للأمام 10 ثوانٍ ↪️", Toast.LENGTH_SHORT).show()
                            true
                        }
                        4 -> { // Back
                            onClose()
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showControls = !showControls
            }
    ) {
        // Player View
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false // Disable default control overlays
                    this.player = exoPlayer
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    playerViewRef = this
                }
            },
            update = { playerView ->
                playerView.resizeMode = resizeMode
            },
            onRelease = { playerView ->
                try {
                    playerView.player = null
                } catch (e: Exception) {
                    // Ignore release errors
                }
                playerViewRef = null
            },
            modifier = Modifier.fillMaxSize()
        )

        // Loading Progress Indicator
        if (isLoading) {
            CircularProgressIndicator(
                color = PrimaryLight,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Custom Premium Overlay Controller
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
            ) {
                
                // --- ON-SCREEN LOCK TRIGGER (Far Left sidebar for ergonomic reach) ---
                IconButton(
                    onClick = { isLocked = !isLocked },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 24.dp)
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = "Lock",
                        tint = if (isLocked) PrimaryLight else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (!isLocked) {
                    // --- TOP BAR OPTIONS ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.4e-1f), shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }

                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            maxLines = 1
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            
                            // Dynamic real stream resolution analyzed live or falling back
                            val resolvedResText = when {
                                videoWidth >= 3840 -> "4K Ultra HD 💎"
                                videoWidth >= 1920 -> "Full HD 1080p ⚡"
                                videoWidth >= 1280 -> "HD 720p ⭐"
                                videoWidth > 0 -> "SD ${videoHeight}p 📱"
                                else -> getPlayerResolutionQualifier(title)
                            }
                            
                            Row(
                                modifier = Modifier
                                    .background(Primary.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small)
                                    .border(
                                        1.dp,
                                        Primary.copy(alpha = 0.35f),
                                        MaterialTheme.shapes.small
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HighQuality,
                                    contentDescription = "Res",
                                    tint = PrimaryLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = resolvedResText,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextWhite
                                )
                            }
                            
                            // 1. Playback Speed Selector Toggle
                            Row(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.4f), shape = MaterialTheme.shapes.small)
                                    .clickable {
                                        videoSpeed = when (videoSpeed) {
                                            1.0f -> 1.25f
                                            1.25f -> 1.5f
                                            1.5f -> 2.0f
                                            2.0f -> 0.75f
                                            else -> 1.0f
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = "Speed",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${videoSpeed}x",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }

                            // 2. Dynamic Aspect Ratio Switcher
                            Row(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.4f), shape = MaterialTheme.shapes.small)
                                    .clickable {
                                        resizeMode = when (resizeMode) {
                                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                            AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AspectRatio,
                                    contentDescription = "Aspect",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when (resizeMode) {
                                        AspectRatioFrameLayout.RESIZE_MODE_FIT -> "مناسب (Fit)"
                                        AspectRatioFrameLayout.RESIZE_MODE_FILL -> "تمديد (Fill)"
                                        else -> "تكبير (Zoom)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // --- MID CONSOLE CONTROL PILLS ---
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10000).coerceAtLeast(0)
                                exoPlayer.seekTo(target)
                                currentPosition = target
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.Black.copy(alpha = 0.4f), shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay10,
                                contentDescription = "Rewind",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    exoPlayer.play()
                                }
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .background(Primary, shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "PlayPause",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition + 10000).coerceAtMost(exoPlayer.duration)
                                exoPlayer.seekTo(target)
                                currentPosition = target
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.Black.copy(alpha = 0.4f), shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forward10,
                                contentDescription = "Forward",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // --- BOTTOM SEEK & TIMER PROGRESS BAR (Only visible for non-Live Movies/Series) ---
                    if (!isLive && duration > 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                                .background(Color.Black.copy(alpha = 0.5f), shape = MaterialTheme.shapes.medium)
                                .padding(12.dp)
                        ) {
                            Slider(
                                value = currentPosition.toFloat(),
                                onValueChange = { newValue ->
                                    currentPosition = newValue.toLong()
                                    exoPlayer.seekTo(currentPosition)
                                },
                                valueRange = 0f..duration.toFloat(),
                                colors = SliderDefaults.colors(
                                    activeTrackColor = Primary,
                                    thumbColor = PrimaryLight,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatTime(currentPosition),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = formatTime(duration),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                } else {
                    // --- LOCKED OVERLAY NOTICE CARD ---
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.8f)),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp)
                    ) {
                        Text(
                            text = "تم قفل الشاشة والتحكم لمنع اللمس غير المقصود",
                            color = Color.White.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun getPlayerResolutionQualifier(name: String?): String {
    if (name == null) return "AUTO HD ⭐"
    val lower = name.lowercase()
    return when {
        lower.contains("4k") || lower.contains("uhd") -> "4K Ultra HD 💎"
        lower.contains("fhd") || lower.contains("1080") -> "Full HD 1080p ⚡"
        lower.contains("hd") || lower.contains("720") -> "HD 720p ⭐"
        lower.contains("sd") || lower.contains("480") || lower.contains("360") -> "SD 480p 📱"
        else -> "AUTO HD ⭐"
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val sec = totalSec % 60
    val totalMin = totalSec / 60
    val min = totalMin % 60
    val hours = totalMin / 60
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, min, sec)
    } else {
        String.format("%02d:%02d", min, sec)
    }
}

private fun android.content.Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is android.content.ContextWrapper) {
        if (ctx is Activity) {
            return ctx
        }
        ctx = ctx.baseContext
    }
    return null
}
