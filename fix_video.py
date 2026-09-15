import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

old_text = """                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = formatVideoTitle(videoUrl.substringAfterLast("/")),
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )"""

new_text = """                Spacer(modifier = Modifier.weight(1f))"""

vps = vps.replace(old_text, new_text)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

