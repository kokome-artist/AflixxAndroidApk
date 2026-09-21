package com.example

import android.content.Context
import android.util.AttributeSet
import androidx.media3.ui.PlayerView

class MyPlayerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PlayerView(context, attrs, defStyleAttr) {
    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun setSystemUiVisibility(visibility: Int) {
        // Ignore legacy system UI changes to prevent ExoPlayer from showing nav bar
    }
}
