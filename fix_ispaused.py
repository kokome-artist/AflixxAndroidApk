import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

# Make sure isPaused uses both STATUS_PAUSED checks
old_isPaused = "val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED"
new_isPaused = """val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED || 
                                               download.status == 193 || download.status == 194 || download.status == 195"""

content = content.replace(old_isPaused, new_isPaused)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

