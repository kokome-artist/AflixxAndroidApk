import re

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    content = f.read()

content = content.replace('Text("Downloads", color = Color.White)', 'Text("Downloads", color = Color.White, fontWeight = FontWeight.Bold)')
content = content.replace('Text("No downloaded videos yet.", color = Color.Gray)', 'Text("No downloaded videos yet.", color = Color.Gray, fontWeight = FontWeight.Bold)')
content = content.replace('Text("Downloading...", color = Color.Gray', 'Text("Downloading...", color = Color.Gray, fontWeight = FontWeight.Bold')
content = content.replace('Text("Completed", color = Color.Gray', 'Text("Completed", color = Color.Gray, fontWeight = FontWeight.Bold')

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(content)

