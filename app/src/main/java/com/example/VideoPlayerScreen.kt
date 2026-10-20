package com.example

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mp4.Mp4Extractor
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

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

enum class GestureType {
    Volume, Brightness
}

class GestureOverlayState {
    var visible by mutableStateOf(false)
    var type by mutableStateOf(GestureType.Volume)
    var percent by mutableIntStateOf(0)
    var fraction by mutableFloatStateOf(0f)
}

@kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
fun VideoPlayerScreen(videoUrl: String, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    
    val globalPrefs = remember { context.getSharedPreferences("PlayerGlobalPreferences", Context.MODE_PRIVATE) }
    val initialBrightness = remember { globalPrefs.getFloat("global_player_brightness", 0.5f).coerceIn(0.01f, 1.0f) }
    
    var isControllerVisible by remember { mutableStateOf(true) }
    var resizeModeState by remember { mutableStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    
    // Fully isolated gesture overlay state (zero parent recompositions during touch drags)
    val gestureOverlayState = remember { GestureOverlayState() }
    
    var playerBrightness by remember { mutableFloatStateOf(initialBrightness) }
    
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    // Subtitle & Audio tracks menu states (prevents auto-hiding while choosing tracks)
    var isSubtitleMenuOpen by remember { mutableStateOf(false) }
    var isAudioMenuOpen by remember { mutableStateOf(false) }
    val isAnyMenuOpen = isSubtitleMenuOpen || isAudioMenuOpen

    var playerViewRef by remember { mutableStateOf<com.example.MyPlayerView?>(null) }

    LaunchedEffect(isAnyMenuOpen) {
        playerViewRef?.let { pView ->
            if (isAnyMenuOpen) {
                pView.controllerShowTimeoutMs = 0
                pView.showController()
            } else {
                pView.controllerShowTimeoutMs = 3000
                pView.showController()
            }
        }
    }

    // Double tap seeking feedback
    var seekFeedbackText by remember { mutableStateOf("") }
    var seekFeedbackVisible by remember { mutableStateOf(false) }
    var seekFeedbackTrigger by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(seekFeedbackTrigger) {
        if (seekFeedbackVisible) {
            kotlinx.coroutines.delay(650)
            seekFeedbackVisible = false
        }
    }

    // Restore saved volume
    LaunchedEffect(Unit) {
        val savedVol = globalPrefs.getInt("global_player_volume", -1)
        if (savedVol in 0..maxVolume) {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, savedVol, 0)
            } catch (_: Exception) {}
        }
    }

    val subtitleConfigurations = remember {
        context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
            ?.listFiles()
            ?.filter { it.extension.lowercase() == "srt" || it.extension.lowercase() == "vtt" }
            ?.map { file ->
                val mimeType = if (file.extension.lowercase() == "vtt") MimeTypes.TEXT_VTT else MimeTypes.APPLICATION_SUBRIP
                MediaItem.SubtitleConfiguration.Builder(Uri.fromFile(file))
                    .setMimeType(mimeType)
                    .setLanguage("en")
                    .setLabel(file.nameWithoutExtension)
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()
            } ?: emptyList()
    }
    
    val exoPlayer = remember {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15000,
                /* maxBufferMs = */ 50000,
                /* bufferForPlaybackMs = */ 500,
                /* bufferForPlaybackAfterRebufferMs = */ 1000
            )
            .setBackBuffer(20000, true)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
            
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 13; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(25000)
            
        val cacheDataSourceFactory = MediaCacheManager.createCacheDataSourceFactory(context, httpDataSourceFactory)
        val dataSourceFactory = DefaultDataSource.Factory(context, cacheDataSourceFactory)
            
        val extractorsFactory = DefaultExtractorsFactory()
            .setConstantBitrateSeekingEnabled(true)
            .setTsExtractorFlags(
                DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES or
                DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS
            )
            .setMp4ExtractorFlags(Mp4Extractor.FLAG_WORKAROUND_IGNORE_EDIT_LISTS)

        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory, extractorsFactory)

        val mediaCodecSelector = MediaCodecSelector { mimeType, requiresSecure, requiresTunneling ->
            val decoders = MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, requiresSecure, requiresTunneling)
            decoders.sortedWith(
                compareByDescending<androidx.media3.exoplayer.mediacodec.MediaCodecInfo> { decoder ->
                    if (decoder.hardwareAccelerated && !decoder.softwareOnly) 3
                    else if (!decoder.softwareOnly && !decoder.name.startsWith("c2.android.", ignoreCase = true) && !decoder.name.startsWith("OMX.google.", ignoreCase = true)) 2
                    else if (decoder.hardwareAccelerated) 1
                    else 0
                }.thenByDescending { decoder ->
                    val hasMain10 = decoder.getProfileLevels()?.any {
                        it.profile == android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10 ||
                        it.profile == android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10HDR10 ||
                        it.profile == android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10HDR10Plus ||
                        it.profile == 4096 ||
                        it.profile == 8192
                    } == true
                    if (hasMain10) 1 else 0
                }.thenByDescending { decoder ->
                    if (decoder.name.contains("qcom", ignoreCase = true) ||
                        decoder.name.contains("exynos", ignoreCase = true) ||
                        decoder.name.contains("mtk", ignoreCase = true) ||
                        decoder.name.contains("qti", ignoreCase = true) ||
                        decoder.name.contains("tensor", ignoreCase = true) ||
                        decoder.name.contains("hisi", ignoreCase = true)) 1 else 0
                }
            )
        }

        val renderersFactory = SafeRenderersFactory(context, mediaCodecSelector)

        val trackSelector = DefaultTrackSelector(context).apply {
            val paramsBuilder = buildUponParameters()
                .setExceedRendererCapabilitiesIfNecessary(true)
                .setExceedVideoConstraintsIfNecessary(true)
                .setAllowVideoMixedMimeTypeAdaptiveness(true)
                .setAllowVideoNonSeamlessAdaptiveness(true)
            
            val savedLang = globalPrefs.getString("global_player_subtitle_lang", null)
            if (savedLang == "off") {
                paramsBuilder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
            } else if (!savedLang.isNullOrEmpty()) {
                paramsBuilder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setPreferredTextLanguage(savedLang)
            }
            setParameters(paramsBuilder)
        }

        ExoPlayer.Builder(context)
            .setRenderersFactory(renderersFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .setSeekBackIncrementMs(10000)
            .setSeekForwardIncrementMs(10000)
            .setSeekParameters(SeekParameters.CLOSEST_SYNC)
            .build().apply {
                setVideoChangeFrameRateStrategy(C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_ONLY_IF_SEAMLESS)
            }
    }
    
    // Tracks state for dropdowns
    var playerTracks by remember { mutableStateOf(exoPlayer.currentTracks) }
    
    LaunchedEffect(videoUrl) {
        val uri = Uri.parse(videoUrl)
        val mediaItemBuilder = MediaItem.Builder().setUri(uri)
        
        val path = uri.path?.lowercase() ?: ""
        val urlLower = videoUrl.lowercase()
        when {
            path.endsWith(".m3u8") || urlLower.contains(".m3u8") -> mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            path.endsWith(".mpd") || urlLower.contains(".mpd") -> mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
            path.endsWith(".mkv") || urlLower.contains(".mkv") -> mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MATROSKA)
            path.endsWith(".webm") || urlLower.contains(".webm") -> mediaItemBuilder.setMimeType(MimeTypes.VIDEO_WEBM)
            path.endsWith(".mp4") || path.endsWith(".m4v") || path.endsWith(".mov") || urlLower.contains(".mp4") -> mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MP4)
            path.endsWith(".ts") || urlLower.contains(".ts") -> mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MP2T)
            path.endsWith(".avi") || urlLower.contains(".avi") -> mediaItemBuilder.setMimeType(MimeTypes.VIDEO_AVI)
            path.endsWith(".flv") || urlLower.contains(".flv") -> mediaItemBuilder.setMimeType(MimeTypes.VIDEO_FLV)
        }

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

    var codecRetryCount by remember { mutableIntStateOf(0) }
    val playerListener = remember {
        object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                playerTracks = tracks
                val savedLang = globalPrefs.getString("global_player_subtitle_lang", null)
                if (savedLang == "off") {
                    if (!exoPlayer.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)) {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                            .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .build()
                    }
                } else if (!savedLang.isNullOrEmpty()) {
                    val textGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                    val hasSelected = textGroups.any { group ->
                        (0 until group.length).any { group.isTrackSelected(it) }
                    }
                    if (!hasSelected && textGroups.isNotEmpty()) {
                        var matchedGroup: Tracks.Group? = null
                        var matchedIndex = -1
                        for (group in textGroups) {
                            for (i in 0 until group.length) {
                                val format = group.mediaTrackGroup.getFormat(i)
                                val lang = format.language ?: ""
                                val label = format.label ?: ""
                                if (lang.equals(savedLang, ignoreCase = true) ||
                                    label.equals(savedLang, ignoreCase = true) ||
                                    (savedLang.length >= 2 && lang.startsWith(savedLang.take(2), ignoreCase = true)) ||
                                    (savedLang.length >= 2 && label.contains(savedLang, ignoreCase = true))) {
                                    matchedGroup = group
                                    matchedIndex = i
                                    break
                                }
                            }
                            if (matchedGroup != null) break
                        }
                        if (matchedGroup != null && matchedIndex >= 0) {
                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                .setOverrideForType(TrackSelectionOverride(matchedGroup.mediaTrackGroup, listOf(matchedIndex)))
                                .build()
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                android.util.Log.e("VideoPlayerScreen", "Player error [${error.errorCodeName}]: ${error.message}", error)
                val isCodecError = error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED
                
                if (isCodecError) {
                    val currentPos = Math.max(0L, exoPlayer.currentPosition)
                    val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
                    prefs.edit().putLong(videoUrl, currentPos).apply()
                    
                    if (codecRetryCount < 2) {
                        codecRetryCount++
                        try {
                            exoPlayer.pause()
                            exoPlayer.stop()
                        } catch (_: Exception) {}
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                            .setMaxVideoSize(1920, 1080)
                            .build()
                        exoPlayer.prepare()
                        if (currentPos > 0) exoPlayer.seekTo(currentPos)
                        exoPlayer.play()
                    } else {
                        android.widget.Toast.makeText(context, "Playback error: ${error.errorCodeName}", android.widget.Toast.LENGTH_LONG).show()
                    }
                } else {
                    android.widget.Toast.makeText(context, "Playback error: ${error.errorCodeName}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    DisposableEffect(exoPlayer) {
        exoPlayer.addListener(playerListener)
        onDispose {
            val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                prefs.edit().remove(videoUrl).apply()
            } else {
                prefs.edit().putLong(videoUrl, Math.max(0L, exoPlayer.currentPosition)).apply()
            }
            exoPlayer.removeListener(playerListener)
            exoPlayer.stop()
            exoPlayer.release()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
                if (exoPlayer.playbackState == Player.STATE_ENDED) {
                    prefs.edit().remove(videoUrl).apply()
                } else {
                    prefs.edit().putLong(videoUrl, Math.max(0L, exoPlayer.currentPosition)).apply()
                }
                exoPlayer.pause()
                activity?.window?.let { window ->
                    val lp = window.attributes
                    lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    window.attributes = lp
                }
            } else if (event == Lifecycle.Event.ON_RESUME) {
                activity?.window?.let { window ->
                    val lp = window.attributes
                    lp.screenBrightness = playerBrightness
                    window.attributes = lp
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        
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
            
            val lp = window.attributes
            lp.screenBrightness = playerBrightness
            window.attributes = lp
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = if (isMobileDevice(context)) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                if (originalOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                    originalOrientation
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
            
            globalPrefs.edit()
                .putFloat("global_player_brightness", playerBrightness)
                .putInt("global_player_volume", audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
                .apply()
                
            activity?.window?.let { window ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode = originalCutoutMode
                    }
                }
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
                val lp = window.attributes
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = lp
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val view = android.view.LayoutInflater.from(ctx).inflate(R.layout.custom_player_view, null) as com.example.MyPlayerView
                playerViewRef = view
                view.apply {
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
                    setShowSubtitleButton(false)
                    setShowNextButton(false)
                    setShowPreviousButton(false)
                    setShowFastForwardButton(true)
                    setShowRewindButton(true)
                    controllerAutoShow = false
                    controllerShowTimeoutMs = if (isAnyMenuOpen) 0 else 3000
                    try { javaClass.getMethod("setControllerAnimationEnabled", Boolean::class.javaPrimitiveType).invoke(this, false) } catch (_: Exception) {}
                    
                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        if (isAnyMenuOpen) {
                            isControllerVisible = true
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.VISIBLE
                        } else {
                            isControllerVisible = visibility == View.VISIBLE
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = if (visibility == View.VISIBLE) View.VISIBLE else View.GONE
                        }
                    })
                    
                    setOnSystemUiVisibilityChangeListener {
                        val window = (context as? Activity)?.window ?: (ctx as? Activity)?.window
                        if (window != null) {
                            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                            insetsController.hide(WindowInsetsCompat.Type.systemBars())
                        }
                    }

                    try {
                        val typeface = ResourcesCompat.getFont(context, R.font.jost_bold) ?: android.graphics.Typeface.DEFAULT_BOLD
                        val font = android.graphics.Typeface.create(typeface, android.graphics.Typeface.BOLD)
                        val captionStyle = CaptionStyleCompat(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                            android.graphics.Color.BLACK,
                            font
                        )
                        subtitleView?.apply {
                            setStyle(captionStyle)
                            setApplyEmbeddedStyles(false)
                            setFractionalTextSize(0.0533f)
                            setBottomPaddingFraction(0.06f)
                        }
                        findViewById<TextView>(androidx.media3.ui.R.id.exo_position)?.typeface = font
                        findViewById<TextView>(androidx.media3.ui.R.id.exo_duration)?.typeface = font
                    } catch (_: Exception) {}

                    val playPauseButton = findViewById<View>(androidx.media3.ui.R.id.exo_play_pause)
                    val rewButton = findViewById<View>(androidx.media3.ui.R.id.exo_rew)
                    val fwdButton = findViewById<View>(androidx.media3.ui.R.id.exo_ffwd)
                    val rewAmountButton = findViewById<View>(androidx.media3.ui.R.id.exo_rew_with_amount)
                    val fwdAmountButton = findViewById<View>(androidx.media3.ui.R.id.exo_ffwd_with_amount)
                    findViewById<View>(androidx.media3.ui.R.id.exo_subtitle)?.visibility = View.GONE
                    findViewById<View>(androidx.media3.ui.R.id.exo_settings)?.visibility = View.GONE
                    val fullscreenButton = findViewById<View>(androidx.media3.ui.R.id.exo_fullscreen)

                    listOf(playPauseButton, rewButton, fwdButton, rewAmountButton, fwdAmountButton, fullscreenButton).forEach { btn ->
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

                    var touchStartX = 0f
                    var touchStartY = 0f
                    var gestureAnchorY = 0f
                    var baseBrightness = 0.5f
                    var baseVolume = 0f
                    var lastAppliedVolume = -1
                    var lastAppliedBrightness = -1f
                    var isGestureActive = false
                    var gestureDirectionLocked = false
                    val touchSlop = android.view.ViewConfiguration.get(context).scaledTouchSlop
                    
                    var singleTapJob: Job? = null
                    var lastTapTime = 0L
                    var lastTapX = 0f
                    var lastTapY = 0f
                    var tapCount = 0
                    var lastSeekTime = 0L
                    var accumulatedSeekSeconds = 0
                    var isLastSeekRightSide = true
                    
                    setOnTouchListener { view, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                isGestureActive = false
                                gestureDirectionLocked = false
                                touchStartX = event.x
                                touchStartY = event.y
                                gestureAnchorY = event.y
                                
                                val winBrightness = activity?.window?.attributes?.screenBrightness ?: -1f
                                baseBrightness = if (winBrightness in 0.01f..1.0f) winBrightness else playerBrightness
                                lastAppliedBrightness = baseBrightness
                                baseVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                                lastAppliedVolume = Math.round(baseVolume)
                                true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                val dx = event.x - touchStartX
                                val dy = event.y - touchStartY
                                val absDx = Math.abs(dx)
                                val absDy = Math.abs(dy)
                                
                                if (!isGestureActive && !gestureDirectionLocked) {
                                    if (absDy > touchSlop && absDy > absDx * 1.2f) {
                                        isGestureActive = true
                                        gestureDirectionLocked = true
                                        singleTapJob?.cancel()
                                        singleTapJob = null
                                        tapCount = 0
                                        lastSeekTime = 0L
                                        val isVolume = touchStartX > view.width / 2f
                                        gestureOverlayState.type = if (isVolume) GestureType.Volume else GestureType.Brightness
                                        gestureAnchorY = event.y
                                        gestureOverlayState.visible = true
                                        hideController()
                                    } else if (absDx > touchSlop) {
                                        gestureDirectionLocked = true
                                        singleTapJob?.cancel()
                                        singleTapJob = null
                                        tapCount = 0
                                        lastSeekTime = 0L
                                    }
                                }
                                
                                if (isGestureActive) {
                                    val deltaY = -(event.y - gestureAnchorY)
                                    val screenHeight = view.height.coerceAtLeast(1)
                                    val deltaFraction = deltaY / (screenHeight * 0.75f)
                                    
                                    if (gestureOverlayState.type == GestureType.Volume) {
                                        val targetVolFloat = (baseVolume + deltaFraction * maxVolume).coerceIn(0f, maxVolume.toFloat())
                                        val targetFraction = (targetVolFloat / maxVolume.toFloat()).coerceIn(0f, 1f)
                                        val targetVolInt = Math.round(targetVolFloat).coerceIn(0, maxVolume)
                                        
                                        if (targetVolInt != lastAppliedVolume) {
                                            lastAppliedVolume = targetVolInt
                                            scope.launch(Dispatchers.Default) {
                                                try {
                                                    audioManager.setStreamVolume(
                                                        AudioManager.STREAM_MUSIC,
                                                        targetVolInt,
                                                        AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE
                                                    )
                                                } catch (_: Exception) {}
                                            }
                                        }
                                        
                                        val pct = (targetFraction * 100).toInt()
                                        if (pct != gestureOverlayState.percent) {
                                            gestureOverlayState.percent = pct
                                            gestureOverlayState.fraction = targetFraction
                                        }
                                    } else {
                                        val targetBrightness = (baseBrightness + deltaFraction).coerceIn(0.01f, 1.0f)
                                        if (Math.abs(targetBrightness - lastAppliedBrightness) >= 0.01f) {
                                            lastAppliedBrightness = targetBrightness
                                            playerBrightness = targetBrightness
                                            activity?.window?.let { window ->
                                                val lp = window.attributes
                                                lp.screenBrightness = targetBrightness
                                                window.attributes = lp
                                            }
                                        }
                                        
                                        val pct = (targetBrightness * 100).toInt()
                                        if (pct != gestureOverlayState.percent) {
                                            gestureOverlayState.percent = pct
                                            gestureOverlayState.fraction = targetBrightness
                                        }
                                    }
                                    true
                                } else {
                                    true
                                }
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                if (isGestureActive) {
                                    isGestureActive = false
                                    gestureOverlayState.visible = false
                                    if (gestureOverlayState.type == GestureType.Volume) {
                                        scope.launch(Dispatchers.Default) {
                                            try {
                                                audioManager.setStreamVolume(
                                                    AudioManager.STREAM_MUSIC,
                                                    lastAppliedVolume,
                                                    AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE
                                                )
                                            } catch (_: Exception) {}
                                            globalPrefs.edit().putInt("global_player_volume", lastAppliedVolume).apply()
                                        }
                                    } else {
                                        if (lastAppliedBrightness != playerBrightness) {
                                            activity?.window?.let { window ->
                                                val lp = window.attributes
                                                lp.screenBrightness = playerBrightness
                                                window.attributes = lp
                                            }
                                        }
                                        globalPrefs.edit().putFloat("global_player_brightness", playerBrightness).apply()
                                    }
                                    true
                                } else if (!gestureDirectionLocked && event.action == MotionEvent.ACTION_UP) {
                                    val now = SystemClock.uptimeMillis()
                                    val isRightSide = touchStartX > view.width / 2f
                                    
                                    if (isAnyMenuOpen) {
                                        isSubtitleMenuOpen = false
                                        isAudioMenuOpen = false
                                        singleTapJob?.cancel()
                                        singleTapJob = null
                                        tapCount = 0
                                        lastTapTime = 0L
                                        lastSeekTime = 0L
                                        return@setOnTouchListener true
                                    }
                                    
                                    val isWithinSeekChain = (now - lastSeekTime < 650L) && (isRightSide == isLastSeekRightSide)
                                    
                                    if (isWithinSeekChain) {
                                        singleTapJob?.cancel()
                                        singleTapJob = null
                                        tapCount = 0
                                        lastSeekTime = now
                                        
                                        accumulatedSeekSeconds += 10
                                        val seekDelta = if (isRightSide) 10000L else -10000L
                                        val newPos = if (isRightSide) {
                                            (exoPlayer.currentPosition + seekDelta).coerceAtMost(exoPlayer.duration)
                                        } else {
                                            (exoPlayer.currentPosition + seekDelta).coerceAtLeast(0L)
                                        }
                                        exoPlayer.seekTo(newPos)
                                        
                                        seekFeedbackText = if (isRightSide) "+${accumulatedSeekSeconds}s" else "-${accumulatedSeekSeconds}s"
                                        seekFeedbackVisible = true
                                        seekFeedbackTrigger++
                                        
                                        hideController()
                                    } else {
                                        val isWithinDoubleTapInterval = (now - lastTapTime < 280L) &&
                                            (Math.abs(touchStartX - lastTapX) < touchSlop * 3f) &&
                                            (Math.abs(touchStartY - lastTapY) < touchSlop * 3f)
                                        
                                        if (isWithinDoubleTapInterval) {
                                            singleTapJob?.cancel()
                                            singleTapJob = null
                                            tapCount = 0
                                            lastTapTime = 0L
                                            
                                            lastSeekTime = now
                                            isLastSeekRightSide = isRightSide
                                            accumulatedSeekSeconds = 10
                                            
                                            val seekDelta = if (isRightSide) 10000L else -10000L
                                            val newPos = if (isRightSide) {
                                                (exoPlayer.currentPosition + seekDelta).coerceAtMost(exoPlayer.duration)
                                            } else {
                                                (exoPlayer.currentPosition + seekDelta).coerceAtLeast(0L)
                                            }
                                            exoPlayer.seekTo(newPos)
                                            
                                            seekFeedbackText = if (isRightSide) "+10s" else "-10s"
                                            seekFeedbackVisible = true
                                            seekFeedbackTrigger++
                                            
                                            hideController()
                                        } else {
                                            lastTapTime = now
                                            lastTapX = touchStartX
                                            lastTapY = touchStartY
                                            tapCount = 1
                                            
                                            singleTapJob?.cancel()
                                            singleTapJob = scope.launch {
                                                delay(280L)
                                                tapCount = 0
                                                lastSeekTime = 0L
                                                if (isControllerVisible) {
                                                    hideController()
                                                } else {
                                                    showController()
                                                }
                                            }
                                        }
                                    }
                                    true
                                } else {
                                    true
                                }
                            }
                            else -> false
                        }
                    }
                }
            },
            update = { playerView ->
                val myView = playerView as? PlayerView
                if (myView?.player != exoPlayer) {
                    myView?.player = exoPlayer
                }
                myView?.resizeMode = resizeModeState
            }
        )
        
        // Top Player Bar Controls (Back, Subtitles, Audio, Resize)
        val showTopBar = isControllerVisible || isAnyMenuOpen
        AnimatedVisibility(
            visible = showTopBar,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            PlayerTopBar(
                exoPlayer = exoPlayer,
                tracks = playerTracks,
                isSubtitleMenuOpen = isSubtitleMenuOpen,
                onSubtitleMenuOpenChange = { open ->
                    isSubtitleMenuOpen = open
                    if (open) isAudioMenuOpen = false
                },
                isAudioMenuOpen = isAudioMenuOpen,
                onAudioMenuOpenChange = { open ->
                    isAudioMenuOpen = open
                    if (open) isSubtitleMenuOpen = false
                },
                onNavigateBack = onNavigateBack,
                onToggleResizeMode = {
                    resizeModeState = when (resizeModeState) {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                onCustomSubtitleLoaded = { uri ->
                    try {
                        val inputStream = context.contentResolver.openInputStream(uri)
                        val extension = context.contentResolver.getType(uri)?.let { 
                            android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(it) 
                        } ?: "srt"
                        val file = File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS), "custom_sub_${System.currentTimeMillis()}.$extension")
                        val outputStream = FileOutputStream(file)
                        inputStream?.copyTo(outputStream)
                        inputStream?.close()
                        outputStream.close()
                        android.widget.Toast.makeText(context, "Subtitle loaded. Please reopen video.", android.widget.Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, "Error loading subtitle: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onSubtitleSelected = { chosenLang, override ->
                    isSubtitleMenuOpen = false
                    globalPrefs.edit().putString("global_player_subtitle_lang", chosenLang).apply()
                    if (override == null) {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                            .build()
                    } else {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                            .setPreferredTextLanguage(chosenLang)
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .setOverrideForType(override)
                            .build()
                    }
                },
                onAudioTrackSelected = { override ->
                    isAudioMenuOpen = false
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                        .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                        .setOverrideForType(override)
                        .build()
                }
            )
        }
        
        // Fast, Butter-Smooth Gesture Overlay HUD (Isolated state)
        GestureIndicatorOverlay(
            state = gestureOverlayState,
            modifier = Modifier.align(Alignment.Center)
        )
        
        // Double-Tap Seek Feedback Overlay (+10s / -10s)
        AnimatedVisibility(
            visible = seekFeedbackVisible,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(animationSpec = tween(100)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Text(
                    text = seekFeedbackText,
                    color = Color.White,
                    fontFamily = com.example.ui.theme.jostFontFamily,
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayerTopBar(
    exoPlayer: ExoPlayer,
    tracks: Tracks,
    isSubtitleMenuOpen: Boolean,
    onSubtitleMenuOpenChange: (Boolean) -> Unit,
    isAudioMenuOpen: Boolean,
    onAudioMenuOpenChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    onToggleResizeMode: () -> Unit,
    onCustomSubtitleLoaded: (Uri) -> Unit,
    onSubtitleSelected: (String, TrackSelectionOverride?) -> Unit,
    onAudioTrackSelected: (TrackSelectionOverride) -> Unit
) {
    val subtitleItems = remember(tracks) { extractSubtitleTracks(tracks) }
    val audioItems = remember(tracks) { extractAudioTracks(tracks) }
    
    val subtitlePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            onCustomSubtitleLoaded(uri)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(Color(0xCC000000), Color.Transparent)
                )
            )
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.weight(1f))
        
        IconButton(onClick = { subtitlePickerLauncher.launch("*/*") }) {
            Icon(Icons.Filled.UploadFile, contentDescription = "Load Subtitle File", tint = Color.White)
        }

        // Subtitles Menu
        Box {
            IconButton(onClick = { onSubtitleMenuOpenChange(!isSubtitleMenuOpen) }) {
                Icon(Icons.Filled.Subtitles, contentDescription = "Subtitles", tint = Color.White)
            }
            DropdownMenu(
                expanded = isSubtitleMenuOpen,
                onDismissRequest = { onSubtitleMenuOpenChange(false) },
                modifier = Modifier.background(Color(0xFF202020))
            ) {
                val isTurnedOff = subtitleItems.all { !it.isSelected }
                DropdownMenuItem(
                    text = { Text("Turn Off", color = Color.White) },
                    trailingIcon = {
                        if (isTurnedOff) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp))
                    },
                    onClick = {
                        onSubtitleSelected("off", null)
                        onSubtitleMenuOpenChange(false)
                    }
                )

                subtitleItems.forEach { item ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(item.title, color = Color.White)
                                if (item.description.isNotEmpty()) {
                                    Text(item.description, color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        },
                        trailingIcon = {
                            if (item.isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp))
                        },
                        onClick = {
                            val chosenLang = item.languageCode?.takeIf { it != "und" && it.isNotEmpty() } ?: item.title
                            val override = TrackSelectionOverride(item.group.mediaTrackGroup, listOf(item.trackIndex))
                            onSubtitleSelected(chosenLang, override)
                            onSubtitleMenuOpenChange(false)
                        }
                    )
                }
            }
        }

        // Audio Tracks Menu
        Box {
            IconButton(onClick = { onAudioMenuOpenChange(!isAudioMenuOpen) }) {
                Icon(Icons.Filled.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
            }
            DropdownMenu(
                expanded = isAudioMenuOpen,
                onDismissRequest = { onAudioMenuOpenChange(false) },
                modifier = Modifier.background(Color(0xFF202020))
            ) {
                if (audioItems.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("Default Audio", color = Color.White) },
                        trailingIcon = { Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp)) },
                        onClick = { onAudioMenuOpenChange(false) }
                    )
                } else {
                    audioItems.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(item.title, color = Color.White)
                                    if (item.description.isNotEmpty()) {
                                        Text(item.description, color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                            },
                            trailingIcon = {
                                if (item.isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp))
                            },
                            onClick = {
                                val override = TrackSelectionOverride(item.group.mediaTrackGroup, listOf(item.trackIndex))
                                onAudioTrackSelected(override)
                                onAudioMenuOpenChange(false)
                            }
                        )
                    }
                }
            }
        }

        // Aspect Ratio Toggle
        IconButton(onClick = onToggleResizeMode) {
            Icon(Icons.Filled.Fullscreen, contentDescription = "Aspect Ratio", tint = Color.White)
        }
    }
}

@Composable
private fun GestureIndicatorOverlay(
    state: GestureOverlayState,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state.visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(80)),
        exit = fadeOut(animationSpec = tween(120))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                .padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            val icon = if (state.type == GestureType.Volume) {
                if (state.percent <= 0) Icons.AutoMirrored.Filled.VolumeOff
                else if (state.percent < 50) Icons.AutoMirrored.Filled.VolumeDown
                else Icons.AutoMirrored.Filled.VolumeUp
            } else {
                Icons.Default.BrightnessHigh
            }
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { state.fraction.coerceIn(0f, 1f) },
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier.width(130.dp).height(6.dp),
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${state.percent}%",
                color = Color.White,
                fontFamily = com.example.ui.theme.jostFontFamily,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}
