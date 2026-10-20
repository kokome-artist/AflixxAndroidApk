package com.example

import android.content.Context
import android.util.AttributeSet
import androidx.media3.ui.PlayerView

class MyPlayerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PlayerView(context, attrs, defStyleAttr) {
    override fun setSystemUiVisibility(visibility: Int) {
        // Ignore legacy system UI changes to prevent ExoPlayer from showing nav bar
    }

    override fun performClick(): Boolean {
        // Suppress PlayerView's automatic controller toggle on raw clicks.
        // Controller visibility is strictly managed by confirmed single-tap gestures.
        return false
    }
}
