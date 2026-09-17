import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

# First attempt at pause/resume might have been skipped because of the target string mismatch. Let's force it.
if "content://downloads/my_downloads" not in content:
    target_row = """                            Row {
                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED ||
                                                download.status == 193 || download.status == 194 || download.status == 195
                                val playPauseIcon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause
                                val playPauseTint = if (isPaused) Color.White else Color.Gray
                                
                                IconButton(onClick = { downloadManager.remove(download.id) }) {"""
    
    # Backup target in case the previous replacement partially succeeded
    backup_target = """                            Row {
                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED
                                val playPauseIcon = if (isPaused) androidx.compose.material.icons.Icons.Default.PlayArrow else androidx.compose.material.icons.Icons.Default.Pause
                                val playPauseTint = if (isPaused) Color.White else Color.Gray
                                
                                IconButton(onClick = { downloadManager.remove(download.id) }) {"""
                                
    replacement_row = """                            Row {
                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED || download.status == 193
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
                                        android.widget.Toast.makeText(context, "Pause/Resume not supported", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(playPauseIcon, contentDescription = if (isPaused) "Resume" else "Pause", tint = playPauseTint)
                                }
                                
                                IconButton(onClick = { downloadManager.remove(download.id) }) {"""

    if target_row in content:
        content = content.replace(target_row, replacement_row)
    elif backup_target in content:
        content = content.replace(backup_target, replacement_row)
    else:
        # Regex replacement if exact match fails
        content = re.sub(
            r'Row \{\s*val isPaused.*?IconButton\(onClick = \{ downloadManager\.remove\(download\.id\) \}\) \{',
            replacement_row.replace('                            Row {\n', 'Row {\n'),
            content,
            flags=re.DOTALL
        )

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)
