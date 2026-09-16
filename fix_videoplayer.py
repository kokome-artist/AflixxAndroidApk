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
                val view = android.view.LayoutInflater.from(ctx).inflate(R.layout.custom_player_view, null) as com.example.MyPlayerView
                view.apply {"""

content = content.replace(target, replace)

# Fix the casting in update
update_target = """            update = { playerView ->
                playerView.resizeMode = resizeModeState
            }"""

update_replace = """            update = { playerView ->
                (playerView as androidx.media3.ui.PlayerView).resizeMode = resizeModeState
            }"""

content = content.replace(update_target, update_replace)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
