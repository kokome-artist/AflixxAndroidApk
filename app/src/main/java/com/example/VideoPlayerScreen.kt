package com.example

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Environment
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.util.VLCVideoLayout
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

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

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000
    val sec = totalSec % 60
    val min = (totalSec / 60) % 60
    val hrs = totalSec / 3600
    return if (hrs > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, min, sec)
    } else {
        String.format(Locale.US, "%02d:%02d", min, sec)
    }
}

data class DetailedTrackInfo(
    val id: Int,
    val name: String,
    val language: String? = null,
    val codec: String? = null,
    val detailTag: String? = null,
    val isExternal: Boolean = false
)

private val ISO_639_MAP = mapOf(
    "en" to "English", "eng" to "English",
    "hi" to "Hindi", "hin" to "Hindi",
    "es" to "Spanish", "spa" to "Spanish",
    "fr" to "French", "fra" to "French", "fre" to "French",
    "de" to "German", "deu" to "German", "ger" to "German",
    "ja" to "Japanese", "jpn" to "Japanese",
    "ko" to "Korean", "kor" to "Korean",
    "zh" to "Chinese", "zho" to "Chinese", "chi" to "Chinese",
    "ru" to "Russian", "rus" to "Russian",
    "it" to "Italian", "ita" to "Italian",
    "pt" to "Portuguese", "por" to "Portuguese",
    "ar" to "Arabic", "ara" to "Arabic",
    "te" to "Telugu", "tel" to "Telugu",
    "ta" to "Tamil", "tam" to "Tamil",
    "bn" to "Bengali", "ben" to "Bengali",
    "pa" to "Punjabi", "pan" to "Punjabi",
    "mr" to "Marathi", "mar" to "Marathi",
    "gu" to "Gujarati", "guj" to "Gujarati",
    "ml" to "Malayalam", "mal" to "Malayalam",
    "kn" to "Kannada", "kan" to "Kannada",
    "id" to "Indonesian", "ind" to "Indonesian",
    "th" to "Thai", "tha" to "Thai",
    "vi" to "Vietnamese", "vie" to "Vietnamese",
    "tr" to "Turkish", "tur" to "Turkish",
    "pl" to "Polish", "pol" to "Polish",
    "nl" to "Dutch", "nld" to "Dutch", "dut" to "Dutch",
    "sv" to "Swedish", "swe" to "Swedish",
    "und" to "Undetermined"
)

private fun resolveDisplayLanguage(langCode: String?, trackName: String): String {
    if (!langCode.isNullOrBlank()) {
        val lowerCode = langCode.trim().lowercase()
        ISO_639_MAP[lowerCode]?.let { return it }
        try {
            val loc = Locale(lowerCode)
            val disp = loc.getDisplayLanguage(Locale.ENGLISH)
            if (disp.isNotBlank() && !disp.equals(lowerCode, ignoreCase = true)) {
                return disp
            }
        } catch (_: Exception) {}
    }

    // Try detecting from trackName (e.g. "English [Original]", "Hindi (5.1)", "Track 1 - spa")
    val nameLower = trackName.lowercase()
    for ((code, name) in ISO_639_MAP) {
        if (code != "und" && code.length >= 2) {
            val pattern = Regex("""\b$name\b|\b$code\b""", RegexOption.IGNORE_CASE)
            if (pattern.containsMatchIn(nameLower)) {
                return name
            }
        }
    }
    return trackName.takeIf { it.isNotBlank() } ?: "Track"
}

fun extractDetailedTracks(mediaPlayer: MediaPlayer): Pair<List<DetailedTrackInfo>, List<DetailedTrackInfo>> {
    val subtitleList = mutableListOf<DetailedTrackInfo>()
    val audioList = mutableListOf<DetailedTrackInfo>()

    val media = mediaPlayer.media
    val mediaTracks = mutableListOf<IMedia.Track>()
    if (media != null) {
        try {
            for (i in 0 until media.trackCount) {
                media.getTrack(i)?.let { mediaTracks.add(it) }
            }
        } catch (_: Exception) {}
    }

    val subtitleMediaTracks = mediaTracks.filterIsInstance<IMedia.SubtitleTrack>()
    val audioMediaTracks = mediaTracks.filterIsInstance<IMedia.AudioTrack>()

    // Process Subtitles (Simple yet effective: Language name + optional format badge or Ext badge)
    mediaPlayer.spuTracks?.forEachIndexed { index, spuDesc ->
        if (spuDesc.id != -1) {
            val matchedTrack = subtitleMediaTracks.firstOrNull { it.id == spuDesc.id }
                ?: subtitleMediaTracks.getOrNull(index - 1)
            val langCode = matchedTrack?.language?.takeIf { it.isNotBlank() }
            val langDisplay = resolveDisplayLanguage(langCode, spuDesc.name)
            
            val rawCodec = matchedTrack?.codec?.takeIf { it.isNotBlank() }?.uppercase()
            val codec = when (rawCodec) {
                "SUBX", "SUBT", "TEXT" -> "TEXT"
                "SRT", "SUBRIP" -> "SRT"
                "SSA", "ASS" -> "ASS"
                "VTT", "WEBVTT" -> "VTT"
                "DVDS", "DVD_SUB" -> "DVD"
                "PGS", "BD_PG" -> "PGS"
                else -> rawCodec
            }
            val isExt = spuDesc.name.contains("user_sub", ignoreCase = true) || spuDesc.name.endsWith(".srt", ignoreCase = true) || spuDesc.name.endsWith(".vtt", ignoreCase = true)

            subtitleList.add(
                DetailedTrackInfo(
                    id = spuDesc.id,
                    name = spuDesc.name,
                    language = langDisplay,
                    codec = codec,
                    detailTag = null,
                    isExternal = isExt
                )
            )
        }
    }

    // Process Audio (Simple yet effective: Language name + Stereo / Mono / 5.1 / 7.1 channel type)
    mediaPlayer.audioTracks?.forEachIndexed { index, audioDesc ->
        if (audioDesc.id != -1) {
            val matchedTrack = audioMediaTracks.firstOrNull { it.id == audioDesc.id }
                ?: audioMediaTracks.getOrNull(index)
            val langCode = matchedTrack?.language?.takeIf { it.isNotBlank() }
            val langDisplay = resolveDisplayLanguage(langCode, audioDesc.name)
            
            val rawCodec = matchedTrack?.codec?.takeIf { it.isNotBlank() }?.uppercase()
            val codec = when (rawCodec) {
                "MP4A" -> "AAC"
                "A52", "AC-3" -> "AC3"
                "EAC3" -> "E-AC3"
                "DTS", "DTSHD" -> "DTS"
                else -> rawCodec
            }
            val channelType = matchedTrack?.channels?.takeIf { it > 0 }?.let {
                when (it) {
                    1 -> "Mono"
                    2 -> "Stereo"
                    6 -> "5.1 Surround"
                    8 -> "7.1 Surround"
                    else -> "$it Ch"
                }
            } ?: run {
                // Fallback detection from track name if codec details aren't in media header yet
                val lower = audioDesc.name.lowercase()
                when {
                    lower.contains("5.1") -> "5.1 Surround"
                    lower.contains("7.1") -> "7.1 Surround"
                    lower.contains("mono") -> "Mono"
                    else -> "Stereo"
                }
            }

            audioList.add(
                DetailedTrackInfo(
                    id = audioDesc.id,
                    name = audioDesc.name,
                    language = langDisplay,
                    codec = codec,
                    detailTag = channelType
                )
            )
        }
    }

    return Pair(subtitleList, audioList)
}

/**
 * Isolated state container for playback progress to prevent recomposition
 * of the main video layout and player surfaces on time change ticks.
 */
class PlaybackProgressState {
    var currentTimeMs by mutableLongStateOf(0L)
    var totalDurationMs by mutableLongStateOf(0L)
    var isDragging by mutableStateOf(false)
    var dragFraction by mutableFloatStateOf(0f)
}

/**
 * Isolated state container for gesture HUD to ensure zero recomposition overhead
 * on the rest of the video player screen when adjusting brightness or volume.
 */
class GestureOverlayState {
    var isVisible by mutableStateOf(false)
    var isVolume by mutableStateOf(false)
    var progress by mutableFloatStateOf(0f)
}

@Composable
fun VideoPlayerScreen(videoUrl: String, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    val globalPrefs = remember { context.getSharedPreferences("PlayerGlobalPreferences", Context.MODE_PRIVATE) }
    val progressPrefs = remember { context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    val initialBrightness = remember { globalPrefs.getFloat("global_player_brightness", 0.5f).coerceIn(0.02f, 1.0f) }
    var currentBrightness by remember { mutableFloatStateOf(initialBrightness) }

    // LibVLC instance with optimized options for ultra-smooth HEVC/H.265, H.264, VP9 and AV1 playback
    val libVLC = remember {
        val options = arrayListOf(
            "--file-caching=2500",
            "--network-caching=3000",
            "--live-caching=2000",
            "--drop-late-frames",
            "--skip-frames",
            "--clock-jitter=0",
            "--clock-synchro=0"
        )
        LibVLC(context.applicationContext, options)
    }

    val mediaPlayer = remember {
        MediaPlayer(libVLC).apply {
            videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
        }
    }

    // Playback state
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var isControllerVisible by remember { mutableStateOf(true) }
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Isolated progress state for 120fps smooth updates without parent recomposition
    val progressState = remember { PlaybackProgressState() }

    // Track states
    var subtitleMenuExpanded by remember { mutableStateOf(false) }
    var audioMenuExpanded by remember { mutableStateOf(false) }
    var availableSubtitles by remember { mutableStateOf<List<DetailedTrackInfo>>(emptyList()) }
    var currentSubtitleId by remember { mutableIntStateOf(-1) }
    var availableAudioTracks by remember { mutableStateOf<List<DetailedTrackInfo>>(emptyList()) }
    var currentAudioTrackId by remember { mutableIntStateOf(-1) }

    // Scale / Aspect ratio state
    var currentScaleTypeIndex by remember { mutableIntStateOf(0) }
    val scaleTypes = remember {
        listOf(
            MediaPlayer.ScaleType.SURFACE_BEST_FIT to "Fit",
            MediaPlayer.ScaleType.SURFACE_FIT_SCREEN to "Zoom",
            MediaPlayer.ScaleType.SURFACE_FILL to "Stretch",
            MediaPlayer.ScaleType.SURFACE_16_9 to "16:9",
            MediaPlayer.ScaleType.SURFACE_ORIGINAL to "Original"
        )
    }
    var scaleFeedbackText by remember { mutableStateOf("") }
    var scaleFeedbackVisible by remember { mutableStateOf(false) }

    // Double tap seek feedback
    var seekFeedbackText by remember { mutableStateOf("") }
    var seekFeedbackVisible by remember { mutableStateOf(false) }

    // Isolated gesture overlay state
    val gestureState = remember { GestureOverlayState() }

    // Subtitle picker launcher
    val subtitlePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val extension = context.contentResolver.getType(uri)?.let {
                    android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(it)
                } ?: "srt"
                val destFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "user_sub_${System.currentTimeMillis()}.$extension")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                mediaPlayer.addSlave(IMedia.Slave.Type.Subtitle, Uri.fromFile(destFile), true)
                Toast.makeText(context, "Subtitle loaded", Toast.LENGTH_SHORT).show()
                val (subs, audios) = extractDetailedTracks(mediaPlayer)
                availableSubtitles = subs
                availableAudioTracks = audios
                currentSubtitleId = mediaPlayer.spuTrack
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading subtitle: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Auto-hide controls timer
    LaunchedEffect(isControllerVisible, lastInteractionTime, isPlaying) {
        if (isControllerVisible && isPlaying && !progressState.isDragging && !subtitleMenuExpanded && !audioMenuExpanded) {
            delay(3500)
            isControllerVisible = false
        }
    }

    // Double tap feedback timer
    LaunchedEffect(seekFeedbackVisible) {
        if (seekFeedbackVisible) {
            delay(750)
            seekFeedbackVisible = false
        }
    }

    // Scale feedback timer
    LaunchedEffect(scaleFeedbackVisible) {
        if (scaleFeedbackVisible) {
            delay(1000)
            scaleFeedbackVisible = false
        }
    }

    // Set initial brightness & fullscreen on launch
    LaunchedEffect(Unit) {
        activity?.let { act ->
            val lp = act.window.attributes
            lp.screenBrightness = initialBrightness
            act.window.attributes = lp
            WindowCompat.setDecorFitsSystemWindows(act.window, false)
            WindowInsetsControllerCompat(act.window, act.window.decorView).let { controller ->
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }

    // Initialize media and event listener
    LaunchedEffect(videoUrl) {
        val savedPos = progressPrefs.getLong(videoUrl, 0L)
        var hasRestoredPosition = false

        val media = Media(libVLC, Uri.parse(videoUrl)).apply {
            setHWDecoderEnabled(true, true) // Enable hardware acceleration with automatic software fallback for HEVC/H.265
            addOption(":network-caching=3000")
            addOption(":file-caching=2500")
            addOption(":live-caching=2000")
            addOption(":clock-jitter=0")
            addOption(":clock-synchro=0")
        }

        mediaPlayer.setEventListener { event ->
            when (event.type) {
                MediaPlayer.Event.Playing -> {
                    isPlaying = true
                    isBuffering = false
                    activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    if (!hasRestoredPosition && savedPos > 1000L) {
                        hasRestoredPosition = true
                        mediaPlayer.time = savedPos
                    }
                }
                MediaPlayer.Event.Paused -> {
                    isPlaying = false
                }
                MediaPlayer.Event.Stopped -> {
                    isPlaying = false
                    activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                MediaPlayer.Event.EndReached -> {
                    isPlaying = false
                    progressPrefs.edit().remove(videoUrl).apply()
                    activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                MediaPlayer.Event.TimeChanged -> {
                    if (!progressState.isDragging) {
                        progressState.currentTimeMs = event.timeChanged
                    }
                }
                MediaPlayer.Event.LengthChanged -> {
                    progressState.totalDurationMs = event.lengthChanged
                }
                MediaPlayer.Event.Buffering -> {
                    val buf = event.buffering
                    isBuffering = buf < 100f
                }
                MediaPlayer.Event.Vout, MediaPlayer.Event.ESAdded, MediaPlayer.Event.ESDeleted, MediaPlayer.Event.ESSelected -> {
                    val (subs, audios) = extractDetailedTracks(mediaPlayer)
                    availableSubtitles = subs
                    availableAudioTracks = audios
                    currentSubtitleId = mediaPlayer.spuTrack
                    currentAudioTrackId = mediaPlayer.audioTrack
                }
                MediaPlayer.Event.EncounteredError -> {
                    isBuffering = false
                    Toast.makeText(context, "Playback error occurred", Toast.LENGTH_SHORT).show()
                }
            }
        }

        mediaPlayer.media = media
        media.release()

        // Scan local downloads for subtitles
        try {
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.listFiles()
                ?.filter { it.extension.lowercase() in listOf("srt", "vtt") }
                ?.forEach { subFile ->
                    mediaPlayer.addSlave(IMedia.Slave.Type.Subtitle, Uri.fromFile(subFile), false)
                }
        } catch (e: Exception) {}

        mediaPlayer.play()
    }

    // Lifecycle observer to pause/resume and persist playback progress
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    val pos = mediaPlayer.time
                    if (pos > 0L) {
                        progressPrefs.edit().putLong(videoUrl, pos).apply()
                    }
                    mediaPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    activity?.window?.let { window ->
                        val lp = window.attributes
                        lp.screenBrightness = currentBrightness
                        window.attributes = lp
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val pos = mediaPlayer.time
            if (pos > 0L) {
                progressPrefs.edit().putLong(videoUrl, pos).apply()
            }
            activity?.window?.let { window ->
                val lp = window.attributes
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = lp
            }
            mediaPlayer.stop()
            mediaPlayer.detachViews()
            mediaPlayer.release()
            libVLC.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Video render view using LibVLC's VLCVideoLayout
        AndroidView(
            factory = { ctx ->
                VLCVideoLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    mediaPlayer.attachViews(this, null, true, false)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Gesture detection surface
        AndroidView(
            factory = { ctx ->
                var touchStartX = 0f
                var touchStartY = 0f
                var baseBrightness = initialBrightness
                var baseVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                var lastAppliedVolume = Math.round(baseVolume)
                var lastAppliedBrightness = initialBrightness
                var isGestureActive = false
                var gestureDirectionLocked = false
                var gestureAnchorY = 0f
                var isVolumeSwipe = false
                var tapCount = 0
                var lastTapTime = 0L
                val touchSlop = 20f

                android.view.View(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    setOnTouchListener { view, event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                touchStartX = event.x
                                touchStartY = event.y
                                isGestureActive = false
                                gestureDirectionLocked = false
                                baseBrightness = currentBrightness
                                baseVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                                lastAppliedVolume = Math.round(baseVolume)
                                lastAppliedBrightness = currentBrightness
                                isVolumeSwipe = event.x > view.width / 2f

                                val currentTime = System.currentTimeMillis()
                                if (currentTime - lastTapTime < 280) {
                                    tapCount++
                                    if (tapCount == 2) {
                                        val isRightSide = event.x > view.width / 2f
                                        val curTime = mediaPlayer.time
                                        val dur = mediaPlayer.length
                                        val targetTime = if (isRightSide) {
                                            (curTime + 10000L).coerceAtMost(dur)
                                        } else {
                                            (curTime - 10000L).coerceAtLeast(0L)
                                        }
                                        mediaPlayer.time = targetTime
                                        progressState.currentTimeMs = targetTime
                                        seekFeedbackText = if (isRightSide) "+10s" else "-10s"
                                        seekFeedbackVisible = true
                                        tapCount = 0
                                        return@setOnTouchListener true
                                    }
                                } else {
                                    tapCount = 1
                                }
                                lastTapTime = currentTime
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
                                        tapCount = 0
                                        isVolumeSwipe = touchStartX > view.width / 2f
                                        gestureAnchorY = event.y
                                        gestureState.isVisible = true
                                        gestureState.isVolume = isVolumeSwipe
                                        isControllerVisible = false
                                    } else if (absDx > touchSlop) {
                                        gestureDirectionLocked = true
                                    }
                                }

                                if (isGestureActive) {
                                    val deltaY = -(event.y - gestureAnchorY)
                                    val screenHeight = view.height.coerceAtLeast(1)
                                    val deltaFraction = deltaY / (screenHeight * 0.8f)

                                    if (isVolumeSwipe) {
                                        val targetVolFloat = (baseVolume + deltaFraction * maxVolume).coerceIn(0f, maxVolume.toFloat())
                                        val targetVolInt = Math.round(targetVolFloat)
                                        if (targetVolInt != lastAppliedVolume) {
                                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVolInt, 0)
                                            mediaPlayer.volume = Math.round((targetVolFloat / maxVolume.toFloat()) * 100f)
                                            lastAppliedVolume = targetVolInt
                                        }
                                        gestureState.progress = targetVolFloat / maxVolume.toFloat()
                                    } else {
                                        // Clamp brightness between 0.02f and 1.0f to prevent screen-off freeze
                                        val targetBrightness = (baseBrightness + deltaFraction).coerceIn(0.02f, 1.0f)
                                        if (Math.abs(targetBrightness - lastAppliedBrightness) >= 0.015f) {
                                            lastAppliedBrightness = targetBrightness
                                            currentBrightness = targetBrightness
                                            activity?.window?.let { window ->
                                                val lp = window.attributes
                                                lp.screenBrightness = targetBrightness
                                                window.attributes = lp
                                            }
                                        }
                                        gestureState.progress = targetBrightness
                                    }
                                    true
                                } else {
                                    false
                                }
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                if (isGestureActive) {
                                    isGestureActive = false
                                    gestureState.isVisible = false
                                    if (isVolumeSwipe) {
                                        globalPrefs.edit().putInt("global_player_volume", lastAppliedVolume).apply()
                                    } else {
                                        globalPrefs.edit().putFloat("global_player_brightness", currentBrightness).apply()
                                    }
                                } else if (tapCount == 1) {
                                    // Single tap toggles controller visibility
                                    isControllerVisible = !isControllerVisible
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                                true
                            }
                            else -> false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering indicator
        if (isBuffering) {
            CircularProgressIndicator(
                color = Color(0xFFE50914),
                strokeWidth = 4.dp,
                modifier = Modifier
                    .size(54.dp)
                    .align(Alignment.Center)
            )
        }

        // Double tap seek feedback (+10s / -10s)
        AnimatedVisibility(
            visible = seekFeedbackVisible,
            enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(150)),
            exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(200)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = seekFeedbackText,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Aspect ratio feedback badge
        AnimatedVisibility(
            visible = scaleFeedbackVisible,
            enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(150)),
            exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(200)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = scaleFeedbackText,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Isolated Gesture Indicator Overlay (Brightness / Volume)
        GestureIndicatorOverlay(
            state = gestureState,
            modifier = Modifier.align(Alignment.Center)
        )

        // Controller Overlay
        AnimatedVisibility(
            visible = isControllerVisible,
            enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(200)),
            exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Bar (Title removed per user request, minimal header)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xCC000000), Color.Transparent)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // External Subtitle Picker
                    IconButton(
                        onClick = {
                            lastInteractionTime = System.currentTimeMillis()
                            subtitlePickerLauncher.launch("*/*")
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.UploadFile,
                            contentDescription = "Upload Subtitle",
                            tint = Color.White
                        )
                    }

                    // Subtitle Tracks Menu
                    Box {
                        IconButton(
                            onClick = {
                                lastInteractionTime = System.currentTimeMillis()
                                val (subs, audios) = extractDetailedTracks(mediaPlayer)
                                availableSubtitles = subs
                                availableAudioTracks = audios
                                currentSubtitleId = mediaPlayer.spuTrack
                                subtitleMenuExpanded = true
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Subtitles,
                                contentDescription = "Subtitles",
                                tint = if (currentSubtitleId != -1) Color(0xFFE50914) else Color.White
                            )
                        }

                        DropdownMenu(
                            expanded = subtitleMenuExpanded,
                            onDismissRequest = { subtitleMenuExpanded = false },
                            modifier = Modifier
                                .widthIn(min = 160.dp, max = 220.dp)
                                .background(Color(0xFF1E1E1E))
                        ) {
                            // Subtitles Header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "SUBTITLES",
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            HorizontalDivider(color = Color(0xFF2C2C2C), thickness = 0.5.dp)

                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("Off", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                trailingIcon = {
                                    if (currentSubtitleId == -1) {
                                        Icon(Icons.Filled.Check, contentDescription = "Active", tint = Color(0xFFE50914), modifier = Modifier.size(16.dp))
                                    }
                                },
                                onClick = {
                                    mediaPlayer.setSpuTrack(-1)
                                    currentSubtitleId = -1
                                    globalPrefs.edit().putString("global_player_subtitle_lang", "off").apply()
                                    subtitleMenuExpanded = false
                                }
                            )

                            availableSubtitles.forEach { track ->
                                DropdownMenuItem(
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    text = {
                                        Column(modifier = Modifier.padding(vertical = 1.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    track.language ?: track.name,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp,
                                                    maxLines = 1
                                                )
                                                track.codec?.let { codecName ->
                                                    Surface(
                                                        color = Color(0xFF333333),
                                                        shape = RoundedCornerShape(3.dp)
                                                    ) {
                                                        Text(
                                                            text = codecName,
                                                            color = Color(0xFFE0E0E0),
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                if (track.isExternal) {
                                                    Surface(
                                                        color = Color(0xFF2E7D32),
                                                        shape = RoundedCornerShape(3.dp)
                                                    ) {
                                                        Text(
                                                            text = "EXT",
                                                            color = Color.White,
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    trailingIcon = {
                                        if (currentSubtitleId == track.id) {
                                            Icon(Icons.Filled.Check, contentDescription = "Active", tint = Color(0xFFE50914), modifier = Modifier.size(16.dp))
                                        }
                                    },
                                    onClick = {
                                        mediaPlayer.setSpuTrack(track.id)
                                        currentSubtitleId = track.id
                                        globalPrefs.edit().putString("global_player_subtitle_lang", track.name).apply()
                                        subtitleMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Audio Tracks Menu
                    Box {
                        IconButton(
                            onClick = {
                                lastInteractionTime = System.currentTimeMillis()
                                val (subs, audios) = extractDetailedTracks(mediaPlayer)
                                availableSubtitles = subs
                                availableAudioTracks = audios
                                currentAudioTrackId = mediaPlayer.audioTrack
                                audioMenuExpanded = true
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Audiotrack,
                                contentDescription = "Audio Tracks",
                                tint = Color.White
                            )
                        }

                        DropdownMenu(
                            expanded = audioMenuExpanded,
                            onDismissRequest = { audioMenuExpanded = false },
                            modifier = Modifier
                                .widthIn(min = 160.dp, max = 220.dp)
                                .background(Color(0xFF1E1E1E))
                        ) {
                            // Audio Header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "AUDIO TRACKS",
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            HorizontalDivider(color = Color(0xFF2C2C2C), thickness = 0.5.dp)

                            if (availableAudioTracks.isEmpty()) {
                                DropdownMenuItem(
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    text = {
                                        Column {
                                            Text("Default Audio", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                            Text("Stereo", color = Color.Gray, fontSize = 10.sp)
                                        }
                                    },
                                    trailingIcon = { Icon(Icons.Filled.Check, contentDescription = "Active", tint = Color(0xFFE50914), modifier = Modifier.size(16.dp)) },
                                    onClick = { audioMenuExpanded = false }
                                )
                            } else {
                                availableAudioTracks.forEach { track ->
                                    DropdownMenuItem(
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        text = {
                                            Column(modifier = Modifier.padding(vertical = 1.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        track.language ?: track.name,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 13.sp,
                                                        maxLines = 1
                                                    )
                                                    track.codec?.let { codecName ->
                                                        Surface(
                                                            color = Color(0xFF2E3D4F),
                                                            shape = RoundedCornerShape(3.dp)
                                                        ) {
                                                            Text(
                                                                text = codecName,
                                                                color = Color(0xFF81D4FA),
                                                                fontSize = 8.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                track.detailTag?.let { detail ->
                                                    Text(
                                                        text = detail,
                                                        color = Color(0xFFAAAAAA),
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        },
                                        trailingIcon = {
                                            if (currentAudioTrackId == track.id) {
                                                Icon(Icons.Filled.Check, contentDescription = "Active", tint = Color(0xFFE50914), modifier = Modifier.size(16.dp))
                                            }
                                        },
                                        onClick = {
                                            mediaPlayer.setAudioTrack(track.id)
                                            currentAudioTrackId = track.id
                                            audioMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Aspect Ratio Button
                    IconButton(
                        onClick = {
                            lastInteractionTime = System.currentTimeMillis()
                            currentScaleTypeIndex = (currentScaleTypeIndex + 1) % scaleTypes.size
                            val (scaleType, label) = scaleTypes[currentScaleTypeIndex]
                            mediaPlayer.videoScale = scaleType
                            scaleFeedbackText = "Aspect Ratio: $label"
                            scaleFeedbackVisible = true
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fullscreen,
                            contentDescription = "Aspect Ratio",
                            tint = Color.White
                        )
                    }
                }

                // Center Play / Pause and Seek Buttons (Per user request: in middle, not at bottom)
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rewind -10s
                    IconButton(
                        onClick = {
                            lastInteractionTime = System.currentTimeMillis()
                            val target = (mediaPlayer.time - 10000L).coerceAtLeast(0L)
                            mediaPlayer.time = target
                            progressState.currentTimeMs = target
                            seekFeedbackText = "-10s"
                            seekFeedbackVisible = true
                        },
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "Rewind 10s",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Play / Pause in middle
                    IconButton(
                        onClick = {
                            lastInteractionTime = System.currentTimeMillis()
                            if (mediaPlayer.isPlaying) {
                                mediaPlayer.pause()
                            } else {
                                mediaPlayer.play()
                            }
                        },
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    // Forward +10s
                    IconButton(
                        onClick = {
                            lastInteractionTime = System.currentTimeMillis()
                            val target = (mediaPlayer.time + 10000L).coerceAtMost(mediaPlayer.length)
                            mediaPlayer.time = target
                            progressState.currentTimeMs = target
                            seekFeedbackText = "+10s"
                            seekFeedbackVisible = true
                        },
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "Forward 10s",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Bottom Controls Bar: Minimalist with Material Line Progress Bar
                VideoPlayerBottomBar(
                    progressState = progressState,
                    onSeekTo = { targetMs ->
                        lastInteractionTime = System.currentTimeMillis()
                        mediaPlayer.time = targetMs
                        progressState.currentTimeMs = targetMs
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

/**
 * Minimal, high-performance Bottom Bar containing only timestamps and the Material Line Progress Bar.
 * Isolated from parent recompositions.
 */
@Composable
private fun VideoPlayerBottomBar(
    progressState: PlaybackProgressState,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xDD000000))
                )
            )
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val displayTime = if (progressState.isDragging) {
                (progressState.dragFraction * progressState.totalDurationMs.coerceAtLeast(1L)).toLong()
            } else {
                progressState.currentTimeMs
            }

            Text(
                text = formatDuration(displayTime),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            MaterialLineProgressBar(
                progressState = progressState,
                onSeekTo = onSeekTo,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            )

            Text(
                text = formatDuration(progressState.totalDurationMs),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Modern Material Line progress scrubber.
 * Ultra smooth, lag-free, responsive with tap and drag gestures.
 */
@Composable
private fun MaterialLineProgressBar(
    progressState: PlaybackProgressState,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    val fraction = if (progressState.isDragging) {
        progressState.dragFraction
    } else if (progressState.totalDurationMs > 0L) {
        (progressState.currentTimeMs.toFloat() / progressState.totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(progressState.totalDurationMs) {
                detectTapGestures { offset ->
                    val w = size.width.coerceAtLeast(1)
                    val targetFraction = (offset.x / w).coerceIn(0f, 1f)
                    val targetMs = (targetFraction * progressState.totalDurationMs).toLong()
                    onSeekTo(targetMs)
                }
            }
            .pointerInput(progressState.totalDurationMs) {
                detectDragGestures(
                    onDragStart = { offset ->
                        progressState.isDragging = true
                        val w = size.width.coerceAtLeast(1)
                        progressState.dragFraction = (offset.x / w).coerceIn(0f, 1f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val w = size.width.coerceAtLeast(1)
                        progressState.dragFraction = (change.position.x / w).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        progressState.isDragging = false
                        val targetMs = (progressState.dragFraction * progressState.totalDurationMs).toLong()
                        onSeekTo(targetMs)
                    },
                    onDragCancel = {
                        progressState.isDragging = false
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val isScrubbing = progressState.isDragging
        val barHeight = if (isScrubbing) 6.dp else 4.dp
        val thumbRadiusDp = if (isScrubbing) 8.dp else 6.dp

        // Background Line (Material track)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .background(Color.White.copy(alpha = 0.28f), RoundedCornerShape(percent = 50))
        )

        // Played Line (Active Material Line in Netflix Red)
        val activeWidthDp = with(density) { (totalWidthPx * fraction).toDp() }
        Box(
            modifier = Modifier
                .width(activeWidthDp.coerceAtLeast(0.dp))
                .height(barHeight)
                .background(Color(0xFFE50914), RoundedCornerShape(percent = 50))
        )

        // Material Thumb Indicator
        val thumbOffsetPx = totalWidthPx * fraction
        val thumbOffsetDp = with(density) { thumbOffsetPx.toDp() } - thumbRadiusDp
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetDp.coerceAtLeast(0.dp))
                .size(thumbRadiusDp * 2)
                .background(Color(0xFFE50914), CircleShape)
        )
    }
}

@Composable
private fun GestureIndicatorOverlay(
    state: GestureOverlayState,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state.isVisible,
        modifier = modifier,
        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(150)),
        exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(200))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.82f), RoundedCornerShape(18.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Icon(
                imageVector = if (state.isVolume) Icons.AutoMirrored.Filled.VolumeUp else Icons.Filled.BrightnessHigh,
                contentDescription = if (state.isVolume) "Volume" else "Brightness",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .width(130.dp)
                    .height(6.dp),
                color = Color(0xFFE50914),
                trackColor = Color.White.copy(alpha = 0.25f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${(state.progress * 100).toInt()}%",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
