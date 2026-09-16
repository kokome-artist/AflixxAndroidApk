import re

with open('app/src/main/java/com/example/MainActivity.kt', 'r') as f:
    content = f.read()

# Transitions for Video Player
old_video_anim = """                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Video,
                        enter = androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.fadeOut()
                    )"""

new_video_anim = """                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Video,
                        enter = androidx.compose.animation.slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = androidx.compose.animation.core.tween(400, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(400)),
                        exit = androidx.compose.animation.slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = androidx.compose.animation.core.tween(400, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(400))
                    )"""

content = content.replace(old_video_anim, new_video_anim)

# Transitions for Downloads
old_dl_anim = """                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Downloads,
                        enter = androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.fadeOut()
                    )"""

new_dl_anim = """                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Downloads,
                        enter = androidx.compose.animation.slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = androidx.compose.animation.core.tween(400, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(400)),
                        exit = androidx.compose.animation.slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = androidx.compose.animation.core.tween(400, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(400))
                    )"""

content = content.replace(old_dl_anim, new_dl_anim)

with open('app/src/main/java/com/example/MainActivity.kt', 'w') as f:
    f.write(content)

