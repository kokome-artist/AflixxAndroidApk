import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

# 1. Add Pause import
content = content.replace('import androidx.compose.material.icons.filled.PlayArrow', 'import androidx.compose.material.icons.filled.PlayArrow\nimport androidx.compose.material.icons.filled.Pause')

# 2. Update Play/Pause logic
old_logic = """                                IconButton(onClick = { 
                                    android.widget.Toast.makeText(context, "Pause/Resume is handled automatically by Android System", android.widget.Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Pause", tint = Color.Gray)
                                }"""

new_logic = """                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED
                                val playPauseIcon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause
                                val playPauseTint = if (isPaused) Color.White else Color.Gray
                                
                                IconButton(onClick = { 
                                    val values = android.content.ContentValues()
                                    values.put("control", if (isPaused) 0 else 1) // 1 = pause, 0 = resume
                                    try {
                                        context.contentResolver.update(android.net.Uri.parse("content://downloads/my_downloads/${download.id}"), values, null, null)
                                    } catch(e: Exception) {
                                        android.widget.Toast.makeText(context, "Pause/Resume is restricted by system.", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(playPauseIcon, contentDescription = "Pause/Resume", tint = playPauseTint)
                                }"""

content = content.replace(old_logic, new_logic)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

