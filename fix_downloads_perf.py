import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

# Replace block fetching files
old_fetch = """            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            files = dir?.listFiles()?.filter { file -> 
                file.extension in listOf("mp4", "mkv", "m3u8", "srt", "vtt") && !activeDownloads.any { it.title == file.name }
            }?.toList() ?: emptyList()"""

new_fetch = """            files = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                dir?.listFiles()?.filter { file -> 
                    file.extension in listOf("mp4", "mkv", "m3u8", "srt", "vtt") && !activeDownloads.any { it.title == file.name }
                }?.toList() ?: emptyList()
            }"""

content = content.replace(old_fetch, new_fetch)
content = content.replace("delay(2500)", "delay(2000)")

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

