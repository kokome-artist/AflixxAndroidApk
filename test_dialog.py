import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

if 'var streamOrDownloadUrl by remember' not in content:
    content = content.replace(
        'var downloadConfirmUrl by remember { mutableStateOf<String?>(null) }',
        'var downloadConfirmUrl by remember { mutableStateOf<String?>(null) }\n    var streamOrDownloadUrl by remember { mutableStateOf<String?>(null) }'
    )

dialog_ui = """    if (streamOrDownloadUrl != null) {
        val jostFontFamily = androidx.compose.ui.text.font.FontFamily(
            androidx.compose.ui.text.font.Font(com.example.R.font.jost_bold, androidx.compose.ui.text.font.FontWeight.Bold)
        )
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { streamOrDownloadUrl = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            title = { Text("External Link", fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = { Text("How would you like to handle this link?", fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            confirmButton = {
                Button(onClick = {
                    val url = streamOrDownloadUrl!!
                    streamOrDownloadUrl = null
                    onPlayVideo(url)
                }, colors = ButtonDefaults.buttonColors(containerColor = RedPrimary), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) {
                    Text("Stream", color = Color.White, fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            dismissButton = {
                Button(onClick = {
                    val url = streamOrDownloadUrl!!
                    streamOrDownloadUrl = null
                    // Trigger download resolver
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
                                fileName = android.webkit.URLUtil.guessFileName(url, disposition, "video/mp4")
                                if (fileName.startsWith("dl_")) fileName = fileName.replace("dl_", "")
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
                }, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) {
                    Text("Download", color = Color.White, fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray
        )
    }"""

if 'streamOrDownloadUrl != null' not in content:
    content = content.replace('if (downloadConfirmUrl != null) {', dialog_ui + '\n\n    if (downloadConfirmUrl != null) {')

# Now replace the external link logic
old_logic = """                                // 4. Standard External links
                                val uri = Uri.parse(url)
                                val host = uri.host
                                if (host != null && !host.contains("aflixx.vercel.app")) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        context.startActivity(intent)
                                        return true
                                    } catch (e: Exception) {
                                        return false
                                    }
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
                                    coroutineScope.launch(Dispatchers.Main) {
                                        streamOrDownloadUrl = url
                                    }
                                    return true
                                }"""

content = content.replace(old_logic, new_logic)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
