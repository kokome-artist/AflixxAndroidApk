import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

bad_start = """
@Composable
fun WebViewScreen(onPlayVideo: (String) -> Unit, onOpenDownloads: () -> Unit) {
    var isOffline by remember { mutableStateOf(false) }"""

good_start = """
@Composable
fun WebViewScreen(onPlayVideo: (String) -> Unit, onOpenDownloads: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isOffline by remember { mutableStateOf(false) }"""

content = content.replace(bad_start, good_start)

# Also fix the duplicate `}` before `if (downloadConfirmUrl != null) {`
content = content.replace("    }\n    if (downloadConfirmUrl != null) {", "    if (downloadConfirmUrl != null) {")

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
