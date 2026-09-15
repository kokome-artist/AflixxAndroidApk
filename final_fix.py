with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace('androidx.compose.ui.unit.sp(24)', '24.sp')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    dl_content = f.read()

dl_content = dl_content.replace('import Icons.Default.PlayArrow', 'import androidx.compose.material.icons.filled.PlayArrow')

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(dl_content)
