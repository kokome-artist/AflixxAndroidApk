import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

# Add Toast for direct links
old_direct_link = """                                } else if (host != null && !host.contains("aflixx.vercel.app")) {
                                    // Direct link - trigger download resolver directly
                                    coroutineScope.launch(Dispatchers.IO) {"""

new_direct_link = """                                } else if (host != null && !host.contains("aflixx.vercel.app")) {
                                    // Direct link - trigger download resolver directly
                                    android.widget.Toast.makeText(context, "Resolving download...", android.widget.Toast.LENGTH_SHORT).show()
                                    coroutineScope.launch(Dispatchers.IO) {"""

wvs = wvs.replace(old_direct_link, new_direct_link)

# Update AlertDialog for download
old_dialog = r"""    if \(downloadConfirmUrl != null\) \{
        androidx\.compose\.material3\.AlertDialog\(
            onDismissRequest = \{ downloadConfirmUrl = null \},
            title = \{ Text\("Confirm Download"\) \},
            text = \{ Text\("Do you want to download \$\{downloadConfirmName\}\?"\) \},
            confirmButton = \{
                Button\(onClick = \{
                    val url = downloadConfirmUrl!!
                    val fileName = downloadConfirmName!!
                    downloadConfirmUrl = null
                    
                    val downloadManager = context\.getSystemService\(android\.content\.Context\.DOWNLOAD_SERVICE\) as android\.app\.DownloadManager
                    val request = android\.app\.DownloadManager\.Request\(android\.net\.Uri\.parse\(url\)\)
                        \.setTitle\(fileName\)
                        \.setDescription\("Downloading file to secure app storage..."\)
                        \.setNotificationVisibility\(android\.app\.DownloadManager\.Request\.VISIBILITY_VISIBLE_NOTIFY_COMPLETED\)
                        \.setDestinationInExternalFilesDir\(context, android\.os\.Environment\.DIRECTORY_DOWNLOADS, fileName\)
                    downloadManager\.enqueue\(request\)
                    android\.widget\.Toast\.makeText\(context, "Download started: \$fileName", android\.widget\.Toast\.LENGTH_SHORT\)\.show\(\)
                \}, colors = ButtonDefaults\.buttonColors\(containerColor = RedPrimary\)\) \{
                    Text\("Download", color = Color\.White\)
                \}
            \},
            dismissButton = \{
                androidx\.compose\.material3\.TextButton\(onClick = \{ downloadConfirmUrl = null \}\) \{
                    Text\("Cancel", color = Color\.Gray\)
                \}
            \},
            containerColor = Color\(0xFF1E1E1E\),
            titleContentColor = Color\.White,
            textContentColor = Color\.LightGray
        \)"""

new_dialog = """    if (downloadConfirmUrl != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { downloadConfirmUrl = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
            title = { Text("Confirm Download", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = { Text("Do you want to download ${downloadConfirmName}?", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            confirmButton = {
                Button(onClick = {
                    val url = downloadConfirmUrl!!
                    val fileName = downloadConfirmName!!
                    downloadConfirmUrl = null
                    
                    val downloadManager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                    val request = android.app.DownloadManager.Request(android.net.Uri.parse(url))
                        .setTitle(fileName)
                        .setDescription("Downloading file to secure app storage...")
                        .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalFilesDir(context, android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
                    downloadManager.enqueue(request)
                    android.widget.Toast.makeText(context, "Download started: $fileName", android.widget.Toast.LENGTH_SHORT).show()
                }, colors = ButtonDefaults.buttonColors(containerColor = RedPrimary), shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)) {
                    Text("Download", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { downloadConfirmUrl = null }, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)) {
                    Text("Cancel", color = Color.Gray, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray
        )"""

wvs = re.sub(old_dialog, new_dialog, wvs)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)

