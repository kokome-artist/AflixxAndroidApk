import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Replace the separate bottom sheets with inline DropdownMenus
target_sheets = re.search(r'    if \(subtitleMenuExpanded\).*?}\n}\n$', content, re.DOTALL)
if target_sheets:
    content = content.replace(target_sheets.group(0), "}\n")
    
# Replace the IconButtons to wrap them in Box with DropdownMenu
target_icons = """                IconButton(onClick = { subtitleMenuExpanded = true }) {
                    Icon(Icons.Filled.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                }

                IconButton(onClick = { audioMenuExpanded = true }) {
                    Icon(Icons.Filled.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
                }"""

replace_icons = """                Box {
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
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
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
                }"""

content = content.replace(target_icons, replace_icons)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
