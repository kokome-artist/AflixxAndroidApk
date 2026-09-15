import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

old_logic = """                                    val values = android.content.ContentValues()
                                    values.put("control", if (isPaused) 0 else 1) // 0 = RUN, 1 = PAUSED
                                    try {
                                        val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                        context.contentResolver.update(uri, values, null, null)
                                    } catch(e: Exception) {
                                        try {
                                            val uri = android.net.Uri.parse("content://downloads/all_downloads/${download.id}")
                                            context.contentResolver.update(uri, values, null, null)
                                        } catch (e2: Exception) {
                                            android.widget.Toast.makeText(context, "Error: ${e2.message}", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }"""

new_logic = """                                    try {
                                        val methodName = if (isPaused) "resumeDownload" else "pauseDownload"
                                        val method = android.app.DownloadManager::class.java.getDeclaredMethod(methodName, LongArray::class.java)
                                        method.isAccessible = true
                                        method.invoke(downloadManager, longArrayOf(download.id))
                                    } catch (e: Exception) {
                                        try {
                                            val values = android.content.ContentValues()
                                            values.put("control", if (isPaused) 0 else 1)
                                            val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                            context.contentResolver.update(uri, values, null, null)
                                        } catch(e2: Exception) {
                                            android.widget.Toast.makeText(context, "Cannot pause/resume: ${e2.localizedMessage}", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }"""

content = content.replace(old_logic, new_logic)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

