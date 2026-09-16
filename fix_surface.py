import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

target = """            factory = { ctx ->
                object : PlayerView(ctx) {
                    override fun setSystemUiVisibility(visibility: Int) {
                        // Ignore legacy system UI changes to prevent ExoPlayer from showing nav bar
                    }
                }.apply {"""

replace = """            factory = { ctx ->
                val view = android.view.LayoutInflater.from(ctx).inflate(R.layout.custom_player_view, null) as androidx.media3.ui.PlayerView
                // Wrap to prevent system UI visibility changes
                val wrapper = object : android.widget.FrameLayout(ctx) {
                    override fun setSystemUiVisibility(visibility: Int) {}
                }
                wrapper.addView(view)
                
                view.apply {"""

# Replace and adjust return
content = content.replace(target, replace)

# Wait, we need to return `wrapper` or `view`? The factory must return the View that will be added to the compose hierarchy.
# If we return `wrapper`, then `update = { playerView -> playerView.resizeMode = resizeModeState }` will fail because `wrapper` is a FrameLayout, not a PlayerView!
