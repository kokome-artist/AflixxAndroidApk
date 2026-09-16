import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

old_pause_logic = """                                        val values = android.content.ContentValues()
                                        values.put("allowed_network_types", if (isPaused) 3 else 0) 
                                        values.put("control", 0) // Always set control to 0 to resume immediately"""

new_pause_logic = """                                        val values = android.content.ContentValues()
                                        // 1 is CONTROL_PAUSED, 0 is CONTROL_RUN
                                        values.put("control", if (isPaused) 0 else 1)"""

content = content.replace(old_pause_logic, new_pause_logic)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)
