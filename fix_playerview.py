import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Replace PlayerView with CustomPlayerView in the factory
target = """            factory = { ctx ->
                PlayerView(ctx).apply {"""
                
replace = """            factory = { ctx ->
                object : PlayerView(ctx) {
                    override fun setSystemUiVisibility(visibility: Int) {
                        // Ignore legacy system UI changes to prevent ExoPlayer from showing nav bar
                    }
                }.apply {"""

content = content.replace(target, replace)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
