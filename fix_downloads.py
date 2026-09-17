import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

# Add pause/resume functionality to ongoing downloads
target_row = """                            Row {
                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED ||
                                                download.status == 193 || download.status == 194 || download.status == 195
                                val playPauseIcon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause
                                val playPauseTint = if (isPaused) Color.White else Color.Gray
                                
                                IconButton(onClick = { downloadManager.remove(download.id) }) {"""
                                
replacement_row = """                            Row {
                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED
                                val playPauseIcon = if (isPaused) androidx.compose.material.icons.Icons.Default.PlayArrow else androidx.compose.material.icons.Icons.Default.Pause
                                val playPauseTint = if (isPaused) Color.White else Color.Gray
                                
                                IconButton(onClick = { 
                                    val contentValues = android.content.ContentValues()
                                    if (isPaused) {
                                        contentValues.put("control", 0) // Resume
                                    } else {
                                        contentValues.put("control", 1) // Pause
                                    }
                                    try {
                                        val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                        context.contentResolver.update(uri, contentValues, null, null)
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(context, "Pause/Resume not supported by device provider", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(playPauseIcon, contentDescription = if (isPaused) "Resume" else "Pause", tint = playPauseTint)
                                }
                                
                                IconButton(onClick = { downloadManager.remove(download.id) }) {"""

content = content.replace(target_row, replacement_row)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)
