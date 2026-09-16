import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Remove the greedy download resolver block
greedy_block = """                                } else if (host != null && !host.contains("aflixx.vercel.app")) {
                                    // Direct link - trigger download resolver directly
                                    android.widget.Toast.makeText(context, "Resolving download...", android.widget.Toast.LENGTH_SHORT).show()
                                    coroutineScope.launch(Dispatchers.IO) {
                                        try {
                                            val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                                            connection.requestMethod = "HEAD"
                                            connection.instanceFollowRedirects = true
                                            connection.connect()
                                            var fileName = ""
                                            val disposition = connection.getHeaderField("Content-Disposition")
                                            if (disposition != null && disposition.contains("filename=")) {
                                                val matcher = java.util.regex.Pattern.compile("filename=\\"?(.*?)\\"?($|;)").matcher(disposition)
                                                if (matcher.find()) {
                                                    fileName = matcher.group(1) ?: ""
                                                }
                                            }
                                            if (fileName.isEmpty()) {
                                                val pathPath = java.net.URL(url).path
                                                fileName = android.webkit.URLUtil.guessFileName(url, disposition, "video/mp4")
                                                if (fileName.startsWith("dl_")) fileName = fileName.replace("dl_", "") // cleanup generic names if any
                                            }
                                            
                                            // Make sure we have a proper extension, but respect known ones
                                            if (!fileName.contains(".")) {
                                                if (url.endsWith(".srt")) fileName += ".srt"
                                                else if (url.endsWith(".zip")) fileName += ".zip"
                                                else if (url.endsWith(".vtt")) fileName += ".vtt"
                                                else fileName += ".mp4"
                                            }
                                            
                                            fileName = fileName.replace("[\\\\/:*?\\"<>|]".toRegex(), "_")
                                            val formattedTitle = formatVideoTitle(fileName)
                                            val extension = fileName.substringAfterLast(".", "")
                                            val finalFileName = if (extension.isNotEmpty() && !formattedTitle.endsWith(extension)) "$formattedTitle.$extension" else formattedTitle
                                            
                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = finalFileName
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = "downloaded_file.mp4"
                                            }
                                        }
                                    }
                                    return true"""

content = content.replace(greedy_block, "")

# Fix the onReceivedError to avoid showing offline screen for intent scheme errors
error_block = """                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    hasError = true
                                }
                            }"""

new_error_block = """                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    val errorCode = error?.errorCode ?: 0
                                    // Don't show offline screen for unsupported schemes (like intent://)
                                    if (errorCode != android.webkit.WebViewClient.ERROR_UNSUPPORTED_SCHEME && 
                                        errorCode != android.webkit.WebViewClient.ERROR_UNKNOWN_URL_SCHEME) {
                                        hasError = true
                                    }
                                }
                            }"""

content = content.replace(error_block, new_error_block)

# Restore software layer type to avoid MESA errors but keep WebView rendering
layer_target = "settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT"
layer_replacement = "settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT\\n                        setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)"
content = content.replace(layer_target, layer_replacement)


with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
