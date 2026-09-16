package com.example

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults



import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.TrackSelectionOverride

import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.UploadFile
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.core.content.res.ResourcesCompat
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.common.MimeTypes
import androidx.media3.common.C
import android.widget.TextView
import android.view.View
import android.view.ViewGroup.MarginLayoutParams
import android.content.Context
import android.media.AudioManager
import android.view.MotionEvent
import kotlin.math.abs
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect
import java.io.File
import java.util.zip.ZipInputStream
import androidx.compose.material3.Text
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment

fun formatVideoTitle(rawTitle: String): String {
    var title = rawTitle
    if (title.contains(".")) {
        title = title.substringBeforeLast(".")
    }
    title = title.replace(".", " ").replace("_", " ").trim()
    
    val yearRegex = Regex("""\(?(20\d{2}|19\d{2})\)?""")
    val sxxExxRegex = Regex("""S(\d{1,2})\s*E(\d{1,2})(?:\s*[-_]\s*E?(\d{1,2})|\s+E(\d{1,2}))?""", RegexOption.IGNORE_CASE)
    val exxRegex = Regex("""E(\d{1,2})(?:\s*[-_]\s*E?(\d{1,2})|\s+E(\d{1,2}))?""", RegexOption.IGNORE_CASE)
    val seasonRegex = Regex("""Season\s*(\d{1,2})""", RegexOption.IGNORE_CASE)
    val completeRegex = Regex("""Complete""", RegexOption.IGNORE_CASE)
    val qualityRegex = Regex("""(720p|1080p|480p|360p|2160p|4K)""", RegexOption.IGNORE_CASE)
    
    val yearMatch = yearRegex.find(title)
    
    var baseName = ""
    var afterName = title
    var year = ""
    
    if (yearMatch != null) {
        year = yearMatch.groupValues[1]
        baseName = title.substring(0, yearMatch.range.first).trim()
        afterName = title.substring(yearMatch.range.last + 1).trim()
    } else {
        val firstMatch = listOfNotNull(
            sxxExxRegex.find(title),
            exxRegex.find(title),
            seasonRegex.find(title),
            qualityRegex.find(title)
        ).minByOrNull { it.range.first }
        
        if (firstMatch != null) {
            baseName = title.substring(0, firstMatch.range.first).trim()
            afterName = title.substring(firstMatch.range.first).trim()
        } else {
            baseName = title
            afterName = ""
        }
    }
    
    baseName = baseName.trim(' ', '-', '(', '[')
    baseName = baseName.split(" ").filter { it.isNotEmpty() }.joinToString(" ") { 
        it.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } 
    }
    
    var episodeStr = ""
    val sMatch = sxxExxRegex.find(afterName)
    val eMatch = exxRegex.find(afterName)
    val seasonMatch = seasonRegex.find(afterName)
    val isComplete = completeRegex.containsMatchIn(afterName)
    
    if (sMatch != null && (eMatch == null || sMatch.range.first <= eMatch.range.first)) {
        val season = sMatch.groupValues[1].padStart(2, '0')
        val ep1 = sMatch.groupValues[2].padStart(2, '0')
        val ep2 = sMatch.groupValues.getOrNull(3)?.takeIf { it.isNotEmpty() } ?: sMatch.groupValues.getOrNull(4)?.takeIf { it.isNotEmpty() }
        
        episodeStr = "S$season E$ep1"
        if (ep2 != null) {
            episodeStr += "-E${ep2.padStart(2, '0')}"
        }
    } else if (eMatch != null && (seasonMatch == null || eMatch.range.first < seasonMatch.range.first)) {
        val ep1 = eMatch.groupValues[1].padStart(2, '0')
        val ep2 = eMatch.groupValues.getOrNull(2)?.takeIf { it.isNotEmpty() } ?: eMatch.groupValues.getOrNull(3)?.takeIf { it.isNotEmpty() }
        
        var season = "01"
        if (seasonMatch != null) {
            season = seasonMatch.groupValues[1].padStart(2, '0')
        }
        
        episodeStr = "S$season E$ep1"
        if (ep2 != null) {
            episodeStr += "-E${ep2.padStart(2, '0')}"
        }
    } else if (seasonMatch != null) {
        val season = seasonMatch.groupValues[1].padStart(2, '0')
        episodeStr = "S$season"
        if (isComplete) {
            episodeStr += " Complete"
        }
    }
    
    var qualityStr = ""
    val qMatch = qualityRegex.find(afterName)
    if (qMatch != null) {
        qualityStr = qMatch.groupValues[1].lowercase()
    }
    
    val parts = mutableListOf<String>()
    if (baseName.isNotEmpty()) parts.add(baseName)
    if (year.isNotEmpty()) parts.add("($year)")
    if (episodeStr.isNotEmpty()) parts.add(episodeStr)
    if (qualityStr.isNotEmpty()) parts.add(qualityStr)
    
    if (parts.isEmpty()) return rawTitle
    return parts.joinToString(" ")
}

@kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(videoUrl: String, onNavigateBack: () -> Unit) {
    var audioMenuExpanded by remember { mutableStateOf(false) }
    var subtitleMenuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as? Activity
    
    var isControllerVisible by remember { mutableStateOf(true) }
    var resizeModeState by remember { mutableStateOf(androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    
    var isSwipingState by remember { mutableStateOf(false) }
    var swipeIsVolumeState by remember { mutableStateOf(false) }
    var swipeProgressState by remember { mutableStateOf(0f) }
    
    var seekFeedbackText by remember { mutableStateOf("") }
    var seekFeedbackVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(seekFeedbackVisible) {
        if (seekFeedbackVisible) {
            kotlinx.coroutines.delay(800)
            seekFeedbackVisible = false
        }
    }

    val subtitleConfigurations = remember {
        context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
            ?.listFiles()
            ?.filter { it.extension.lowercase() == "srt" || it.extension.lowercase() == "vtt" }
            ?.map { file ->
                val mimeType = if (file.extension.lowercase() == "vtt") MimeTypes.TEXT_VTT else MimeTypes.APPLICATION_SUBRIP
                MediaItem.SubtitleConfiguration.Builder(android.net.Uri.fromFile(file))
                    .setMimeType(mimeType)
                    .setLanguage("en")
                    .setLabel(file.nameWithoutExtension)
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()
            } ?: emptyList()
    }
    
    val exoPlayer = remember {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15000, 50000, 2500, 5000)
            .build()
            
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 13; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            
        val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(context, httpDataSourceFactory)
            
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        
        val renderersFactory = DefaultRenderersFactory(context).apply {
            setEnableDecoderFallback(true)
        }

        ExoPlayer.Builder(context)
            .setRenderersFactory(renderersFactory)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .setSeekBackIncrementMs(10000)
            .setSeekForwardIncrementMs(10000)
            .build()
    }
    
    androidx.compose.runtime.LaunchedEffect(videoUrl) {
        val mediaItemBuilder = MediaItem.Builder().setUri(videoUrl)
        if (subtitleConfigurations.isNotEmpty()) {
            mediaItemBuilder.setSubtitleConfigurations(subtitleConfigurations)
        }
        val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
        val savedPos = prefs.getLong(videoUrl, 0L)
        exoPlayer.setMediaItem(mediaItemBuilder.build())
        if (savedPos > 0) exoPlayer.seekTo(savedPos)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    val playerListener = remember {
        object : androidx.media3.common.Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        
        exoPlayer.addListener(playerListener)
        
        var originalCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
        activity?.window?.let { window ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                originalCutoutMode = window.attributes.layoutInDisplayCutoutMode
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        onDispose {
            exoPlayer.removeListener(playerListener)
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            exoPlayer.release()
            activity?.requestedOrientation = originalOrientation
            activity?.window?.let { window ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode = originalCutoutMode
                    }
                }
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                object : PlayerView(ctx) {
                    override fun setSystemUiVisibility(visibility: Int) {
                        // Ignore legacy system UI changes to prevent ExoPlayer from showing nav bar
                    }
                }.apply {
                    findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.let { bottomBar ->
                        val gd = android.graphics.drawable.GradientDrawable(
                            android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
                            intArrayOf(0xCC000000.toInt(), 0x00000000)
                        )
                        bottomBar.background = gd
                    }
                    player = exoPlayer
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = true
                    setShowSubtitleButton(true)
                    setShowNextButton(false)
                    setShowPreviousButton(false)
                    setShowFastForwardButton(true)
                    setShowRewindButton(true)
                    controllerAutoShow = true
                    controllerShowTimeoutMs = 3000
                    try { javaClass.getMethod("setControllerAnimationEnabled", Boolean::class.javaPrimitiveType).invoke(this, false) } catch (e: Exception) {}
                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        isControllerVisible = visibility == View.VISIBLE
                        if (visibility == View.GONE) {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.GONE
                        } else {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.VISIBLE
                        }
                    })
                    
                    // We remove PlayerView's internal system UI visibility changes
                    // by setting an empty listener for system UI visibility, or resetting it.
                    setOnSystemUiVisibilityChangeListener {
                        val window = (context as? android.app.Activity)?.window ?: (ctx as? android.app.Activity)?.window
                        if (window != null) {
                            val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                            insetsController.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                        }
                    }

                    try {
                        val typeface = ResourcesCompat.getFont(context, R.font.jost_bold)
                        typeface?.let { font ->
                            val captionStyle = CaptionStyleCompat(
                                android.graphics.Color.WHITE,
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                                CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                                android.graphics.Color.BLACK,
                                font
                            )
                            subtitleView?.setStyle(captionStyle)
                            findViewById<TextView>(androidx.media3.ui.R.id.exo_position)?.typeface = font
                            findViewById<TextView>(androidx.media3.ui.R.id.exo_duration)?.typeface = font
                        }
                    } catch (e: Exception) {}

                    val playPauseButton = findViewById<View>(androidx.media3.ui.R.id.exo_play_pause)
                    val rewButton = findViewById<View>(androidx.media3.ui.R.id.exo_rew)
                    val fwdButton = findViewById<View>(androidx.media3.ui.R.id.exo_ffwd)
                    val rewAmountButton = findViewById<View>(androidx.media3.ui.R.id.exo_rew_with_amount)
                    val fwdAmountButton = findViewById<View>(androidx.media3.ui.R.id.exo_ffwd_with_amount)
                    
                    
                    val subtitleButton = findViewById<View>(androidx.media3.ui.R.id.exo_subtitle)
                    subtitleButton?.visibility = View.GONE
                    val settingsButton = findViewById<View>(androidx.media3.ui.R.id.exo_settings)
                    settingsButton?.visibility = View.GONE

                    
                    val fullscreenButton = findViewById<View>(androidx.media3.ui.R.id.exo_fullscreen)

                    listOf(playPauseButton, rewButton, fwdButton, rewAmountButton, fwdAmountButton, subtitleButton, settingsButton, fullscreenButton).forEach { btn ->
                        btn?.scaleX = 1.15f
                        btn?.scaleY = 1.15f
                    }

                    val spacingPx = 56
                    listOf(rewButton, rewAmountButton).forEach { btn ->
                        (btn?.layoutParams as? MarginLayoutParams)?.apply {
                            marginEnd = spacingPx
                        }
                    }
                    listOf(fwdButton, fwdAmountButton).forEach { btn ->
                        (btn?.layoutParams as? MarginLayoutParams)?.apply {
                            marginStart = spacingPx
                        }
                    }

                    var startY = 0f
                    var startBrightness = -1f
                    var startVolume = 0
                    
                    var lastTapTime = 0L
                    var tapCount = 0
                    
                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    
                    setOnTouchListener { view, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                isSwipingState = false
                                startY = event.y
                                startBrightness = activity?.window?.attributes?.screenBrightness ?: -1f
                                startVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                swipeIsVolumeState = event.x > view.width / 2f
                                
                                val currentTime = System.currentTimeMillis()
                                if (currentTime - lastTapTime < 300) {
                                    tapCount++
                                    if (tapCount == 2) {
                                        val isRightSide = event.x > view.width / 2f
                                        val seekPosition = if (isRightSide) {
                                            (exoPlayer.currentPosition + 10000).coerceAtMost(exoPlayer.duration)
                                        } else {
                                            (exoPlayer.currentPosition - 10000).coerceAtLeast(0)
                                        }
                                        exoPlayer.seekTo(seekPosition)
                                        
                                        seekFeedbackText = if (isRightSide) "+10s" else "-10s"
                                        seekFeedbackVisible = true
                                        
                                        (view as? androidx.media3.ui.PlayerView)?.hideController()
                                        
                                        tapCount = 0
                                        return@setOnTouchListener true
                                    }
                                } else {
                                    tapCount = 1
                                }
                                lastTapTime = currentTime
                                
                                false
                            }
                            MotionEvent.ACTION_MOVE -> {
                                val deltaY = event.y - startY
                                if (!isSwipingState && abs(deltaY) > 50) {
                                    isSwipingState = true
                                    tapCount = 0
                                    hideController()
                                }
                                
                                if (isSwipingState) {
                                    val deltaNormalized = -deltaY / view.height
                                    if (swipeIsVolumeState) {
                                        val volumeDelta = (deltaNormalized * maxVolume * 2).toInt()
                                        val newVolume = (startVolume + volumeDelta).coerceIn(0, maxVolume)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVolume, 0)
                                        swipeProgressState = newVolume.toFloat() / maxVolume
                                    } else {
                                        var currentBrightness = startBrightness
                                        if (currentBrightness < 0) {
                                            currentBrightness = 0.5f
                                        }
                                        val newBrightness = (currentBrightness + deltaNormalized * 2).coerceIn(0f, 1f)
                                        activity?.window?.let { window ->
                                            val lp = window.attributes
                                            lp.screenBrightness = newBrightness
                                            window.attributes = lp
                                        }
                                        swipeProgressState = newBrightness
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                if (isSwipingState) {
                                    isSwipingState = false
                                    true
                                } else {
                                    false
                                }
                            }
                            else -> false
                        }
                    }
                }
            },
            update = { playerView ->
                playerView.resizeMode = resizeModeState
            }
        )
        
        androidx.compose.animation.AnimatedVisibility(
            visible = isControllerVisible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color(0xAA000000), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                
                
                // Add Subtitle Picker
                val subtitlePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                    if (uri != null) {
                        try {
                            // Copy to local app storage to use as file
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val extension = context.contentResolver.getType(uri)?.let { 
                                android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(it) 
                            } ?: "srt"
                            val file = java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS), "custom_subtitle_${System.currentTimeMillis()}.$extension")
                            val outputStream = java.io.FileOutputStream(file)
                            inputStream?.copyTo(outputStream)
                            inputStream?.close()
                            outputStream.close()
                            android.widget.Toast.makeText(context, "Subtitle loaded. Please restart video.", android.widget.Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(context, "Error loading subtitle: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                
                IconButton(onClick = { subtitlePickerLauncher.launch("*/*") }) {
                    Icon(Icons.Filled.UploadFile, contentDescription = "Load Subtitle", tint = Color.White)
                }

                IconButton(onClick = { subtitleMenuExpanded = true }) {
                    Icon(Icons.Filled.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                }

                IconButton(onClick = { audioMenuExpanded = true }) {
                    Icon(Icons.Filled.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
                }

                IconButton(onClick = {
                    resizeModeState = when (resizeModeState) {
                        androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
                        else -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                }) {
                    Icon(Icons.Filled.Fullscreen, contentDescription = "Aspect Ratio", tint = Color.White)
                }
            }
        }
        
        androidx.compose.animation.AnimatedVisibility(
            visible = isSwipingState,
            modifier = Modifier.align(Alignment.Center),
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(Color(0x88000000), RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                val icon = if (swipeIsVolumeState) Icons.Default.VolumeUp else Icons.Default.BrightnessHigh
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { swipeProgressState },
                    color = Color.Red,
                    trackColor = Color.DarkGray,
                    modifier = Modifier.width(120.dp).height(8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("${(swipeProgressState * 100).toInt()}%", color = Color.White)
            }
        }
        
        androidx.compose.animation.AnimatedVisibility(
            visible = seekFeedbackVisible,
            modifier = Modifier.align(Alignment.Center),
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(seekFeedbackText, color = Color.White, fontSize = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }

    if (subtitleMenuExpanded) {
        ModalBottomSheet(
            onDismissRequest = { subtitleMenuExpanded = false },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Icon(Icons.Filled.Subtitles, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Subtitles",
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                    )
                }
                HorizontalDivider(color = Color(0xFF333333), thickness = 1.dp)
                LazyColumn {
                    val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                    
                    item {
                        val isTurnedOff = textGroups.all { group ->
                            (0 until group.length).none { group.isTrackSelected(it) }
                        }
                        ListItem(
                            headlineContent = { Text("Turn Off", color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium) },
                            trailingContent = { if (isTurnedOff) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                    .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                                    .build()
                                subtitleMenuExpanded = false
                            }.padding(horizontal = 8.dp)
                        )
                    }

                    textGroups.forEach { group ->
                        items(group.length) { i ->
                            val format = group.mediaTrackGroup.getFormat(i)
                            val isSelected = group.isTrackSelected(i)
                            val langCode = format.language
                            val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                            } else {
                                "Subtitle ${i + 1}"
                            }
                            
                            val desc = getSubtitleTrackDescription(format)
                            
                            ListItem(
                                headlineContent = { Text(name, color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium) },
                                supportingContent = { if (desc.isNotEmpty()) Text(desc, color = Color.LightGray, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) },
                                trailingContent = { if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(i)))
                                        .build()
                                    subtitleMenuExpanded = false
                                }.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (audioMenuExpanded) {
        ModalBottomSheet(
            onDismissRequest = { audioMenuExpanded = false },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Icon(Icons.Filled.Audiotrack, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Audio Tracks",
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                    )
                }
                HorizontalDivider(color = Color(0xFF333333), thickness = 1.dp)
                LazyColumn {
                    val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                    if (audioGroups.isEmpty()) {
                        item {
                            ListItem(
                                headlineContent = { Text("Default Audio", color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium) },
                                trailingContent = { Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { audioMenuExpanded = false }.padding(horizontal = 8.dp)
                            )
                        }
                    }
                    audioGroups.forEach { group ->
                        items(group.length) { i ->
                            val format = group.mediaTrackGroup.getFormat(i)
                            val isSelected = group.isTrackSelected(i)
                            val langCode = format.language
                            val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                            } else {
                                "Audio ${i + 1}"
                            }
                            
                            val desc = getAudioTrackDescription(format)
                            
                            ListItem(
                                headlineContent = { Text(name, color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium) },
                                supportingContent = { if (desc.isNotEmpty()) Text(desc, color = Color.LightGray, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) },
                                trailingContent = { if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(i)))
                                        .build()
                                    audioMenuExpanded = false
                                }.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
