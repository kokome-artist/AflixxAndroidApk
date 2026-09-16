import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# 1. Remove the old DialogBuilders
dialog_block = re.search(r'val subtitleButton.*?clearFlags\(android\.view\.WindowManager\.LayoutParams\.FLAG_NOT_FOCUSABLE\)\n                    }', content, re.DOTALL)
if dialog_block:
    content = content.replace(dialog_block.group(0), """
                    val subtitleButton = findViewById<View>(androidx.media3.ui.R.id.exo_subtitle)
                    subtitleButton?.visibility = View.GONE
                    val settingsButton = findViewById<View>(androidx.media3.ui.R.id.exo_settings)
                    settingsButton?.visibility = View.GONE
""")

# 2. Add SharedPreferences for resume support
# Look for currentPos
current_pos_block = """        val currentPos = exoPlayer.currentPosition
        exoPlayer.setMediaItem(mediaItemBuilder.build())
        if (currentPos > 0) exoPlayer.seekTo(currentPos)"""

new_current_pos_block = """        val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
        val savedPos = prefs.getLong(videoUrl, 0L)
        exoPlayer.setMediaItem(mediaItemBuilder.build())
        if (savedPos > 0) exoPlayer.seekTo(savedPos)"""
content = content.replace(current_pos_block, new_current_pos_block)

# 3. Save position in DisposableEffect
dispose_block = """        onDispose {
            exoPlayer.removeListener(playerListener)
            exoPlayer.release()"""

new_dispose_block = """        onDispose {
            val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
            prefs.edit().putLong(videoUrl, exoPlayer.currentPosition).apply()
            
            exoPlayer.removeListener(playerListener)
            exoPlayer.release()"""
content = content.replace(dispose_block, new_dispose_block)

# 4. Add TopBar Icons + Dropdowns + Subtitle Picker
# Let's find the Spacer in TopBar
top_bar_spacer = """                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {"""

new_top_bar = """                Spacer(modifier = Modifier.weight(1f))
                
                var audioMenuExpanded by remember { mutableStateOf(false) }
                var subtitleMenuExpanded by remember { mutableStateOf(false) }
                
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
                    DropdownMenu(expanded = subtitleMenuExpanded, onDismissRequest = { subtitleMenuExpanded = false }) {
                        val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                        if (textGroups.isEmpty()) {
                            DropdownMenuItem(text = { Text("No Subtitles", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) }, onClick = { subtitleMenuExpanded = false })
                        }
                        textGroups.forEach { group ->
                            for (i in 0 until group.length) {
                                val format = group.mediaTrackGroup.getFormat(i)
                                val isSelected = group.isTrackSelected(i)
                                val name = format.label ?: format.language ?: "Subtitle ${i + 1}"
                                DropdownMenuItem(
                                    text = { Text(name, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = if(isSelected) Color.Red else Color.Unspecified) },
                                    onClick = {
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(i)))
                                            .build()
                                        subtitleMenuExpanded = false
                                    }
                                )
                            }
                        }
                        // Option to disable subtitles
                        DropdownMenuItem(
                            text = { Text("Turn Off", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) },
                            onClick = {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                    .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                                    .build()
                                subtitleMenuExpanded = false
                            }
                        )
                    }
                }

                Box {
                    IconButton(onClick = { audioMenuExpanded = true }) {
                        Icon(Icons.Filled.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
                    }
                    DropdownMenu(expanded = audioMenuExpanded, onDismissRequest = { audioMenuExpanded = false }) {
                        val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                        if (audioGroups.isEmpty()) {
                            DropdownMenuItem(text = { Text("Default Audio", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) }, onClick = { audioMenuExpanded = false })
                        }
                        audioGroups.forEach { group ->
                            for (i in 0 until group.length) {
                                val format = group.mediaTrackGroup.getFormat(i)
                                val isSelected = group.isTrackSelected(i)
                                val name = format.label ?: format.language ?: "Audio ${i + 1}"
                                DropdownMenuItem(
                                    text = { Text(name, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = if(isSelected) Color.Red else Color.Unspecified) },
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

                IconButton(onClick = {"""

content = content.replace(top_bar_spacer, new_top_bar)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

