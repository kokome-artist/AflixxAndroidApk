import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

# 1. Update list sorting
content = content.replace('activeDownloads = list', 'activeDownloads = list.sortedBy { it.id }')

# 2. Update delay
content = content.replace('delay(1000)', 'delay(2500)')

# 3. Update speed display
old_speed = """                                        val speedStr = if (download.speedBytesPerSec > 1024 * 1024) {
                                            String.format(java.util.Locale.US, "%.1f MB/s", download.speedBytesPerSec / (1024f * 1024f))
                                        } else if (download.speedBytesPerSec > 1024) {
                                            String.format(java.util.Locale.US, "%.1f KB/s", download.speedBytesPerSec / 1024f)
                                        } else {
                                            ""
                                        }"""

new_speed = """                                        val speedStr = if (download.speedBytesPerSec >= 1024 * 1024) {
                                            String.format(java.util.Locale.US, "%.1f MB/s", download.speedBytesPerSec / (1024f * 1024f))
                                        } else {
                                            String.format(java.util.Locale.US, "%.0f KB/s", download.speedBytesPerSec / 1024f)
                                        }"""
content = content.replace(old_speed, new_speed)

# 4. Update Resume logic
old_resume = """                                    val values = android.content.ContentValues()
                                    values.put("control", if (isPaused) 0 else 1) // 1 = pause, 0 = resume
                                    try {
                                        context.contentResolver.update(android.net.Uri.parse("content://downloads/my_downloads/${download.id}"), values, null, null)
                                    } catch(e: Exception) {"""

new_resume = """                                    val values = android.content.ContentValues()
                                    values.put("control", if (isPaused) 0 else 1) // 1 = pause, 0 = resume
                                    if (isPaused) {
                                        values.put("status", 190) // STATUS_PENDING
                                    }
                                    try {
                                        context.contentResolver.update(android.net.Uri.parse("content://downloads/my_downloads/${download.id}"), values, null, null)
                                    } catch(e: Exception) {"""

content = content.replace(old_resume, new_resume)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

