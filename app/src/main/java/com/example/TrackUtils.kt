package com.example

import androidx.media3.common.Format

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
