import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Remove FAB
fab_block = """            FloatingActionButton(
                onClick = onOpenDownloads,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(32.dp),
                containerColor = RedPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Download, contentDescription = "Downloads")
            }"""
content = content.replace(fab_block, "")

# Add JS Interface
target_js = "                        settings.javaScriptEnabled = true"
replacement_js = """                        settings.javaScriptEnabled = true
                        addJavascriptInterface(object : Any() {
                            @android.webkit.JavascriptInterface
                            fun openDownloads() {
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                    onOpenDownloads()
                                }
                            }
                        }, "AndroidApp")"""
content = content.replace(target_js, replacement_js)

# Add URL interceptor for downloads
target_url = """                                val url = request?.url?.toString() ?: return false
                                
                                // 1. Download Links (HTTP/HTTPS) -> Internal Downloader"""
replacement_url = """                                val url = request?.url?.toString() ?: return false
                                
                                // Intercept Downloads navigation from site
                                if (url.endsWith("/downloads") || url.startsWith("app://downloads")) {
                                    onOpenDownloads()
                                    return true
                                }
                                
                                // 1. Download Links (HTTP/HTTPS) -> Internal Downloader"""
content = content.replace(target_url, replacement_url)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)

