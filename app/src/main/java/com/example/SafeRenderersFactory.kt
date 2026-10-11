package com.example

import android.content.Context
import android.media.MediaFormat
import android.os.Build
import android.os.Handler
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.RendererCapabilities
import androidx.media3.exoplayer.mediacodec.MediaCodecAdapter
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer
import androidx.media3.exoplayer.video.VideoRendererEventListener
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory
import java.util.ArrayList

@OptIn(UnstableApi::class)
class SafeRenderersFactory(
    context: Context,
    private val customCodecSelector: MediaCodecSelector
) : NextRenderersFactory(context) {

    init {
        setEnableDecoderFallback(true)
        setMediaCodecSelector(customCodecSelector)
        setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
    }

    override fun getCodecAdapterFactory(): MediaCodecAdapter.Factory {
        val defaultFactory = super.getCodecAdapterFactory()
        return MediaCodecAdapter.Factory { configuration ->
            val adapter = defaultFactory.createAdapter(configuration)
            SafeMediaCodecAdapter(adapter)
        }
    }

    override fun buildVideoRenderers(
        context: Context,
        extensionRendererMode: Int,
        mediaCodecSelector: MediaCodecSelector,
        enableDecoderFallback: Boolean,
        eventHandler: Handler,
        eventListener: VideoRendererEventListener,
        allowedVideoJoiningTimeMs: Long,
        out: ArrayList<Renderer>
    ) {
        val safeRenderer = object : MediaCodecVideoRenderer(
            context,
            codecAdapterFactory,
            mediaCodecSelector,
            allowedVideoJoiningTimeMs,
            enableDecoderFallback,
            eventHandler,
            eventListener,
            50
        ) {
            override fun supportsFormat(
                mediaCodecSelector: MediaCodecSelector,
                format: Format
            ): Int {
                val support = super.supportsFormat(mediaCodecSelector, format)
                val formatSupport = RendererCapabilities.getFormatSupport(support)
                val isSupportedMime = format.sampleMimeType == MimeTypes.VIDEO_H265 ||
                        format.sampleMimeType == MimeTypes.VIDEO_H264 ||
                        format.sampleMimeType == MimeTypes.VIDEO_VP9 ||
                        format.sampleMimeType == MimeTypes.VIDEO_VP8 ||
                        format.sampleMimeType == MimeTypes.VIDEO_AV1 ||
                        format.sampleMimeType == MimeTypes.VIDEO_MP4V ||
                        format.sampleMimeType == MimeTypes.VIDEO_H263

                return if ((formatSupport == C.FORMAT_EXCEEDS_CAPABILITIES || formatSupport == C.FORMAT_UNSUPPORTED_SUBTYPE) && isSupportedMime) {
                    RendererCapabilities.create(
                        C.FORMAT_HANDLED,
                        RendererCapabilities.ADAPTIVE_SEAMLESS,
                        RendererCapabilities.TUNNELING_NOT_SUPPORTED
                    )
                } else {
                    support
                }
            }

            override fun getMediaFormat(
                format: Format,
                codecMimeType: String,
                codecMaxValues: CodecMaxValues,
                codecOperatingRate: Float,
                deviceNeedsNoPostProcessWorkaround: Boolean,
                tunnelingAudioSessionId: Int
            ): MediaFormat {
                return super.getMediaFormat(
                    format,
                    codecMimeType,
                    codecMaxValues,
                    codecOperatingRate,
                    deviceNeedsNoPostProcessWorkaround,
                    tunnelingAudioSessionId
                )
            }
        }
        out.add(safeRenderer)

        // Add NextLib FFmpeg video decoder extension fallback
        if (extensionRendererMode == EXTENSION_RENDERER_MODE_ON || extensionRendererMode == EXTENSION_RENDERER_MODE_PREFER) {
            try {
                val ffmpegRendererClass = Class.forName("io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegVideoRenderer")
                val constructor = ffmpegRendererClass.getConstructor(
                    Long::class.javaPrimitiveType,
                    Handler::class.java,
                    VideoRendererEventListener::class.java,
                    Int::class.javaPrimitiveType
                )
                val renderer = constructor.newInstance(
                    allowedVideoJoiningTimeMs,
                    eventHandler,
                    eventListener,
                    50
                ) as Renderer
                out.add(renderer)
            } catch (_: Exception) {}
        }
    }
}
