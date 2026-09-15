import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# 1. Remove subSearch states and network logic
content = re.sub(r'var showSearchDialog by remember.*?\n', '', content)
content = re.sub(r'var searchQuery by remember.*?\n', '', content)
content = re.sub(r'var initialSearchTitle by remember.*?\n', '', content)
content = re.sub(r'LaunchedEffect\(videoUrl\) \{.*?withContext\(Dispatchers\.Main\) \{.*?initialSearchTitle.*?\}\n\s*\}\n\s*\}\n', '', content, flags=re.DOTALL)
content = re.sub(r'var isSearchingSubs by remember.*?\n', '', content)
content = re.sub(r'var subSearchResults by remember.*?\n', '', content)
content = re.sub(r'var subSearchStatus by remember.*?\n', '', content)
content = re.sub(r'var selectedLanguage by remember.*?\n', '', content)
content = re.sub(r'val subtitleLanguages = remember.*?\}\n\s*\}\n', '', content, flags=re.DOTALL)
content = re.sub(r'val subtitlePicker = rememberLauncherForActivityResult.*?\}\n\s*\}\n', '', content, flags=re.DOTALL)
content = re.sub(r'var subtitleUri by remember \{ mutableStateOf<android\.net\.Uri\?>\(null\) \}', '''var seekFeedbackText by remember { mutableStateOf("") }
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
    }''', content)

# 2. Update LaunchedEffect for videoUrl and subtitleConfigurations
content = re.sub(r'androidx\.compose\.runtime\.LaunchedEffect\(videoUrl, subtitleUri\) \{.*?exoPlayer\.setMediaItem\(mediaItemBuilder\.build\(\)\)', '''androidx.compose.runtime.LaunchedEffect(videoUrl) {
        val mediaItemBuilder = MediaItem.Builder().setUri(videoUrl)
        if (subtitleConfigurations.isNotEmpty()) {
            mediaItemBuilder.setSubtitleConfigurations(subtitleConfigurations)
        }
        val currentPos = exoPlayer.currentPosition
        exoPlayer.setMediaItem(mediaItemBuilder.build())''', content, flags=re.DOTALL)

# 3. Handle ControllerVisibilityListener to hide exo_bottom_bar
content = re.sub(r'setControllerVisibilityListener\(PlayerView\.ControllerVisibilityListener \{ visibility ->.*?\}\)', '''setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        isControllerVisible = visibility == View.VISIBLE
                        if (visibility == View.GONE) {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.GONE
                        }
                    })''', content, flags=re.DOTALL)

# 4. Handle Subtitle and Setting buttons immersive dialogs
replacement_buttons = '''
                    val subtitleButton = findViewById<View>(androidx.media3.ui.R.id.exo_subtitle)
                    subtitleButton?.setOnClickListener {
                        val builder = androidx.media3.ui.TrackSelectionDialogBuilder(context, "Subtitles", exoPlayer, androidx.media3.common.C.TRACK_TYPE_TEXT)
                        val dialog = builder.build()
                        dialog.window?.setFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                        dialog.show()
                        dialog.window?.decorView?.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN)
                        dialog.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                    }
                    val settingsButton = findViewById<View>(androidx.media3.ui.R.id.exo_settings)
                    settingsButton?.setOnClickListener {
                        val builder = androidx.media3.ui.TrackSelectionDialogBuilder(context, "Audio Tracks", exoPlayer, androidx.media3.common.C.TRACK_TYPE_AUDIO)
                        val dialog = builder.build()
                        dialog.window?.setFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                        dialog.show()
                        dialog.window?.decorView?.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN)
                        dialog.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                    }
'''
content = re.sub(r'val subtitleButton = findViewById<View>\(androidx\.media3\.ui\.R\.id\.exo_subtitle\)\n.*?val settingsButton = findViewById<View>\(androidx\.media3\.ui\.R\.id\.exo_settings\)', replacement_buttons.strip(), content, flags=re.DOTALL)

# 5. Fix double tap logic
replacement_seek = '''
                                        exoPlayer.seekTo(seekPosition)
                                        
                                        seekFeedbackText = if (isRightSide) "+10s" else "-10s"
                                        seekFeedbackVisible = true
                                        
                                        tapCount = 0
'''
content = re.sub(r'exoPlayer\.seekTo\(seekPosition\).*?// Show seek feedback logic here if desired.*?tapCount = 0', replacement_seek.strip(), content, flags=re.DOTALL)

# 6. Remove the showSearchDialog UI overlay entirely
content = re.sub(r'if \(isControllerVisible\) \{.*?\}\n\s*if \(showSearchDialog\) \{.*?\n\s*\}\n\s*\}\n\s*\}\n\s*\}\n', '}\n}\n', content, flags=re.DOTALL)

# Also add the seek feedback animated visibility at the end of the Box
seek_ui = '''
        androidx.compose.animation.AnimatedVisibility(
            visible = seekFeedbackVisible,
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(seekFeedbackText, color = Color.White, fontSize = androidx.compose.ui.unit.sp(24), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }
    }
}
'''
# Find the end of the Box in VideoPlayerScreen and replace it
# The Box ends right before the closing brace of VideoPlayerScreen
content = content.rsplit('    }\n}', 1)[0] + seek_ui

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

