import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Subtitle UI Replace
sub_target = """    if (subtitleMenuExpanded) {
        ModalBottomSheet(
            onDismissRequest = { subtitleMenuExpanded = false },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    text = "Subtitles",
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                LazyColumn {
                    val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                    
                    item {
                        val isTurnedOff = textGroups.all { group ->
                            (0 until group.length).none { group.isTrackSelected(it) }
                        }
                        ListItem(
                            headlineContent = { Text("Turn Off", color = Color.White) },
                            trailingContent = { if (isTurnedOff) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                    .setIgnoredTextSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                                    .build()
                                subtitleMenuExpanded = false
                            }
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
                            
                            ListItem(
                                headlineContent = { Text(name, color = Color.White) },
                                trailingContent = { if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(i)))
                                        .build()
                                    subtitleMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }"""

sub_replace = """    if (subtitleMenuExpanded) {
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
    }"""

audio_target = """    if (audioMenuExpanded) {
        ModalBottomSheet(
            onDismissRequest = { audioMenuExpanded = false },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    text = "Audio Tracks",
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                LazyColumn {
                    val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                    if (audioGroups.isEmpty()) {
                        item {
                            ListItem(
                                headlineContent = { Text("Default Audio", color = Color.White) },
                                trailingContent = { Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { audioMenuExpanded = false }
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
                            
                            ListItem(
                                headlineContent = { Text(name, color = Color.White) },
                                trailingContent = { if (isSelected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.Red) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable {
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
        }
    }"""

audio_replace = """    if (audioMenuExpanded) {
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
    }"""

content = content.replace(sub_target, sub_replace)
content = content.replace(audio_target, audio_replace)

# Now fix the navigation bar issue
nav_target = """                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        isControllerVisible = visibility == View.VISIBLE
                        if (visibility == View.GONE) {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.GONE
                        } else {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.VISIBLE
                        }
                        
                        val window = (context as? android.app.Activity)?.window ?: (ctx as? android.app.Activity)?.window
                        if (window != null) {
                            val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                            insetsController.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                        }
                    })"""
                    
nav_replace = """                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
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
                    }"""

content = content.replace(nav_target, nav_replace)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
