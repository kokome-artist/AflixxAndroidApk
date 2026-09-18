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
import java.util.ArrayList

@OptIn(UnstableApi::class)
class SafeRenderersFactory(
    context: Context,
    private val customCodecSelector: MediaCodecSelector
) : DefaultRenderersFactory(context) {

    init {
        setEnableDecoderFallback(true)
        forceDisableMediaCodecAsynchronousQueueing()
        setMediaCodecSelector(customCodecSelector)
        setExtensionRendererMode(EXTENSION_RENDERER_MODE_PREFER)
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
                return if (formatSupport == C.FORMAT_EXCEEDS_CAPABILITIES &&
                    (format.sampleMimeType == MimeTypes.VIDEO_H265 || format.sampleMimeType == MimeTypes.VIDEO_H264)
                ) {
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
                val mediaFormat = super.getMediaFormat(
                    format,
                    codecMimeType,
                    codecMaxValues,
                    codecOperatingRate,
                    deviceNeedsNoPostProcessWorkaround,
                    tunnelingAudioSessionId
                )

                // Set non-realtime priority (1) and strip real-time priority & excessive operating rate
                // to prevent Codec2 CCodecResources query for system resources (error code 6 / err 0xe/14)
                try {
                    mediaFormat.setInteger(MediaFormat.KEY_PRIORITY, 1)
                } catch (e: Exception) {}

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    try {
                        mediaFormat.removeKey("priority")
                    } catch (e: Exception) {}
                    try {
                        mediaFormat.removeKey("operating-rate")
                    } catch (e: Exception) {}
                    try {
                        mediaFormat.removeKey("color-standard")
                        mediaFormat.removeKey("color-transfer")
                        mediaFormat.removeKey("color-range")
                        mediaFormat.removeKey("hdr-static-info")
                    } catch (e: Exception) {}
                }
                return mediaFormat
            }
        }
        out.add(safeRenderer)

        if (extensionRendererMode != EXTENSION_RENDERER_MODE_OFF) {
            val extensionCount = out.size
            try {
                val clazz = Class.forName("androidx.media3.decoder.vp9.LibvpxVideoRenderer")
                val constructor = clazz.getConstructor(
                    Long::class.javaPrimitiveType,
                    Handler::class.java,
                    VideoRendererEventListener::class.java,
                    Int::class.javaPrimitiveType
                )
                val extRenderer = constructor.newInstance(
                    allowedVideoJoiningTimeMs,
                    eventHandler,
                    eventListener,
                    50
                ) as Renderer
                out.add(if (extensionRendererMode == EXTENSION_RENDERER_MODE_PREFER) extensionCount - 1 else out.size, extRenderer)
            } catch (e: Exception) {}
            try {
                val clazz = Class.forName("androidx.media3.decoder.av1.Libgav1VideoRenderer")
                val constructor = clazz.getConstructor(
                    Long::class.javaPrimitiveType,
                    Handler::class.java,
                    VideoRendererEventListener::class.java,
                    Int::class.javaPrimitiveType
                )
                val extRenderer = constructor.newInstance(
                    allowedVideoJoiningTimeMs,
                    eventHandler,
                    eventListener,
                    50
                ) as Renderer
                out.add(if (extensionRendererMode == EXTENSION_RENDERER_MODE_PREFER) extensionCount - 1 else out.size, extRenderer)
            } catch (e: Exception) {}
        }
    }
}
