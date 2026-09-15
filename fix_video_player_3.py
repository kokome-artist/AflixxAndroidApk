with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace('                    visible = seekFeedbackVisible', '        androidx.compose.animation.AnimatedVisibility(\n            visible = seekFeedbackVisible')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
