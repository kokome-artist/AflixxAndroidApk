package com.example

import androidx.media3.common.Format
import androidx.media3.common.Tracks
import androidx.media3.common.C
import java.util.Locale

data class UiTrackItem(
    val groupIndex: Int,
    val trackIndex: Int,
    val group: Tracks.Group,
    val title: String,
    val description: String,
    val isSelected: Boolean,
    val languageCode: String?
)

fun extractAudioTracks(tracks: Tracks): List<UiTrackItem> {
    val result = mutableListOf<UiTrackItem>()
    val audioGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
    var trackCount = 0
    audioGroups.forEachIndexed { gIdx, group ->
        for (i in 0 until group.length) {
            trackCount++
            val format = group.mediaTrackGroup.getFormat(i)
            val isSelected = group.isTrackSelected(i)
            val langCode = format.language
            val name = if (!langCode.isNullOrEmpty() && langCode != "und" && langCode.length <= 5) {
                try {
                    Locale(langCode).displayLanguage.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                } catch (_: Exception) {
                    "Audio $trackCount"
                }
            } else if (!format.label.isNullOrEmpty()) {
                format.label!!
            } else {
                "Audio $trackCount"
            }
            val desc = getAudioTrackDescription(format)
            result.add(
                UiTrackItem(
                    groupIndex = gIdx,
                    trackIndex = i,
                    group = group,
                    title = name,
                    description = desc,
                    isSelected = isSelected,
                    languageCode = langCode
                )
            )
        }
    }
    return result
}

fun extractSubtitleTracks(tracks: Tracks): List<UiTrackItem> {
    val result = mutableListOf<UiTrackItem>()
    val textGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
    var trackCount = 0
    textGroups.forEachIndexed { gIdx, group ->
        for (i in 0 until group.length) {
            trackCount++
            val format = group.mediaTrackGroup.getFormat(i)
            val isSelected = group.isTrackSelected(i)
            val langCode = format.language
            val name = if (!langCode.isNullOrEmpty() && langCode != "und" && langCode.length <= 5) {
                try {
                    Locale(langCode).displayLanguage.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                } catch (_: Exception) {
                    "Subtitle $trackCount"
                }
            } else if (!format.label.isNullOrEmpty()) {
                format.label!!
            } else {
                "Subtitle $trackCount"
            }
            val desc = getSubtitleTrackDescription(format)
            result.add(
                UiTrackItem(
                    groupIndex = gIdx,
                    trackIndex = i,
                    group = group,
                    title = name,
                    description = desc,
                    isSelected = isSelected,
                    languageCode = langCode
                )
            )
        }
    }
    return result
}

fun getAudioTrackDescription(format: Format): String {
    val details = mutableListOf<String>()
    
    // Codec
    val mimeType = format.sampleMimeType ?: ""
    val codec = when {
        mimeType.contains("ac3") -> "Dolby Digital (AC3)"
        mimeType.contains("eac3") -> "Dolby Digital Plus (E-AC3)"
        mimeType.contains("dts") -> "DTS"
        mimeType.contains("mp4a") || mimeType.contains("aac") -> "AAC"
        mimeType.contains("opus") -> "Opus"
        mimeType.contains("flac") -> "FLAC"
        mimeType.contains("mpeg-L2") -> "MP2"
        mimeType.contains("mpeg") -> "MP3"
        mimeType.isNotEmpty() -> mimeType.substringAfterLast("/")
        else -> ""
    }
    if (codec.isNotEmpty()) details.add(codec)
    
    // Channels
    val channels = when (format.channelCount) {
        1 -> "Mono"
        2 -> "Stereo"
        6 -> "5.1"
        8 -> "7.1"
        else -> if (format.channelCount > 0) "${format.channelCount} Channels" else ""
    }
    if (channels.isNotEmpty()) details.add(channels)
    
    // Bitrate
    if (format.bitrate > 0) {
        details.add("${format.bitrate / 1000} kbps")
    }
    
    return details.joinToString(" • ")
}

fun getSubtitleTrackDescription(format: Format): String {
    val details = mutableListOf<String>()
    
    // Label if present
    if (!format.label.isNullOrEmpty() && format.label != format.language) {
        details.add(format.label!!)
    }
    
    // Codec
    val mimeType = format.sampleMimeType ?: ""
    val formatName = when {
        mimeType.contains("subrip") -> "SRT"
        mimeType.contains("vtt") -> "VTT"
        mimeType.contains("ssa") || mimeType.contains("ass") -> "ASS/SSA"
        mimeType.contains("pgs") -> "PGS"
        mimeType.contains("dvb") -> "DVB"
        mimeType.isNotEmpty() -> mimeType.substringAfterLast("/")
        else -> ""
    }
    if (formatName.isNotEmpty()) details.add(formatName)
    
    return details.joinToString(" • ")
}
