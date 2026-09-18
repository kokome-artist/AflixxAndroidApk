package com.example

import android.media.MediaCodec
import android.media.MediaFormat
import android.os.Bundle
import android.os.Handler
import android.os.PersistableBundle
import android.view.Surface
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.decoder.CryptoInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecAdapter
import java.nio.ByteBuffer

@OptIn(UnstableApi::class)
class SafeMediaCodecAdapter(
    private val delegate: MediaCodecAdapter
) : MediaCodecAdapter {

    override fun dequeueInputBufferIndex(): Int {
        return try {
            delegate.dequeueInputBufferIndex()
        } catch (e: IllegalStateException) {
            MediaCodec.INFO_TRY_AGAIN_LATER
        }
    }

    override fun dequeueOutputBufferIndex(bufferInfo: MediaCodec.BufferInfo): Int {
        return try {
            delegate.dequeueOutputBufferIndex(bufferInfo)
        } catch (e: IllegalStateException) {
            MediaCodec.INFO_TRY_AGAIN_LATER
        }
    }

    override fun getOutputFormat(): MediaFormat = delegate.outputFormat

    override fun getInputBuffer(index: Int): ByteBuffer? = delegate.getInputBuffer(index)

    override fun getOutputBuffer(index: Int): ByteBuffer? = delegate.getOutputBuffer(index)

    override fun queueInputBuffer(
        index: Int,
        offset: Int,
        size: Int,
        presentationTimeUs: Long,
        flags: Int
    ) {
        try {
            delegate.queueInputBuffer(index, offset, size, presentationTimeUs, flags)
        } catch (e: IllegalStateException) {
            // Safe guard against native codec state transitions
        }
    }

    override fun queueSecureInputBuffer(
        index: Int,
        offset: Int,
        cryptoInfo: CryptoInfo,
        presentationTimeUs: Long,
        flags: Int
    ) {
        try {
            delegate.queueSecureInputBuffer(index, offset, cryptoInfo, presentationTimeUs, flags)
        } catch (e: IllegalStateException) {
            // Safe guard
        }
    }

    override fun releaseOutputBuffer(index: Int, render: Boolean) {
        try {
            delegate.releaseOutputBuffer(index, render)
        } catch (e: IllegalStateException) {
            // Safe guard
        }
    }

    override fun releaseOutputBuffer(index: Int, renderTimeStampNs: Long) {
        try {
            delegate.releaseOutputBuffer(index, renderTimeStampNs)
        } catch (e: IllegalStateException) {
            // Safe guard
        }
    }

    override fun flush() {
        try {
            delegate.flush()
        } catch (e: IllegalStateException) {
            // Suppress "flush() is valid only at Executing states; currently at Released state"
        }
    }

    override fun release() {
        try {
            delegate.release()
        } catch (e: Exception) {
            // Safe guard against released codec errors
        }
    }

    override fun setOnFrameRenderedListener(
        listener: MediaCodecAdapter.OnFrameRenderedListener,
        handler: Handler
    ) {
        delegate.setOnFrameRenderedListener(listener, handler)
    }

    override fun setOutputSurface(surface: Surface) {
        try {
            delegate.setOutputSurface(surface)
        } catch (e: IllegalStateException) {
            // Safe guard
        }
    }

    override fun setParameters(params: Bundle) {
        try {
            delegate.setParameters(params)
        } catch (e: IllegalStateException) {
            // Safe guard
        }
    }

    override fun setVideoScalingMode(scalingMode: Int) {
        try {
            delegate.setVideoScalingMode(scalingMode)
        } catch (e: IllegalStateException) {
            // Safe guard
        }
    }

    override fun needsReconfiguration(): Boolean = delegate.needsReconfiguration()

    override fun getMetrics(): PersistableBundle = delegate.metrics
}
