import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Add imports for Lifecycle
if 'import androidx.lifecycle.Lifecycle' not in content:
    content = content.replace('import androidx.compose.runtime.DisposableEffect',
                              'import androidx.compose.runtime.DisposableEffect\nimport androidx.lifecycle.Lifecycle\nimport androidx.lifecycle.LifecycleEventObserver\nimport androidx.compose.ui.platform.LocalLifecycleOwner')

# Find DisposableEffect(Unit) and replace it with Lifecycle aware one
target = """    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED"""

replacement = """    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
                if (exoPlayer.playbackState == androidx.media3.common.Player.STATE_ENDED) {
                    prefs.edit().remove(videoUrl).apply()
                } else {
                    prefs.edit().putLong(videoUrl, Math.max(0L, exoPlayer.currentPosition)).apply()
                }
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED"""

content = content.replace(target, replacement)

# Find onDispose {
target_dispose = """        onDispose {
            exoPlayer.removeListener(playerListener)"""

replacement_dispose = """        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val prefs = context.getSharedPreferences("VideoProgress", Context.MODE_PRIVATE)
            if (exoPlayer.playbackState == androidx.media3.common.Player.STATE_ENDED) {
                prefs.edit().remove(videoUrl).apply()
            } else {
                prefs.edit().putLong(videoUrl, Math.max(0L, exoPlayer.currentPosition)).apply()
            }
            exoPlayer.removeListener(playerListener)"""

content = content.replace(target_dispose, replacement_dispose)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

