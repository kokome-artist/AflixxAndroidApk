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
import androidx.compose.foundation.border
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.mutableFloatStateOf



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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import androidx.media3.extractor.mkv.MatroskaExtractor
import androidx.media3.extractor.mp4.Mp4Extractor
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
    
    val globalPrefs = remember { context.getSharedPreferences("PlayerGlobalPreferences", Context.MODE_PRIVATE) }
    val initialBrightness = remember { globalPrefs.getFloat("global_player_brightness", 0.5f).coerceIn(0.01f, 1.0f) }
    
    var isControllerVisible by remember { mutableStateOf(true) }
    var resizeModeState by remember { mutableStateOf(androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    
    var isSwipingState by remember { mutableStateOf(false) }
    var swipeIsVolumeState by remember { mutableStateOf(false) }
    var swipeProgressState by remember { mutableFloatStateOf(0f) }
    var playerBrightness by remember { mutableFloatStateOf(initialBrightness) }
    
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    // Restore global volume on launch
    LaunchedEffect(Unit) {
        val savedVol = globalPrefs.getInt("global_player_volume", -1)
        if (savedVol in 0..maxVolume) {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, savedVol, 0)
            } catch (e: Exception) {
                // ignore
            }
        }
    }
    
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
            .setBufferDurationsMs(
                /* minBufferMs = */ 10000,
                /* maxBufferMs = */ 30000,
                /* bufferForPlaybackMs = */ 500,
                /* bufferForPlaybackAfterRebufferMs = */ 1500
            )
            .setBackBuffer(15000, true)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
            
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 13; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(25000)
            
        val cacheDataSourceFactory = MediaCacheManager.createCacheDataSourceFactory(context, httpDataSourceFactory)
            
        val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(context, cacheDataSourceFactory)
            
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
            
            // Prioritize hardware-accelerated decoders exclusively with full HEVC / H.264 / VP9 / AV1 support
            decoders.sortedWith(
                compareByDescending<androidx.media3.exoplayer.mediacodec.MediaCodecInfo> { decoder ->
                    if (decoder.hardwareAccelerated && !decoder.softwareOnly) 3
                    else if (!decoder.softwareOnly && !decoder.name.startsWith("c2.android.", ignoreCase = true) && !decoder.name.startsWith("OMX.google.", ignoreCase = true)) 2
                    else if (decoder.hardwareAccelerated) 1
                    else 0
                }.thenByDescending { decoder ->
                    // Prioritize Main10 / 10-bit HDR for HEVC (H.265) & VP9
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
            .setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC)
            .build().apply {
                setVideoChangeFrameRateStrategy(C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_ONLY_IF_SEAMLESS)
            }
    }
    
    androidx.compose.runtime.LaunchedEffect(videoUrl) {
        val uri = android.net.Uri.parse(videoUrl)
        val mediaItemBuilder = MediaItem.Builder().setUri(uri)
        
        val path = uri.path?.lowercase() ?: ""
        val urlLower = videoUrl.lowercase()
        when {
            path.endsWith(".m3u8") || urlLower.contains(".m3u8") -> {
                mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            }
            path.endsWith(".mpd") || urlLower.contains(".mpd") -> {
                mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
            }
            path.endsWith(".mkv") || urlLower.contains(".mkv") -> {
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MATROSKA)
            }
            path.endsWith(".webm") || urlLower.contains(".webm") -> {
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_WEBM)
            }
            path.endsWith(".mp4") || path.endsWith(".m4v") || path.endsWith(".mov") || urlLower.contains(".mp4") -> {
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MP4)
            }
            path.endsWith(".ts") || urlLower.contains(".ts") -> {
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_MP2T)
            }
            path.endsWith(".avi") || urlLower.contains(".avi") -> {
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_AVI)
            }
            path.endsWith(".flv") || urlLower.contains(".flv") -> {
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_FLV)
            }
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

    var codecRetryCount by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val playerListener = remember {
        object : androidx.media3.common.Player.Listener {
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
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
                        var matchedGroup: androidx.media3.common.Tracks.Group? = null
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

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                android.util.Log.e("VideoPlayerScreen", "Player error [${error.errorCodeName}]: ${error.message}", error)
                val isCodecError = error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                    error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_DECODING_FAILED ||
                    error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED
                
                if (isCodecError) {
                    val currentPos = Math.max(0L, exoPlayer.currentPosition)
                    val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
                    prefs.edit().putLong(videoUrl, currentPos).apply()
                    
                    if (codecRetryCount < 2) {
                        codecRetryCount++
                        try {
                            exoPlayer.pause()
                            exoPlayer.stop()
                        } catch (e: Exception) {}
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

    // Lifecycle effect for player instance (stops and releases player whenever decoder switches or screen is dismissed)
    DisposableEffect(exoPlayer) {
        exoPlayer.addListener(playerListener)
        onDispose {
            val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
            if (exoPlayer.playbackState == androidx.media3.common.Player.STATE_ENDED) {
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
        val originalBrightness = activity?.window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
                if (exoPlayer.playbackState == androidx.media3.common.Player.STATE_ENDED) {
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
            
            // Persist brightness and volume settings globally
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
                // Strictly reset screen brightness back to normal so it doesn't affect the rest of the app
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
                    
                    var lastTapTime = 0L
                    var tapCount = 0
                    
                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                    
                    setOnTouchListener { view, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                isGestureActive = false
                                gestureDirectionLocked = false
                                isSwipingState = false
                                touchStartX = event.x
                                touchStartY = event.y
                                gestureAnchorY = event.y
                                
                                val winBrightness = activity?.window?.attributes?.screenBrightness ?: -1f
                                baseBrightness = if (winBrightness in 0.01f..1.0f) winBrightness else playerBrightness
                                lastAppliedBrightness = baseBrightness
                                baseVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                                lastAppliedVolume = Math.round(baseVolume)
                                swipeIsVolumeState = event.x > view.width / 2f
                                
                                val currentTime = System.currentTimeMillis()
                                if (currentTime - lastTapTime < 280) {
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
                                val dx = event.x - touchStartX
                                val dy = event.y - touchStartY
                                val absDx = Math.abs(dx)
                                val absDy = Math.abs(dy)
                                
                                if (!isGestureActive && !gestureDirectionLocked) {
                                    if (absDy > touchSlop && absDy > absDx * 1.2f) {
                                        isGestureActive = true
                                        gestureDirectionLocked = true
                                        isSwipingState = true
                                        tapCount = 0
                                        swipeIsVolumeState = touchStartX > view.width / 2f
                                        gestureAnchorY = event.y // Anchor exactly here to eliminate jump
                                        hideController()
                                    } else if (absDx > touchSlop) {
                                        gestureDirectionLocked = true
                                    }
                                }
                                
                                if (isGestureActive) {
                                    val deltaY = -(event.y - gestureAnchorY)
                                    val screenHeight = view.height.coerceAtLeast(1)
                                    // 80% screen height = full 0% to 100% gesture sweep
                                    val deltaFraction = deltaY / (screenHeight * 0.8f)
                                    
                                    if (swipeIsVolumeState) {
                                        val targetVolFloat = (baseVolume + deltaFraction * maxVolume).coerceIn(0f, maxVolume.toFloat())
                                        val targetFraction = (targetVolFloat / maxVolume.toFloat()).coerceIn(0f, 1f)
                                        
                                        // Direct internal gain control gives instant, butter-smooth audio fading with 0 lag
                                        exoPlayer.volume = targetFraction

                                        val targetVolInt = Math.round(targetVolFloat)
                                        if (targetVolInt != lastAppliedVolume) {
                                            lastAppliedVolume = targetVolInt
                                            try {
                                                // Suppress system sound effects & vibrations to prevent UI thread lock
                                                audioManager.setStreamVolume(
                                                    AudioManager.STREAM_MUSIC,
                                                    targetVolInt,
                                                    AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE
                                                )
                                            } catch (_: Exception) {}
                                        }
                                        swipeProgressState = targetFraction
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
                                        swipeProgressState = targetBrightness
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                if (isGestureActive) {
                                    isGestureActive = false
                                    isSwipingState = false
                                    if (swipeIsVolumeState) {
                                        if (lastAppliedVolume == 0) {
                                            exoPlayer.volume = 0f
                                        } else {
                                            exoPlayer.volume = 1f
                                        }
                                        try {
                                            audioManager.setStreamVolume(
                                                AudioManager.STREAM_MUSIC,
                                                lastAppliedVolume,
                                                AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE
                                            )
                                        } catch (_: Exception) {}
                                        globalPrefs.edit().putInt("global_player_volume", lastAppliedVolume).apply()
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
                val myView = playerView as? androidx.media3.ui.PlayerView
                if (myView?.player != exoPlayer) {
                    myView?.player = exoPlayer
                }
                myView?.resizeMode = resizeModeState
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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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

                Box {
                    IconButton(onClick = { subtitleMenuExpanded = true }) {
                        Icon(Icons.Filled.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = subtitleMenuExpanded,
                        onDismissRequest = { subtitleMenuExpanded = false },
                        modifier = Modifier.background(Color(0xFF222222))
                    ) {
                        val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                        
                        val isTurnedOff = textGroups.all { group ->
                            (0 until group.length).none { group.isTrackSelected(it) }
                        }
                        DropdownMenuItem(
                            text = { Text("Turn Off", color = Color.White) },
                            trailingIcon = { if (isTurnedOff) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp)) },
                            onClick = {
                                globalPrefs.edit().putString("global_player_subtitle_lang", "off").apply()
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                    .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                                    .build()
                                subtitleMenuExpanded = false
                            }
                        )

                        textGroups.forEach { group ->
                            (0 until group.length).forEach { i ->
                                val format = group.mediaTrackGroup.getFormat(i)
                                val isSelected = group.isTrackSelected(i)
                                val langCode = format.language
                                val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                    java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Subtitle ${i + 1}"
                                }
                                val desc = getSubtitleTrackDescription(format)
                                
                                DropdownMenuItem(
                                    text = { 
                                        Column {
                                            Text(name, color = Color.White)
                                            if (desc.isNotEmpty()) Text(desc, color = Color.Gray, fontSize = 12.sp)
                                        }
                                    },
                                    trailingIcon = { if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        val chosenLang = format.language?.takeIf { it != "und" && it.isNotEmpty() } ?: format.label ?: "en"
                                        globalPrefs.edit().putString("global_player_subtitle_lang", chosenLang).apply()
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .setPreferredTextLanguage(chosenLang)
                                            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(i)))
                                            .build()
                                        subtitleMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Box {
                    IconButton(onClick = { audioMenuExpanded = true }) {
                        Icon(Icons.Filled.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = audioMenuExpanded,
                        onDismissRequest = { audioMenuExpanded = false },
                        modifier = Modifier.background(Color(0xFF222222))
                    ) {
                        val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                        if (audioGroups.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Default Audio", color = Color.White) },
                                trailingIcon = { Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp)) },
                                onClick = { audioMenuExpanded = false }
                            )
                        }
                        audioGroups.forEach { group ->
                            (0 until group.length).forEach { i ->
                                val format = group.mediaTrackGroup.getFormat(i)
                                val isSelected = group.isTrackSelected(i)
                                val langCode = format.language
                                val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                    java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Audio ${i + 1}"
                                }
                                val desc = getAudioTrackDescription(format)
                                
                                DropdownMenuItem(
                                    text = { 
                                        Column {
                                            Text(name, color = Color.White)
                                            if (desc.isNotEmpty()) Text(desc, color = Color.Gray, fontSize = 12.sp)
                                        }
                                    },
                                    trailingIcon = { if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red, modifier = Modifier.size(20.dp)) },
                                    onClick = {
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(i)))
                                            .build()
                                        audioMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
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
        
        GestureIndicatorOverlay(
            visible = isSwipingState,
            isVolume = swipeIsVolumeState,
            progress = swipeProgressState,
            modifier = Modifier.align(Alignment.Center)
        )
        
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
}

@Composable
private fun GestureIndicatorOverlay(
    visible: Boolean,
    isVolume: Boolean,
    progress: Float,
    modifier: Modifier = Modifier
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(150)),
        exit = androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(200))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            val icon = if (isVolume) {
                if (progress <= 0.001f) Icons.AutoMirrored.Filled.VolumeOff
                else if (progress < 0.5f) Icons.AutoMirrored.Filled.VolumeDown
                else Icons.AutoMirrored.Filled.VolumeUp
            } else {
                Icons.Default.BrightnessHigh
            }
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier.width(130.dp).height(6.dp),
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
                color = Color.White,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
