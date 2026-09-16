import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Add offline handling in WebViewClient
old_client = """                override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                    val url = request?.url?.toString() ?: ""
                    if (url.contains(".mp4") || url.contains(".mkv") || url.contains(".m3u8")) {
                        onPlayVideo(url)
                        return true
                    }
                    return false
                }
            }"""

new_client = """                override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                    val url = request?.url?.toString() ?: ""
                    if (url.contains(".mp4") || url.contains(".mkv") || url.contains(".m3u8")) {
                        onPlayVideo(url)
                        return true
                    }
                    return false
                }
                
                override fun onReceivedError(view: WebView?, request: android.webkit.WebResourceRequest?, error: android.webkit.WebResourceError?) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        view?.loadDataWithBaseURL(null, "<html><body style='background-color:black;color:white;display:flex;justify-content:center;align-items:center;height:100%;font-family:sans-serif;'><h2>You are offline. Please check your connection.</h2></body></html>", "text/html", "utf-8", null)
                    }
                }
            }"""
if "onReceivedError" not in content:
    content = content.replace(old_client, new_client)

# Fix Typography for AlertDialog
content = content.replace("Text(\"Confirm Download\", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)", "Text(\"Confirm Download\", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)")
content = content.replace("Text(\"Do you want to download ${downloadConfirmName}?\", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)", "Text(\"Do you want to download ${downloadConfirmName}?\", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)")
content = content.replace("Text(\"Download\", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)", "Text(\"Download\", style = androidx.compose.material3.MaterialTheme.typography.labelLarge)")
content = content.replace("Text(\"Cancel\", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)", "Text(\"Cancel\", style = androidx.compose.material3.MaterialTheme.typography.labelLarge)")

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)

