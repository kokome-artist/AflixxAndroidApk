import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

old_logic = """                                    try {
                                        val values = android.content.ContentValues()
                                        // 0 = no network (pause), 3 = wifi+mobile (resume)
                                        values.put("allowed_network_types", if (isPaused) 3 else 0)
                                        val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                        context.contentResolver.update(uri, values, null, null)
                                    } catch(e: Exception) {
                                        android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                                    }"""

new_logic = """                                    try {
                                        val values = android.content.ContentValues()
                                        // Workaround for Android 10+ DownloadManager Pause/Resume restriction
                                        // We pause by restricting allowed network types to 0.
                                        values.put("allowed_network_types", if (isPaused) 3 else 0) 
                                        values.put("control", 0) // Always force control to RUN so the network restriction governs it
                                        
                                        val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                        context.contentResolver.update(uri, values, null, null)
                                    } catch(e: Exception) {
                                        android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                                    }"""

content = content.replace(old_logic, new_logic)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

