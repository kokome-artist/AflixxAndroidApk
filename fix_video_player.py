import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Add imports
imports = """import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
"""
content = content.replace("import androidx.compose.material3.DropdownMenuItem", "import androidx.compose.material3.DropdownMenuItem\n" + imports)

# 1. Fix System UI

sys_ui_target = """                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        isControllerVisible = visibility == View.VISIBLE
                        if (visibility == View.GONE) {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.GONE
                        } else {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.VISIBLE
                        }
                    })"""

sys_ui_replacement = """                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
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

if sys_ui_target in content:
    content = content.replace(sys_ui_target, sys_ui_replacement)
else:
    print("Could not find sys_ui_target")

# 2. Refactor DropdownMenu to ModalBottomSheet

# Find the box with subtitles
subtitle_target = """                Box {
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
                                val langCode = format.language
                                val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                    java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Subtitle ${i + 1}"
                                }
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
                }"""


subtitle_replacement = """                IconButton(onClick = { subtitleMenuExpanded = true }) {
                    Icon(Icons.Filled.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                }"""

# Find the box with audio
audio_target = """                Box {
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
                                val langCode = format.language
                                val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                    java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Audio ${i + 1}"
                                }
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
                }"""

audio_replacement = """                IconButton(onClick = { audioMenuExpanded = true }) {
                    Icon(Icons.Filled.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
                }"""

if subtitle_target in content:
    content = content.replace(subtitle_target, subtitle_replacement)
else:
    print("Could not find subtitle_target")

if audio_target in content:
    content = content.replace(audio_target, audio_replacement)
else:
    print("Could not find audio_target")


bottom_sheets_code = """
    if (subtitleMenuExpanded) {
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
    }

    if (audioMenuExpanded) {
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
    }
"""

content = content.replace("fun VideoPlayerScreen(", "@OptIn(ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(")

# Insert at the very end before the last closing brace
last_brace_index = content.rfind("}")
content = content[:last_brace_index] + bottom_sheets_code + content[last_brace_index:]

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
