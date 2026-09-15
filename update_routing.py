import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

# 1. Replace the external links routing to just trigger download resolver
old_logic = """                                // 4. Standard External links
                                val uri = Uri.parse(url)
                                val host = uri.host
                                if (host != null && host.contains("omg10.com")) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        context.startActivity(intent)
                                        return true
                                    } catch (e: Exception) {
                                        return false
                                    }
                                } else if (host != null && !host.contains("aflixx.vercel.app")) {
                                    coroutineScope.launch(Dispatchers.Main) {
                                        streamOrDownloadUrl = url
                                    }
                                    return true
                                }"""

new_logic = """                                // 4. Standard External links
                                val uri = Uri.parse(url)
                                val host = uri.host
                                if (host != null && host.contains("omg10.com")) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        context.startActivity(intent)
                                        return true
                                    } catch (e: Exception) {
                                        return false
                                    }
                                } else if (host != null && !host.contains("aflixx.vercel.app")) {
                                    // Direct link - trigger download resolver directly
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
                                    return true
                                }"""

wvs = wvs.replace(old_logic, new_logic)

# 2. Remove the streamOrDownloadUrl dialog
# We'll use regex to remove the `if (streamOrDownloadUrl != null) { ... }` block
stream_dialog_regex = r'\s*if\s*\(streamOrDownloadUrl\s*!=\s*null\)\s*\{[\s\S]*?dismissButton\s*=\s*\{[\s\S]*?\}\s*,\s*containerColor[\s\S]*?\)\s*\}'
wvs = re.sub(stream_dialog_regex, '', wvs)

# 3. Remove `var streamOrDownloadUrl by remember { mutableStateOf<String?>(null) }`
wvs = wvs.replace('var streamOrDownloadUrl by remember { mutableStateOf<String?>(null) }', '')

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)
