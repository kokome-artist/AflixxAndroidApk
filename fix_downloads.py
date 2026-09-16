import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

target = """                                IconButton(onClick = { 
                                    try {
                                        val values = android.content.ContentValues()
                                        // 1 is CONTROL_PAUSED, 0 is CONTROL_RUN
                                        values.put("control", if (isPaused) 0 else 1)
                                        val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                        context.contentResolver.update(uri, values, null, null)
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(playPauseIcon, contentDescription = "Pause/Resume", tint = playPauseTint)
                                }"""

# Replacing it with empty or nothing
content = content.replace(target, "")

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)
